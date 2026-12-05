package com.xlxyvergil.tcc.items.curios.tcc;

import com.xlxyvergil.tcc.config.TccConfig;
import com.xlxyvergil.tcc.items.variants.TccVariantCurioItem;
import com.xlxyvergil.tcc.items.variants.TccVariantProfile;
import com.xlxyvergil.tcc.util.FusionData;
import com.xlxyvergil.tcclib.util.LibEffectValues;
import com.xlxyvergil.tcclib.variant.VariantDefinition;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

/**
 * 宿主物品 {@code hydraulic_crosshair}：合并掉 2 个变体（hydraulic_crosshair / gilded_hydraulic_crosshair）。
 *
 * <p>变体（id / 稀有度 / 枪型限制）：</p>
 * <ul>
 *   <li>{@code hydraulic_crosshair} / minecraft:common / PISTOL</li>
 *   <li>{@code gilded_hydraulic_crosshair} / minecraft:epic / PISTOL</li>
 * </ul>
 *
 * <p><b>属性</b>：无装备常驻属性（旧实现里 {@code declareModifiers} / {@code removeModifiers} 本就是空体，
 * 注释写着「不再有装备常驻效果，暴击几率由爆头 Buff 提供」）。暴击几率全部来自 tcclib 的效果类，
 * 本类只负责 tooltip。</p>
 */
public class HydraulicCrosshair extends TccVariantCurioItem {

    public HydraulicCrosshair(Item.Properties properties) {
        super(properties, "hydraulic_crosshair", "gilded_hydraulic_crosshair");
    }

    /** 第二档（gilded）：旧类 {@code GildedHydraulicCrosshair}。 */
    private static boolean gilded(String variantId) {
        return "gilded_hydraulic_crosshair".equals(variantId);
    }

    @Override
    protected void declareProfileModifiers(LivingEntity entity, ItemStack stack,
                                           VariantDefinition definition, TccVariantProfile profile) {
        // 不声明任何常驻属性：暴击几率由爆头 / 击杀 Buff 提供（与旧实现一致）。
    }

    @Override
    protected void appendVariantTooltip(ItemStack stack, @Nullable Level level,
                                        List<Component> tooltip, TooltipFlag flag, VariantDefinition definition) {
        String variantId = definition.id().getPath();
        FusionData data = FusionData.from(stack);

        tooltip.add(Component.literal(""));

        if (gilded(variantId)) {
            double baseCrit = LibEffectValues.value(LibEffectValues.KEY_GILDED_HYDRAULIC_CROSSHAIR)
                    * 100 * (data.level() + 1);
            double buffCrit = LibEffectValues.value(LibEffectValues.KEY_GILDED_HYDRAULIC_CROSSHAIR_KILL)
                    * 100 * (data.level() + 1);
            int duration = TccConfig.GILDED_HYDRAULIC_CROSSHAIR_DURATION.get();
            // 除零守卫：maxLevelEpic 允许被配成 0
            int maxStacks = TccConfig.GILDED_HYDRAULIC_CROSSHAIR_MAX_STACKS.get()
                    / Math.max(1, TccConfig.MAX_LEVEL_EPIC.get());
            tooltip.add(Component.translatable("item.tcc.gilded_hydraulic_crosshair.effect_base",
                    String.format("%+.0f", baseCrit), duration)
                    .withStyle(ChatFormatting.WHITE));
            tooltip.add(Component.translatable("item.tcc.gilded_hydraulic_crosshair.effect_kill",
                    String.format("%+.0f", buffCrit), maxStacks, duration)
                    .withStyle(ChatFormatting.WHITE));
        } else {
            double baseCrit = data.getActualValue(LibEffectValues.value(LibEffectValues.KEY_HYDRAULIC_CROSSHAIR)) * 100;
            int duration = TccConfig.HYDRAULIC_CROSSHAIR_DURATION.get();
            tooltip.add(Component.translatable("item.tcc.hydraulic_crosshair.effect",
                    String.format("%+.0f", baseCrit), duration)
                    .withStyle(ChatFormatting.BLUE));
        }

        tooltip.add(Component.literal(""));
    }
}
