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
 * 宿主物品 {@code dismemberment}：合并掉 1 个旧 id（{@code dismemberment}）。
 *
 * <p>变体（id / 稀有度 / 枪型限制 / 对应旧类）：</p>
 * <ul>
 *   <li>{@code dismemberment} / minecraft:common / MELEE / {@code Dismemberment}</li>
 * </ul>
 *
 * <p><b>属性</b>：暴击伤害 {@code CRIT_DAMAGE}（{@code MULTIPLY_BASE}，随融合等级缩放）。
 * 旧实现在 {@code matchesRestriction} 为假的分支里显式调用 {@code removeModifiers}；
 * 现在宿主恒声明，枪型不满足时由 {@code gated(...)} 传中性值 0.0。</p>
 *
 * <p><b>有意变更</b>：UUID 由硬编码字面量改为 {@code uuidFor(变体id, 属性)} 派生；
 * tooltip 走 {@link BaseCurioItem#formatModifierTooltip}
 * （数值与配色同旧实现：BLUE，{@code %.0f%%}）。</p>
 */
public class Dismemberment extends TccVariantCurioItem {

    public Dismemberment(Item.Properties properties) {
        super(properties, "dismemberment");
    }

    @Override
    protected void declareProfileModifiers(LivingEntity entity, ItemStack stack,
                                           VariantDefinition definition, TccVariantProfile profile) {
        String variantId = profile.variantId();
        double value = FusionData.from(stack).getActualValue(TccConfig.DISMEMBERMENT_CRIT_DAMAGE.get());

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
        double value = FusionData.from(stack).getActualValue(TccConfig.DISMEMBERMENT_CRIT_DAMAGE.get()) * 100;

        tooltip.add(Component.literal(""));

        tooltip.add(BaseCurioItem.formatModifierTooltip(value, "%.0f%%",
                        Component.translatable(AttributeHelper.CRIT_DAMAGE.value().getDescriptionId()))
                .withStyle(ChatFormatting.BLUE));

        tooltip.add(Component.literal(""));
    }

}
