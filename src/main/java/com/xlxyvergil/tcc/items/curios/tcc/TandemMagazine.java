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
 * 宿主物品 {@code tandem_magazine}：合并掉 2 个旧 id
 * （{@code tandem_magazine} / {@code tandem_magazine_prime}）。
 *
 * <p>变体（id / 稀有度 / 枪型限制 / 对应旧类）：</p>
 * <ul>
 *   <li>{@code tandem_magazine} / minecraft:common / PISTOL / {@code TandemMagazine}</li>
 *   <li>{@code tandem_magazine_prime} / minecraft:epic / PISTOL / {@code TandemMagazinePrime}</li>
 * </ul>
 *
 * <p><b>属性</b>：两个变体都只有 {@code MAGAZINE_CAPACITY}（手枪容量加成），
 * 运算为 <b>{@code ADDITION}</b>，随融合等级缩放；数值分别取
 * {@code tandemMagazineCapacityBoost} / {@code tandemMagazinePrimeCapacityBoost}。</p>
 *
 * <p><b>有意变更</b>：旧实现两个类各自把声明包在 {@code matchesRestriction} 里，
 * 不满足时直接 return 且不 remove；现在恒声明，条件不满足由 {@code gated(...)} 传中性值 0.0
 * （收集模式下 {@code AttributeHelper.removeModifier} 是空操作）。手枪枪型守卫由基类按 profile 判定。
 * 旧类均无 {@code @SubscribeEvent}。</p>
 */
public class TandemMagazine extends TccVariantCurioItem {

    private static final String PRIME_VARIANT = "tandem_magazine_prime";

    public TandemMagazine(Item.Properties properties) {
        super(properties, "tandem_magazine", "tandem_magazine_prime");
    }

    private static double capacityBoostFor(String variantId) {
        return PRIME_VARIANT.equals(variantId)
                ? TccConfig.TANDEM_MAGAZINE_PRIME_CAPACITY_BOOST.get()
                : TccConfig.TANDEM_MAGAZINE_CAPACITY_BOOST.get();
    }

    @Override
    protected void declareProfileModifiers(LivingEntity entity, ItemStack stack,
                                            VariantDefinition definition, TccVariantProfile profile) {
        String variantId = profile.variantId();

        AttributeHelper.applyModifier(entity, AttributeHelper.MAGAZINE_CAPACITY,
                gated(entity, profile, FusionData.from(stack).getActualValue(capacityBoostFor(variantId))),
                uuidFor(variantId, AttributeHelper.MAGAZINE_CAPACITY),
                "tcc." + variantId + ".magazine_capacity",
                AttributeModifier.Operation.ADD_VALUE);
    }

    @Override
    protected void removeVariantModifiers(LivingEntity entity) {
        for (String variantId : this.variantIds()) {
            AttributeHelper.removeModifier(entity, AttributeHelper.MAGAZINE_CAPACITY,
                    uuidFor(variantId, AttributeHelper.MAGAZINE_CAPACITY));
        }
    }

    @Override
    protected void appendVariantTooltip(ItemStack stack, @Nullable Level level,
                                         List<Component> tooltip, TooltipFlag flag, VariantDefinition definition) {
        boolean prime = PRIME_VARIANT.equals(definition.id().getPath());
        double value = FusionData.from(stack).getActualValue(capacityBoostFor(definition.id().getPath()));

        tooltip.add(Component.literal(""));

        tooltip.add(BaseCurioItem.formatModifierTooltip(value * 100, "%.0f%%",
                        Component.translatable(AttributeHelper.MAGAZINE_CAPACITY.value().getDescriptionId()))
                .withStyle(prime ? ChatFormatting.WHITE : ChatFormatting.BLUE));

        tooltip.add(Component.literal(""));
    }
}
