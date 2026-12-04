package com.xlxyvergil.tcc.items.curios.tcc;

import com.xlxyvergil.tcc.config.TccConfig;
import com.xlxyvergil.tcc.items.variants.TccVariantCurioItem;
import com.xlxyvergil.tcc.items.variants.TccVariantProfile;
import com.xlxyvergil.tcc.util.FusionData;
import com.xlxyvergil.tcclib.util.AttributeHelper;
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
 * 宿主物品 {@code argon_scope}：合并掉 2 个变体（argon_scope / gilded_argon_scope）。
 *
 * <p>变体（id / 稀有度 / 枪型限制）：</p>
 * <ul>
 *   <li>{@code argon_scope} / minecraft:rare / FIVE</li>
 *   <li>{@code gilded_argon_scope} / minecraft:epic / FIVE</li>
 * </ul>
 *
 * <p><b>属性</b>：无装备常驻属性（旧实现里 declareModifiers / removeModifiers 本就是空体），
 * 暴击几率全部来自爆头 Buff（{@code tcclib} 的效果类）。这里只负责 tooltip。</p>
 */
public class ArgonScope extends TccVariantCurioItem {

    public ArgonScope(Item.Properties properties) {
        super(properties, "argon_scope", "gilded_argon_scope");
    }

    @Override
    protected void declareProfileModifiers(LivingEntity entity, ItemStack stack,
                                           VariantDefinition definition, TccVariantProfile profile) {
        // 不声明任何常驻属性：暴击几率由爆头 Buff 提供（与旧实现一致）。
    }

    @Override
    protected void appendVariantTooltip(ItemStack stack, @Nullable Level level,
                                        List<Component> tooltip, TooltipFlag flag, VariantDefinition definition) {
        String variantId = definition.id().getPath();
        FusionData data = FusionData.from(stack);

        tooltip.add(Component.literal(""));

        if ("gilded_argon_scope".equals(variantId)) {
            double baseCrit = LibEffectValues.value(LibEffectValues.KEY_GILDED_ARGON_SCOPE) * 100 * (data.level() + 1);
            double buffCrit = LibEffectValues.value(LibEffectValues.KEY_GILDED_ARGON_SCOPE_KILL) * 100 * (data.level() + 1);
            int duration = TccConfig.GILDED_ARGON_SCOPE_DURATION.get();
            // 除零守卫：maxLevelEpic 允许被配成 0
            int maxStacks = TccConfig.GILDED_ARGON_SCOPE_MAX_STACKS.get()
                    / Math.max(1, TccConfig.MAX_LEVEL_EPIC.get());
            tooltip.add(Component.translatable("item.tcc.gilded_argon_scope.effect_base",
                    String.format("%+.0f", baseCrit), duration)
                    .withStyle(ChatFormatting.WHITE));
            tooltip.add(Component.translatable("item.tcc.gilded_argon_scope.effect_kill",
                    String.format("%+.0f", buffCrit), maxStacks, duration)
                    .withStyle(ChatFormatting.WHITE));
        } else {
            double baseCrit = data.getActualValue(LibEffectValues.value(LibEffectValues.KEY_ARGON_SCOPE)) * 100;
            int duration = TccConfig.ARGON_SCOPE_DURATION.get();
            tooltip.add(Component.translatable("item.tcc.argon_scope.effect",
                    String.format("%+.0f", baseCrit), duration)
                    .withStyle(ChatFormatting.GOLD));
        }

        tooltip.add(Component.literal(""));
    }
}
