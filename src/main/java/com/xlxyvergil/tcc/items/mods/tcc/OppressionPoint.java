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
 * 宿主物品 {@code oppression_point}：合并掉 2 个变体（oppression_point / oppression_point_prime）。
 *
 * <p>变体（id / 稀有度 / 枪型限制）：</p>
 * <ul>
 *   <li>{@code oppression_point} / minecraft:common / MELEE</li>
 *   <li>{@code oppression_point_prime} / minecraft:epic / MELEE</li>
 * </ul>
 *
 * <p><b>属性</b>：近战攻击伤害（{@code ATTACK_DAMAGE}）的 {@code MULTIPLY_BASE}，两档只差数值来源。
 * 属性由 {@code WeaponModAttributeHandler} 作为原生物品属性修饰符输出；武器类型/枪型准入在安装时校验，仅主手生效。</p>
 */
public class OppressionPoint extends TccWeaponModItem {

    public OppressionPoint(Item.Properties properties) {
        super(properties, "oppression_point", "oppression_point_prime");
    }

    /** 第二档（prime）：旧类 {@code OppressionPointPrime}。 */
    private static boolean prime(String variantId) {
        return "oppression_point_prime".equals(variantId);
    }

    /** 该变体的近战伤害加成基础值（0 级）。 */
    private static double meleeDamageBoost(String variantId) {
        return prime(variantId)
                ? TccConfig.OPPRESSION_POINT_PRIME_MELEE_DAMAGE_BOOST.get()
                : TccConfig.OPPRESSION_POINT_MELEE_DAMAGE_BOOST.get();
    }

    @Override
    protected void collectModifiers(ItemStack stack, ItemVariantDefinition definition, WeaponModProfile profile,
                                    ModifierContext ctx, ModifierSink sink) {
        String variantId = profile.variantId();
        double value = FusionData.from(stack).getActualValue(meleeDamageBoost(variantId));

        sink.add(AttributeHelper.ATTACK_DAMAGE, AttributeModifier.Operation.ADD_MULTIPLIED_BASE, value, "attack_damage");
    }

    @Override
    protected void appendVariantTooltip(ItemStack stack, @Nullable Level level,
                                        List<Component> tooltip, TooltipFlag flag, ItemVariantDefinition definition) {
        String variantId = definition.id().getPath();

        tooltip.add(Component.literal(""));

        double damageBoost = FusionData.from(stack).getActualValue(meleeDamageBoost(variantId)) * 100;
        tooltip.add(WeaponModTooltips.formatModifierTooltip(damageBoost, "%.0f%%",
                        Component.translatable(AttributeHelper.ATTACK_DAMAGE.value().getDescriptionId()))
                .withStyle(prime(variantId) ? ChatFormatting.WHITE : ChatFormatting.BLUE));

        tooltip.add(Component.literal(""));
    }

}
