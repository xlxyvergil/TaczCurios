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
 * 宿主物品 {@code close_range_shot}：合并掉 2 个变体（close_range_shot / close_combat_prime）。
 *
 * <p>变体（id / 稀有度 / 枪型限制）：</p>
 * <ul>
 *   <li>{@code close_range_shot} / minecraft:uncommon / SHOTGUN</li>
 *   <li>{@code close_combat_prime} / minecraft:epic / SHOTGUN</li>
 * </ul>
 *
 * <p><b>属性</b>：霰弹枪伤害（{@code BULLET_GUNDAMAGE_SHOTGUN}）的 {@code ADDITION}，两档运算方式相同、
 * 只有数值来源不同，因此共用一条声明路径。
 * 属性由 {@code WeaponModAttributeHandler} 作为原生物品属性修饰符输出；武器类型/枪型准入在安装时校验，仅主手生效。</p>
 */
public class CloseRangeShot extends TccWeaponModItem {

    public CloseRangeShot(Item.Properties properties) {
        super(properties, "close_range_shot", "close_combat_prime");
    }

    /** 第二档（prime）：旧类 {@code CloseCombatPrime}。 */
    private static boolean prime(String variantId) {
        return "close_combat_prime".equals(variantId);
    }

    /** 该变体的霰弹枪伤害加成基础值（0 级）。 */
    private static double shotgunDamageBoost(String variantId) {
        return prime(variantId)
                ? TccConfig.CLOSE_COMBAT_PRIME_SHOTGUN_DAMAGE_BOOST.get()
                : TccConfig.CLOSE_RANGE_SHOT_DAMAGE_BOOST.get();
    }

    @Override
    protected void collectModifiers(ItemStack stack, ItemVariantDefinition definition, WeaponModProfile profile,
                                    ModifierContext ctx, ModifierSink sink) {
        String variantId = profile.variantId();
        double value = FusionData.from(stack).getActualValue(shotgunDamageBoost(variantId));

        sink.add(AttributeHelper.BULLET_GUNDAMAGE_SHOTGUN, AttributeModifier.Operation.ADD_VALUE, value, "shotgun_damage");
    }

    @Override
    protected void appendVariantTooltip(ItemStack stack, @Nullable Level level,
                                        List<Component> tooltip, TooltipFlag flag, ItemVariantDefinition definition) {
        String variantId = definition.id().getPath();

        tooltip.add(Component.literal(""));

        double damageBoost = FusionData.from(stack).getActualValue(shotgunDamageBoost(variantId)) * 100;
        // 颜色照旧实现：close_range_shot 是 AQUA，close_combat_prime 是 WHITE
        tooltip.add(WeaponModTooltips.formatModifierTooltip(damageBoost, "%.0f%%",
                        Component.translatable(AttributeHelper.BULLET_GUNDAMAGE_SHOTGUN.value().getDescriptionId()))
                .withStyle(prime(variantId) ? ChatFormatting.WHITE : ChatFormatting.AQUA));

        tooltip.add(Component.literal(""));
    }

}
