package com.xlxyvergil.xlcc.items.mods.xlcc;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.xlxyvergil.xlvlib.effect.TriggeredEffects;
import com.xlxyvergil.xlvlib.fusion.FusionData;
import com.xlxyvergil.xlvlib.variant.plain.ItemVariantDatapackSource;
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

    /**
     * Renders the stacking buff line from the card's {@code xlvlib_stack_effects} definition:
     * locates the entry whose {@code effect} equals {@code effectId}, reads its per-rank amplifier
     * units at this card's fusion rank, and renders the per-stack value, the maximum stack count and
     * the fixed duration. Malformed or missing data renders the shared invalid line instead of throwing.
     */
    static void appendStack(ItemStack stack, ItemVariantDefinition variant, List<Component> tooltip,
                            String effectId, double valuePerLevel, String translationKey, ChatFormatting color) {
        JsonObject raw = variant == null ? null : ItemVariantDatapackSource.findRawJson(variant.id());
        if (raw == null || !raw.has("xlvlib_stack_effects") || !raw.get("xlvlib_stack_effects").isJsonArray()) {
            tooltip.add(Component.translatable("item.xlcc.triggered_effect.invalid").withStyle(ChatFormatting.RED));
            return;
        }
        JsonObject entry = null;
        for (JsonElement element : raw.getAsJsonArray("xlvlib_stack_effects")) {
            if (element == null || !element.isJsonObject()) continue;
            JsonObject candidate = element.getAsJsonObject();
            if (effectId.equals(text(candidate.get("effect")))) {
                entry = candidate;
                break;
            }
        }
        FusionData fusion = FusionData.from(stack);
        int rank = fusion.level();
        int maxLevel = fusion.maxLevel();
        int units = entry == null ? 0 : unitsAt(entry.get("per_rank"), rank, maxLevel);
        int maxStacks = entry == null ? 0 : positiveInt(entry.get("max_stacks"));
        int seconds = entry == null ? 0 : positiveInt(entry.get("duration_seconds"));
        if (seconds > Integer.MAX_VALUE / 20) seconds = 0;
        if (units <= 0 || maxStacks <= 0 || seconds <= 0) {
            tooltip.add(Component.translatable("item.xlcc.triggered_effect.invalid").withStyle(ChatFormatting.RED));
            return;
        }
        double value = valuePerLevel * units * 100.0D;
        tooltip.add(Component.translatable(translationKey, String.format("%.1f", value),
                Integer.toString(maxStacks), Integer.toString(seconds)).withStyle(color));
    }

    private static int unitsAt(JsonElement element, int rank, int maxLevel) {
        if (element == null || !element.isJsonArray()) return 0;
        JsonArray array = element.getAsJsonArray();
        if (maxLevel < 0 || rank < 0 || array.size() != (long) maxLevel + 1 || rank >= array.size()) return 0;
        for (JsonElement value : array) if (!validNumber(value)) return 0;
        double units = array.get(rank).getAsDouble();
        if (!(units >= 1 && units == Math.floor(units) && units <= 1_000_000)) return 0;
        return (int) units;
    }

    private static int positiveInt(JsonElement element) {
        if (!validNumber(element)) return 0;
        double value = element.getAsDouble();
        if (!(value >= 1 && value == Math.floor(value) && value <= Integer.MAX_VALUE)) return 0;
        return (int) value;
    }

    private static boolean validNumber(JsonElement value) {
        return value != null && value.isJsonPrimitive() && value.getAsJsonPrimitive().isNumber()
                && Double.isFinite(value.getAsDouble()) && value.getAsDouble() >= 0;
    }

    private static String text(JsonElement value) {
        return value != null && value.isJsonPrimitive() && value.getAsJsonPrimitive().isString()
                ? value.getAsString() : null;
    }
}
