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
 * 宿主物品 {@code pistol_mastery}：合并掉 2 个变体（pistol_mastery / pistol_mastery_prime）。
 *
 * <p>变体（id / 稀有度 / 枪型限制）：</p>
 * <ul>
 *   <li>{@code pistol_mastery} / minecraft:common / PISTOL</li>
 *   <li>{@code pistol_mastery_prime} / minecraft:epic / PISTOL</li>
 * </ul>
 *
 * <p><b>属性</b>：手枪暴击几率（{@code CRIT_CHANCE}）的 {@code MULTIPLY_BASE}，两档只差数值来源。
 * 属性由 {@code WeaponModAttributeHandler} 作为原生物品属性修饰符输出；武器类型/枪型准入在安装时校验，仅主手生效。</p>
 */
public class PistolMastery extends TccWeaponModItem {

    public PistolMastery(Item.Properties properties) {
        super(properties, "pistol_mastery", "pistol_mastery_prime");
    }

    /** 第二档（prime）：旧类 {@code PistolMasteryPrime}。 */
    private static boolean prime(String variantId) {
        return "pistol_mastery_prime".equals(variantId);
    }

    /** 该变体的暴击几率加成基础值（0 级）。 */
    private static double critChanceBoost(String variantId) {
        return prime(variantId)
                ? TccConfig.PISTOL_MASTERY_PRIME_CRIT_CHANCE.get()
                : TccConfig.PISTOL_MASTERY_CRIT_CHANCE.get();
    }

    @Override
    protected void collectModifiers(ItemStack stack, ItemVariantDefinition definition, WeaponModProfile profile,
                                    ModifierContext ctx, ModifierSink sink) {
        String variantId = profile.variantId();
        double value = FusionData.from(stack).getActualValue(critChanceBoost(variantId));

        sink.add(AttributeHelper.CRIT_CHANCE, AttributeModifier.Operation.ADD_MULTIPLIED_BASE, value, "crit_chance");
    }

    @Override
    protected void appendVariantTooltip(ItemStack stack, @Nullable Level level,
                                        List<Component> tooltip, TooltipFlag flag, ItemVariantDefinition definition) {
        String variantId = definition.id().getPath();

        tooltip.add(Component.literal(""));

        double critChance = FusionData.from(stack).getActualValue(critChanceBoost(variantId)) * 100;
        tooltip.add(WeaponModTooltips.formatModifierTooltip(critChance, "%.0f%%",
                        Component.translatable(AttributeHelper.CRIT_CHANCE.value().getDescriptionId()))
                .withStyle(prime(variantId) ? ChatFormatting.WHITE : ChatFormatting.BLUE));

        tooltip.add(Component.literal(""));
    }

}
