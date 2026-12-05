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
 * 宿主物品 {@code lethal_crit}：合并掉 1 个旧 id（{@code lethal_crit}）。
 *
 * <p>变体（id / 稀有度 / 枪型限制 / 对应旧类）：</p>
 * <ul>
 *   <li>{@code lethal_crit} / minecraft:common / FIVE / {@code LethalCrit}</li>
 * </ul>
 *
 * <p><b>属性</b>：{@code CRIT_CHANCE} 的 {@code MULTIPLY_BASE}，随融合等级缩放。</p>
 *
 * <p><b>有意变更</b>：旧实现在 {@code matchesRestriction} 不满足时走 else 分支 remove；
 * 现在恒声明，条件不满足由 {@code gated(...)} 传中性值 0.0（收集模式下 remove 是空操作）。
 * 枪型守卫（rifle / sniper / smg / mg / rpg）由基类按 profile 判定，本类不重复写。</p>
 */
public class LethalCrit extends TccVariantCurioItem {

    public LethalCrit(Item.Properties properties) {
        super(properties, "lethal_crit");
    }

    @Override
    protected void declareProfileModifiers(LivingEntity entity, ItemStack stack,
                                            VariantDefinition definition, TccVariantProfile profile) {
        String variantId = profile.variantId();

        AttributeHelper.applyModifier(entity, AttributeHelper.CRIT_CHANCE,
                gated(entity, profile, FusionData.from(stack).getActualValue(TccConfig.LETHAL_CRIT_CRIT_CHANCE.get())),
                uuidFor(variantId, AttributeHelper.CRIT_CHANCE),
                "tcc." + variantId + ".crit_chance",
                AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
    }

    @Override
    protected void removeVariantModifiers(LivingEntity entity) {
        for (String variantId : this.variantIds()) {
            AttributeHelper.removeModifier(entity, AttributeHelper.CRIT_CHANCE,
                    uuidFor(variantId, AttributeHelper.CRIT_CHANCE));
        }
    }

    @Override
    protected void appendVariantTooltip(ItemStack stack, @Nullable Level level,
                                         List<Component> tooltip, TooltipFlag flag, VariantDefinition definition) {
        tooltip.add(Component.literal(""));

        tooltip.add(BaseCurioItem.formatModifierTooltip(
                        FusionData.from(stack).getActualValue(TccConfig.LETHAL_CRIT_CRIT_CHANCE.get()) * 100, "%.0f%%",
                        Component.translatable(AttributeHelper.CRIT_CHANCE.value().getDescriptionId()))
                .withStyle(ChatFormatting.BLUE));

        tooltip.add(Component.literal(""));
    }
}
