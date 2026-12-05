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
 * 宿主物品 {@code wasp_stinger}：合并掉 1 个变体。
 *
 * <p>变体（id / 稀有度 / 枪型限制）：</p>
 * <ul>
 *   <li>{@code wasp_stinger} / minecraft:uncommon / PISTOL</li>
 * </ul>
 *
 * <p><b>属性</b>：手枪伤害（{@code BULLET_GUNDAMAGE_PISTOL}）的 {@code ADDITION}，
 * 随融合等级缩放。恒声明，枪型限制不满足时由 {@code gated(...)} 传中性值 0.0。</p>
 */
public class WaspStinger extends TccVariantCurioItem {

    public WaspStinger(Item.Properties properties) {
        super(properties, "wasp_stinger");
    }

    /** 手枪伤害加成基础值（0 级）。 */
    private static double pistolDamageBoost() {
        return TccConfig.WASP_STINGER_DAMAGE_BOOST.get();
    }

    @Override
    protected void declareProfileModifiers(LivingEntity entity, ItemStack stack,
                                            VariantDefinition definition, TccVariantProfile profile) {
        String variantId = profile.variantId();
        double value = FusionData.from(stack).getActualValue(pistolDamageBoost());

        AttributeHelper.applyModifier(entity, AttributeHelper.BULLET_GUNDAMAGE_PISTOL,
                gated(entity, profile, value),
                uuidFor(variantId, AttributeHelper.BULLET_GUNDAMAGE_PISTOL),
                "tcc." + variantId + ".pistol_damage",
                AttributeModifier.Operation.ADD_VALUE);
    }

    @Override
    protected void removeVariantModifiers(LivingEntity entity) {
        for (String variantId : this.variantIds()) {
            AttributeHelper.removeModifier(entity, AttributeHelper.BULLET_GUNDAMAGE_PISTOL,
                    uuidFor(variantId, AttributeHelper.BULLET_GUNDAMAGE_PISTOL));
        }
    }

    @Override
    protected void appendVariantTooltip(ItemStack stack, @Nullable Level level,
                                        List<Component> tooltip, TooltipFlag flag, VariantDefinition definition) {
        double value = FusionData.from(stack).getActualValue(pistolDamageBoost()) * 100;

        tooltip.add(Component.literal(""));
        tooltip.add(BaseCurioItem.formatModifierTooltip(value, "%.0f%%",
                        Component.translatable(AttributeHelper.BULLET_GUNDAMAGE_PISTOL.value().getDescriptionId()))
                .withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.literal(""));
    }

}
