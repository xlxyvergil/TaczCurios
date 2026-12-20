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
 * 宿主物品 {@code blaze_storm}：合并掉 2 个变体（blaze_storm / blaze_storm_prime）。
 *
 * <p>变体（id / 稀有度 / 枪型限制）：</p>
 * <ul>
 *   <li>{@code blaze_storm} / minecraft:rare / ALL7</li>
 *   <li>{@code blaze_storm_prime} / minecraft:epic / ALL7</li>
 * </ul>
 *
 * <p><b>属性</b>：爆炸范围 / 爆炸伤害（{@code MULTIPLY_BASE}，随融合等级缩放）与爆炸启用开关
 * （{@code MULTIPLY_BASE}，<b>不</b>随等级缩放，直接取配置原值；&gt; 2.0 视为开启）。
 * 属性由 {@code WeaponModAttributeHandler} 作为原生物品属性修饰符输出；武器类型/枪型准入在安装时校验，仅主手生效。</p>
 */
public class BlazeStorm extends TccWeaponModItem {

    public BlazeStorm(Item.Properties properties) {
        super(properties, "blaze_storm", "blaze_storm_prime");
    }

    private static boolean prime(String variantId) {
        return "blaze_storm_prime".equals(variantId);
    }

    private static double explosionRadiusBoost(String variantId) {
        return prime(variantId)
                ? TccConfig.BLAZE_STORM_PRIME_EXPLOSION_RADIUS_BOOST.get()
                : TccConfig.BLAZE_STORM_EXPLOSION_RADIUS_BOOST.get();
    }

    private static double explosionDamageBoost(String variantId) {
        return prime(variantId)
                ? TccConfig.BLAZE_STORM_PRIME_EXPLOSION_DAMAGE_BOOST.get()
                : TccConfig.BLAZE_STORM_EXPLOSION_DAMAGE_BOOST.get();
    }

    private static double explosionEnabled(String variantId) {
        return prime(variantId)
                ? TccConfig.BLAZE_STORM_PRIME_EXPLOSION_ENABLED.get()
                : TccConfig.BLAZE_STORM_EXPLOSION_ENABLED.get();
    }

    @Override
    protected void collectModifiers(ItemStack stack, ItemVariantDefinition definition, WeaponModProfile profile,
                                    ModifierContext ctx, ModifierSink sink) {
        String variantId = profile.variantId();
        FusionData data = FusionData.from(stack);

        sink.add(AttributeHelper.EXPLOSION_RADIUS, AttributeModifier.Operation.ADD_MULTIPLIED_BASE, data.getActualValue(explosionRadiusBoost(variantId)), "explosion_radius");

        sink.add(AttributeHelper.EXPLOSION_DAMAGE, AttributeModifier.Operation.ADD_MULTIPLIED_BASE, data.getActualValue(explosionDamageBoost(variantId)), "explosion_damage");

        // 开关/阈值类属性：旧实现直接取配置原值，不乘等级。
        sink.add(AttributeHelper.EXPLOSION_ENABLED, AttributeModifier.Operation.ADD_MULTIPLIED_BASE, explosionEnabled(variantId), "explosion_enabled");
    }

    @Override
    protected void appendVariantTooltip(ItemStack stack, @Nullable Level level,
                                        List<Component> tooltip, TooltipFlag flag, ItemVariantDefinition definition) {
        String variantId = definition.id().getPath();
        ChatFormatting color = prime(variantId) ? ChatFormatting.WHITE : ChatFormatting.GOLD;
        FusionData data = FusionData.from(stack);

        tooltip.add(Component.literal(""));

        tooltip.add(WeaponModTooltips.formatModifierTooltip(
                        data.getActualValue(explosionRadiusBoost(variantId)) * 100, "%.0f%%",
                        Component.translatable(AttributeHelper.EXPLOSION_RADIUS.value().getDescriptionId()))
                .withStyle(color));
        tooltip.add(WeaponModTooltips.formatModifierTooltip(
                        data.getActualValue(explosionDamageBoost(variantId)) * 100, "%.0f%%",
                        Component.translatable(AttributeHelper.EXPLOSION_DAMAGE.value().getDescriptionId()))
                .withStyle(color));
        tooltip.add(Component.translatable(prime(variantId)
                        ? "item.tcc.blaze_storm_prime.note" : "item.tcc.blaze_storm.note")
                .withStyle(ChatFormatting.GRAY));

        tooltip.add(Component.literal(""));
    }

}
