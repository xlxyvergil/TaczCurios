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
 * 宿主物品 {@code split_chamber}：合并掉 2 个变体（split_chamber / gilded_split_chamber）。
 *
 * <p>变体（id / 稀有度 / 枪型限制）：</p>
 * <ul>
 *   <li>{@code split_chamber} / minecraft:rare / FIVE —— {@code ADDITION}</li>
 *   <li>{@code gilded_split_chamber} / minecraft:epic / FIVE —— {@code MULTIPLY_BASE}，另带击杀叠加 Buff</li>
 * </ul>
 *
 * <p><b>属性</b>：弹头数量（{@code BULLET_COUNT}）。两个变体运算方式不同，UUID 由变体 id 派生。</p>
 */
public class SplitChamber extends TccVariantCurioItem {

    public SplitChamber(Item.Properties properties) {
        super(properties, "split_chamber", "gilded_split_chamber");
    }

    private static boolean gilded(String variantId) {
        return "gilded_split_chamber".equals(variantId);
    }

    private static double bulletCount(String variantId) {
        return gilded(variantId)
                ? TccConfig.GILDED_SPLIT_CHAMBER_BULLET_COUNT_BASE.get()
                : TccConfig.SPLIT_CHAMBER_BULLET_COUNT_BOOST.get();
    }

    @Override
    protected void declareProfileModifiers(LivingEntity entity, ItemStack stack,
                                           VariantDefinition definition, TccVariantProfile profile) {
        String variantId = profile.variantId();
        boolean isGilded = gilded(variantId);
        double value = FusionData.from(stack).getActualValue(bulletCount(variantId));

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

        tooltip.add(BaseCurioItem.formatModifierTooltip(
                        data.getActualValue(bulletCount(variantId)) * 100, "%.0f%%",
                        Component.translatable(AttributeHelper.BULLET_COUNT.value().getDescriptionId()))
                .withStyle(gilded(variantId) ? ChatFormatting.WHITE : ChatFormatting.GOLD));

        if (gilded(variantId)) {
            double buffBulletCount = LibEffectValues.value(LibEffectValues.KEY_GILDED_SPLIT_CHAMBER)
                    * 100 * (data.level() + 1);
            int duration = TccConfig.GILDED_SPLIT_CHAMBER_DURATION.get();
            int maxStacks = TccConfig.GILDED_SPLIT_CHAMBER_MAX_STACKS.get()
                    / Math.max(1, TccConfig.MAX_LEVEL_EPIC.get());
            tooltip.add(Component.translatable("item.tcc.gilded_split_chamber.effect_kill",
                    String.format("%+.0f", buffBulletCount), maxStacks, duration)
                    .withStyle(ChatFormatting.WHITE));
        }

        tooltip.add(Component.literal(""));
    }
}
