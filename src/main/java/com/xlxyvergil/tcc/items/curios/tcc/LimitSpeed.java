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
 * 宿主物品 {@code limit_speed}：合并掉 1 个变体。
 *
 * <p>变体（id / 稀有度 / 枪型限制）：</p>
 * <ul>
 *   <li>{@code limit_speed} / minecraft:uncommon / ALL7</li>
 * </ul>
 *
 * <p><b>属性</b>：弹药速度（{@code AMMO_SPEED}）的 {@code MULTIPLY_BASE}。旧实现只在手持任意枪械时声明；
 * 新框架改为恒声明，不满足时由 {@code gated(...)} 给中性值 {@code 0.0D}（{@code MULTIPLY_BASE} 的中性值同为 0）。</p>
 */
public class LimitSpeed extends TccVariantCurioItem {

    public LimitSpeed(Item.Properties properties) {
        super(properties, "limit_speed");
    }

    @Override
    protected void declareProfileModifiers(LivingEntity entity, ItemStack stack,
                                           VariantDefinition definition, TccVariantProfile profile) {
        String variantId = profile.variantId();
        double ammoSpeedBoost = FusionData.from(stack)
                .getActualValue(TccConfig.LIMIT_SPEED_BULLET_SPEED_BOOST.get());

        AttributeHelper.applyModifier(entity, AttributeHelper.AMMO_SPEED,
                gated(entity, profile, ammoSpeedBoost),
                uuidFor(variantId, AttributeHelper.AMMO_SPEED),
                "tcc." + variantId + ".ammo_speed",
                AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
    }

    @Override
    protected void removeVariantModifiers(LivingEntity entity) {
        for (String variantId : this.variantIds()) {
            AttributeHelper.removeModifier(entity, AttributeHelper.AMMO_SPEED,
                    uuidFor(variantId, AttributeHelper.AMMO_SPEED));
        }
    }

    @Override
    protected void appendVariantTooltip(ItemStack stack, @Nullable Level level,
                                        List<Component> tooltip, TooltipFlag flag, VariantDefinition definition) {
        double ammoSpeedBoost = FusionData.from(stack)
                .getActualValue(TccConfig.LIMIT_SPEED_BULLET_SPEED_BOOST.get()) * 100;

        tooltip.add(Component.literal(""));

        tooltip.add(BaseCurioItem.formatModifierTooltip(ammoSpeedBoost, "%.0f%%",
                        Component.translatable(AttributeHelper.AMMO_SPEED.value().getDescriptionId()))
                .withStyle(ChatFormatting.AQUA));

        tooltip.add(Component.literal(""));
    }

}
