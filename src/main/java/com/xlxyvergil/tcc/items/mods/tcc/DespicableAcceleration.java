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
 * 宿主物品 {@code despicable_acceleration}：合并掉 1 个旧 id（{@code despicable_acceleration}）。
 *
 * <p>变体（id / 稀有度 / 枪型限制 / 对应旧类）：</p>
 * <ul>
 *   <li>{@code despicable_acceleration} / minecraft:rare / FIVE（rifle/sniper/smg/mg/rpg） /
 *       {@code DespicableAcceleration}</li>
 * </ul>
 *
 * <p><b>属性</b>（全部 {@code ADDITION}，均随融合等级缩放）：射速 {@code ROUNDS_PER_MINUTE}
 * + 通用伤害 {@code BULLET_GUNDAMAGE} + 七种枪型伤害
 * {@code BULLET_GUNDAMAGE_PISTOL/RIFLE/SHOTGUN/SNIPER/SMG/LMG/LAUNCHER}，
 * 后八条共用同一个 {@code damageReduction} 值。
 * 属性由 {@code WeaponModAttributeHandler} 作为原生物品属性修饰符输出；武器类型/枪型准入在安装时校验，仅主手生效。</p>
 *
 * <p><b>有意保留</b>：旧实现虽然把物品限制在五类主武器，却同样为 pistol / shotgun 声明伤害属性
 * （手持该类武器时本改装件本就不生效，这些修改器永不实际生效）。此处逐条保留，不裁剪语义。</p>
 *
 * <p><b>说明</b>：属性以原生物品属性修饰符输出（由 {@code WeaponModAttributeHandler}
 * 在主手事件中追加）；武器类型/枪型准入在安装时校验，属性只在武器位于主手时生效。</p>
 */
public class DespicableAcceleration extends TccWeaponModItem {

    public DespicableAcceleration(Item.Properties properties) {
        super(properties, "despicable_acceleration");
    }

    @Override
    protected void collectModifiers(ItemStack stack, ItemVariantDefinition definition, WeaponModProfile profile,
                                    ModifierContext ctx, ModifierSink sink) {
        String variantId = profile.variantId();
        FusionData data = FusionData.from(stack);

        double firingSpeedBoost = data.getActualValue(TccConfig.DESPICABLE_ACCELERATION_FIRE_RATE_BOOST.get());
        double damageReduction = data.getActualValue(TccConfig.DESPICABLE_ACCELERATION_DAMAGE_REDUCTION.get());

        emit(sink, AttributeHelper.ROUNDS_PER_MINUTE, "rounds_per_minute", firingSpeedBoost);
        emit(sink, AttributeHelper.BULLET_GUNDAMAGE, "general_damage", damageReduction);
        emit(sink, AttributeHelper.BULLET_GUNDAMAGE_RIFLE, "rifle_damage", damageReduction);
        emit(sink, AttributeHelper.BULLET_GUNDAMAGE_SNIPER, "sniper_damage", damageReduction);
        emit(sink, AttributeHelper.BULLET_GUNDAMAGE_SMG, "smg_damage", damageReduction);
        emit(sink, AttributeHelper.BULLET_GUNDAMAGE_LMG, "lmg_damage", damageReduction);
        emit(sink, AttributeHelper.BULLET_GUNDAMAGE_LAUNCHER, "launcher_damage", damageReduction);
        emit(sink, AttributeHelper.BULLET_GUNDAMAGE_PISTOL, "pistol_damage", damageReduction);
        emit(sink, AttributeHelper.BULLET_GUNDAMAGE_SHOTGUN, "shotgun_damage", damageReduction);
    }

    /** 9 条属性加成的单一输出写法：属性不同、数值与短键由调用方给出（全部 ADDITION）。 */
    private static void emit(ModifierSink sink, net.minecraft.core.Holder<Attribute> attribute, String key, double value) {
        sink.add(attribute, AttributeModifier.Operation.ADD_VALUE, value, key);
    }

    @Override
    protected void appendVariantTooltip(ItemStack stack, @Nullable Level level,
                                        List<Component> tooltip, TooltipFlag flag, ItemVariantDefinition definition) {
        FusionData data = FusionData.from(stack);

        double firingSpeedBoost = data.getActualValue(TccConfig.DESPICABLE_ACCELERATION_FIRE_RATE_BOOST.get()) * 100;
        double damageReduction = data.getActualValue(TccConfig.DESPICABLE_ACCELERATION_DAMAGE_REDUCTION.get()) * 100;

        tooltip.add(Component.literal(""));

        line(tooltip, firingSpeedBoost, AttributeHelper.ROUNDS_PER_MINUTE);
        line(tooltip, damageReduction, AttributeHelper.BULLET_GUNDAMAGE);
        line(tooltip, damageReduction, AttributeHelper.BULLET_GUNDAMAGE_RIFLE);
        line(tooltip, damageReduction, AttributeHelper.BULLET_GUNDAMAGE_SNIPER);
        line(tooltip, damageReduction, AttributeHelper.BULLET_GUNDAMAGE_SMG);
        line(tooltip, damageReduction, AttributeHelper.BULLET_GUNDAMAGE_LMG);
        line(tooltip, damageReduction, AttributeHelper.BULLET_GUNDAMAGE_LAUNCHER);
        line(tooltip, damageReduction, AttributeHelper.BULLET_GUNDAMAGE_PISTOL);
        line(tooltip, damageReduction, AttributeHelper.BULLET_GUNDAMAGE_SHOTGUN);

        tooltip.add(Component.literal(""));
    }

    private static void line(List<Component> tooltip, double value, net.minecraft.core.Holder<Attribute> attribute) {
        tooltip.add(WeaponModTooltips.formatModifierTooltip(value, "%.0f%%",
                        Component.translatable(attribute.value().getDescriptionId()))
                .withStyle(ChatFormatting.GOLD));
    }

}
