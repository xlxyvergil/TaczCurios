package com.xlxyvergil.xlcc.firearms;

import com.xlxyvergil.xlcc.card.XlccDataCardItem;
import com.xlxyvergil.xlvlib.variant.plain.ItemVariantDefinition;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Objects;
import java.util.function.BiConsumer;

/** Data card with a shard-supplied tooltip for event-driven effects. */
public final class FirearmDataCardItem extends XlccDataCardItem {
    private final BiConsumer<ItemStack, List<Component>> eventTooltip;

    public FirearmDataCardItem(Item.Properties properties, String id,
                               BiConsumer<ItemStack, List<Component>> eventTooltip) {
        super(properties, id);
        this.eventTooltip = Objects.requireNonNull(eventTooltip);
    }

    @Override
    protected void appendVariantTooltip(ItemStack stack, @Nullable Level level,
                                        List<Component> tooltip, TooltipFlag flag, ItemVariantDefinition def) {
        super.appendVariantTooltip(stack, level, tooltip, flag, def);
        eventTooltip.accept(stack, tooltip);
    }
}
