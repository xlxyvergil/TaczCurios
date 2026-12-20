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
 * 宿主物品 {@code thunder_barrel}：合并掉 2 个旧 id（{@code thunder_barrel} / {@code thunder_barrel_prime}）。
 *
 * <p>变体（id / 稀有度 / 枪型限制 / 对应旧类）：</p>
 * <ul>
 *   <li>{@code thunder_barrel} / minecraft:common / SHOTGUN / {@code ThunderBarrel}</li>
 *   <li>{@code thunder_barrel_prime} / minecraft:epic / SHOTGUN / {@code ThunderBarrelPrime}</li>
 * </ul>
 *
 * <p><b>属性</b>：{@code CRIT_CHANCE} 的 {@code MULTIPLY_BASE}，仅数值随变体不同
 * （base 0.08 / prime 0.13），随融合等级缩放。</p>
 *
 * <p><b>说明</b>：属性以原生物品属性修饰符输出（由 {@code WeaponModAttributeHandler}
 * 在主手事件中追加）；武器类型/枪型准入在安装时校验，属性只在武器位于主手时生效。</p>
 */
public class ThunderBarrel extends TccWeaponModItem {

    public ThunderBarrel(Item.Properties properties) {
        super(properties, "thunder_barrel", "thunder_barrel_prime");
    }

    private static boolean prime(String variantId) {
        return "thunder_barrel_prime".equals(variantId);
    }

    /** 该变体的霰弹枪暴击几率加成基础值（0 级）。 */
    private static double critChance(String variantId) {
        return prime(variantId)
                ? TccConfig.THUNDER_BARREL_PRIME_CRIT_CHANCE.get()
                : TccConfig.THUNDER_BARREL_CRIT_CHANCE.get();
    }

    @Override
    protected void collectModifiers(ItemStack stack, ItemVariantDefinition definition, WeaponModProfile profile,
                                    ModifierContext ctx, ModifierSink sink) {
        String variantId = profile.variantId();

        sink.add(AttributeHelper.CRIT_CHANCE, AttributeModifier.Operation.ADD_MULTIPLIED_BASE, FusionData.from(stack).getActualValue(critChance(variantId)), "crit_chance");
    }

    @Override
    protected void appendVariantTooltip(ItemStack stack, @Nullable Level level,
                                         List<Component> tooltip, TooltipFlag flag, ItemVariantDefinition definition) {
        String variantId = definition.id().getPath();

        tooltip.add(Component.literal(""));

        tooltip.add(WeaponModTooltips.formatModifierTooltip(
                        FusionData.from(stack).getActualValue(critChance(variantId)) * 100, "%.0f%%",
                        Component.translatable(AttributeHelper.CRIT_CHANCE.value().getDescriptionId()))
                .withStyle(prime(variantId) ? ChatFormatting.WHITE : ChatFormatting.BLUE));

        tooltip.add(Component.literal(""));
    }
}
