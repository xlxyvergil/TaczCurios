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
 * 宿主物品 {@code destruction}：合并掉 2 个变体（destruction / destruction_prime）。
 *
 * <p>变体（id / 稀有度 / 枪型限制）：</p>
 * <ul>
 *   <li>{@code destruction} / minecraft:rare / SHOTGUN</li>
 *   <li>{@code destruction_prime} / minecraft:epic / SHOTGUN</li>
 * </ul>
 *
 * <p><b>属性</b>：暴击伤害（{@code CRIT_DAMAGE}，{@code MULTIPLY_BASE}，随融合等级缩放）。
 * 旧实现包在 {@code matchesRestriction} 里；现在宿主必须恒声明，枪型不满足时由
 * {@code gated(...)} 传中性值 0.0（收集模式无法撤销，「不声明」会保留旧值）。</p>
 */
public class Destruction extends TccVariantCurioItem {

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
    protected void declareProfileModifiers(LivingEntity entity, ItemStack stack,
                                           VariantDefinition definition, TccVariantProfile profile) {
        String variantId = profile.variantId();
        double value = FusionData.from(stack).getActualValue(critDamage(variantId));

        AttributeHelper.applyModifier(entity, AttributeHelper.CRIT_DAMAGE,
                gated(entity, profile, value),
                uuidFor(variantId, AttributeHelper.CRIT_DAMAGE),
                "tcc." + variantId + ".crit_damage",
                AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
    }

    @Override
    protected void removeVariantModifiers(LivingEntity entity) {
        for (String variantId : this.variantIds()) {
            AttributeHelper.removeModifier(entity, AttributeHelper.CRIT_DAMAGE,
                    uuidFor(variantId, AttributeHelper.CRIT_DAMAGE));
        }
    }

    @Override
    protected void appendVariantTooltip(ItemStack stack, @Nullable Level level,
                                        List<Component> tooltip, TooltipFlag flag, VariantDefinition definition) {
        String variantId = definition.id().getPath();
        double value = FusionData.from(stack).getActualValue(critDamage(variantId)) * 100;

        tooltip.add(Component.literal(""));
        tooltip.add(BaseCurioItem.formatModifierTooltip(value, "%.0f%%",
                        Component.translatable(AttributeHelper.CRIT_DAMAGE.value().getDescriptionId()))
                .withStyle(prime(variantId) ? ChatFormatting.WHITE : ChatFormatting.GOLD));
        tooltip.add(Component.literal(""));
    }

}
