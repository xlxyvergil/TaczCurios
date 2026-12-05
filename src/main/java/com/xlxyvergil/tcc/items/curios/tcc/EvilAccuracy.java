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
 * 宿主物品 {@code evil_accuracy}：合并掉 1 个旧 id（{@code evil_accuracy}）。
 *
 * <p>变体（id / 稀有度 / 枪型限制 / 对应旧类）：</p>
 * <ul>
 *   <li>{@code evil_accuracy} / minecraft:rare / ALL7 / {@code EvilAccuracy}</li>
 * </ul>
 *
 * <p><b>属性</b>（均 {@code ADDITION}，随融合等级缩放）：后坐力 {@code RECOIL}
 * （配置值为负，即降低后坐力）与射速 {@code ROUNDS_PER_MINUTE}（配置值为负，即降低射速）。
 * 旧实现包在 {@code matchesRestriction} 里；现在宿主恒声明，枪型不满足由 {@code gated(...)}
 * 传 0.0。</p>
 *
 * <p><b>有意变更</b>：UUID 由硬编码字面量改为 {@code uuidFor(变体id, 属性)} 派生；
 * tooltip 走 {@link BaseCurioItem#formatModifierTooltip}
 * （数值与配色同旧实现：GOLD，{@code %.0f%%}）。</p>
 */
public class EvilAccuracy extends TccVariantCurioItem {

    public EvilAccuracy(Item.Properties properties) {
        super(properties, "evil_accuracy");
    }

    @Override
    protected void declareProfileModifiers(LivingEntity entity, ItemStack stack,
                                           VariantDefinition definition, TccVariantProfile profile) {
        String variantId = profile.variantId();
        FusionData data = FusionData.from(stack);

        double recoilReduction = data.getActualValue(TccConfig.EVIL_ACCURACY_RECOIL_REDUCTION.get());
        double fireRateReduction = data.getActualValue(TccConfig.EVIL_ACCURACY_FIRE_RATE_REDUCTION.get());

        AttributeHelper.applyModifier(entity, AttributeHelper.RECOIL,
                gated(entity, profile, recoilReduction),
                uuidFor(variantId, AttributeHelper.RECOIL),
                "tcc." + variantId + ".recoil",
                AttributeModifier.Operation.ADD_VALUE);

        AttributeHelper.applyModifier(entity, AttributeHelper.ROUNDS_PER_MINUTE,
                gated(entity, profile, fireRateReduction),
                uuidFor(variantId, AttributeHelper.ROUNDS_PER_MINUTE),
                "tcc." + variantId + ".rounds_per_minute",
                AttributeModifier.Operation.ADD_VALUE);
    }

    @Override
    protected void removeVariantModifiers(LivingEntity entity) {
        for (String variantId : this.variantIds()) {
            AttributeHelper.removeModifier(entity, AttributeHelper.RECOIL,
                    uuidFor(variantId, AttributeHelper.RECOIL));
            AttributeHelper.removeModifier(entity, AttributeHelper.ROUNDS_PER_MINUTE,
                    uuidFor(variantId, AttributeHelper.ROUNDS_PER_MINUTE));
        }
    }

    @Override
    protected void appendVariantTooltip(ItemStack stack, @Nullable Level level,
                                        List<Component> tooltip, TooltipFlag flag, VariantDefinition definition) {
        FusionData data = FusionData.from(stack);

        double recoilReduction = data.getActualValue(TccConfig.EVIL_ACCURACY_RECOIL_REDUCTION.get()) * 100;
        double fireRateReduction = data.getActualValue(TccConfig.EVIL_ACCURACY_FIRE_RATE_REDUCTION.get()) * 100;

        tooltip.add(Component.literal(""));

        tooltip.add(BaseCurioItem.formatModifierTooltip(recoilReduction, "%.0f%%",
                        Component.translatable(AttributeHelper.RECOIL.value().getDescriptionId()))
                .withStyle(ChatFormatting.GOLD));

        tooltip.add(BaseCurioItem.formatModifierTooltip(fireRateReduction, "%.0f%%",
                        Component.translatable(AttributeHelper.ROUNDS_PER_MINUTE.value().getDescriptionId()))
                .withStyle(ChatFormatting.GOLD));

        tooltip.add(Component.literal(""));
    }

}
