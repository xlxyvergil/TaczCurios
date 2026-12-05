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
 * 宿主物品 {@code ferocious_extension}：合并掉 1 个旧 id（{@code ferocious_extension}）。
 *
 * <p>变体（id / 稀有度 / 枪型限制 / 对应旧类）：</p>
 * <ul>
 *   <li>{@code ferocious_extension} / minecraft:uncommon / ALL7 / {@code FerociousExtension}</li>
 * </ul>
 *
 * <p><b>属性</b>：只有 {@code EFFECTIVE_RANGE}（子弹射程加成），
 * 运算为 <b>{@code MULTIPLY_BASE}</b>（百分比乘算），随融合等级缩放。</p>
 *
 * <p><b>有意变更</b>：旧实现把声明包在 {@code matchesRestriction} 里，不满足时直接 return
 * 且不 remove；现在恒声明，条件不满足由 {@code gated(...)} 传中性值 0.0
 * （{@code MULTIPLY_BASE} 的结算式是 {@code X * (1 + value)}，故 0.0 即「不改变」；
 * 收集模式下 {@code AttributeHelper.removeModifier} 是空操作）。
 * 全枪型守卫由基类按 profile 判定。旧类无 {@code @SubscribeEvent}。</p>
 */
public class FerociousExtension extends TccVariantCurioItem {

    public FerociousExtension(Item.Properties properties) {
        super(properties, "ferocious_extension");
    }

    @Override
    protected void declareProfileModifiers(LivingEntity entity, ItemStack stack,
                                            VariantDefinition definition, TccVariantProfile profile) {
        String variantId = profile.variantId();

        AttributeHelper.applyModifier(entity, AttributeHelper.EFFECTIVE_RANGE,
                gated(entity, profile, FusionData.from(stack)
                        .getActualValue(TccConfig.FEROCIOUS_EXTENSION_RANGE_BOOST.get())),
                uuidFor(variantId, AttributeHelper.EFFECTIVE_RANGE),
                "tcc." + variantId + ".effective_range",
                AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
    }

    @Override
    protected void removeVariantModifiers(LivingEntity entity) {
        for (String variantId : this.variantIds()) {
            AttributeHelper.removeModifier(entity, AttributeHelper.EFFECTIVE_RANGE,
                    uuidFor(variantId, AttributeHelper.EFFECTIVE_RANGE));
        }
    }

    @Override
    protected void appendVariantTooltip(ItemStack stack, @Nullable Level level,
                                         List<Component> tooltip, TooltipFlag flag, VariantDefinition definition) {
        double value = FusionData.from(stack)
                .getActualValue(TccConfig.FEROCIOUS_EXTENSION_RANGE_BOOST.get());

        tooltip.add(Component.literal(""));

        tooltip.add(BaseCurioItem.formatModifierTooltip(value * 100, "%.0f%%",
                        Component.translatable(AttributeHelper.EFFECTIVE_RANGE.value().getDescriptionId()))
                .withStyle(ChatFormatting.AQUA));

        tooltip.add(Component.literal(""));
    }
}
