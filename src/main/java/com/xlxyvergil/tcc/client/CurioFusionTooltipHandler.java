package com.xlxyvergil.tcc.client;

import com.xlxyvergil.tcc.Tcc;
import com.xlxyvergil.tcc.util.FusionData;
import com.xlxyvergil.tcclib.items.BaseCurioItem;
import com.xlxyvergil.tcclib.registry.LibRarities;
import com.xlxyvergil.tcclib.variant.CurioVariantItem;
import com.xlxyvergil.tcclib.variant.VariantDefinition;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

/**
 * 融合信息 tooltip 层：把「融合等级」与「稀有度」两行插到物品名之后（index 1 起）。
 *
 * <p><b>与旧工程的分工差异：</b>旧 {@code client.CurioFusionTooltipHandler} 一件事全包——等级行、
 * 稀有度行、「限定：xxx」两行、限宽 160、底部夹紧。现在后三件已由 tcclib 的
 * {@code client.CurioTooltipHandler} 接管（限定行由 {@code LibClientTooltip.restrictionLines}
 * 插在 index 1，限宽与 {@code RESERVED_BOTTOM} 夹紧也在那边），本类只补回库里没做的那两行。</p>
 *
 * <p><b>为什么不走 {@code LibClientTooltip.registerExtension}：</b>扩展点是「追加到 tooltip 末尾」
 * （{@code TooltipBuilder} 只往 target 尾部写），而旧版的等级行必须紧跟物品名。要复刻旧顺序
 * 「名称 → 等级 → 稀有度 → 限定行」，只能在库把限定行插到 index 1 <b>之后</b>再往 index 1
 * 插一次，把它们顶下去，所以这里用独立订阅者 + {@link EventPriority#LOW}（库的
 * {@code CurioTooltipHandler.onTooltip} 是默认 NORMAL，先执行）。</p>
 *
 * <p><b>稀有度行不另造语言键：</b>直接取 {@link LibRarities#lines}，六档文本与旧
 * {@code tcc.tooltip.rarity.*} 逐字一致（库自带 {@code tooltip.minecraft.rarity.*} 与
 * {@code tooltip.tcclib.rarity.rift / rift_legacy}，其中 rift_legacy 就是旧的「星辉」）。</p>
 *
 * <p>{@code value = Dist.CLIENT}：专用服务器上 FML 的自动订阅扫描会跳过本类，不会加载
 * 任何客户端类。</p>
 */
@EventBusSubscriber(modid = Tcc.MODID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class CurioFusionTooltipHandler {

    /** 融合等级只对 TCC 饰品栏里的饰品显示（与升级配方 {@code isUpgradeableCurio} 同一判定）。 */
    private static final TagKey<Item> TCC_SLOT = TagKey.create(Registries.ITEM,
            ResourceLocation.fromNamespaceAndPath("curios", "tcc_slot"));

    /** 旧键名原样保留（新工程语言文件里仍在）。 */
    private static final String LEVEL_KEY = "tcc.tooltip.fusion_level";

    private CurioFusionTooltipHandler() {
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        if (stack.isEmpty()) {
            return;
        }
        // 与库同一道门：库里所有 tooltip 处理都只认 BaseCurioItem（含 CurioVariantItem 与 RivenItem）
        if (!(stack.getItem() instanceof BaseCurioItem)) {
            return;
        }

        List<Component> tooltip = event.getToolTip();
        List<Component> lines = new ArrayList<>(2);

        // ① 融合等级：仅 tcc_slot 槽位 + 可升级（RIFT / 原版四档），值夹到封顶等级
        FusionData data = FusionData.from(stack);
        if (stack.is(TCC_SLOT) && data.isUpgradeable()
                && net.minecraft.locale.Language.getInstance().has(LEVEL_KEY)) {
            int maxLevel = data.maxLevel();
            // 与旧实现一致：先取译文字符串再包 literal，不做额外着色（§ 全在语言值里）
            // 缺键保护：语言文件里没有该键时整行不出现，避免 tooltip 里冒出 "tcc.tooltip.fusion_level"
            lines.add(Component.literal(Component.translatable(LEVEL_KEY,
                    Math.min(data.level(), maxLevel), maxLevel).getString()));
        }

        // ② 稀有度整行：复用库的键与文本，缺键时库返回空列表（不会多出空行）
        ResourceLocation rarityId = rarityIdOf(stack);
        if (rarityId != null) {
            lines.addAll(LibRarities.lines(rarityId));
        }

        // ③ 限定行由库负责（LibClientTooltip.restrictionLines 已插在 index 1），这里不重复
        //
        // 槽位属性段标题（curios.modifiers.<槽位>）也由库统一摘除（tcclib 的 CurioTooltipHandler），
        // 这里不再重复一份：那段标题由 Curios 自己画，和 tcc 的融合等级/稀有度无关。
        if (lines.isEmpty()) {
            return;
        }
        tooltip.addAll(Math.min(1, tooltip.size()), lines);
    }

    /**
     * 取该物品栈当前稀有度在 {@link LibRarities} 里的 id。
     *
     * <p>变体物品优先读数据包定义上的 {@code rarity}（{@code minecraft:*} 或 {@code tcclib:rift_legacy}），
     * 这条路不依赖「Rarity → id」反查；{@code RivenItem} 这类直接持有 {@link Rarity} 的物品走反查。
     * {@code Rarity} 在 1.20.1 没有 id，库也没有反查方法，只能遍历 {@link LibRarities#declaredIds()}
     * 比较实例（登记表只有 6 项，开销可忽略）。</p>
     */
    @Nullable
    private static ResourceLocation rarityIdOf(ItemStack stack) {
        VariantDefinition definition = CurioVariantItem.definitionOf(stack);
        if (definition != null && definition.rarityId() != null
                && LibRarities.isDeclared(definition.rarityId())) {
            return definition.rarityId();
        }
        Rarity rarity = stack.getRarity();
        if (rarity == null) {
            return null;
        }
        for (ResourceLocation id : LibRarities.declaredIds()) {
            if (LibRarities.get(id) == rarity) {
                return id;
            }
        }
        return null;
    }
}
