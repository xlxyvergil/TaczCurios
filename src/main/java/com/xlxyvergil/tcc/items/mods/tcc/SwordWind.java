package com.xlxyvergil.tcc.items.mods.tcc;

import com.xlxyvergil.tcc.config.TccConfig;
import com.xlxyvergil.tcc.items.mods.TccWeaponModItem;
import com.xlxyvergil.tcclib.weapon.api.WeaponModProfile;
import com.xlxyvergil.tcclib.fusion.FusionData;
import com.xlxyvergil.tcclib.weapon.api.WeaponModTooltips;
import com.xlxyvergil.tcclib.util.AttributeHelper;
import com.xlxyvergil.tcclib.variant.plain.ItemVariantDefinition;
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
import com.xlxyvergil.tcclib.weapon.api.ModifierContext;
import com.xlxyvergil.tcclib.weapon.api.ModifierSink;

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
public class SwordWind extends TccWeaponModItem {

    public SwordWind(Item.Properties properties) {
        super(properties, "sword_wind", "sword_wind_prime");
    }

    private static double meleeRangeBoost(String variantId) {
        return "sword_wind_prime".equals(variantId)
                ? TccConfig.SWORD_WIND_PRIME_MELEE_RANGE_BOOST.get()
                : TccConfig.SWORD_WIND_MELEE_RANGE_BOOST.get();
    }

    @Override
    protected void collectModifiers(ItemStack stack, ItemVariantDefinition definition, WeaponModProfile profile,
                                    ModifierContext ctx, ModifierSink sink) {
        String variantId = profile.variantId();
        double value = FusionData.from(stack).getActualValue(meleeRangeBoost(variantId));

        sink.add(AttributeHelper.ENTITY_REACH, AttributeModifier.Operation.ADD_VALUE, value, "entity_interaction_range");
    }

    @Override
    protected void appendVariantTooltip(ItemStack stack, @Nullable Level level,
                                        List<Component> tooltip, TooltipFlag flag, ItemVariantDefinition definition) {
        String variantId = definition.id().getPath();

        tooltip.add(Component.literal(""));

        double meleeRange = FusionData.from(stack).getActualValue(meleeRangeBoost(variantId));
        tooltip.add(WeaponModTooltips.formatModifierTooltip(meleeRange, "%.1f",
                        Component.translatable(AttributeHelper.ENTITY_REACH.value().getDescriptionId()))
                .withStyle("sword_wind_prime".equals(variantId) ? ChatFormatting.WHITE : ChatFormatting.BLUE));

        tooltip.add(Component.literal(""));
    }
}
