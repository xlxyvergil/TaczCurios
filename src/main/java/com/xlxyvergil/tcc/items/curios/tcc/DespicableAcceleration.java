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
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

/**
 * 宿主物品 {@code despicable_acceleration}：合并掉 1 个旧 id（{@code despicable_acceleration}）。
 *
 * <p>变体（id / 稀有度 / 枪型限制 / 对应旧类）：</p>
 * <ul>
 *   <li>{@code despicable_acceleration} / minecraft:rare / FIVE（rifle/sniper/smg/mg/rpg） /
 *       {@code DespicableAcceleration}</li>
 * </ul>
 *
 * <p><b>属性</b>（全部 {@code ADDITION}，均随融合等级缩放）：射速 {@code ROUNDS_PER_MINUTE}
 * + 通用伤害 {@code BULLET_GUNDAMAGE} + 七种枪型伤害
 * {@code BULLET_GUNDAMAGE_PISTOL/RIFLE/SHOTGUN/SNIPER/SMG/LMG/LAUNCHER}，
 * 后八条共用同一个 {@code damageReduction} 值。旧实现只在 {@code matchesRestriction}
 * 内声明、并按 {@code HashMap} 键集遍历；现在宿主恒声明（枪型不满足时由 {@code gated(...)}
 * 传中性值 0.0），声明顺序改为 tooltip 顺序，消除旧 {@code HashMap} 迭代顺序的不确定性。</p>
 *
 * <p><b>有意保留</b>：旧实现虽然把物品限制在五类主武器，却同样为 pistol / shotgun 声明伤害属性
 * （手持该类武器时本饰品本就不生效，这些修改器永不实际生效）。此处逐条保留，不裁剪语义。</p>
 *
 * <p><b>有意变更</b>：UUID 从硬编码字面量改为 {@code uuidFor(变体id, 属性)} 派生；
 * modifier 名统一为 {@code tcc.<变体id>.<属性>} 后缀。</p>
 */
public class DespicableAcceleration extends TccVariantCurioItem {

    public DespicableAcceleration(Item.Properties properties) {
        super(properties, "despicable_acceleration");
    }

    @Override
    protected void declareProfileModifiers(LivingEntity entity, ItemStack stack,
                                           VariantDefinition definition, TccVariantProfile profile) {
        String variantId = profile.variantId();
        FusionData data = FusionData.from(stack);

        double firingSpeedBoost = data.getActualValue(TccConfig.DESPICABLE_ACCELERATION_FIRE_RATE_BOOST.get());
        double damageReduction = data.getActualValue(TccConfig.DESPICABLE_ACCELERATION_DAMAGE_REDUCTION.get());

        apply(entity, profile, variantId, AttributeHelper.ROUNDS_PER_MINUTE, "rounds_per_minute", firingSpeedBoost);
        apply(entity, profile, variantId, AttributeHelper.BULLET_GUNDAMAGE, "general_damage", damageReduction);
        apply(entity, profile, variantId, AttributeHelper.BULLET_GUNDAMAGE_RIFLE, "rifle_damage", damageReduction);
        apply(entity, profile, variantId, AttributeHelper.BULLET_GUNDAMAGE_SNIPER, "sniper_damage", damageReduction);
        apply(entity, profile, variantId, AttributeHelper.BULLET_GUNDAMAGE_SMG, "smg_damage", damageReduction);
        apply(entity, profile, variantId, AttributeHelper.BULLET_GUNDAMAGE_LMG, "lmg_damage", damageReduction);
        apply(entity, profile, variantId, AttributeHelper.BULLET_GUNDAMAGE_LAUNCHER, "launcher_damage", damageReduction);
        apply(entity, profile, variantId, AttributeHelper.BULLET_GUNDAMAGE_PISTOL, "pistol_damage", damageReduction);
        apply(entity, profile, variantId, AttributeHelper.BULLET_GUNDAMAGE_SHOTGUN, "shotgun_damage", damageReduction);
    }

    private static void apply(LivingEntity entity, TccVariantProfile profile, String variantId,
                              net.minecraft.core.Holder<Attribute> attribute, String suffix, double value) {
        AttributeHelper.applyModifier(entity, attribute,
                gated(entity, profile, value),
                uuidFor(variantId, attribute),
                "tcc." + variantId + "." + suffix,
                AttributeModifier.Operation.ADD_VALUE);
    }

    @Override
    protected void removeVariantModifiers(LivingEntity entity) {
        for (String variantId : this.variantIds()) {
            AttributeHelper.removeModifier(entity, AttributeHelper.ROUNDS_PER_MINUTE,
                    uuidFor(variantId, AttributeHelper.ROUNDS_PER_MINUTE));
            AttributeHelper.removeModifier(entity, AttributeHelper.BULLET_GUNDAMAGE,
                    uuidFor(variantId, AttributeHelper.BULLET_GUNDAMAGE));
            AttributeHelper.removeModifier(entity, AttributeHelper.BULLET_GUNDAMAGE_RIFLE,
                    uuidFor(variantId, AttributeHelper.BULLET_GUNDAMAGE_RIFLE));
            AttributeHelper.removeModifier(entity, AttributeHelper.BULLET_GUNDAMAGE_SNIPER,
                    uuidFor(variantId, AttributeHelper.BULLET_GUNDAMAGE_SNIPER));
            AttributeHelper.removeModifier(entity, AttributeHelper.BULLET_GUNDAMAGE_SMG,
                    uuidFor(variantId, AttributeHelper.BULLET_GUNDAMAGE_SMG));
            AttributeHelper.removeModifier(entity, AttributeHelper.BULLET_GUNDAMAGE_LMG,
                    uuidFor(variantId, AttributeHelper.BULLET_GUNDAMAGE_LMG));
            AttributeHelper.removeModifier(entity, AttributeHelper.BULLET_GUNDAMAGE_LAUNCHER,
                    uuidFor(variantId, AttributeHelper.BULLET_GUNDAMAGE_LAUNCHER));
            AttributeHelper.removeModifier(entity, AttributeHelper.BULLET_GUNDAMAGE_PISTOL,
                    uuidFor(variantId, AttributeHelper.BULLET_GUNDAMAGE_PISTOL));
            AttributeHelper.removeModifier(entity, AttributeHelper.BULLET_GUNDAMAGE_SHOTGUN,
                    uuidFor(variantId, AttributeHelper.BULLET_GUNDAMAGE_SHOTGUN));
        }
    }

    @Override
    protected void appendVariantTooltip(ItemStack stack, @Nullable Level level,
                                        List<Component> tooltip, TooltipFlag flag, VariantDefinition definition) {
        FusionData data = FusionData.from(stack);

        double firingSpeedBoost = data.getActualValue(TccConfig.DESPICABLE_ACCELERATION_FIRE_RATE_BOOST.get()) * 100;
        double damageReduction = data.getActualValue(TccConfig.DESPICABLE_ACCELERATION_DAMAGE_REDUCTION.get()) * 100;

        tooltip.add(Component.literal(""));

        line(tooltip, firingSpeedBoost, AttributeHelper.ROUNDS_PER_MINUTE);
        line(tooltip, damageReduction, AttributeHelper.BULLET_GUNDAMAGE);
        line(tooltip, damageReduction, AttributeHelper.BULLET_GUNDAMAGE_RIFLE);
        line(tooltip, damageReduction, AttributeHelper.BULLET_GUNDAMAGE_SNIPER);
        line(tooltip, damageReduction, AttributeHelper.BULLET_GUNDAMAGE_SMG);
        line(tooltip, damageReduction, AttributeHelper.BULLET_GUNDAMAGE_LMG);
        line(tooltip, damageReduction, AttributeHelper.BULLET_GUNDAMAGE_LAUNCHER);
        line(tooltip, damageReduction, AttributeHelper.BULLET_GUNDAMAGE_PISTOL);
        line(tooltip, damageReduction, AttributeHelper.BULLET_GUNDAMAGE_SHOTGUN);

        tooltip.add(Component.literal(""));
    }

    private static void line(List<Component> tooltip, double value, net.minecraft.core.Holder<Attribute> attribute) {
        tooltip.add(BaseCurioItem.formatModifierTooltip(value, "%.0f%%",
                        Component.translatable(attribute.value().getDescriptionId()))
                .withStyle(ChatFormatting.GOLD));
    }

}
