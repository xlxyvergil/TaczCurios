package com.xlxyvergil.xlcc.items.mods.xlcc;

import com.xlxyvergil.xlcc.effect.ArgonScopeEffect;
import com.xlxyvergil.xlcc.effect.GildedArgonScopeEffect;
import com.xlxyvergil.xlcc.effect.GildedArgonScopeKillEffect;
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
 * 宿主物品 {@code argon_scope}。
 * 暴击几率来自 XLCC 自有状态效果（{@code xlcc:argon_scope} 与镀层系列）；
 * 普通变体与镀层变体的基础爆头 Buff 由变体 JSON 的 {@code xlvlib_triggered_effects}
 * 经 XLVLib 施加；镀层变体的爆头击杀叠层 Buff 由 {@code xlvlib_stack_effects} 施加，
 * tooltip 也由同一份数据驱动。
 */
public class ArgonScope extends TaczWeaponModItem {

    public ArgonScope(Item.Properties properties) {
        super(properties, "argon_scope", "gilded_argon_scope");
    }

    private static final String VARIANT_GILDED_ARGON_SCOPE = "gilded_argon_scope";

    @Override
    protected void appendVariantTooltip(ItemStack stack, @Nullable Level level,
                                        List<Component> tooltip, TooltipFlag flag, ItemVariantDefinition definition) {
        String variantId = definition.id().getPath();

        tooltip.add(Component.literal(""));

        if (VARIANT_GILDED_ARGON_SCOPE.equals(variantId)) {
            TriggeredTooltip.append(stack, definition, tooltip, ChatFormatting.WHITE, Map.of(
                    "xlcc:gilded_argon_scope", new TriggeredTooltip.Line(
                            GildedArgonScopeEffect.DEFAULT_VALUE_PER_LEVEL, "item.xlcc.gilded_argon_scope.effect_base")));
            TriggeredTooltip.appendStack(stack, definition, tooltip, "xlcc:gilded_argon_scope_kill",
                    GildedArgonScopeKillEffect.DEFAULT_VALUE_PER_LEVEL, "item.xlcc.gilded_argon_scope.effect_kill",
                    ChatFormatting.WHITE);
        } else {
            TriggeredTooltip.append(stack, definition, tooltip, "xlcc:argon_scope",
                    ArgonScopeEffect.DEFAULT_VALUE_PER_LEVEL, "item.xlcc.argon_scope.effect", ChatFormatting.GOLD);
        }

        tooltip.add(Component.literal(""));
    }
}
