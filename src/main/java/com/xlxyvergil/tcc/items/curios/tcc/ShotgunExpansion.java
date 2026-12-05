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
 * 宿主物品 {@code shotgun_expansion}：合并掉 2 个变体（shotgun_expansion / shotgun_expansion_prime）。
 *
 * <p>变体（id / 稀有度 / 枪型限制）：</p>
 * <ul>
 *   <li>{@code shotgun_expansion} / minecraft:common / SHOTGUN —— {@code ADDITION}</li>
 *   <li>{@code shotgun_expansion_prime} / minecraft:epic / SHOTGUN —— {@code ADDITION}</li>
 * </ul>
 *
 * <p><b>属性</b>：弹匣容量（{@code MAGAZINE_CAPACITY}）。两个变体的 UUID 由变体 id 派生，天然不同。</p>
 */
public class ShotgunExpansion extends TccVariantCurioItem {

    public ShotgunExpansion(Item.Properties properties) {
        super(properties, "shotgun_expansion", "shotgun_expansion_prime");
    }

    private static double capacityBoost(String variantId) {
        return "shotgun_expansion_prime".equals(variantId)
                ? TccConfig.SHOTGUN_EXPANSION_PRIME_CAPACITY_BOOST.get()
                : TccConfig.SHOTGUN_EXPANSION_CAPACITY_BOOST.get();
    }

    @Override
    protected void declareProfileModifiers(LivingEntity entity, ItemStack stack,
                                           VariantDefinition definition, TccVariantProfile profile) {
        String variantId = profile.variantId();
        double value = FusionData.from(stack).getActualValue(capacityBoost(variantId));

        AttributeHelper.applyModifier(entity, AttributeHelper.MAGAZINE_CAPACITY,
                gated(entity, profile, value),
                uuidFor(variantId, AttributeHelper.MAGAZINE_CAPACITY),
                "tcc." + variantId + ".magazine_capacity",
                AttributeModifier.Operation.ADD_VALUE);
    }

    @Override
    protected void removeVariantModifiers(LivingEntity entity) {
        for (String variantId : this.variantIds()) {
            AttributeHelper.removeModifier(entity, AttributeHelper.MAGAZINE_CAPACITY,
                    uuidFor(variantId, AttributeHelper.MAGAZINE_CAPACITY));
        }
    }

    @Override
    protected void appendVariantTooltip(ItemStack stack, @Nullable Level level,
                                        List<Component> tooltip, TooltipFlag flag, VariantDefinition definition) {
        String variantId = definition.id().getPath();

        tooltip.add(Component.literal(""));

        double capacity = FusionData.from(stack).getActualValue(capacityBoost(variantId)) * 100;
        tooltip.add(BaseCurioItem.formatModifierTooltip(capacity, "%.0f%%",
                        Component.translatable(AttributeHelper.MAGAZINE_CAPACITY.value().getDescriptionId()))
                .withStyle("shotgun_expansion_prime".equals(variantId) ? ChatFormatting.WHITE : ChatFormatting.BLUE));

        tooltip.add(Component.literal(""));
    }
}
