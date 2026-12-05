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
 * 宿主物品 {@code magazine_boost}：合并掉 2 个变体（magazine_boost / magazine_boost_prime）。
 *
 * <p>变体（id / 稀有度 / 枪型限制）：</p>
 * <ul>
 *   <li>{@code magazine_boost} / minecraft:common / rifle・sniper・smg・mg・rpg</li>
 *   <li>{@code magazine_boost_prime} / minecraft:epic / 同上 5 类</li>
 * </ul>
 *
 * <p><b>属性</b>：弹匣容量（{@code MAGAZINE_CAPACITY}）的 {@code ADDITION}，两档只差数值来源。
 * 旧 {@code magazine_boost} 段里还有一个 {@code reloadSpeedBoost} 配置项，旧类从未读取，此处不搬。</p>
 */
public class MagazineBoost extends TccVariantCurioItem {

    public MagazineBoost(Item.Properties properties) {
        super(properties, "magazine_boost", "magazine_boost_prime");
    }

    /** 第二档（prime）：旧类 {@code MagazineBoostPrime}。 */
    private static boolean prime(String variantId) {
        return "magazine_boost_prime".equals(variantId);
    }

    /** 该变体的弹匣容量加成基础值（0 级）。 */
    private static double capacityBoost(String variantId) {
        return prime(variantId)
                ? TccConfig.MAGAZINE_BOOST_PRIME_CAPACITY_BOOST.get()
                : TccConfig.MAGAZINE_BOOST_CAPACITY_BOOST.get();
    }

    @Override
    protected void declareProfileModifiers(LivingEntity entity, ItemStack stack,
                                           VariantDefinition definition, TccVariantProfile profile) {
        String variantId = profile.variantId();
        double value = FusionData.from(stack).getActualValue(capacityBoost(variantId));

        AttributeHelper.applyModifier(entity, AttributeHelper.MAGAZINE_CAPACITY,
                gated(entity, profile, value),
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
        String variantId = definition.id().getPath();

        tooltip.add(Component.literal(""));

        double capacity = FusionData.from(stack).getActualValue(capacityBoost(variantId)) * 100;
        tooltip.add(BaseCurioItem.formatModifierTooltip(capacity, "%.0f%%",
                        Component.translatable(AttributeHelper.MAGAZINE_CAPACITY.value().getDescriptionId()))
                .withStyle(prime(variantId) ? ChatFormatting.WHITE : ChatFormatting.BLUE));

        tooltip.add(Component.literal(""));
    }

}
