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
 * 宿主物品 {@code malignant_spread}：合并掉 1 个变体。
 *
 * <p>变体（id / 稀有度 / 枪型限制）：</p>
 * <ul>
 *   <li>{@code malignant_spread} / minecraft:rare / SHOTGUN</li>
 * </ul>
 *
 * <p><b>属性</b>：霰弹枪子弹伤害（{@code BULLET_GUNDAMAGE_SHOTGUN}）与 {@code INACCURACY}，均 {@code ADDITION}。
 * 条件只有「霰弹枪限制」，改为恒声明两条、不满足时由 {@code gated(...)} 给中性值 {@code 0.0D}。</p>
 */
public class MalignantSpread extends TccVariantCurioItem {

    public MalignantSpread(Item.Properties properties) {
        super(properties, "malignant_spread");
    }

    @Override
    protected void declareProfileModifiers(LivingEntity entity, ItemStack stack,
                                           VariantDefinition definition, TccVariantProfile profile) {
        String variantId = profile.variantId();
        double damageBoost = FusionData.from(stack)
                .getActualValue(TccConfig.MALIGNANT_SPREAD_DAMAGE_BOOST.get());
        double inaccuracyBoost = FusionData.from(stack)
                .getActualValue(TccConfig.MALIGNANT_SPREAD_ACCURACY_REDUCTION.get());

        AttributeHelper.applyModifier(entity, AttributeHelper.BULLET_GUNDAMAGE_SHOTGUN,
                gated(entity, profile, damageBoost),
                uuidFor(variantId, AttributeHelper.BULLET_GUNDAMAGE_SHOTGUN),
                "tcc." + variantId + ".damage",
                AttributeModifier.Operation.ADD_VALUE);

        AttributeHelper.applyModifier(entity, AttributeHelper.INACCURACY,
                gated(entity, profile, inaccuracyBoost),
                uuidFor(variantId, AttributeHelper.INACCURACY),
                "tcc." + variantId + ".inaccuracy",
                AttributeModifier.Operation.ADD_VALUE);
    }

    @Override
    protected void removeVariantModifiers(LivingEntity entity) {
        for (String variantId : this.variantIds()) {
            AttributeHelper.removeModifier(entity, AttributeHelper.BULLET_GUNDAMAGE_SHOTGUN,
                    uuidFor(variantId, AttributeHelper.BULLET_GUNDAMAGE_SHOTGUN));
            AttributeHelper.removeModifier(entity, AttributeHelper.INACCURACY,
                    uuidFor(variantId, AttributeHelper.INACCURACY));
        }
    }

    @Override
    protected void appendVariantTooltip(ItemStack stack, @Nullable Level level,
                                        List<Component> tooltip, TooltipFlag flag, VariantDefinition definition) {
        FusionData fusion = FusionData.from(stack);
        double damageBoost = fusion.getActualValue(TccConfig.MALIGNANT_SPREAD_DAMAGE_BOOST.get()) * 100;
        double inaccuracyBoost = fusion.getActualValue(TccConfig.MALIGNANT_SPREAD_ACCURACY_REDUCTION.get()) * 100;

        tooltip.add(Component.literal(""));

        tooltip.add(BaseCurioItem.formatModifierTooltip(damageBoost, "%.0f%%",
                        Component.translatable(AttributeHelper.BULLET_GUNDAMAGE_SHOTGUN.value().getDescriptionId()))
                .withStyle(ChatFormatting.GOLD));
        tooltip.add(BaseCurioItem.formatModifierTooltip(inaccuracyBoost, "%.0f%%",
                        Component.translatable(AttributeHelper.INACCURACY.value().getDescriptionId()))
                .withStyle(ChatFormatting.GOLD));

        tooltip.add(Component.literal(""));
    }

}
