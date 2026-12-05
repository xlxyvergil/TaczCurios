package com.xlxyvergil.tcc.items.curios.tcc;

import com.xlxyvergil.tcc.config.TccConfig;
import com.xlxyvergil.tcc.items.variants.TccVariantCurioItem;
import com.xlxyvergil.tcc.items.variants.TccVariantProfile;
import com.xlxyvergil.tcc.util.FusionData;
import com.xlxyvergil.tcclib.items.BaseCurioItem;
import com.xlxyvergil.tcclib.util.AttributeHelper;
import com.xlxyvergil.tcclib.util.CurioSearchHelper;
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
 * 宿主物品 {@code sacrifice_oppression}：合并掉 1 个变体。
 *
 * <p>变体（id / 稀有度 / 枪型限制）：</p>
 * <ul>
 *   <li>{@code sacrifice_oppression} / minecraft:epic / MELEE</li>
 * </ul>
 *
 * <p><b>属性</b>：近战伤害（{@code ATTACK_DAMAGE}）的 {@code MULTIPLY_BASE}，随融合等级缩放。
 * 恒声明，枪型限制不满足时由 {@code gated(...)} 传中性值 0.0。</p>
 *
 * <p><b>套装</b>：与 {@code steel_slash} 的 {@code sacrifice_steel} 变体配对，同时佩戴时按
 * {@code sacrifice_set.setBonus} 放大近战伤害（融合等级线性插值，0 级为 1.0）。旧实现另加一个
 * {@code set_bonus} 修饰符，这里折进同一个值：两者都是同一属性上的 {@code MULTIPLY_BASE}，
 * 系数线性相加，{@code base * setBonus} 与旧实现数值等价，且不额外造 UUID。</p>
 */
public class SacrificeOppression extends TccVariantCurioItem {

    public SacrificeOppression(Item.Properties properties) {
        super(properties, "sacrifice_oppression");
    }

    /** 近战伤害加成基础值（0 级）。 */
    private static double meleeDamageBoost() {
        return TccConfig.SACRIFICE_OPPRESSION_MELEE_DAMAGE.get();
    }

    /** 身上是否戴着 {@code steel_slash} 的 {@code sacrifice_steel} 变体。 */
    private static boolean hasSacrificeSteel(LivingEntity entity) {
        return CurioSearchHelper.findFirstEquippedStack(entity, SteelSlash::isSacrificeSteel) != ItemStack.EMPTY;
    }

    /**
     * 套装倍率，按融合等级在 1.0 与配置值之间线性插值。
     *
     * <p>旧实现从 {@code fusionMaxLevelEpic} 取上限，新工程同一套等级表，改用
     * {@link FusionData#maxLevel()}；不可升级（上限 0）时直接返回配置值。</p>
     */
    private static double setBonusMultiplier(ItemStack stack) {
        double config = TccConfig.SACRIFICE_SET_BONUS.get();
        FusionData fusion = FusionData.from(stack);
        int maxLevel = fusion.maxLevel();
        return maxLevel > 0 ? 1.0D + (config - 1.0D) * ((double) fusion.level() / maxLevel) : config;
    }

    @Override
    protected void declareProfileModifiers(LivingEntity entity, ItemStack stack,
                                            VariantDefinition definition, TccVariantProfile profile) {
        String variantId = profile.variantId();
        double value = FusionData.from(stack).getActualValue(meleeDamageBoost());
        if (hasSacrificeSteel(entity)) {
            value *= setBonusMultiplier(stack);
        }

        AttributeHelper.applyModifier(entity, AttributeHelper.ATTACK_DAMAGE,
                gated(entity, profile, value),
                uuidFor(variantId, AttributeHelper.ATTACK_DAMAGE),
                "tcc." + variantId + ".melee_damage",
                AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
    }

    @Override
    protected void removeVariantModifiers(LivingEntity entity) {
        for (String variantId : this.variantIds()) {
            AttributeHelper.removeModifier(entity, AttributeHelper.ATTACK_DAMAGE,
                    uuidFor(variantId, AttributeHelper.ATTACK_DAMAGE));
        }
    }

    @Override
    protected void appendVariantTooltip(ItemStack stack, @Nullable Level level,
                                        List<Component> tooltip, TooltipFlag flag, VariantDefinition definition) {
        FusionData fusion = FusionData.from(stack);
        double meleeDamage = fusion.getActualValue(meleeDamageBoost()) * 100;
        double setBonus = setBonusMultiplier(stack) - 1.0D;

        tooltip.add(Component.literal(""));
        tooltip.add(BaseCurioItem.formatModifierTooltip(meleeDamage, "%.0f%%",
                        Component.translatable(AttributeHelper.ATTACK_DAMAGE.value().getDescriptionId()))
                .withStyle(ChatFormatting.WHITE));
        tooltip.add(Component.translatable("item.tcc.sacrifice_oppression.set_bonus",
                        String.format("%+.0f", setBonus * 100))
                .withStyle(ChatFormatting.LIGHT_PURPLE));
        tooltip.add(Component.literal(""));
    }

}
