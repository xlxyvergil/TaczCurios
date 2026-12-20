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
 * 宿主物品 {@code destruction}：合并掉 2 个变体（destruction / destruction_prime）。
 *
 * <p>变体（id / 稀有度 / 枪型限制）：</p>
 * <ul>
 *   <li>{@code destruction} / minecraft:rare / SHOTGUN</li>
 *   <li>{@code destruction_prime} / minecraft:epic / SHOTGUN</li>
 * </ul>
 *
 * <p><b>属性</b>：暴击伤害（{@code CRIT_DAMAGE}，{@code MULTIPLY_BASE}，随融合等级缩放）。
 * 属性由 {@code WeaponModAttributeHandler} 作为原生物品属性修饰符输出；武器类型/枪型准入在安装时校验，仅主手生效。</p>
 */
public class Destruction extends TccWeaponModItem {

    public Destruction(Item.Properties properties) {
        super(properties, "destruction", "destruction_prime");
    }

    private static boolean prime(String variantId) {
        return "destruction_prime".equals(variantId);
    }

    private static double critDamage(String variantId) {
        return prime(variantId)
                ? TccConfig.DESTRUCTION_PRIME_CRIT_DAMAGE.get()
                : TccConfig.DESTRUCTION_CRIT_DAMAGE.get();
    }

    @Override
    protected void collectModifiers(ItemStack stack, ItemVariantDefinition definition, WeaponModProfile profile,
                                    ModifierContext ctx, ModifierSink sink) {
        String variantId = profile.variantId();
        double value = FusionData.from(stack).getActualValue(critDamage(variantId));

        sink.add(AttributeHelper.CRIT_DAMAGE, AttributeModifier.Operation.ADD_MULTIPLIED_BASE, value, "crit_damage");
    }

    @Override
    protected void appendVariantTooltip(ItemStack stack, @Nullable Level level,
                                        List<Component> tooltip, TooltipFlag flag, ItemVariantDefinition definition) {
        String variantId = definition.id().getPath();
        double value = FusionData.from(stack).getActualValue(critDamage(variantId)) * 100;

        tooltip.add(Component.literal(""));
        tooltip.add(WeaponModTooltips.formatModifierTooltip(value, "%.0f%%",
                        Component.translatable(AttributeHelper.CRIT_DAMAGE.value().getDescriptionId()))
                .withStyle(prime(variantId) ? ChatFormatting.WHITE : ChatFormatting.GOLD));
        tooltip.add(Component.literal(""));
    }

}
