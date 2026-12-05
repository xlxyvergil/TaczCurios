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
 * 宿主物品 {@code red_movement_tag}：合并掉 1 个变体。
 *
 * <p>变体（id / 稀有度 / 枪型限制）：</p>
 * <ul>
 *   <li>{@code red_movement_tag} / minecraft:uncommon / ALL7</li>
 * </ul>
 *
 * <p><b>属性</b>：TAA 的 {@code MOVE_SPEED}（持枪移动速度）的 {@code ADDITION}。旧实现只在手持任意枪械时声明；
 * 新框架改为恒声明，不满足时由 {@code gated(...)} 给中性值 {@code 0.0D}。</p>
 *
 * <p>注意属性是 {@code AttributeHelper.MOVE_SPEED}（TAA 的持枪移速），不是原版 {@code MOVEMENT_SPEED}，
 * 与旧实现、旧 tooltip 描述 id 保持一致。</p>
 */
public class RedMovementTag extends TccVariantCurioItem {

    public RedMovementTag(Item.Properties properties) {
        super(properties, "red_movement_tag");
    }

    @Override
    protected void declareProfileModifiers(LivingEntity entity, ItemStack stack,
                                           VariantDefinition definition, TccVariantProfile profile) {
        String variantId = profile.variantId();
        double speedBoost = FusionData.from(stack)
                .getActualValue(TccConfig.RED_MOVEMENT_TAG_SPEED_BOOST.get());

        AttributeHelper.applyModifier(entity, AttributeHelper.MOVE_SPEED,
                gated(entity, profile, speedBoost),
                uuidFor(variantId, AttributeHelper.MOVE_SPEED),
                "tcc." + variantId + ".movement_speed",
                AttributeModifier.Operation.ADD_VALUE);
    }

    @Override
    protected void removeVariantModifiers(LivingEntity entity) {
        for (String variantId : this.variantIds()) {
            AttributeHelper.removeModifier(entity, AttributeHelper.MOVE_SPEED,
                    uuidFor(variantId, AttributeHelper.MOVE_SPEED));
        }
    }

    @Override
    protected void appendVariantTooltip(ItemStack stack, @Nullable Level level,
                                        List<Component> tooltip, TooltipFlag flag, VariantDefinition definition) {
        double speedBoost = FusionData.from(stack)
                .getActualValue(TccConfig.RED_MOVEMENT_TAG_SPEED_BOOST.get()) * 100;

        tooltip.add(Component.literal(""));

        tooltip.add(BaseCurioItem.formatModifierTooltip(speedBoost, "%.0f%%",
                        Component.translatable(AttributeHelper.MOVE_SPEED.value().getDescriptionId()))
                .withStyle(ChatFormatting.AQUA));

        tooltip.add(Component.literal(""));
    }

}
