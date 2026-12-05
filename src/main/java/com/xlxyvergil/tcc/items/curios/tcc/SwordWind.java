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
 * 宿主物品 {@code sword_wind}：合并掉 2 个变体（sword_wind / sword_wind_prime）。
 *
 * <p>变体（id / 稀有度 / 枪型限制）：</p>
 * <ul>
 *   <li>{@code sword_wind} / minecraft:common / MELEE —— {@code ADDITION}</li>
 *   <li>{@code sword_wind_prime} / minecraft:epic / MELEE —— {@code ADDITION}</li>
 * </ul>
 *
 * <p><b>属性</b>：实体交互距离（{@code ENTITY_REACH}）。tooltip 用 {@code "%.1f"} 显示方块数，
 * 不带百分号（旧实现如此）。</p>
 */
public class SwordWind extends TccVariantCurioItem {

    public SwordWind(Item.Properties properties) {
        super(properties, "sword_wind", "sword_wind_prime");
    }

    private static double meleeRangeBoost(String variantId) {
        return "sword_wind_prime".equals(variantId)
                ? TccConfig.SWORD_WIND_PRIME_MELEE_RANGE_BOOST.get()
                : TccConfig.SWORD_WIND_MELEE_RANGE_BOOST.get();
    }

    @Override
    protected void declareProfileModifiers(LivingEntity entity, ItemStack stack,
                                           VariantDefinition definition, TccVariantProfile profile) {
        String variantId = profile.variantId();
        double value = FusionData.from(stack).getActualValue(meleeRangeBoost(variantId));

        AttributeHelper.applyModifier(entity, AttributeHelper.ENTITY_REACH,
                gated(entity, profile, value),
                uuidFor(variantId, AttributeHelper.ENTITY_REACH),
                "tcc." + variantId + ".entity_interaction_range",
                AttributeModifier.Operation.ADD_VALUE);
    }

    @Override
    protected void removeVariantModifiers(LivingEntity entity) {
        for (String variantId : this.variantIds()) {
            AttributeHelper.removeModifier(entity, AttributeHelper.ENTITY_REACH,
                    uuidFor(variantId, AttributeHelper.ENTITY_REACH));
        }
    }

    @Override
    protected void appendVariantTooltip(ItemStack stack, @Nullable Level level,
                                        List<Component> tooltip, TooltipFlag flag, VariantDefinition definition) {
        String variantId = definition.id().getPath();

        tooltip.add(Component.literal(""));

        double meleeRange = FusionData.from(stack).getActualValue(meleeRangeBoost(variantId));
        tooltip.add(BaseCurioItem.formatModifierTooltip(meleeRange, "%.1f",
                        Component.translatable(AttributeHelper.ENTITY_REACH.value().getDescriptionId()))
                .withStyle("sword_wind_prime".equals(variantId) ? ChatFormatting.WHITE : ChatFormatting.BLUE));

        tooltip.add(Component.literal(""));
    }
}
