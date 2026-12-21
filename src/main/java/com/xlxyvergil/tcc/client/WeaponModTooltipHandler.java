package com.xlxyvergil.tcc.client;

import com.xlxyvergil.tcc.Tcc;
import com.xlxyvergil.tcclib.weapon.WeaponModSlotTooltip;
import com.xlxyvergil.tcclib.weapon.api.WeaponModItem;
import com.xlxyvergil.tcclib.weapon.api.WeaponModProfile;
import com.xlxyvergil.tcclib.weapon.api.WeaponRestriction;
import com.xlxyvergil.tcclib.fusion.FusionData;
import com.xlxyvergil.tcclib.registry.LibRarities;
import com.xlxyvergil.tcclib.util.GunTypeChecker;
import com.xlxyvergil.tcclib.variant.plain.ItemVariantDefinition;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.core.registries.Registries;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.RenderTooltipEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

/**
 * 武器改装件 tooltip 层（取代旧版改装件融合 tooltip 处理器与库的改装件 tooltip 事件入口）。
 *
 * <p>只对 {@link WeaponModItem}（含内置宿主与裂罅）生效，集中处理改装件的显示行为：</p>
 * <ol>
 *   <li>融合等级行：仅 {@code tcc:weapon_mods} 标签内、可升级（封顶等级 &gt; 0）且语言键存在时显示；</li>
 *   <li>稀有度整行：取 {@link LibRarities#lines}（数据包定义的 rarity，退回物品当前稀有度反查）；</li>
 *   <li>槽位类型行：调用 TCCLib {@link WeaponModSlotTooltip}，按变体数据包声明与实际槽组定义输出
 *       「槽位：普通改装槽 / 特殊功能槽 / 赋能槽」；</li>
 *   <li>武器类型限定行：按变体画像的 {@link WeaponRestriction} 输出「限定：近战武器 / 全枪械 / 限定枪械：…」；</li>
 *   <li>以上四类行一起插在物品名之后（index 1），顺序 等级 → 稀有度 → 槽位 → 限定；各宿主自己的效果行由
 *       {@code appendVariantTooltip} 生成，排在这些行之后；</li>
 *   <li>渲染阶段：tooltip 限宽 160，并把底部夹到屏幕底部预留 64px 之上。</li>
 * </ol>
 *
 * <p>{@code value = Dist.CLIENT}：专用服务器上 FML 的自动订阅扫描会跳过本类，不会加载客户端类。</p>
 */
@EventBusSubscriber(modid = Tcc.MODID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class WeaponModTooltipHandler {

    /** 合并后的改装件权威清单标签（与升级/分解判定同一份数据）。 */
    private static final TagKey<Item> WEAPON_MODS_TAG = TagKey.create(Registries.ITEM,
            ResourceLocation.fromNamespaceAndPath(Tcc.MODID, "weapon_mods"));

    /** 融合等级行语言键（沿用旧键名，不新增）。 */
    private static final String LEVEL_KEY = "tcc.tooltip.fusion_level";

    /** tooltip 宽度上限（像素），与旧版改装件 tooltip 一致。 */
    private static final int MAX_TOOLTIP_WIDTH = 160;

    /** 屏幕底部为其它模组的固定 UI（如 JEI 面板）预留的高度。 */
    private static final int RESERVED_BOTTOM = 64;

    private WeaponModTooltipHandler() {
    }

    /** 物品提示文本：把等级、稀有度、槽位类型、限定行插到物品名下方（index 1）。 */
    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        if (stack.isEmpty() || !(stack.getItem() instanceof WeaponModItem)) {
            return;
        }
        List<Component> tooltip = event.getToolTip();
        List<Component> lines = new ArrayList<>(5);

        // ① 融合等级：仅 tcc:weapon_mods 标签内 + 可升级的改装件
        FusionData data = FusionData.from(stack);
        if (stack.is(WEAPON_MODS_TAG) && data.isUpgradeable() && Language.getInstance().has(LEVEL_KEY)) {
            int maxLevel = data.maxLevel();
            lines.add(Component.literal(Component.translatable(LEVEL_KEY,
                    Math.min(data.level(), maxLevel), maxLevel).getString()));
        }

        // ② 稀有度整行：缺键时库返回空列表（不会多出空行）
        ResourceLocation rarityId = rarityIdOf(stack);
        if (rarityId != null) {
            lines.addAll(LibRarities.lines(rarityId));
        }

        // ③ 槽位类型行
        lines.addAll(WeaponModSlotTooltip.lines(stack));

        // ④ 武器类型限定行
        lines.addAll(restrictionLines(stack));

        if (lines.isEmpty()) {
            return;
        }
        tooltip.addAll(Math.min(1, tooltip.size()), lines);
    }

    /** 限宽：改装件 tooltip 压到 160px 以内，避免宽屏下伸进其它模组 UI。 */
    @SubscribeEvent
    public static void onGatherComponents(RenderTooltipEvent.GatherComponents event) {
        if (!(event.getItemStack().getItem() instanceof WeaponModItem)) {
            return;
        }
        int max = event.getMaxWidth();
        if (max < 0 || max > MAX_TOOLTIP_WIDTH) {
            event.setMaxWidth(MAX_TOOLTIP_WIDTH);
        }
    }

    /** 底部夹紧：把 tooltip 往上夹，底边不进入屏幕底部的预留区域。 */
    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onTooltipPre(RenderTooltipEvent.Pre event) {
        if (!(event.getItemStack().getItem() instanceof WeaponModItem)) {
            return;
        }
        Font font = event.getFont();
        int height = 8; // 上下内边距
        for (ClientTooltipComponent component : event.getComponents()) {
            height += component.getHeight();
        }
        int screenHeight = event.getScreenHeight();
        int desiredY = Math.max(4, screenHeight - RESERVED_BOTTOM - height);
        int maxAnchorY = desiredY + 12;
        if (event.getY() > maxAnchorY) {
            event.setY(maxAnchorY);
        }
    }

    // ------------------------------------------------------------------ 内部

    /**
     * 取该物品栈当前稀有度在 {@link LibRarities} 里的 id：变体物品优先读定义上的 {@code rarity}；
     * 没有定义（或定义稀有度未登记）时按物品当前 {@link Rarity} 反查已登记表。
     */
    @Nullable
    private static ResourceLocation rarityIdOf(ItemStack stack) {
        ItemVariantDefinition definition = WeaponModItem.definitionOf(stack);
        if (definition != null && definition.rarityId() != null
                && LibRarities.isDeclared(definition.rarityId())) {
            return definition.rarityId();
        }
        // 1.21.1：稀有度是 DataComponents.RARITY 组件，经 ItemStack#getRarity 读取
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

    /**
     * 武器类型限定行：不设限 → 无；近战专属 → 近战两行；全枪械 → 全枪械两行；其余按枪型列表
     * 由 {@link GunTypeChecker#formatGunTypes} 本地化后输出「限定枪械：xxx」两行。
     * 键缺失时整行跳过（不把原始键名塞进 tooltip）。
     */
    private static List<Component> restrictionLines(ItemStack stack) {
        if (!(stack.getItem() instanceof WeaponModItem item)) {
            return List.of();
        }
        WeaponModProfile profile = item.profileOf(stack);
        if (profile == null) {
            return List.of();
        }
        WeaponRestriction restriction = profile.restriction();
        if (restriction == null || restriction.isAny()) {
            return List.of();
        }
        List<Component> lines = new ArrayList<>(2);
        if (restriction.isMeleeOnly()) {
            addLineIfTranslated(lines, "tooltip.tcclib.restricted_melee.line1");
            addLineIfTranslated(lines, "tooltip.tcclib.restricted_melee.line2");
            return lines;
        }
        if (restriction.isBowOnly()) {
            addLineIfTranslated(lines, "tooltip.tcclib.restricted_bow.line1");
            addLineIfTranslated(lines, "tooltip.tcclib.restricted_bow.line2");
            return lines;
        }
        List<String> gunTypes = restriction.gunTypes();
        if (gunTypes == null || gunTypes.isEmpty()) {
            return List.of();
        }
        if (gunTypes.equals(GunTypeChecker.ALL_GUN_TYPES_LIST)) {
            addLineIfTranslated(lines, "tooltip.tcclib.restricted_all_guns.line1");
            addLineIfTranslated(lines, "tooltip.tcclib.restricted_all_guns.line2");
            return lines;
        }
        String formatted = GunTypeChecker.formatGunTypes(gunTypes);
        addLineIfTranslated(lines, "tooltip.tcclib.restricted_gun_types.line1");
        addLineIfTranslated(lines, "tooltip.tcclib.restricted_gun_types.line2", formatted);
        return lines;
    }

    /** 键缺失时整行跳过；存在时按有无参数组装。 */
    private static void addLineIfTranslated(List<Component> lines, String translationKey, Object... args) {
        if (!Language.getInstance().has(translationKey)) {
            return;
        }
        lines.add(args.length == 0
                ? Component.translatable(translationKey)
                : Component.translatable(translationKey, args));
    }
}
