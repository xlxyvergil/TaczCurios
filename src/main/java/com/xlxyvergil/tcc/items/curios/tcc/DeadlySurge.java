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
 * 宿主物品 {@code deadly_surge}：合并掉 1 个旧 id（{@code deadly_surge}）。
 *
 * <p>变体（id / 稀有度 / 枪型限制 / 对应旧类）：</p>
 * <ul>
 *   <li>{@code deadly_surge} / minecraft:rare / PISTOL / {@code DeadlySurge}</li>
 * </ul>
 *
 * <p><b>属性</b>：手枪射速（{@code ROUNDS_PER_MINUTE}）与弹头数量（{@code BULLET_COUNT}），
 * 均 {@code ADDITION}，随融合等级缩放。旧实现把两条声明包在 {@code matchesRestriction}
 * 里；现在宿主恒声明，枪型不满足时由 {@code gated(...)} 传中性值 0.0
 * （收集模式无法撤销，「不声明」会保留旧值）。</p>
 *
 * <p><b>有意变更</b>：modifier 名从旧的 {@code tcc.deadly_surge.*}_damage 系命名改为
 * {@code tcc.deadly_surge.<属性>} 统一后缀；tooltip 由手写行改为
 * {@link BaseCurioItem#formatModifierTooltip}（数值与配色同旧实现：GOLD，{@code %.0f%%}）。</p>
 */
public class DeadlySurge extends TccVariantCurioItem {

    public DeadlySurge(Item.Properties properties) {
        super(properties, "deadly_surge");
    }

    @Override
    protected void declareProfileModifiers(LivingEntity entity, ItemStack stack,
                                           VariantDefinition definition, TccVariantProfile profile) {
        String variantId = profile.variantId();
        FusionData data = FusionData.from(stack);

        double roundsPerMinuteBoost = data.getActualValue(TccConfig.DEADLY_SURGE_FIRE_RATE_BOOST.get());
        double bulletCountBoost = data.getActualValue(TccConfig.DEADLY_SURGE_BULLET_COUNT_BOOST.get());

        AttributeHelper.applyModifier(entity, AttributeHelper.ROUNDS_PER_MINUTE,
                gated(entity, profile, roundsPerMinuteBoost),
                uuidFor(variantId, AttributeHelper.ROUNDS_PER_MINUTE),
                "tcc." + variantId + ".rounds_per_minute",
                AttributeModifier.Operation.ADD_VALUE);

        AttributeHelper.applyModifier(entity, AttributeHelper.BULLET_COUNT,
                gated(entity, profile, bulletCountBoost),
                uuidFor(variantId, AttributeHelper.BULLET_COUNT),
                "tcc." + variantId + ".bullet_count",
                AttributeModifier.Operation.ADD_VALUE);
    }

    @Override
    protected void removeVariantModifiers(LivingEntity entity) {
        for (String variantId : this.variantIds()) {
            AttributeHelper.removeModifier(entity, AttributeHelper.ROUNDS_PER_MINUTE,
                    uuidFor(variantId, AttributeHelper.ROUNDS_PER_MINUTE));
            AttributeHelper.removeModifier(entity, AttributeHelper.BULLET_COUNT,
                    uuidFor(variantId, AttributeHelper.BULLET_COUNT));
        }
    }

    @Override
    protected void appendVariantTooltip(ItemStack stack, @Nullable Level level,
                                        List<Component> tooltip, TooltipFlag flag, VariantDefinition definition) {
        FusionData data = FusionData.from(stack);

        double roundsPerMinuteBoost = data.getActualValue(TccConfig.DEADLY_SURGE_FIRE_RATE_BOOST.get()) * 100;
        double bulletCountBoost = data.getActualValue(TccConfig.DEADLY_SURGE_BULLET_COUNT_BOOST.get()) * 100;

        tooltip.add(Component.literal(""));

        tooltip.add(BaseCurioItem.formatModifierTooltip(roundsPerMinuteBoost, "%.0f%%",
                        Component.translatable(AttributeHelper.ROUNDS_PER_MINUTE.value().getDescriptionId()))
                .withStyle(ChatFormatting.GOLD));

        tooltip.add(BaseCurioItem.formatModifierTooltip(bulletCountBoost, "%.0f%%",
                        Component.translatable(AttributeHelper.BULLET_COUNT.value().getDescriptionId()))
                .withStyle(ChatFormatting.GOLD));

        tooltip.add(Component.literal(""));
    }

}
