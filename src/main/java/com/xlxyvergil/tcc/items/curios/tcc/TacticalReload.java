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
 * 宿主物品 {@code tactical_reload}：合并掉 2 个变体（tactical_reload / tactical_reload_prime）。
 *
 * <p>变体（id / 稀有度 / 枪型限制）：</p>
 * <ul>
 *   <li>{@code tactical_reload} / minecraft:uncommon / SHOTGUN —— {@code ADDITION}（负值=更快）</li>
 *   <li>{@code tactical_reload_prime} / minecraft:epic / SHOTGUN —— {@code ADDITION}（负值=更快）</li>
 * </ul>
 *
 * <p><b>属性</b>：装填时间（{@code RELOAD_TIME}）。</p>
 */
public class TacticalReload extends TccVariantCurioItem {

    public TacticalReload(Item.Properties properties) {
        super(properties, "tactical_reload", "tactical_reload_prime");
    }

    private static double reloadSpeedBoost(String variantId) {
        return "tactical_reload_prime".equals(variantId)
                ? TccConfig.TACTICAL_RELOAD_PRIME_RELOAD_SPEED_BOOST.get()
                : TccConfig.TACTICAL_RELOAD_RELOAD_SPEED_BOOST.get();
    }

    @Override
    protected void declareProfileModifiers(LivingEntity entity, ItemStack stack,
                                           VariantDefinition definition, TccVariantProfile profile) {
        String variantId = profile.variantId();
        double value = FusionData.from(stack).getActualValue(reloadSpeedBoost(variantId));

        AttributeHelper.applyModifier(entity, AttributeHelper.RELOAD_TIME,
                gated(entity, profile, value),
                uuidFor(variantId, AttributeHelper.RELOAD_TIME),
                "tcc." + variantId + ("tactical_reload_prime".equals(variantId) ? ".reload_speed" : ".reload"),
                AttributeModifier.Operation.ADD_VALUE);
    }

    @Override
    protected void removeVariantModifiers(LivingEntity entity) {
        for (String variantId : this.variantIds()) {
            AttributeHelper.removeModifier(entity, AttributeHelper.RELOAD_TIME,
                    uuidFor(variantId, AttributeHelper.RELOAD_TIME));
        }
    }

    @Override
    protected void appendVariantTooltip(ItemStack stack, @Nullable Level level,
                                        List<Component> tooltip, TooltipFlag flag, VariantDefinition definition) {
        String variantId = definition.id().getPath();

        tooltip.add(Component.literal(""));

        double reloadSpeed = FusionData.from(stack).getActualValue(reloadSpeedBoost(variantId)) * 100;
        tooltip.add(BaseCurioItem.formatModifierTooltip(reloadSpeed, "%.0f%%",
                        Component.translatable(AttributeHelper.RELOAD_TIME.value().getDescriptionId()))
                .withStyle("tactical_reload_prime".equals(variantId) ? ChatFormatting.WHITE : ChatFormatting.AQUA));

        tooltip.add(Component.literal(""));
    }
}
