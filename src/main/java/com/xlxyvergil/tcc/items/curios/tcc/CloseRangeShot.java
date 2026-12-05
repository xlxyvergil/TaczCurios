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
 * 宿主物品 {@code close_range_shot}：合并掉 2 个变体（close_range_shot / close_combat_prime）。
 *
 * <p>变体（id / 稀有度 / 枪型限制）：</p>
 * <ul>
 *   <li>{@code close_range_shot} / minecraft:uncommon / SHOTGUN</li>
 *   <li>{@code close_combat_prime} / minecraft:epic / SHOTGUN</li>
 * </ul>
 *
 * <p><b>属性</b>：霰弹枪伤害（{@code BULLET_GUNDAMAGE_SHOTGUN}）的 {@code ADDITION}，两档运算方式相同、
 * 只有数值来源不同，因此共用一条声明路径。旧实现只在枪型限制成立时声明；现在宿主必须恒声明，
 * 枪型不满足时由 {@code gated(...)} 传中性值 0.0（收集模式无法撤销，「不声明」会保留旧值）。</p>
 */
public class CloseRangeShot extends TccVariantCurioItem {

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
    protected void declareProfileModifiers(LivingEntity entity, ItemStack stack,
                                           VariantDefinition definition, TccVariantProfile profile) {
        String variantId = profile.variantId();
        double value = FusionData.from(stack).getActualValue(shotgunDamageBoost(variantId));

        AttributeHelper.applyModifier(entity, AttributeHelper.BULLET_GUNDAMAGE_SHOTGUN,
                gated(entity, profile, value),
                uuidFor(variantId, AttributeHelper.BULLET_GUNDAMAGE_SHOTGUN),
                "tcc." + variantId + ".shotgun_damage",
                AttributeModifier.Operation.ADD_VALUE);
    }

    @Override
    protected void removeVariantModifiers(LivingEntity entity) {
        for (String variantId : this.variantIds()) {
            AttributeHelper.removeModifier(entity, AttributeHelper.BULLET_GUNDAMAGE_SHOTGUN,
                    uuidFor(variantId, AttributeHelper.BULLET_GUNDAMAGE_SHOTGUN));
        }
    }

    @Override
    protected void appendVariantTooltip(ItemStack stack, @Nullable Level level,
                                        List<Component> tooltip, TooltipFlag flag, VariantDefinition definition) {
        String variantId = definition.id().getPath();

        tooltip.add(Component.literal(""));

        double damageBoost = FusionData.from(stack).getActualValue(shotgunDamageBoost(variantId)) * 100;
        // 颜色照旧实现：close_range_shot 是 AQUA，close_combat_prime 是 WHITE
        tooltip.add(BaseCurioItem.formatModifierTooltip(damageBoost, "%.0f%%",
                        Component.translatable(AttributeHelper.BULLET_GUNDAMAGE_SHOTGUN.value().getDescriptionId()))
                .withStyle(prime(variantId) ? ChatFormatting.WHITE : ChatFormatting.AQUA));

        tooltip.add(Component.literal(""));
    }

}
