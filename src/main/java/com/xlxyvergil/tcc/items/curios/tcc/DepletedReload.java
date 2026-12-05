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
 * 宿主物品 {@code depleted_reload}：合并掉 1 个旧 id（{@code depleted_reload}）。
 *
 * <p>变体（id / 稀有度 / 枪型限制 / 对应旧类）：</p>
 * <ul>
 *   <li>{@code depleted_reload} / minecraft:rare / SNIPER / {@code DepletedReload}</li>
 * </ul>
 *
 * <p><b>属性</b>：{@code MAGAZINE_CAPACITY}（容量惩罚，负值）与 {@code RELOAD_TIME}
 * （装填时间加成，负值 = 更快）均为 <b>{@code ADDITION}</b>，随融合等级缩放。</p>
 *
 * <p><b>有意变更</b>：旧实现把两条声明整段包在 {@code matchesRestriction} 里，
 * 不满足时直接 return 且不 remove；现在恒声明，条件不满足由 {@code gated(...)} 传中性值 0.0
 * （收集模式下 {@code AttributeHelper.removeModifier} 是空操作）。
 * 狙击枪枪型守卫由基类按 profile 判定，本类不重复写。旧类无 {@code @SubscribeEvent}。</p>
 */
public class DepletedReload extends TccVariantCurioItem {

    public DepletedReload(Item.Properties properties) {
        super(properties, "depleted_reload");
    }

    @Override
    protected void declareProfileModifiers(LivingEntity entity, ItemStack stack,
                                            VariantDefinition definition, TccVariantProfile profile) {
        String variantId = profile.variantId();
        FusionData data = FusionData.from(stack);

        AttributeHelper.applyModifier(entity, AttributeHelper.MAGAZINE_CAPACITY,
                gated(entity, profile, data.getActualValue(TccConfig.DEPLETED_RELOAD_MAGAZINE_CAPACITY_PENALTY.get())),
                uuidFor(variantId, AttributeHelper.MAGAZINE_CAPACITY),
                "tcc." + variantId + ".magazine_capacity",
                AttributeModifier.Operation.ADD_VALUE);

        AttributeHelper.applyModifier(entity, AttributeHelper.RELOAD_TIME,
                gated(entity, profile, data.getActualValue(TccConfig.DEPLETED_RELOAD_RELOAD_SPEED_BOOST.get())),
                uuidFor(variantId, AttributeHelper.RELOAD_TIME),
                "tcc." + variantId + ".reload",
                AttributeModifier.Operation.ADD_VALUE);
    }

    @Override
    protected void removeVariantModifiers(LivingEntity entity) {
        for (String variantId : this.variantIds()) {
            AttributeHelper.removeModifier(entity, AttributeHelper.MAGAZINE_CAPACITY,
                    uuidFor(variantId, AttributeHelper.MAGAZINE_CAPACITY));
            AttributeHelper.removeModifier(entity, AttributeHelper.RELOAD_TIME,
                    uuidFor(variantId, AttributeHelper.RELOAD_TIME));
        }
    }

    @Override
    protected void appendVariantTooltip(ItemStack stack, @Nullable Level level,
                                         List<Component> tooltip, TooltipFlag flag, VariantDefinition definition) {
        FusionData data = FusionData.from(stack);

        // 旧实现第一行取绝对值展示：容量惩罚本身是负数，绝对值才是玩家看到的「减少 X%」
        double magazinePenalty =
                Math.abs(data.getActualValue(TccConfig.DEPLETED_RELOAD_MAGAZINE_CAPACITY_PENALTY.get()) * 100);

        tooltip.add(Component.literal(""));

        tooltip.add(BaseCurioItem.formatModifierTooltip(magazinePenalty, "%.0f%%",
                        Component.translatable(AttributeHelper.MAGAZINE_CAPACITY.value().getDescriptionId()))
                .withStyle(ChatFormatting.GOLD));
        tooltip.add(BaseCurioItem.formatModifierTooltip(
                        data.getActualValue(TccConfig.DEPLETED_RELOAD_RELOAD_SPEED_BOOST.get()) * 100, "%.0f%%",
                        Component.translatable(AttributeHelper.RELOAD_TIME.value().getDescriptionId()))
                .withStyle(ChatFormatting.GOLD));

        tooltip.add(Component.literal(""));
    }
}
