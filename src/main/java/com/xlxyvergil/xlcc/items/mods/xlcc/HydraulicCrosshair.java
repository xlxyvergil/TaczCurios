package com.xlxyvergil.xlcc.items.mods.xlcc;

import com.xlxyvergil.xlcc.effect.GildedHydraulicCrosshairEffect;
import com.xlxyvergil.xlcc.effect.GildedHydraulicCrosshairKillEffect;
import com.xlxyvergil.xlcc.effect.HydraulicCrosshairEffect;
import com.xlxyvergil.xlvlib.compat.tacz.TaczWeaponModItem;
import com.xlxyvergil.xlvlib.variant.plain.ItemVariantDefinition;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Map;

/**
 * 宿主物品 {@code hydraulic_crosshair}。
 * 变体：{@code hydraulic_crosshair} / {@code gilded_hydraulic_crosshair}。
 * 暴击几率来自 XLCC 自有状态效果（{@code xlcc:hydraulic_crosshair} 与镀层系列）；
 * 普通变体与镀层变体的基础爆头 Buff 由变体 JSON 的 {@code xlvlib_triggered_effects}
 * 经 XLVLib 施加；镀层变体的爆头击杀叠层 Buff 由 {@code xlvlib_stack_effects} 施加，
 * tooltip 也由同一份数据驱动。
 */
public class HydraulicCrosshair extends TaczWeaponModItem {

    public HydraulicCrosshair(Item.Properties properties) {
        super(properties, "hydraulic_crosshair", "gilded_hydraulic_crosshair");
    }

    private static final String VARIANT_GILDED_HYDRAULIC_CROSSHAIR = "gilded_hydraulic_crosshair";

    private static boolean gilded(String variantId) {
        return VARIANT_GILDED_HYDRAULIC_CROSSHAIR.equals(variantId);
    }

    @Override
    protected void appendVariantTooltip(ItemStack stack, @Nullable Level level,
                                        List<Component> tooltip, TooltipFlag flag, ItemVariantDefinition definition) {
        String variantId = definition.id().getPath();

        tooltip.add(Component.literal(""));

        if (gilded(variantId)) {
            TriggeredTooltip.append(stack, definition, tooltip, ChatFormatting.WHITE, Map.of(
                    "xlcc:gilded_hydraulic_crosshair", new TriggeredTooltip.Line(
                            GildedHydraulicCrosshairEffect.DEFAULT_VALUE_PER_LEVEL,
                            "item.xlcc.gilded_hydraulic_crosshair.effect_base")));
            TriggeredTooltip.appendStack(stack, definition, tooltip, "xlcc:gilded_hydraulic_crosshair_kill",
                    GildedHydraulicCrosshairKillEffect.DEFAULT_VALUE_PER_LEVEL,
                    "item.xlcc.gilded_hydraulic_crosshair.effect_kill", ChatFormatting.WHITE);
        } else {
            TriggeredTooltip.append(stack, definition, tooltip, "xlcc:hydraulic_crosshair",
                    HydraulicCrosshairEffect.DEFAULT_VALUE_PER_LEVEL, "item.xlcc.hydraulic_crosshair.effect", ChatFormatting.BLUE);
        }

        tooltip.add(Component.literal(""));
    }
}
