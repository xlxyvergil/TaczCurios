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
 * 宿主物品 {@code fragment_shot}：合并掉 1 个旧 id（{@code fragment_shot}）。
 *
 * <p>变体（id / 稀有度 / 枪型限制 / 对应旧类）：</p>
 * <ul>
 *   <li>{@code fragment_shot} / minecraft:common / SHOTGUN / {@code FragmentShot}</li>
 * </ul>
 *
 * <p><b>属性</b>：无装备常驻属性——效果是「击杀后获得非叠加 Buff」：旧
 * {@code CurioCombatEventHandler} 在玩家击杀时判定 {@code hasCurioWithRestriction(player, FRAGMENT_SHOT)}，
 * 命中则 {@code applyNonStackingBuff(player, FragmentShotEffect, duration)}，
 * 该 Buff 自身按层数给霰弹枪暴击伤害（{@code MULTIPLY_BASE}）。
 * 本宿主只提供配置值与 tooltip；事件类/优先级/判据/动作已整理进本批报告，由事件切片统一接线。</p>
 *
 * <p><b>有意偏离</b>：旧 tooltip 的数值参数来自效果类常量
 * {@code FragmentShotEffect.VALUE_PER_LEVEL = 0.11}，而效果类尚未迁移到本工程，
 * 因此这里以 {@link #CRIT_DAMAGE_PER_STACK} 逐字保留该常量（数值未改动），
 * 待效果切片迁移后应改为引用效果类，避免两处定义漂移。</p>
 */
public class FragmentShot extends TccVariantCurioItem {

    /** 旧 {@code FragmentShotEffect.VALUE_PER_LEVEL}：每层霰弹枪暴击伤害加成（逐字保留）。 */
    private static final double CRIT_DAMAGE_PER_STACK = 0.11D;

    public FragmentShot(Item.Properties properties) {
        super(properties, "fragment_shot");
    }

    @Override
    protected void declareProfileModifiers(LivingEntity entity, ItemStack stack,
                                           VariantDefinition definition, TccVariantProfile profile) {
        // 不声明常驻属性：暴击伤害由击杀后获得的 Buff 提供（与旧实现一致）。
    }

    @Override
    protected void appendVariantTooltip(ItemStack stack, @Nullable Level level,
                                        List<Component> tooltip, TooltipFlag flag, VariantDefinition definition) {
        double baseCritDamage = FusionData.from(stack).getActualValue(CRIT_DAMAGE_PER_STACK) * 100;
        int duration = TccConfig.FRAGMENT_SHOT_DURATION.get();

        tooltip.add(Component.literal(""));

        tooltip.add(Component.translatable("item.tcc.fragment_shot.effect",
                        String.format("%+.0f", baseCritDamage), duration)
                .withStyle(ChatFormatting.BLUE));

        tooltip.add(Component.literal(""));
    }

}
