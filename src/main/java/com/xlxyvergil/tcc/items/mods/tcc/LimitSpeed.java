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
 * 宿主物品 {@code limit_speed}：合并掉 1 个变体。
 *
 * <p>变体（id / 稀有度 / 枪型限制）：</p>
 * <ul>
 *   <li>{@code limit_speed} / minecraft:uncommon / ALL7</li>
 * </ul>
 *
 * <p><b>属性</b>：弹药速度（{@code AMMO_SPEED}）的 {@code MULTIPLY_BASE}。
 * 属性由 {@code WeaponModAttributeHandler} 作为原生物品属性修饰符输出；武器类型/枪型准入在安装时校验，仅主手生效。</p>
 */
public class LimitSpeed extends TccWeaponModItem {

    public LimitSpeed(Item.Properties properties) {
        super(properties, "limit_speed");
    }

    @Override
    protected void collectModifiers(ItemStack stack, ItemVariantDefinition definition, WeaponModProfile profile,
                                    ModifierContext ctx, ModifierSink sink) {
        String variantId = profile.variantId();
        double ammoSpeedBoost = FusionData.from(stack)
                .getActualValue(TccConfig.LIMIT_SPEED_BULLET_SPEED_BOOST.get());

        sink.add(AttributeHelper.AMMO_SPEED, AttributeModifier.Operation.ADD_MULTIPLIED_BASE, ammoSpeedBoost, "ammo_speed");
    }

    @Override
    protected void appendVariantTooltip(ItemStack stack, @Nullable Level level,
                                        List<Component> tooltip, TooltipFlag flag, ItemVariantDefinition definition) {
        double ammoSpeedBoost = FusionData.from(stack)
                .getActualValue(TccConfig.LIMIT_SPEED_BULLET_SPEED_BOOST.get()) * 100;

        tooltip.add(Component.literal(""));

        tooltip.add(WeaponModTooltips.formatModifierTooltip(ammoSpeedBoost, "%.0f%%",
                        Component.translatable(AttributeHelper.AMMO_SPEED.value().getDescriptionId()))
                .withStyle(ChatFormatting.AQUA));

        tooltip.add(Component.literal(""));
    }

}
