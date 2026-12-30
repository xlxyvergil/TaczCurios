package com.xlxyvergil.xlcc.items.mods.xlcc;

import com.google.gson.JsonObject;
import com.xlxyvergil.xlcc.firearms.shard.effects.RankStackEffects;
import com.xlxyvergil.xlvlib.effect.StackEffectDefinitions;
import com.xlxyvergil.xlvlib.effect.TriggeredEffects;
import com.xlxyvergil.xlvlib.fusion.FusionData;
import com.xlxyvergil.xlvlib.variant.plain.ItemVariantDatapackSource;
import com.xlxyvergil.xlvlib.variant.plain.ItemVariantDefinition;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import java.util.List;
import java.util.Map;
import java.util.Set;

final class TriggeredTooltip {
    private TriggeredTooltip() {}

    private static final Set<String> STACK_TRIGGERS = Set.of("owner_kill", "melee_kill", "owner_hurt", "melee_hurt",
            "on_headshot", "on_gun_kill", "on_headshot_kill");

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
     * resolves the mapped native effect id at this card's fusion rank, reads its per-layer amount
     * from the content-owned rank registration ({@link RankStackEffects}), and shows the layer
     * value, maximum stack count and fixed duration. Malformed or unknown data renders the shared
     * invalid line instead of throwing.
     */
    static void appendStack(ItemStack stack, ItemVariantDefinition variant, List<Component> tooltip,
                            String legacyEffectId, String translationKey, ChatFormatting color) {
        JsonObject raw = variant == null ? null : ItemVariantDatapackSource.findRawJson(variant.id());
        FusionData fusion = FusionData.from(stack);
        int rank = fusion.level();
        try {
            StackEffectDefinitions.Definition match = null;
            for (StackEffectDefinitions.Definition definition
                    : StackEffectDefinitions.parse(raw, fusion.maxLevel(), STACK_TRIGGERS::contains)) {
                if (definition.legacyEffects().contains(legacyEffectId)
                        || definition.effectsByRank().containsValue(legacyEffectId)) {
                    match = definition;
                    break;
                }
            }
            if (match == null || rank < 0 || rank >= match.effectsByRank().size()) {
                invalid(tooltip);
                return;
            }
            Double perLayer = RankStackEffects.perLayerValue(match.effectsByRank().get(rank));
            int seconds = match.durationTicks() / 20;
            if (perLayer == null || perLayer <= 0 || match.durationTicks() % 20 != 0 || seconds <= 0) {
                invalid(tooltip);
                return;
            }
            double value = perLayer * 100.0D;
            tooltip.add(Component.translatable(translationKey, String.format("%.1f", value),
                    Integer.toString(match.maxStacks()), Integer.toString(seconds)).withStyle(color));
        } catch (IllegalArgumentException ex) {
            invalid(tooltip);
        }
    }

    private static void invalid(List<Component> tooltip) {
        tooltip.add(Component.translatable("item.xlcc.triggered_effect.invalid").withStyle(ChatFormatting.RED));
    }
}
