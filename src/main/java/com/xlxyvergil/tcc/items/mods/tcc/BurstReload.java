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
 * 宿主物品 {@code burst_reload}：合并掉 2 个变体（burst_reload / burst_reload_prime）。
 *
 * <p>变体（id / 稀有度 / 枪型限制）：</p>
 * <ul>
 *   <li>{@code burst_reload} / minecraft:common / FIVE</li>
 *   <li>{@code burst_reload_prime} / minecraft:epic / FIVE</li>
 * </ul>
 *
 * <p><b>属性</b>：装填速度（{@code RELOAD_TIME}，{@code ADDITION}，配置默认值为负=更快）。
 * 属性由 {@code WeaponModAttributeHandler} 作为原生物品属性修饰符输出；武器类型/枪型准入在安装时校验，仅主手生效。</p>
 */
public class BurstReload extends TccWeaponModItem {

    public BurstReload(Item.Properties properties) {
        super(properties, "burst_reload", "burst_reload_prime");
    }

    private static boolean prime(String variantId) {
        return "burst_reload_prime".equals(variantId);
    }

    private static double reloadSpeedBoost(String variantId) {
        return prime(variantId)
                ? TccConfig.BURST_RELOAD_PRIME_RELOAD_SPEED_BOOST.get()
                : TccConfig.BURST_RELOAD_RELOAD_SPEED_BOOST.get();
    }

    @Override
    protected void collectModifiers(ItemStack stack, ItemVariantDefinition definition, WeaponModProfile profile,
                                    ModifierContext ctx, ModifierSink sink) {
        String variantId = profile.variantId();
        double value = FusionData.from(stack).getActualValue(reloadSpeedBoost(variantId));

        sink.add(AttributeHelper.RELOAD_TIME, AttributeModifier.Operation.ADD_VALUE, value, "reload_speed");
    }

    @Override
    protected void appendVariantTooltip(ItemStack stack, @Nullable Level level,
                                        List<Component> tooltip, TooltipFlag flag, ItemVariantDefinition definition) {
        String variantId = definition.id().getPath();
        double value = FusionData.from(stack).getActualValue(reloadSpeedBoost(variantId)) * 100;

        tooltip.add(Component.literal(""));
        tooltip.add(WeaponModTooltips.formatModifierTooltip(value, "%.0f%%",
                        Component.translatable(AttributeHelper.RELOAD_TIME.value().getDescriptionId()))
                .withStyle(prime(variantId) ? ChatFormatting.WHITE : ChatFormatting.BLUE));
        tooltip.add(Component.literal(""));
    }

}
