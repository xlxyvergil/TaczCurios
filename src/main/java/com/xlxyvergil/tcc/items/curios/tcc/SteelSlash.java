package com.xlxyvergil.tcc.items.curios.tcc;

import com.xlxyvergil.tcc.config.TccConfig;
import com.xlxyvergil.tcc.items.variants.TccVariantCurioItem;
import com.xlxyvergil.tcc.items.variants.TccVariantProfile;
import com.xlxyvergil.tcc.registries.TccItems;
import com.xlxyvergil.tcc.util.FusionData;
import com.xlxyvergil.tcclib.items.BaseCurioItem;
import com.xlxyvergil.tcclib.util.AttributeHelper;
import com.xlxyvergil.tcclib.util.CurioSearchHelper;
import com.xlxyvergil.tcclib.util.LibEffectValues;
import com.xlxyvergil.tcclib.variant.VariantDefinition;
import com.xlxyvergil.tcclib.variant.VariantNbt;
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
 * 宿主物品 {@code steel_slash}：合并掉 3 个变体。
 *
 * <p>变体（id / 稀有度 / 枪型限制）：</p>
 * <ul>
 *   <li>{@code steel_slash} / minecraft:common / MELEE（base）</li>
 *   <li>{@code sacrifice_steel} / minecraft:epic / MELEE</li>
 *   <li>{@code gilded_steel_slash} / minecraft:epic / MELEE（效果变体）</li>
 * </ul>
 *
 * <p><b>属性</b>：三者都是暴击几率（{@code CRIT_CHANCE}）的 {@code MULTIPLY_BASE}，按变体取不同配置键，
 * 随融合等级缩放；{@code gilded_steel_slash} 除基础暴击几率外还挂「击杀叠层加暴击伤害」效果
 * （{@code tcclib:gilded_steel_slash}，数值取 {@link LibEffectValues#KEY_GILDED_STEEL_SLASH}，
 * 击杀触发在事件侧）。恒声明，枪型限制不满足时由 {@code gated(...)} 传中性值 0.0。</p>
 *
 * <p><b>套装</b>：{@code sacrifice_steel} 与 {@code sacrifice_oppression} 互为一对，
 * 同时佩戴时按 {@code sacrifice_set.setBonus} 放大暴击几率（融合等级线性插值，0 级为 1.0）。
 * 旧实现用第二个修饰符叠加，这里折进同一个值——两条都是同一属性上的 {@code MULTIPLY_BASE}，
 * 系数线性相加，故 {@code base * setBonus} 与旧实现数值等价，且不额外造 UUID。</p>
 */
public class SteelSlash extends TccVariantCurioItem {

    private static final String VARIANT_SACRIFICE_STEEL = "sacrifice_steel";
    private static final String VARIANT_GILDED_STEEL_SLASH = "gilded_steel_slash";

    public SteelSlash(Item.Properties properties) {
        super(properties, "steel_slash", "sacrifice_steel", "gilded_steel_slash");
    }

    /** 该变体的暴击几率加成基础值（0 级）。base 键平铺，非 base 键下沉在各自变体段。 */
    private static double critChanceBoost(String variantId) {
        return switch (variantId) {
            case VARIANT_SACRIFICE_STEEL -> TccConfig.SACRIFICE_STEEL_CRIT_CHANCE.get();
            case VARIANT_GILDED_STEEL_SLASH -> TccConfig.GILDED_STEEL_SLASH_CRIT_CHANCE_BASE.get();
            default -> TccConfig.STEEL_SLASH_CRIT_CHANCE.get();
        };
    }

    /** 修饰符名字后缀：{@code gilded_steel_slash} 沿用旧名 {@code base_crit_chance}，其余为 {@code crit_chance}。 */
    private static String modifierName(String variantId) {
        String key = VARIANT_GILDED_STEEL_SLASH.equals(variantId) ? "base_crit_chance" : "crit_chance";
        return "tcc." + variantId + "." + key;
    }

    /** 把一个可能带命名空间的变体 id 归一成路径段。 */
    private static String pathOf(String variantId) {
        int colon = variantId.indexOf(':');
        return colon >= 0 ? variantId.substring(colon + 1) : variantId;
    }

    /**
     * 该栈是否为 {@code sacrifice_steel} 变体。
     *
     * <p>公开给 {@link SacrificeOppression} 做套装判定：旧实现直接比较物品
     * {@code TccItems.SACRIFICE_STEEL}，合并后同一物品承载三个变体，必须再看变体 id。</p>
     */
    public static boolean isSacrificeSteel(@Nullable ItemStack stack) {
        if (stack == null || stack.isEmpty() || !(stack.getItem() instanceof SteelSlash)) {
            return false;
        }
        VariantNbt data = VariantNbt.read(stack);
        return data != null && VARIANT_SACRIFICE_STEEL.equals(pathOf(data.variantId()));
    }

    /** 身上是否戴着 {@code sacrifice_oppression}（任一变体）。 */
    private static boolean hasSacrificeOppression(LivingEntity entity) {
        return CurioSearchHelper.findFirstEquippedStack(entity,
                stack -> stack.getItem() == TccItems.SACRIFICE_OPPRESSION.get()) != ItemStack.EMPTY;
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
        double base = FusionData.from(stack).getActualValue(critChanceBoost(variantId));

        double multiplier = 1.0D;
        if (VARIANT_SACRIFICE_STEEL.equals(variantId) && hasSacrificeOppression(entity)) {
            multiplier = setBonusMultiplier(stack);
        }

        AttributeHelper.applyModifier(entity, AttributeHelper.CRIT_CHANCE,
                gated(entity, profile, base * multiplier),
                uuidFor(variantId, AttributeHelper.CRIT_CHANCE),
                modifierName(variantId),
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
        FusionData fusion = FusionData.from(stack);
        double critChance = fusion.getActualValue(critChanceBoost(variantId)) * 100;

        tooltip.add(Component.literal(""));
        tooltip.add(BaseCurioItem.formatModifierTooltip(critChance, "%.0f%%",
                        Component.translatable(AttributeHelper.CRIT_CHANCE.value().getDescriptionId()))
                .withStyle("steel_slash".equals(variantId) ? ChatFormatting.BLUE : ChatFormatting.WHITE));

        if (VARIANT_SACRIFICE_STEEL.equals(variantId)) {
            double setBonus = setBonusMultiplier(stack) - 1.0D;
            tooltip.add(Component.translatable("item.tcc.sacrifice_steel.set_bonus",
                            String.format("%+.0f", setBonus * 100))
                    .withStyle(ChatFormatting.LIGHT_PURPLE));
        } else if (VARIANT_GILDED_STEEL_SLASH.equals(variantId)) {
            double perLevel = LibEffectValues.value(LibEffectValues.KEY_GILDED_STEEL_SLASH) * 100;
            double bonus = perLevel * (fusion.level() + 1);
            int maxStacks = maxStacks();
            tooltip.add(Component.translatable("item.tcc.gilded_steel_slash.effect_kill",
                            String.format("%+.0f", bonus),
                            maxStacks,
                            TccConfig.GILDED_STEEL_SLASH_DURATION.get())
                    .withStyle(ChatFormatting.WHITE));
        }

        tooltip.add(Component.literal(""));
    }

    /**
     * 叠层上限：旧实现是 {@code maxStacks / fusionMaxLevelEpic}（48/12=4 组），
     * 表达「每个融合等级占一份」。等级表上限为 0 时退回原始叠层数，避免除零。
     */
    private static int maxStacks() {
        int maxLevel = TccConfig.MAX_LEVEL_EPIC.get();
        int stacks = TccConfig.GILDED_STEEL_SLASH_MAX_STACKS.get();
        return maxLevel > 0 ? stacks / maxLevel : stacks;
    }

}
