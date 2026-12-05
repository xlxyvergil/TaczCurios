package com.xlxyvergil.tcc.items.curios.tcc;

import com.xlxyvergil.tcc.config.TccConfig;
import com.xlxyvergil.tcc.items.variants.TccVariantCurioItem;
import com.xlxyvergil.tcc.items.variants.TccVariantProfile;
import com.xlxyvergil.tcc.util.FusionData;
import com.xlxyvergil.tcclib.items.BaseCurioItem;
import com.xlxyvergil.tcclib.util.AttributeHelper;
import com.xlxyvergil.tcclib.variant.VariantDefinition;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

/**
 * 宿主物品 {@code hollow_point}：合并掉 1 个旧 id（{@code hollow_point}）。
 *
 * <p>变体（id / 稀有度 / 枪型限制 / 对应旧类）：</p>
 * <ul>
 *   <li>{@code hollow_point} / minecraft:rare / PISTOL / {@code HollowPoint}</li>
 * </ul>
 *
 * <p><b>属性</b>：{@code CRIT_DAMAGE} 与 {@code BULLET_GUNDAMAGE_PISTOL} 两条
 * {@code MULTIPLY_BASE}，随融合等级缩放；手枪伤害键默认负值（{@code -0.01}），
 * 即「用伤害换暴击伤害」，与原值同号。</p>
 *
 * <p><b>有意变更</b>：旧实现在 {@code matchesRestriction} 不满足时走 else 分支 remove；
 * 现在恒声明，条件不满足由 {@code gated(...)} 传中性值 0.0（收集模式下 remove 是空操作）。
 * 手枪枪型守卫由基类按 profile 判定，本类不重复写。</p>
 */
public class HollowPoint extends TccVariantCurioItem {

    public HollowPoint(Item.Properties properties) {
        super(properties, "hollow_point");
    }

    @Override
    protected void declareProfileModifiers(LivingEntity entity, ItemStack stack,
                                            VariantDefinition definition, TccVariantProfile profile) {
        String variantId = profile.variantId();
        FusionData data = FusionData.from(stack);

        AttributeHelper.applyModifier(entity, AttributeHelper.CRIT_DAMAGE,
                gated(entity, profile, data.getActualValue(TccConfig.HOLLOW_POINT_CRIT_DAMAGE.get())),
                uuidFor(variantId, AttributeHelper.CRIT_DAMAGE),
                "tcc." + variantId + ".crit_damage",
                AttributeModifier.Operation.ADD_MULTIPLIED_BASE);

        AttributeHelper.applyModifier(entity, AttributeHelper.BULLET_GUNDAMAGE_PISTOL,
                gated(entity, profile, data.getActualValue(TccConfig.HOLLOW_POINT_PISTOL_DAMAGE_REDUCTION.get())),
                uuidFor(variantId, AttributeHelper.BULLET_GUNDAMAGE_PISTOL),
                "tcc." + variantId + ".pistol_damage",
                AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
    }

    @Override
    protected void removeVariantModifiers(LivingEntity entity) {
        for (String variantId : this.variantIds()) {
            AttributeHelper.removeModifier(entity, AttributeHelper.CRIT_DAMAGE,
                    uuidFor(variantId, AttributeHelper.CRIT_DAMAGE));
            AttributeHelper.removeModifier(entity, AttributeHelper.BULLET_GUNDAMAGE_PISTOL,
                    uuidFor(variantId, AttributeHelper.BULLET_GUNDAMAGE_PISTOL));
        }
    }

    @Override
    protected void appendVariantTooltip(ItemStack stack, @Nullable Level level,
                                         List<Component> tooltip, TooltipFlag flag, VariantDefinition definition) {
        FusionData data = FusionData.from(stack);

        tooltip.add(Component.literal(""));

        tooltip.add(BaseCurioItem.formatModifierTooltip(
                        data.getActualValue(TccConfig.HOLLOW_POINT_CRIT_DAMAGE.get()) * 100, "%.0f%%",
                        Component.translatable(AttributeHelper.CRIT_DAMAGE.value().getDescriptionId()))
                .withStyle(ChatFormatting.GOLD));
        tooltip.add(BaseCurioItem.formatModifierTooltip(
                        data.getActualValue(TccConfig.HOLLOW_POINT_PISTOL_DAMAGE_REDUCTION.get()) * 100, "%.0f%%",
                        Component.translatable(AttributeHelper.BULLET_GUNDAMAGE_PISTOL.value().getDescriptionId()))
                .withStyle(ChatFormatting.GOLD));

        tooltip.add(Component.literal(""));
    }
}
