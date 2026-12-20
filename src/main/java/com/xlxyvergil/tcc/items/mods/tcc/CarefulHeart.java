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
 * 宿主物品 {@code careful_heart}：合并掉 1 个旧 id（{@code careful_heart}）。
 *
 * <p>变体（id / 稀有度 / 枪型限制 / 对应旧类）：</p>
 * <ul>
 *   <li>{@code careful_heart} / minecraft:epic / RPG+MG / {@code CarefulHeart}</li>
 * </ul>
 *
 * <p><b>属性</b>：{@code BULLET_GUNDAMAGE_LAUNCHER}（重型武器伤害）、
 * {@code EXPLOSION_DAMAGE}（爆炸伤害）、{@code EXPLOSION_RADIUS}（爆炸范围）与
 * {@code EXPLOSION_ENABLED}（爆炸启用阈值）均为 <b>{@code ADDITION}</b>。
 * 前三条随融合等级缩放；{@code EXPLOSION_ENABLED} 是开关/阈值型属性，
 * 按旧实现<b>直接取配置原值、不乘融合等级</b>（与 {@code BlazeStorm} 同口径）。</p>
 *
 * <p><b>说明</b>：属性以原生物品属性修饰符输出（由 {@code WeaponModAttributeHandler}
 * 在主手事件中追加）；武器类型/枪型准入在安装时校验，属性只在武器位于主手时生效。</p>
 */
public class CarefulHeart extends TccWeaponModItem {

    public CarefulHeart(Item.Properties properties) {
        super(properties, "careful_heart");
    }

    @Override
    protected void collectModifiers(ItemStack stack, ItemVariantDefinition definition, WeaponModProfile profile,
                                    ModifierContext ctx, ModifierSink sink) {
        String variantId = profile.variantId();
        FusionData data = FusionData.from(stack);

        sink.add(AttributeHelper.BULLET_GUNDAMAGE_LAUNCHER, AttributeModifier.Operation.ADD_VALUE, data.getActualValue(TccConfig.CAREFUL_HEART_LAUNCHER_DAMAGE_BOOST.get()), "launcher_damage");

        sink.add(AttributeHelper.EXPLOSION_DAMAGE, AttributeModifier.Operation.ADD_VALUE, data.getActualValue(TccConfig.CAREFUL_HEART_EXPLOSION_DAMAGE_BOOST.get()), "explosion_damage");

        sink.add(AttributeHelper.EXPLOSION_RADIUS, AttributeModifier.Operation.ADD_VALUE, data.getActualValue(TccConfig.CAREFUL_HEART_EXPLOSION_RADIUS_BOOST.get()), "explosion_radius");

        // 阈值型属性：不随融合等级缩放，直接取配置原值
        sink.add(AttributeHelper.EXPLOSION_ENABLED, AttributeModifier.Operation.ADD_VALUE, TccConfig.CAREFUL_HEART_EXPLOSION_ENABLED.get(), "explosion_enabled");
    }

    @Override
    protected void appendVariantTooltip(ItemStack stack, @Nullable Level level,
                                         List<Component> tooltip, TooltipFlag flag, ItemVariantDefinition definition) {
        FusionData data = FusionData.from(stack);

        tooltip.add(Component.literal(""));

        tooltip.add(WeaponModTooltips.formatModifierTooltip(
                        data.getActualValue(TccConfig.CAREFUL_HEART_LAUNCHER_DAMAGE_BOOST.get()) * 100, "%.0f%%",
                        Component.translatable(AttributeHelper.BULLET_GUNDAMAGE_LAUNCHER.value().getDescriptionId()))
                .withStyle(ChatFormatting.WHITE));
        tooltip.add(WeaponModTooltips.formatModifierTooltip(
                        data.getActualValue(TccConfig.CAREFUL_HEART_EXPLOSION_DAMAGE_BOOST.get()) * 100, "%.0f%%",
                        Component.translatable(AttributeHelper.EXPLOSION_DAMAGE.value().getDescriptionId()))
                .withStyle(ChatFormatting.WHITE));
        tooltip.add(WeaponModTooltips.formatModifierTooltip(
                        data.getActualValue(TccConfig.CAREFUL_HEART_EXPLOSION_RADIUS_BOOST.get()) * 100, "%.0f%%",
                        Component.translatable(AttributeHelper.EXPLOSION_RADIUS.value().getDescriptionId()))
                .withStyle(ChatFormatting.WHITE));

        tooltip.add(Component.literal(""));
    }
}
