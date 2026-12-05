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
 * 宿主物品 {@code sustained_fire}：合并掉 1 个旧 id（{@code sustained_fire}）。
 *
 * <p>变体（id / 稀有度 / 枪型限制 / 对应旧类）：</p>
 * <ul>
 *   <li>{@code sustained_fire} / minecraft:common / PISTOL / {@code SustainedFire}</li>
 * </ul>
 *
 * <p><b>属性</b>：只有 {@code RELOAD_TIME}（手枪装填时间加成，负值 = 更快），
 * 运算为 <b>{@code ADDITION}</b>，随融合等级缩放。</p>
 *
 * <p><b>有意变更</b>：旧实现把声明包在 {@code matchesRestriction} 里，不满足时直接 return
 * 且不 remove；现在恒声明，条件不满足由 {@code gated(...)} 传中性值 0.0
 * （收集模式下 {@code AttributeHelper.removeModifier} 是空操作）。
 * 手枪枪型守卫由基类按 profile 判定。旧类无 {@code @SubscribeEvent}。</p>
 */
public class SustainedFire extends TccVariantCurioItem {

    public SustainedFire(Item.Properties properties) {
        super(properties, "sustained_fire");
    }

    @Override
    protected void declareProfileModifiers(LivingEntity entity, ItemStack stack,
                                            VariantDefinition definition, TccVariantProfile profile) {
        String variantId = profile.variantId();

        AttributeHelper.applyModifier(entity, AttributeHelper.RELOAD_TIME,
                gated(entity, profile, FusionData.from(stack)
                        .getActualValue(TccConfig.SUSTAINED_FIRE_RELOAD_SPEED_BOOST.get())),
                uuidFor(variantId, AttributeHelper.RELOAD_TIME),
                "tcc." + variantId + ".reload",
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
        double value = FusionData.from(stack)
                .getActualValue(TccConfig.SUSTAINED_FIRE_RELOAD_SPEED_BOOST.get());

        tooltip.add(Component.literal(""));

        tooltip.add(BaseCurioItem.formatModifierTooltip(value * 100, "%.0f%%",
                        Component.translatable(AttributeHelper.RELOAD_TIME.value().getDescriptionId()))
                .withStyle(ChatFormatting.BLUE));

        tooltip.add(Component.literal(""));
    }
}
