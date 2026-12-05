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
 * 宿主物品 {@code soldier_basic_tag}：合并掉 2 个变体（soldier_basic_tag / soldier_specific_tag）。
 *
 * <p>变体（id / 稀有度 / 枪型限制）：</p>
 * <ul>
 *   <li>{@code soldier_basic_tag} / minecraft:uncommon / ALL7 —— {@code MULTIPLY_BASE}</li>
 *   <li>{@code soldier_specific_tag} / minecraft:epic / ALL7 —— {@code MULTIPLY_BASE}</li>
 * </ul>
 *
 * <p><b>属性</b>：全枪械伤害（{@code BULLET_GUNDAMAGE}），两个变体只有数值与颜色不同。</p>
 */
public class SoldierBasicTag extends TccVariantCurioItem {

    public SoldierBasicTag(Item.Properties properties) {
        super(properties, "soldier_basic_tag", "soldier_specific_tag");
    }

    private static double damageBoost(String variantId) {
        return "soldier_specific_tag".equals(variantId)
                ? TccConfig.SOLDIER_SPECIFIC_TAG_DAMAGE_BOOST.get()
                : TccConfig.SOLDIER_BASIC_TAG_DAMAGE_BOOST.get();
    }

    @Override
    protected void declareProfileModifiers(LivingEntity entity, ItemStack stack,
                                           VariantDefinition definition, TccVariantProfile profile) {
        String variantId = profile.variantId();
        double value = FusionData.from(stack).getActualValue(damageBoost(variantId));

        AttributeHelper.applyModifier(entity, AttributeHelper.BULLET_GUNDAMAGE,
                gated(entity, profile, value),
                uuidFor(variantId, AttributeHelper.BULLET_GUNDAMAGE),
                "tcc." + variantId + ".gun_damage",
                AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
    }

    @Override
    protected void removeVariantModifiers(LivingEntity entity) {
        for (String variantId : this.variantIds()) {
            AttributeHelper.removeModifier(entity, AttributeHelper.BULLET_GUNDAMAGE,
                    uuidFor(variantId, AttributeHelper.BULLET_GUNDAMAGE));
        }
    }

    @Override
    protected void appendVariantTooltip(ItemStack stack, @Nullable Level level,
                                        List<Component> tooltip, TooltipFlag flag, VariantDefinition definition) {
        String variantId = definition.id().getPath();

        tooltip.add(Component.literal(""));

        double damage = FusionData.from(stack).getActualValue(damageBoost(variantId)) * 100;
        tooltip.add(BaseCurioItem.formatModifierTooltip(damage, "%.0f%%",
                        Component.translatable(AttributeHelper.BULLET_GUNDAMAGE.value().getDescriptionId()))
                .withStyle("soldier_specific_tag".equals(variantId) ? ChatFormatting.WHITE : ChatFormatting.BLUE));

        tooltip.add(Component.literal(""));
    }
}
