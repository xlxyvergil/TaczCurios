package com.xlxyvergil.xlcc.items.mods.xlcc;

import com.xlxyvergil.xlcc.effect.FragmentShotEffect;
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

/** 破片射击：枪械击杀后获得暴击伤害提升，触发定义在变体 JSON 的 {@code xlvlib_triggered_effects}（{@code xlcc:fragment_shot}）。 */
public class FragmentShot implements TaczVariantBehavior {


    @Override
    public void appendTooltip(ItemStack stack, @Nullable Level level,
                                        List<Component> tooltip, TooltipFlag flag, ItemVariantDefinition definition) {
        TriggeredTooltip.append(stack, definition, tooltip, "xlcc:fragment_shot",
                FragmentShotEffect.DEFAULT_VALUE_PER_LEVEL, "item.xlcc.fragment_shot.effect", ChatFormatting.BLUE);
    }
}
