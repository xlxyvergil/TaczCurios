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
 * 宿主物品 {@code heavy_caliber_tag}：合并掉 1 个变体。
 *
 * <p>变体（id / 稀有度 / 枪型限制）：</p>
 * <ul>
 *   <li>{@code heavy_caliber_tag} / minecraft:rare / FIVE</li>
 * </ul>
 *
 * <p><b>属性</b>：5 条枪型专属子弹伤害（{@code BULLET_GUNDAMAGE_RIFLE / SNIPER / SMG / LMG / LAUNCHER}）
 * 与 {@code INACCURACY}，全部 {@code ADDITION}。旧实现只在枪型限制成立时声明（不成立走
 * {@code removeModifiers}）；新框架下收集模式无法撤销，因此改为<b>恒声明 6 条</b>，
 * 枪型不满足时由 {@code gated(...)} 给中性值 {@code 0.0D}。</p>
 */
public class HeavyCaliberTag extends TccVariantCurioItem {

    public HeavyCaliberTag(Item.Properties properties) {
        super(properties, "heavy_caliber_tag");
    }

    @Override
    protected void declareProfileModifiers(LivingEntity entity, ItemStack stack,
                                           VariantDefinition definition, TccVariantProfile profile) {
        String variantId = profile.variantId();
        double damageBoost = FusionData.from(stack)
                .getActualValue(TccConfig.HEAVY_CALIBER_TAG_DAMAGE_BOOST.get());
        double inaccuracyBoost = FusionData.from(stack)
                .getActualValue(TccConfig.HEAVY_CALIBER_TAG_INACCURACY_BOOST.get());

        applyGunDamage(entity, profile, variantId, AttributeHelper.BULLET_GUNDAMAGE_RIFLE, damageBoost, "rifle_damage");
        applyGunDamage(entity, profile, variantId, AttributeHelper.BULLET_GUNDAMAGE_SNIPER, damageBoost, "sniper_damage");
        applyGunDamage(entity, profile, variantId, AttributeHelper.BULLET_GUNDAMAGE_SMG, damageBoost, "smg_damage");
        applyGunDamage(entity, profile, variantId, AttributeHelper.BULLET_GUNDAMAGE_LMG, damageBoost, "lmg_damage");
        applyGunDamage(entity, profile, variantId, AttributeHelper.BULLET_GUNDAMAGE_LAUNCHER, damageBoost, "launcher_damage");

        AttributeHelper.applyModifier(entity, AttributeHelper.INACCURACY,
                gated(entity, profile, inaccuracyBoost),
                uuidFor(variantId, AttributeHelper.INACCURACY),
                "tcc." + variantId + ".inaccuracy",
                AttributeModifier.Operation.ADD_VALUE);
    }

    /** 5 条伤害加成的单一写法：属性不同、数值与修饰符名按枪型区分。 */
    private static void applyGunDamage(LivingEntity entity, TccVariantProfile profile, String variantId,
                                       net.minecraft.core.Holder<Attribute> attribute, double value, String modifierName) {
        AttributeHelper.applyModifier(entity, attribute,
                gated(entity, profile, value),
                uuidFor(variantId, attribute),
                "tcc." + variantId + "." + modifierName,
                AttributeModifier.Operation.ADD_VALUE);
    }

    @Override
    protected void removeVariantModifiers(LivingEntity entity) {
        for (String variantId : this.variantIds()) {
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
            AttributeHelper.removeModifier(entity, AttributeHelper.INACCURACY,
                    uuidFor(variantId, AttributeHelper.INACCURACY));
        }
    }

    @Override
    protected void appendVariantTooltip(ItemStack stack, @Nullable Level level,
                                        List<Component> tooltip, TooltipFlag flag, VariantDefinition definition) {
        FusionData fusion = FusionData.from(stack);
        double damageBoost = fusion.getActualValue(TccConfig.HEAVY_CALIBER_TAG_DAMAGE_BOOST.get()) * 100;
        double inaccuracyBoost = fusion.getActualValue(TccConfig.HEAVY_CALIBER_TAG_INACCURACY_BOOST.get()) * 100;

        tooltip.add(Component.literal(""));

        tooltip.add(BaseCurioItem.formatModifierTooltip(damageBoost, "%.0f%%",
                        Component.translatable(AttributeHelper.BULLET_GUNDAMAGE_RIFLE.value().getDescriptionId()))
                .withStyle(ChatFormatting.GOLD));
        tooltip.add(BaseCurioItem.formatModifierTooltip(damageBoost, "%.0f%%",
                        Component.translatable(AttributeHelper.BULLET_GUNDAMAGE_SNIPER.value().getDescriptionId()))
                .withStyle(ChatFormatting.GOLD));
        tooltip.add(BaseCurioItem.formatModifierTooltip(damageBoost, "%.0f%%",
                        Component.translatable(AttributeHelper.BULLET_GUNDAMAGE_SMG.value().getDescriptionId()))
                .withStyle(ChatFormatting.GOLD));
        tooltip.add(BaseCurioItem.formatModifierTooltip(damageBoost, "%.0f%%",
                        Component.translatable(AttributeHelper.BULLET_GUNDAMAGE_LMG.value().getDescriptionId()))
                .withStyle(ChatFormatting.GOLD));
        tooltip.add(BaseCurioItem.formatModifierTooltip(damageBoost, "%.0f%%",
                        Component.translatable(AttributeHelper.BULLET_GUNDAMAGE_LAUNCHER.value().getDescriptionId()))
                .withStyle(ChatFormatting.GOLD));
        tooltip.add(BaseCurioItem.formatModifierTooltip(inaccuracyBoost, "%.0f%%",
                        Component.translatable(AttributeHelper.INACCURACY.value().getDescriptionId()))
                .withStyle(ChatFormatting.GOLD));

        tooltip.add(Component.literal(""));
    }

}
