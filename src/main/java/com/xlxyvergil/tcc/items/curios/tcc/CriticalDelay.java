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
 * 宿主物品 {@code critical_delay}：合并掉 1 个旧 id（{@code critical_delay}）。
 *
 * <p>变体（id / 稀有度 / 枪型限制 / 对应旧类）：</p>
 * <ul>
 *   <li>{@code critical_delay} / minecraft:rare / ALL7 / {@code CriticalDelay}</li>
 * </ul>
 *
 * <p><b>属性</b>：暴击几率与射速均为 {@code MULTIPLY_BASE}，基础值随融合等级缩放。
 * 射速键默认是负值（{@code -0.02}），即「射速降低」，与原值同号，不做取反。</p>
 *
 * <p><b>有意变更</b>：旧实现把整段声明包在 {@code matchesRestriction} 里（不满足直接 return，
 * 依赖 {@code GunSwitchEventHandler} 的 remove 才撤销）。现在宿主恒声明，枪型不满足时由
 * {@code gated(...)} 传中性值 0.0——收集模式下 remove 是空操作，早退会把上一轮的值留在实体上。
 * 枪型守卫本身由基类按 profile 的 {@code weaponRestriction} 判定，本类不再重复写。</p>
 */
public class CriticalDelay extends TccVariantCurioItem {

    public CriticalDelay(Item.Properties properties) {
        super(properties, "critical_delay");
    }

    @Override
    protected void declareProfileModifiers(LivingEntity entity, ItemStack stack,
                                            VariantDefinition definition, TccVariantProfile profile) {
        String variantId = profile.variantId();
        FusionData data = FusionData.from(stack);

        AttributeHelper.applyModifier(entity, AttributeHelper.CRIT_CHANCE,
                gated(entity, profile, data.getActualValue(TccConfig.CRITICAL_DELAY_CRIT_CHANCE_BOOST.get())),
                uuidFor(variantId, AttributeHelper.CRIT_CHANCE),
                "tcc." + variantId + ".crit_chance",
                AttributeModifier.Operation.ADD_MULTIPLIED_BASE);

        AttributeHelper.applyModifier(entity, AttributeHelper.ROUNDS_PER_MINUTE,
                gated(entity, profile, data.getActualValue(TccConfig.CRITICAL_DELAY_FIRE_RATE_REDUCTION.get())),
                uuidFor(variantId, AttributeHelper.ROUNDS_PER_MINUTE),
                "tcc." + variantId + ".fire_rate",
                AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
    }

    @Override
    protected void removeVariantModifiers(LivingEntity entity) {
        for (String variantId : this.variantIds()) {
            AttributeHelper.removeModifier(entity, AttributeHelper.CRIT_CHANCE,
                    uuidFor(variantId, AttributeHelper.CRIT_CHANCE));
            AttributeHelper.removeModifier(entity, AttributeHelper.ROUNDS_PER_MINUTE,
                    uuidFor(variantId, AttributeHelper.ROUNDS_PER_MINUTE));
        }
    }

    @Override
    protected void appendVariantTooltip(ItemStack stack, @Nullable Level level,
                                         List<Component> tooltip, TooltipFlag flag, VariantDefinition definition) {
        FusionData data = FusionData.from(stack);

        tooltip.add(Component.literal(""));

        tooltip.add(BaseCurioItem.formatModifierTooltip(
                        data.getActualValue(TccConfig.CRITICAL_DELAY_CRIT_CHANCE_BOOST.get()) * 100, "%.0f%%",
                        Component.translatable(AttributeHelper.CRIT_CHANCE.value().getDescriptionId()))
                .withStyle(ChatFormatting.GOLD));
        tooltip.add(BaseCurioItem.formatModifierTooltip(
                        data.getActualValue(TccConfig.CRITICAL_DELAY_FIRE_RATE_REDUCTION.get()) * 100, "%.0f%%",
                        Component.translatable(AttributeHelper.ROUNDS_PER_MINUTE.value().getDescriptionId()))
                .withStyle(ChatFormatting.GOLD));

        tooltip.add(Component.literal(""));
    }
}
