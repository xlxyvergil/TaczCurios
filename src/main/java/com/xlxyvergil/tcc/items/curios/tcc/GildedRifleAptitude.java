package com.xlxyvergil.tcc.items.curios.tcc;

import com.xlxyvergil.tcc.config.TccConfig;
import com.xlxyvergil.tcc.items.variants.TccVariantCurioItem;
import com.xlxyvergil.tcc.items.variants.TccVariantProfile;
import com.xlxyvergil.tcc.util.FusionData;
import com.xlxyvergil.tcclib.variant.VariantDefinition;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

/**
 * 宿主物品 {@code gilded_rifle_aptitude}：合并掉 1 个旧 id（{@code gilded_rifle_aptitude}）。
 *
 * <p>变体（id / 稀有度 / 枪型限制 / 对应旧类）：</p>
 * <ul>
 *   <li>{@code gilded_rifle_aptitude} / minecraft:epic / FIVE（rifle/sniper/smg/mg/rpg） /
 *       {@code GildedRifleAptitude}</li>
 * </ul>
 *
 * <p><b>为什么是独立宿主而不是某个 base 的 gilded 变体</b>：旧工程只有
 * {@code GildedRifleAptitude.java}，没有 {@code RifleAptitude.java} 本体；
 * {@code MERGE-PLAN.md} §0.2 的 57 id 清单、§1.1 宿主总表、本工程
 * {@code TccVariantRestrictions} 与 {@code curio_variants/gilded_rifle_aptitude.json} 也一致
 * 把它登记为单变体宿主（旧 id 数 = 1）。因此本类是宿主本体，不存在需要归并的 base 宿主。</p>
 *
 * <p><b>属性</b>：无装备常驻属性——伤害乘算发生在 {@code LivingIncomingDamageEvent} 里（目标每有一种
 * HARMFUL 效果就乘 {@code 1 + n * perHarmful}，见旧 {@code CurioCombatEventHandler#onLivingHurt}
 * 的 {@code LOW} 优先级处理器，与 {@code condition_overload} 同处）。本宿主只提供配置值与 tooltip，
 * 触发点已由 {@code event.CurioCombatBuffHandler#onLivingHurt}（{@code EventPriority.LOW}）接线，
 * 经 {@code applyHarmfulMultiplier(..., TccItems.GILDED_RIFLE_APTITUDE, ...)} 施加。</p>
 *
 * <p><b>有意变更</b>：tooltip 保留旧的 {@code item.tcc.gilded_rifle_aptitude.effect} 键
 * （没有可命名的常驻属性），参数为 0 级融合后的 {@code perHarmful * 100}，配色沿用旧的 WHITE。</p>
 */
public class GildedRifleAptitude extends TccVariantCurioItem {

    public GildedRifleAptitude(Item.Properties properties) {
        super(properties, "gilded_rifle_aptitude");
    }

    @Override
    protected void declareProfileModifiers(LivingEntity entity, ItemStack stack,
                                           VariantDefinition definition, TccVariantProfile profile) {
        // 不声明任何常驻属性：伤害乘算由 LivingIncomingDamageEvent 读取配置后直接乘算（与旧实现一致）。
    }

    @Override
    protected void appendVariantTooltip(ItemStack stack, @Nullable Level level,
                                        List<Component> tooltip, TooltipFlag flag, VariantDefinition definition) {
        double perHarmful = FusionData.from(stack).getActualValue(TccConfig.GILDED_RIFLE_APTITUDE_PER_HARMFUL.get()) * 100;

        tooltip.add(Component.literal(""));

        tooltip.add(Component.translatable("item.tcc.gilded_rifle_aptitude.effect",
                        String.format("%+.0f", perHarmful))
                .withStyle(ChatFormatting.WHITE));

        tooltip.add(Component.literal(""));
    }

}
