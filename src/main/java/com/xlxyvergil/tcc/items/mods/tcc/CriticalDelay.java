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
 * 宿主物品 {@code critical_delay}：合并掉 1 个旧 id（{@code critical_delay}）。
 *
 * <p>变体（id / 稀有度 / 枪型限制 / 对应旧类）：</p>
 * <ul>
 *   <li>{@code critical_delay} / minecraft:rare / ALL7 / {@code CriticalDelay}</li>
 * </ul>
 *
 * <p><b>属性</b>：暴击几率与射速均为 {@code MULTIPLY_BASE}，基础值随融合等级缩放。
 * 射速键默认是负值（{@code -0.02}），即「射速降低」，与原值同号，不做取反。</p>
 *
 * <p><b>说明</b>：属性以原生物品属性修饰符输出（由 {@code WeaponModAttributeHandler}
 * 在主手事件中追加）；武器类型/枪型准入在安装时校验，属性只在武器位于主手时生效。</p>
 */
public class CriticalDelay extends TccWeaponModItem {

    public CriticalDelay(Item.Properties properties) {
        super(properties, "critical_delay");
    }

    @Override
    protected void collectModifiers(ItemStack stack, ItemVariantDefinition definition, WeaponModProfile profile,
                                    ModifierContext ctx, ModifierSink sink) {
        String variantId = profile.variantId();
        FusionData data = FusionData.from(stack);

        sink.add(AttributeHelper.CRIT_CHANCE, AttributeModifier.Operation.ADD_MULTIPLIED_BASE, data.getActualValue(TccConfig.CRITICAL_DELAY_CRIT_CHANCE_BOOST.get()), "crit_chance");

        sink.add(AttributeHelper.ROUNDS_PER_MINUTE, AttributeModifier.Operation.ADD_MULTIPLIED_BASE, data.getActualValue(TccConfig.CRITICAL_DELAY_FIRE_RATE_REDUCTION.get()), "fire_rate");
    }

    @Override
    protected void appendVariantTooltip(ItemStack stack, @Nullable Level level,
                                         List<Component> tooltip, TooltipFlag flag, ItemVariantDefinition definition) {
        FusionData data = FusionData.from(stack);

        tooltip.add(Component.literal(""));

        tooltip.add(WeaponModTooltips.formatModifierTooltip(
                        data.getActualValue(TccConfig.CRITICAL_DELAY_CRIT_CHANCE_BOOST.get()) * 100, "%.0f%%",
                        Component.translatable(AttributeHelper.CRIT_CHANCE.value().getDescriptionId()))
                .withStyle(ChatFormatting.GOLD));
        tooltip.add(WeaponModTooltips.formatModifierTooltip(
                        data.getActualValue(TccConfig.CRITICAL_DELAY_FIRE_RATE_REDUCTION.get()) * 100, "%.0f%%",
                        Component.translatable(AttributeHelper.ROUNDS_PER_MINUTE.value().getDescriptionId()))
                .withStyle(ChatFormatting.GOLD));

        tooltip.add(Component.literal(""));
    }
}
