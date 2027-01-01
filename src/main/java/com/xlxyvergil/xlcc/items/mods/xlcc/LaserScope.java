package com.xlxyvergil.xlcc.items.mods.xlcc;

import com.xlxyvergil.xlcc.effect.LaserScopeEffect;
import com.xlxyvergil.xlvlib.compat.tacz.TaczVariantBehavior;
import com.xlxyvergil.xlvlib.variant.plain.ItemVariantDefinition;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

/** 雷射瞄具：爆头后获得暴击率提升，触发定义在变体 JSON 的 {@code xlvlib_triggered_effects}（{@code xlcc:laser_scope}）。 */
public class LaserScope implements TaczVariantBehavior {


    @Override
    public void appendTooltip(ItemStack stack, @Nullable Level level,
                                        List<Component> tooltip, TooltipFlag flag, ItemVariantDefinition definition) {
        TriggeredTooltip.append(stack, definition, tooltip, "xlcc:laser_scope",
                LaserScopeEffect.DEFAULT_VALUE_PER_LEVEL, "item.xlcc.laser_scope.effect", ChatFormatting.AQUA);
    }
}
