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
 * 宿主物品 {@code ripping_prime}：合并掉 1 个变体。
 *
 * <p>变体（id / 稀有度 / 枪型限制）：</p>
 * <ul>
 *   <li>{@code ripping_prime} / minecraft:epic / FIVE</li>
 * </ul>
 *
 * <p><b>属性</b>：射速（{@code ROUNDS_PER_MINUTE}）的 {@code MULTIPLY_BASE} +
 * 穿透（{@code PIERCE}）的 {@code ADDITION}，两条都随融合等级缩放。
 * 属性由 {@code WeaponModAttributeHandler} 作为原生物品属性修饰符输出；武器类型/枪型准入在安装时校验，仅主手生效。</p>
 *
 * <p><b>tooltip 口径修正</b>：旧实现穿透行取的是<b>未经融合缩放</b>的原始配置值
 * （旧工程配置键 {@code ripping_prime.penetrationBoost} 的原始值，未经 {@code FusionData} 换算），而属性用的是
 * {@code getActualValue(...)}，于是 0 级以上穿透行与真实加成不一致。这里两行统一用融合后的实际值，
 * 与属性面板一致（只有显示口径变化，加成本身与旧实现同值）。</p>
 */
public class RippingPrime extends TccWeaponModItem {

    public RippingPrime(Item.Properties properties) {
        super(properties, "ripping_prime");
    }

    /** 射速加成基础值（0 级）。 */
    private static double fireRateBoost() {
        return TccConfig.RIPPING_PRIME_FIRE_RATE_BOOST.get();
    }

    /** 穿透加成基础值（0 级）。 */
    private static double penetrationBoost() {
        return TccConfig.RIPPING_PRIME_PENETRATION_BOOST.get();
    }

    @Override
    protected void collectModifiers(ItemStack stack, ItemVariantDefinition definition, WeaponModProfile profile,
                                    ModifierContext ctx, ModifierSink sink) {
        String variantId = profile.variantId();
        FusionData fusion = FusionData.from(stack);

        sink.add(AttributeHelper.ROUNDS_PER_MINUTE, AttributeModifier.Operation.ADD_MULTIPLIED_BASE, fusion.getActualValue(fireRateBoost()), "rounds_per_minute");

        sink.add(AttributeHelper.PIERCE, AttributeModifier.Operation.ADD_VALUE, fusion.getActualValue(penetrationBoost()), "pierce");
    }

    @Override
    protected void appendVariantTooltip(ItemStack stack, @Nullable Level level,
                                        List<Component> tooltip, TooltipFlag flag, ItemVariantDefinition definition) {
        tooltip.add(Component.literal(""));

        FusionData fusion = FusionData.from(stack);
        double fireRate = fusion.getActualValue(fireRateBoost()) * 100;
        // 与属性同口径：用融合后的实际值（旧实现这里取的是未缩放的原始配置）
        double pierce = fusion.getActualValue(penetrationBoost());

        tooltip.add(WeaponModTooltips.formatModifierTooltip(fireRate, "%.0f%%",
                        Component.translatable(AttributeHelper.ROUNDS_PER_MINUTE.value().getDescriptionId()))
                .withStyle(ChatFormatting.WHITE));
        tooltip.add(WeaponModTooltips.formatModifierTooltip(pierce, "%.1f",
                        Component.translatable(AttributeHelper.PIERCE.value().getDescriptionId()))
                .withStyle(ChatFormatting.WHITE));

        tooltip.add(Component.literal(""));
    }

}
