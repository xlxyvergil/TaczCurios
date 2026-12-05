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
 * 宿主物品 {@code weakness_mastery}：合并掉 2 个变体。
 *
 * <p>变体（id / 稀有度 / 枪型限制）：</p>
 * <ul>
 *   <li>{@code weakness_mastery} / minecraft:uncommon / PISTOL（base）</li>
 *   <li>{@code weakness_mastery_prime} / minecraft:epic / PISTOL</li>
 * </ul>
 *
 * <p><b>属性</b>：暴击伤害（{@code CRIT_DAMAGE}）的 {@code MULTIPLY_BASE}，随融合等级缩放；
 * 两个变体同属性不同数值，按变体分派。恒声明，枪型限制不满足时由 {@code gated(...)} 传中性值 0.0。</p>
 */
public class WeaknessMastery extends TccVariantCurioItem {

    public WeaknessMastery(Item.Properties properties) {
        super(properties, "weakness_mastery", "weakness_mastery_prime");
    }

    /** 该变体的暴击伤害加成基础值（0 级），base 键平铺、prime 键下沉在 {@code weakness_mastery_prime} 段。 */
    private static double critDamageBoost(String variantId) {
        return "weakness_mastery_prime".equals(variantId)
                ? TccConfig.WEAKNESS_MASTERY_PRIME_CRIT_DAMAGE.get()
                : TccConfig.WEAKNESS_MASTERY_CRIT_DAMAGE.get();
    }

    /** prime 变体在 tooltip 中用白色，base 用青色（沿用旧实现）。 */
    private static ChatFormatting tooltipColor(String variantId) {
        return "weakness_mastery_prime".equals(variantId) ? ChatFormatting.WHITE : ChatFormatting.AQUA;
    }

    @Override
    protected void declareProfileModifiers(LivingEntity entity, ItemStack stack,
                                            VariantDefinition definition, TccVariantProfile profile) {
        String variantId = profile.variantId();
        double value = FusionData.from(stack).getActualValue(critDamageBoost(variantId));

        AttributeHelper.applyModifier(entity, AttributeHelper.CRIT_DAMAGE,
                gated(entity, profile, value),
                uuidFor(variantId, AttributeHelper.CRIT_DAMAGE),
                "tcc." + variantId + ".crit_damage",
                AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
    }

    @Override
    protected void removeVariantModifiers(LivingEntity entity) {
        for (String variantId : this.variantIds()) {
            AttributeHelper.removeModifier(entity, AttributeHelper.CRIT_DAMAGE,
                    uuidFor(variantId, AttributeHelper.CRIT_DAMAGE));
        }
    }

    @Override
    protected void appendVariantTooltip(ItemStack stack, @Nullable Level level,
                                        List<Component> tooltip, TooltipFlag flag, VariantDefinition definition) {
        String variantId = definition.id().getPath();
        double value = FusionData.from(stack).getActualValue(critDamageBoost(variantId)) * 100;

        tooltip.add(Component.literal(""));
        tooltip.add(BaseCurioItem.formatModifierTooltip(value, "%.0f%%",
                        Component.translatable(AttributeHelper.CRIT_DAMAGE.value().getDescriptionId()))
                .withStyle(tooltipColor(variantId)));
        tooltip.add(Component.literal(""));
    }

}
