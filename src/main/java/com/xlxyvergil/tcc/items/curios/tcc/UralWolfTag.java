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
 * 宿主物品 {@code ural_wolf_tag}：合并掉 1 个变体。
 *
 * <p>变体（id / 稀有度 / 枪型限制）：</p>
 * <ul>
 *   <li>{@code ural_wolf_tag} / minecraft:uncommon / ALL7</li>
 * </ul>
 *
 * <p><b>属性</b>：爆头倍率（{@code HEADSHOT_MULTIPLIER}）的 {@code ADDITION}，随融合等级缩放。
 * 恒声明，枪型限制不满足时由 {@code gated(...)} 传中性值 0.0。</p>
 */
public class UralWolfTag extends TccVariantCurioItem {

    public UralWolfTag(Item.Properties properties) {
        super(properties, "ural_wolf_tag");
    }

    /** 爆头倍率加成基础值（0 级）。 */
    private static double headshotMultiplierBoost() {
        return TccConfig.URAL_WOLF_TAG_HEADSHOT_MULTIPLIER_BOOST.get();
    }

    @Override
    protected void declareProfileModifiers(LivingEntity entity, ItemStack stack,
                                            VariantDefinition definition, TccVariantProfile profile) {
        String variantId = profile.variantId();
        double value = FusionData.from(stack).getActualValue(headshotMultiplierBoost());

        AttributeHelper.applyModifier(entity, AttributeHelper.HEADSHOT_MULTIPLIER,
                gated(entity, profile, value),
                uuidFor(variantId, AttributeHelper.HEADSHOT_MULTIPLIER),
                "tcc." + variantId + ".headshot_multiplier",
                AttributeModifier.Operation.ADD_VALUE);
    }

    @Override
    protected void removeVariantModifiers(LivingEntity entity) {
        for (String variantId : this.variantIds()) {
            AttributeHelper.removeModifier(entity, AttributeHelper.HEADSHOT_MULTIPLIER,
                    uuidFor(variantId, AttributeHelper.HEADSHOT_MULTIPLIER));
        }
    }

    @Override
    protected void appendVariantTooltip(ItemStack stack, @Nullable Level level,
                                        List<Component> tooltip, TooltipFlag flag, VariantDefinition definition) {
        double value = FusionData.from(stack).getActualValue(headshotMultiplierBoost()) * 100;

        tooltip.add(Component.literal(""));
        tooltip.add(BaseCurioItem.formatModifierTooltip(value, "%.0f%%",
                        Component.translatable(AttributeHelper.HEADSHOT_MULTIPLIER.value().getDescriptionId()))
                .withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.literal(""));
    }

}
