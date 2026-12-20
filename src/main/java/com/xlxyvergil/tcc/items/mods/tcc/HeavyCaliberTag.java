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
import net.minecraft.world.entity.ai.attributes.Attribute;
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
 * 宿主物品 {@code heavy_caliber_tag}：合并掉 1 个变体。
 *
 * <p>变体（id / 稀有度 / 枪型限制）：</p>
 * <ul>
 *   <li>{@code heavy_caliber_tag} / minecraft:rare / FIVE</li>
 * </ul>
 *
 * <p><b>属性</b>：5 条枪型专属子弹伤害（{@code BULLET_GUNDAMAGE_RIFLE / SNIPER / SMG / LMG / LAUNCHER}）
 * 与 {@code INACCURACY}，全部 {@code ADDITION}。
 * 属性由 {@code WeaponModAttributeHandler} 作为原生物品属性修饰符输出；武器类型/枪型准入在安装时校验，仅主手生效。</p>
 */
public class HeavyCaliberTag extends TccWeaponModItem {

    public HeavyCaliberTag(Item.Properties properties) {
        super(properties, "heavy_caliber_tag");
    }

    @Override
    protected void collectModifiers(ItemStack stack, ItemVariantDefinition definition, WeaponModProfile profile,
                                    ModifierContext ctx, ModifierSink sink) {
        String variantId = profile.variantId();
        double damageBoost = FusionData.from(stack)
                .getActualValue(TccConfig.HEAVY_CALIBER_TAG_DAMAGE_BOOST.get());
        double inaccuracyBoost = FusionData.from(stack)
                .getActualValue(TccConfig.HEAVY_CALIBER_TAG_INACCURACY_BOOST.get());

        emit(sink, AttributeHelper.BULLET_GUNDAMAGE_RIFLE, damageBoost, "rifle_damage");
        emit(sink, AttributeHelper.BULLET_GUNDAMAGE_SNIPER, damageBoost, "sniper_damage");
        emit(sink, AttributeHelper.BULLET_GUNDAMAGE_SMG, damageBoost, "smg_damage");
        emit(sink, AttributeHelper.BULLET_GUNDAMAGE_LMG, damageBoost, "lmg_damage");
        emit(sink, AttributeHelper.BULLET_GUNDAMAGE_LAUNCHER, damageBoost, "launcher_damage");

        sink.add(AttributeHelper.INACCURACY, AttributeModifier.Operation.ADD_VALUE, inaccuracyBoost, "inaccuracy");
    }

    /** 5 条伤害加成的单一写法：属性不同、数值与短键按枪型区分（全部 ADDITION）。 */
    private static void emit(ModifierSink sink, net.minecraft.core.Holder<Attribute> attribute, double value, String key) {
        sink.add(attribute, AttributeModifier.Operation.ADD_VALUE, value, key);
    }

    @Override
    protected void appendVariantTooltip(ItemStack stack, @Nullable Level level,
                                        List<Component> tooltip, TooltipFlag flag, ItemVariantDefinition definition) {
        FusionData fusion = FusionData.from(stack);
        double damageBoost = fusion.getActualValue(TccConfig.HEAVY_CALIBER_TAG_DAMAGE_BOOST.get()) * 100;
        double inaccuracyBoost = fusion.getActualValue(TccConfig.HEAVY_CALIBER_TAG_INACCURACY_BOOST.get()) * 100;

        tooltip.add(Component.literal(""));

        tooltip.add(WeaponModTooltips.formatModifierTooltip(damageBoost, "%.0f%%",
                        Component.translatable(AttributeHelper.BULLET_GUNDAMAGE_RIFLE.value().getDescriptionId()))
                .withStyle(ChatFormatting.GOLD));
        tooltip.add(WeaponModTooltips.formatModifierTooltip(damageBoost, "%.0f%%",
                        Component.translatable(AttributeHelper.BULLET_GUNDAMAGE_SNIPER.value().getDescriptionId()))
                .withStyle(ChatFormatting.GOLD));
        tooltip.add(WeaponModTooltips.formatModifierTooltip(damageBoost, "%.0f%%",
                        Component.translatable(AttributeHelper.BULLET_GUNDAMAGE_SMG.value().getDescriptionId()))
                .withStyle(ChatFormatting.GOLD));
        tooltip.add(WeaponModTooltips.formatModifierTooltip(damageBoost, "%.0f%%",
                        Component.translatable(AttributeHelper.BULLET_GUNDAMAGE_LMG.value().getDescriptionId()))
                .withStyle(ChatFormatting.GOLD));
        tooltip.add(WeaponModTooltips.formatModifierTooltip(damageBoost, "%.0f%%",
                        Component.translatable(AttributeHelper.BULLET_GUNDAMAGE_LAUNCHER.value().getDescriptionId()))
                .withStyle(ChatFormatting.GOLD));
        tooltip.add(WeaponModTooltips.formatModifierTooltip(inaccuracyBoost, "%.0f%%",
                        Component.translatable(AttributeHelper.INACCURACY.value().getDescriptionId()))
                .withStyle(ChatFormatting.GOLD));

        tooltip.add(Component.literal(""));
    }

}
