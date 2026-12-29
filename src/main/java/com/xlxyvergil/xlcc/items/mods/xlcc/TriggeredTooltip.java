package com.xlxyvergil.xlcc.items.mods.xlcc;

import com.xlxyvergil.xlvlib.effect.TriggeredEffects;
import com.xlxyvergil.xlvlib.fusion.FusionData;
import com.xlxyvergil.xlvlib.variant.plain.ItemVariantDefinition;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import java.util.List;
import java.util.Map;

final class TriggeredTooltip {
    private TriggeredTooltip() {}

    /**
     * One tooltip line: {@code valuePerLevel} is multiplied by the entry's displayed level and
     * {@code translationKey} receives the formatted value and the entry's fixed duration.
     */
    record Line(double valuePerLevel, String translationKey) {}

    /**
     * Renders the data-driven buff line from the validated {@code xlvlib_triggered_effects} definition:
     * the value uses the definition's displayed level at this card's fusion rank and the duration uses
     * the definition's fixed {@code durationSeconds}, so the tooltip and the lib application agree.
     */
    static void append(ItemStack stack, ItemVariantDefinition variant, List<Component> tooltip,
                       String effectId, double valuePerLevel, String translationKey, ChatFormatting color) {
        append(stack, variant, tooltip, color, Map.of(effectId, new Line(valuePerLevel, translationKey)));
    }

    /**
     * Renders every entry of the validated definition, picking each entry's value scale and
     * translation key by its effect id. Entries without a mapped line fall back to the generic line.
     */
    static void append(ItemStack stack, ItemVariantDefinition variant, List<Component> tooltip,
                       ChatFormatting color, Map<String, Line> lines) {
        TriggeredEffects.Parsed parsed = TriggeredEffects.resolve(variant.id());
        if (parsed.status() == TriggeredEffects.Status.INVALID) {
            tooltip.add(Component.translatable("item.xlcc.triggered_effect.invalid").withStyle(ChatFormatting.RED));
            return;
        }
        int rank = FusionData.from(stack).level();
        for (TriggeredEffects.Definition entry : parsed.definitions()) {
            int displayLevel = TriggeredEffects.displayLevel(entry, rank);
            Line line = lines.get(entry.effectId().toString());
            if (line != null) {
                double value = line.valuePerLevel() * displayLevel * 100.0D;
                tooltip.add(Component.translatable(line.translationKey(), String.format("%.1f", value),
                        entry.durationSeconds()).withStyle(color));
            } else {
                Component triggerName = entry.typeId().indexOf(':') < 0
                        ? Component.translatable("item.xlcc.triggered_effect." + entry.typeId())
                        : TriggeredEffects.typeDisplayName(entry.typeId());
                Component effectName = Component.translatable(
                        "effect." + entry.effectId().getNamespace() + "." + entry.effectId().getPath());
                tooltip.add(Component.translatable("item.xlcc.triggered_effect.generic",
                        effectName, displayLevel, entry.durationSeconds(), triggerName).withStyle(color));
            }
        }
    }
}
