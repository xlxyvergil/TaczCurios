package com.xlxyvergil.tcc.items.mods.tcc;

import com.xlxyvergil.tcc.config.TccConfig;
import com.xlxyvergil.tcc.items.mods.TccWeaponModItem;
import com.xlxyvergil.tcclib.weapon.api.WeaponModProfile;
import com.xlxyvergil.tcclib.fusion.FusionData;
import com.xlxyvergil.tcclib.weapon.api.WeaponModTooltips;
import com.xlxyvergil.tcclib.util.AttributeHelper;
import com.xlxyvergil.tcclib.variant.plain.ItemVariantDefinition;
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
import com.xlxyvergil.tcclib.weapon.api.ModifierContext;
import com.xlxyvergil.tcclib.weapon.api.ModifierSink;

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
 * <p><b>说明</b>：属性以原生物品属性修饰符输出（由 {@code WeaponModAttributeHandler}
 * 在主手事件中追加）；武器类型/枪型准入在安装时校验，属性只在武器位于主手时生效。</p>
 */
public class TandemMagazine extends TccWeaponModItem {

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
    protected void collectModifiers(ItemStack stack, ItemVariantDefinition definition, WeaponModProfile profile,
                                    ModifierContext ctx, ModifierSink sink) {
        String variantId = profile.variantId();

        sink.add(AttributeHelper.MAGAZINE_CAPACITY, AttributeModifier.Operation.ADD_VALUE, FusionData.from(stack).getActualValue(capacityBoostFor(variantId)), "magazine_capacity");
    }

    @Override
    protected void appendVariantTooltip(ItemStack stack, @Nullable Level level,
                                         List<Component> tooltip, TooltipFlag flag, ItemVariantDefinition definition) {
        boolean prime = PRIME_VARIANT.equals(definition.id().getPath());
        double value = FusionData.from(stack).getActualValue(capacityBoostFor(definition.id().getPath()));

        tooltip.add(Component.literal(""));

        tooltip.add(WeaponModTooltips.formatModifierTooltip(value * 100, "%.0f%%",
                        Component.translatable(AttributeHelper.MAGAZINE_CAPACITY.value().getDescriptionId()))
                .withStyle(prime ? ChatFormatting.WHITE : ChatFormatting.BLUE));

        tooltip.add(Component.literal(""));
    }
}
