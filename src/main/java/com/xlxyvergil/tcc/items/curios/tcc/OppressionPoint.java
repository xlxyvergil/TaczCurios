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
 * 宿主物品 {@code oppression_point}：合并掉 2 个变体（oppression_point / oppression_point_prime）。
 *
 * <p>变体（id / 稀有度 / 枪型限制）：</p>
 * <ul>
 *   <li>{@code oppression_point} / minecraft:common / MELEE</li>
 *   <li>{@code oppression_point_prime} / minecraft:epic / MELEE</li>
 * </ul>
 *
 * <p><b>属性</b>：近战攻击伤害（{@code ATTACK_DAMAGE}）的 {@code MULTIPLY_BASE}，两档只差数值来源。
 * 旧实现 <b>带 else 分支</b>（不持近战武器时 {@code removeModifier}）；新框架改为每 tick 恒声明，
 * 不满足时给中性值 {@code 0.0D}，见 {@code AttributeHelper#applyModifier} 的收集模式语义。</p>
 */
public class OppressionPoint extends TccVariantCurioItem {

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
    protected void declareProfileModifiers(LivingEntity entity, ItemStack stack,
                                           VariantDefinition definition, TccVariantProfile profile) {
        String variantId = profile.variantId();
        double value = FusionData.from(stack).getActualValue(meleeDamageBoost(variantId));

        AttributeHelper.applyModifier(entity, AttributeHelper.ATTACK_DAMAGE,
                gated(entity, profile, value),
                uuidFor(variantId, AttributeHelper.ATTACK_DAMAGE),
                "tcc." + variantId + ".attack_damage",
                AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
    }

    @Override
    protected void removeVariantModifiers(LivingEntity entity) {
        for (String variantId : this.variantIds()) {
            AttributeHelper.removeModifier(entity, AttributeHelper.ATTACK_DAMAGE,
                    uuidFor(variantId, AttributeHelper.ATTACK_DAMAGE));
        }
    }

    @Override
    protected void appendVariantTooltip(ItemStack stack, @Nullable Level level,
                                        List<Component> tooltip, TooltipFlag flag, VariantDefinition definition) {
        String variantId = definition.id().getPath();

        tooltip.add(Component.literal(""));

        double damageBoost = FusionData.from(stack).getActualValue(meleeDamageBoost(variantId)) * 100;
        tooltip.add(BaseCurioItem.formatModifierTooltip(damageBoost, "%.0f%%",
                        Component.translatable(AttributeHelper.ATTACK_DAMAGE.value().getDescriptionId()))
                .withStyle(prime(variantId) ? ChatFormatting.WHITE : ChatFormatting.BLUE));

        tooltip.add(Component.literal(""));
    }

}
