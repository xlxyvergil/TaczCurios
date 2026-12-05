package com.xlxyvergil.tcc.items.curios.tcc;

import com.xlxyvergil.tcc.config.TccConfig;
import com.xlxyvergil.tcc.items.variants.TccVariantCurioItem;
import com.xlxyvergil.tcc.items.variants.TccVariantProfile;
import com.xlxyvergil.tcc.util.FusionData;
import com.xlxyvergil.tcclib.items.BaseCurioItem;
import com.xlxyvergil.tcclib.util.AttributeHelper;
import com.xlxyvergil.tcclib.util.LibEffectValues;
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
 * 宿主物品 {@code infernal_chamber}：合并掉 2 个变体（infernal_chamber / gilded_infernal_chamber）。
 *
 * <p>变体（id / 稀有度 / 枪型限制）：</p>
 * <ul>
 *   <li>{@code infernal_chamber} / minecraft:common / SHOTGUN</li>
 *   <li>{@code gilded_infernal_chamber} / minecraft:epic / SHOTGUN</li>
 * </ul>
 *
 * <p><b>属性</b>：霰弹枪弹头数量（{@code BULLET_COUNT}）。两档运算方式不同——基础档 {@code ADDITION}，
 * 镀层档 {@code MULTIPLY_BASE}，所以是同一属性、两个独立的声明分支。镀层档另有击杀叠层效果
 * （tcclib {@code GildedInfernalChamberEffect}），那部分不在这里声明，只体现在 tooltip。</p>
 */
public class InfernalChamber extends TccVariantCurioItem {

    public InfernalChamber(Item.Properties properties) {
        super(properties, "infernal_chamber", "gilded_infernal_chamber");
    }

    /** 第二档（gilded）：旧类 {@code GildedInfernalChamber}。 */
    private static boolean gilded(String variantId) {
        return "gilded_infernal_chamber".equals(variantId);
    }

    /** 该变体的弹头数量加成基础值（0 级）。 */
    private static double bulletCountBoost(String variantId) {
        return gilded(variantId)
                ? TccConfig.GILDED_INFERNAL_CHAMBER_BULLET_COUNT_BASE.get()
                : TccConfig.INFERNAL_CHAMBER_BULLET_COUNT_BOOST.get();
    }

    @Override
    protected void declareProfileModifiers(LivingEntity entity, ItemStack stack,
                                           VariantDefinition definition, TccVariantProfile profile) {
        String variantId = profile.variantId();
        boolean isGilded = gilded(variantId);
        double value = FusionData.from(stack).getActualValue(bulletCountBoost(variantId));

        AttributeHelper.applyModifier(entity, AttributeHelper.BULLET_COUNT,
                gated(entity, profile, value),
                uuidFor(variantId, AttributeHelper.BULLET_COUNT),
                "tcc." + variantId + (isGilded ? ".base_bullet_count" : ".bullet_count"),
                isGilded ? AttributeModifier.Operation.ADD_MULTIPLIED_BASE : AttributeModifier.Operation.ADD_VALUE);
    }

    @Override
    protected void removeVariantModifiers(LivingEntity entity) {
        for (String variantId : this.variantIds()) {
            AttributeHelper.removeModifier(entity, AttributeHelper.BULLET_COUNT,
                    uuidFor(variantId, AttributeHelper.BULLET_COUNT));
        }
    }

    @Override
    protected void appendVariantTooltip(ItemStack stack, @Nullable Level level,
                                        List<Component> tooltip, TooltipFlag flag, VariantDefinition definition) {
        String variantId = definition.id().getPath();
        FusionData data = FusionData.from(stack);

        tooltip.add(Component.literal(""));

        double bulletCount = data.getActualValue(bulletCountBoost(variantId)) * 100;
        tooltip.add(BaseCurioItem.formatModifierTooltip(bulletCount, "%.0f%%",
                        Component.translatable(AttributeHelper.BULLET_COUNT.value().getDescriptionId()))
                .withStyle(gilded(variantId) ? ChatFormatting.WHITE : ChatFormatting.GOLD));

        if (gilded(variantId)) {
            double killBoost = LibEffectValues.value(LibEffectValues.KEY_GILDED_INFERNAL_CHAMBER)
                    * 100 * (data.level() + 1);
            int duration = TccConfig.GILDED_INFERNAL_CHAMBER_DURATION.get();
            // 除零守卫：maxLevelEpic 允许被配成 0
            int maxStacks = TccConfig.GILDED_INFERNAL_CHAMBER_MAX_STACKS.get()
                    / Math.max(1, TccConfig.MAX_LEVEL_EPIC.get());
            tooltip.add(Component.translatable("item.tcc.gilded_infernal_chamber.effect_kill",
                    String.format("%+.0f", killBoost), maxStacks, duration)
                    .withStyle(ChatFormatting.WHITE));
        }

        tooltip.add(Component.literal(""));
    }

}
