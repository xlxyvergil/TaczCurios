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
 * 宿主物品 {@code burst_reload}：合并掉 2 个变体（burst_reload / burst_reload_prime）。
 *
 * <p>变体（id / 稀有度 / 枪型限制）：</p>
 * <ul>
 *   <li>{@code burst_reload} / minecraft:common / FIVE</li>
 *   <li>{@code burst_reload_prime} / minecraft:epic / FIVE</li>
 * </ul>
 *
 * <p><b>属性</b>：装填速度（{@code RELOAD_TIME}，{@code ADDITION}，配置默认值为负=更快）。
 * 旧实现包在 {@code matchesRestriction} 里；现在宿主必须恒声明，枪型不满足时由
 * {@code gated(...)} 传中性值 0.0（收集模式无法撤销，「不声明」会保留旧值）。</p>
 */
public class BurstReload extends TccVariantCurioItem {

    public BurstReload(Item.Properties properties) {
        super(properties, "burst_reload", "burst_reload_prime");
    }

    private static boolean prime(String variantId) {
        return "burst_reload_prime".equals(variantId);
    }

    private static double reloadSpeedBoost(String variantId) {
        return prime(variantId)
                ? TccConfig.BURST_RELOAD_PRIME_RELOAD_SPEED_BOOST.get()
                : TccConfig.BURST_RELOAD_RELOAD_SPEED_BOOST.get();
    }

    @Override
    protected void declareProfileModifiers(LivingEntity entity, ItemStack stack,
                                           VariantDefinition definition, TccVariantProfile profile) {
        String variantId = profile.variantId();
        double value = FusionData.from(stack).getActualValue(reloadSpeedBoost(variantId));

        AttributeHelper.applyModifier(entity, AttributeHelper.RELOAD_TIME, gated(entity, profile, value),
                uuidFor(variantId, AttributeHelper.RELOAD_TIME),
                "tcc." + variantId + ".reload_speed",
                AttributeModifier.Operation.ADD_VALUE);
    }

    @Override
    protected void removeVariantModifiers(LivingEntity entity) {
        for (String variantId : this.variantIds()) {
            AttributeHelper.removeModifier(entity, AttributeHelper.RELOAD_TIME,
                    uuidFor(variantId, AttributeHelper.RELOAD_TIME));
        }
    }

    @Override
    protected void appendVariantTooltip(ItemStack stack, @Nullable Level level,
                                        List<Component> tooltip, TooltipFlag flag, VariantDefinition definition) {
        String variantId = definition.id().getPath();
        double value = FusionData.from(stack).getActualValue(reloadSpeedBoost(variantId)) * 100;

        tooltip.add(Component.literal(""));
        tooltip.add(BaseCurioItem.formatModifierTooltip(value, "%.0f%%",
                        Component.translatable(AttributeHelper.RELOAD_TIME.value().getDescriptionId()))
                .withStyle(prime(variantId) ? ChatFormatting.WHITE : ChatFormatting.BLUE));
        tooltip.add(Component.literal(""));
    }

}
