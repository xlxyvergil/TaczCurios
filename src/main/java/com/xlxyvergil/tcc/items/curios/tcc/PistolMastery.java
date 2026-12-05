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
 * 宿主物品 {@code pistol_mastery}：合并掉 2 个变体（pistol_mastery / pistol_mastery_prime）。
 *
 * <p>变体（id / 稀有度 / 枪型限制）：</p>
 * <ul>
 *   <li>{@code pistol_mastery} / minecraft:common / PISTOL</li>
 *   <li>{@code pistol_mastery_prime} / minecraft:epic / PISTOL</li>
 * </ul>
 *
 * <p><b>属性</b>：手枪暴击几率（{@code CRIT_CHANCE}）的 {@code MULTIPLY_BASE}，两档只差数值来源。
 * 旧实现 <b>带 else 分支</b>（不持手枪时 {@code removeModifier}）；新框架改为每 tick 恒声明，
 * 不满足时给中性值 {@code 0.0D}。</p>
 */
public class PistolMastery extends TccVariantCurioItem {

    public PistolMastery(Item.Properties properties) {
        super(properties, "pistol_mastery", "pistol_mastery_prime");
    }

    /** 第二档（prime）：旧类 {@code PistolMasteryPrime}。 */
    private static boolean prime(String variantId) {
        return "pistol_mastery_prime".equals(variantId);
    }

    /** 该变体的暴击几率加成基础值（0 级）。 */
    private static double critChanceBoost(String variantId) {
        return prime(variantId)
                ? TccConfig.PISTOL_MASTERY_PRIME_CRIT_CHANCE.get()
                : TccConfig.PISTOL_MASTERY_CRIT_CHANCE.get();
    }

    @Override
    protected void declareProfileModifiers(LivingEntity entity, ItemStack stack,
                                           VariantDefinition definition, TccVariantProfile profile) {
        String variantId = profile.variantId();
        double value = FusionData.from(stack).getActualValue(critChanceBoost(variantId));

        AttributeHelper.applyModifier(entity, AttributeHelper.CRIT_CHANCE,
                gated(entity, profile, value),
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
        String variantId = definition.id().getPath();

        tooltip.add(Component.literal(""));

        double critChance = FusionData.from(stack).getActualValue(critChanceBoost(variantId)) * 100;
        tooltip.add(BaseCurioItem.formatModifierTooltip(critChance, "%.0f%%",
                        Component.translatable(AttributeHelper.CRIT_CHANCE.value().getDescriptionId()))
                .withStyle(prime(variantId) ? ChatFormatting.WHITE : ChatFormatting.BLUE));

        tooltip.add(Component.literal(""));
    }

}
