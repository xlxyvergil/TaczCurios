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
 * 宿主物品 {@code thunder_barrel}：合并掉 2 个旧 id（{@code thunder_barrel} / {@code thunder_barrel_prime}）。
 *
 * <p>变体（id / 稀有度 / 枪型限制 / 对应旧类）：</p>
 * <ul>
 *   <li>{@code thunder_barrel} / minecraft:common / SHOTGUN / {@code ThunderBarrel}</li>
 *   <li>{@code thunder_barrel_prime} / minecraft:epic / SHOTGUN / {@code ThunderBarrelPrime}</li>
 * </ul>
 *
 * <p><b>属性</b>：{@code CRIT_CHANCE} 的 {@code MULTIPLY_BASE}，仅数值随变体不同
 * （base 0.08 / prime 0.13），随融合等级缩放。</p>
 *
 * <p><b>有意变更</b>：旧实现两个类各自在 {@code matchesRestriction} 不满足时 remove；
 * 现在恒声明，条件不满足由 {@code gated(...)} 传中性值 0.0。两者原本是独立物品，
 * 合并后同宿主变体的「不可同时装备」由 tcclib 的同一 Item 全域判重提供，无需额外代码。</p>
 */
public class ThunderBarrel extends TccVariantCurioItem {

    public ThunderBarrel(Item.Properties properties) {
        super(properties, "thunder_barrel", "thunder_barrel_prime");
    }

    private static boolean prime(String variantId) {
        return "thunder_barrel_prime".equals(variantId);
    }

    /** 该变体的霰弹枪暴击几率加成基础值（0 级）。 */
    private static double critChance(String variantId) {
        return prime(variantId)
                ? TccConfig.THUNDER_BARREL_PRIME_CRIT_CHANCE.get()
                : TccConfig.THUNDER_BARREL_CRIT_CHANCE.get();
    }

    @Override
    protected void declareProfileModifiers(LivingEntity entity, ItemStack stack,
                                            VariantDefinition definition, TccVariantProfile profile) {
        String variantId = profile.variantId();

        AttributeHelper.applyModifier(entity, AttributeHelper.CRIT_CHANCE,
                gated(entity, profile, FusionData.from(stack).getActualValue(critChance(variantId))),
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

        tooltip.add(BaseCurioItem.formatModifierTooltip(
                        FusionData.from(stack).getActualValue(critChance(variantId)) * 100, "%.0f%%",
                        Component.translatable(AttributeHelper.CRIT_CHANCE.value().getDescriptionId()))
                .withStyle(prime(variantId) ? ChatFormatting.WHITE : ChatFormatting.BLUE));

        tooltip.add(Component.literal(""));
    }
}
