package com.xlxyvergil.tcc.items.curios.tcc;

import com.xlxyvergil.tcc.config.TccConfig;
import com.xlxyvergil.tcc.items.variants.TccVariantCurioItem;
import com.xlxyvergil.tcc.items.variants.TccVariantProfile;
import com.xlxyvergil.tcc.util.FusionData;
import com.xlxyvergil.tcclib.items.BaseCurioItem;
import com.xlxyvergil.tcclib.util.AttributeHelper;
import com.xlxyvergil.tcclib.variant.VariantDefinition;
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
 * 旧实现整段包在 {@code matchesRestriction} 里；现在宿主必须恒声明，枪型不满足时由
 * {@code gated(...)} 传中性值 0.0（收集模式无法撤销，「不声明」会保留旧值）。</p>
 */
public class BlazeStorm extends TccVariantCurioItem {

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
    protected void declareProfileModifiers(LivingEntity entity, ItemStack stack,
                                           VariantDefinition definition, TccVariantProfile profile) {
        String variantId = profile.variantId();
        FusionData data = FusionData.from(stack);

        AttributeHelper.applyModifier(entity, AttributeHelper.EXPLOSION_RADIUS,
                gated(entity, profile, data.getActualValue(explosionRadiusBoost(variantId))),
                uuidFor(variantId, AttributeHelper.EXPLOSION_RADIUS),
                "tcc." + variantId + ".explosion_radius",
                AttributeModifier.Operation.ADD_MULTIPLIED_BASE);

        AttributeHelper.applyModifier(entity, AttributeHelper.EXPLOSION_DAMAGE,
                gated(entity, profile, data.getActualValue(explosionDamageBoost(variantId))),
                uuidFor(variantId, AttributeHelper.EXPLOSION_DAMAGE),
                "tcc." + variantId + ".explosion_damage",
                AttributeModifier.Operation.ADD_MULTIPLIED_BASE);

        // 开关/阈值类属性：旧实现直接取配置原值，不乘等级。
        AttributeHelper.applyModifier(entity, AttributeHelper.EXPLOSION_ENABLED,
                gated(entity, profile, explosionEnabled(variantId)),
                uuidFor(variantId, AttributeHelper.EXPLOSION_ENABLED),
                "tcc." + variantId + ".explosion_enabled",
                AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
    }

    @Override
    protected void removeVariantModifiers(LivingEntity entity) {
        for (String variantId : this.variantIds()) {
            AttributeHelper.removeModifier(entity, AttributeHelper.EXPLOSION_RADIUS,
                    uuidFor(variantId, AttributeHelper.EXPLOSION_RADIUS));
            AttributeHelper.removeModifier(entity, AttributeHelper.EXPLOSION_DAMAGE,
                    uuidFor(variantId, AttributeHelper.EXPLOSION_DAMAGE));
            AttributeHelper.removeModifier(entity, AttributeHelper.EXPLOSION_ENABLED,
                    uuidFor(variantId, AttributeHelper.EXPLOSION_ENABLED));
        }
    }

    @Override
    protected void appendVariantTooltip(ItemStack stack, @Nullable Level level,
                                        List<Component> tooltip, TooltipFlag flag, VariantDefinition definition) {
        String variantId = definition.id().getPath();
        ChatFormatting color = prime(variantId) ? ChatFormatting.WHITE : ChatFormatting.GOLD;
        FusionData data = FusionData.from(stack);

        tooltip.add(Component.literal(""));

        tooltip.add(BaseCurioItem.formatModifierTooltip(
                        data.getActualValue(explosionRadiusBoost(variantId)) * 100, "%.0f%%",
                        Component.translatable(AttributeHelper.EXPLOSION_RADIUS.value().getDescriptionId()))
                .withStyle(color));
        tooltip.add(BaseCurioItem.formatModifierTooltip(
                        data.getActualValue(explosionDamageBoost(variantId)) * 100, "%.0f%%",
                        Component.translatable(AttributeHelper.EXPLOSION_DAMAGE.value().getDescriptionId()))
                .withStyle(color));
        tooltip.add(Component.translatable(prime(variantId)
                        ? "item.tcc.blaze_storm_prime.note" : "item.tcc.blaze_storm.note")
                .withStyle(ChatFormatting.GRAY));

        tooltip.add(Component.literal(""));
    }

}
