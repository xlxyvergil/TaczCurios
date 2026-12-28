package com.xlxyvergil.xlcc.items.mods.xlcc;

import com.xlxyvergil.xlvlib.effect.TriggeredEffects;
import com.xlxyvergil.xlvlib.fusion.FusionData;
import com.xlxyvergil.xlvlib.util.LibEffectValues;
import com.xlxyvergil.xlvlib.variant.plain.ItemVariantDefinition;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import java.util.List;
import java.util.Locale;

final class TriggeredTooltip {
    private TriggeredTooltip() {}

    static void append(ItemStack stack, ItemVariantDefinition variant, List<Component> tooltip,
                       String effectId, String valueKey, String translationKey, ChatFormatting color) {
        TriggeredEffects.Parsed parsed = TriggeredEffects.resolve(variant.id());
        if (parsed.status() == TriggeredEffects.Status.INVALID) {
            tooltip.add(Component.translatable("item.xlcc.triggered_effect.invalid").withStyle(ChatFormatting.RED));
            return;
        }
        int rank = FusionData.from(stack).level();
        for (TriggeredEffects.Definition entry : parsed.definitions()) {
            int displayLevel = TriggeredEffects.displayLevel(entry, rank);
            if (entry.type() == TriggeredEffects.Type.ON_HEADSHOT && entry.effectId().toString().equals(effectId)) {
                double value = LibEffectValues.value(valueKey) * displayLevel * 100;
                tooltip.add(Component.translatable(translationKey, String.format("%.1f", value),
                        entry.durationSeconds()).withStyle(color));
            } else {
                tooltip.add(Component.translatable("item.xlcc.triggered_effect.generic",
                        Component.translatable(entry.effect().getDescriptionId()), displayLevel,
                        entry.durationSeconds(), Component.translatable("item.xlcc.triggered_effect."
                                + entry.type().name().toLowerCase(Locale.ROOT))).withStyle(color));
            }
        }
    }
}
