package com.xlxyvergil.tcc.items.mods.tcc;

import com.xlxyvergil.tcc.config.TccConfig;
import com.xlxyvergil.tcc.items.mods.TccWeaponModItem;
import com.xlxyvergil.tcclib.weapon.api.WeaponModProfile;
import com.xlxyvergil.tcclib.fusion.FusionData;
import com.xlxyvergil.tcclib.weapon.api.WeaponModTooltips;
import com.xlxyvergil.tcclib.util.AttributeHelper;
import com.xlxyvergil.tcclib.variant.plain.ItemVariantDefinition;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;
import com.xlxyvergil.tcclib.weapon.api.ModifierContext;
import com.xlxyvergil.tcclib.weapon.api.ModifierSink;

/**
 * 宿主物品 {@code tactical_reload}：合并掉 2 个变体（tactical_reload / tactical_reload_prime）。
 *
 * <p>变体（id / 稀有度 / 枪型限制）：</p>
 * <ul>
 *   <li>{@code tactical_reload} / minecraft:uncommon / SHOTGUN —— {@code ADDITION}（负值=更快）</li>
 *   <li>{@code tactical_reload_prime} / minecraft:epic / SHOTGUN —— {@code ADDITION}（负值=更快）</li>
 * </ul>
 *
 * <p><b>属性</b>：装填时间（{@code RELOAD_TIME}）。</p>
 */
public class TacticalReload extends TccWeaponModItem {

    public TacticalReload(Item.Properties properties) {
        super(properties, "tactical_reload", "tactical_reload_prime");
    }

    private static double reloadSpeedBoost(String variantId) {
        return "tactical_reload_prime".equals(variantId)
                ? TccConfig.TACTICAL_RELOAD_PRIME_RELOAD_SPEED_BOOST.get()
                : TccConfig.TACTICAL_RELOAD_RELOAD_SPEED_BOOST.get();
    }

    @Override
    protected void collectModifiers(ItemStack stack, ItemVariantDefinition definition, WeaponModProfile profile,
                                    ModifierContext ctx, ModifierSink sink) {
        String variantId = profile.variantId();
        double value = FusionData.from(stack).getActualValue(reloadSpeedBoost(variantId));

        sink.add(AttributeHelper.RELOAD_TIME, AttributeModifier.Operation.ADD_VALUE, value, ("tactical_reload_prime".equals(variantId) ? "reload_speed" : "reload"));
    }

    @Override
    protected void appendVariantTooltip(ItemStack stack, @Nullable Level level,
                                        List<Component> tooltip, TooltipFlag flag, ItemVariantDefinition definition) {
        String variantId = definition.id().getPath();

        tooltip.add(Component.literal(""));

        double reloadSpeed = FusionData.from(stack).getActualValue(reloadSpeedBoost(variantId)) * 100;
        tooltip.add(WeaponModTooltips.formatModifierTooltip(reloadSpeed, "%.0f%%",
                        Component.translatable(AttributeHelper.RELOAD_TIME.value().getDescriptionId()))
                .withStyle("tactical_reload_prime".equals(variantId) ? ChatFormatting.WHITE : ChatFormatting.AQUA));

        tooltip.add(Component.literal(""));
    }
}
