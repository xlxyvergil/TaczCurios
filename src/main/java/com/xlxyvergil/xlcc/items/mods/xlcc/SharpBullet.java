package com.xlxyvergil.xlcc.items.mods.xlcc;

import com.xlxyvergil.xlvlib.compat.tacz.TaczWeaponModItem;
import com.xlxyvergil.xlvlib.effect.TriggeredEffects;
import com.xlxyvergil.xlvlib.fusion.FusionData;
import com.xlxyvergil.xlvlib.util.LibEffectValues;
import com.xlxyvergil.xlvlib.variant.plain.ItemVariantDefinition;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

/** SharpBullet 的触发效果由变体数据和 XLVLib 处理。 */
public class SharpBullet extends TaczWeaponModItem {
    public SharpBullet(Item.Properties properties) {
        super(properties, "sharp_bullet");
    }

    @Override
    protected void appendVariantTooltip(ItemStack stack, @Nullable Level level,
                                        List<Component> tooltip, TooltipFlag flag, ItemVariantDefinition definition) {
        TriggeredEffects.Parsed parsed = TriggeredEffects.resolve(definition.id());
        if (parsed.status() == TriggeredEffects.Status.INVALID) {
            tooltip.add(Component.translatable("item.xlcc.triggered_effect.invalid").withStyle(ChatFormatting.RED));
            return;
        }
        int rank = FusionData.from(stack).level();
        for (TriggeredEffects.Definition effect : parsed.definitions()) {
            int displayLevel = TriggeredEffects.displayLevel(effect, rank);
            if (effect.type() == TriggeredEffects.Type.ON_GUN_KILL
                    && effect.effectId().toString().equals("xlvlib:sharp_bullet")) {
                double value = LibEffectValues.value(LibEffectValues.KEY_SHARP_BULLET) * displayLevel * 100;
                tooltip.add(Component.translatable("item.xlcc.sharp_bullet.effect",
                        String.format("%.1f", value), effect.durationSeconds()).withStyle(ChatFormatting.AQUA));
            } else {
                tooltip.add(Component.translatable("item.xlcc.triggered_effect.generic",
                        Component.translatable(effect.effect().getDescriptionId()), displayLevel,
                        effect.durationSeconds(), Component.translatable("item.xlcc.triggered_effect."
                                + effect.type().name().toLowerCase(java.util.Locale.ROOT)))
                        .withStyle(ChatFormatting.AQUA));
            }
        }
    }
}
