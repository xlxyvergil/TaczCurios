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
 * 宿主物品 {@code ferocious_extension}：合并掉 1 个旧 id（{@code ferocious_extension}）。
 *
 * <p>变体（id / 稀有度 / 枪型限制 / 对应旧类）：</p>
 * <ul>
 *   <li>{@code ferocious_extension} / minecraft:uncommon / ALL7 / {@code FerociousExtension}</li>
 * </ul>
 *
 * <p><b>属性</b>：只有 {@code EFFECTIVE_RANGE}（子弹射程加成），
 * 运算为 <b>{@code MULTIPLY_BASE}</b>（百分比乘算），随融合等级缩放。</p>
 *
 * <p><b>说明</b>：属性以原生物品属性修饰符输出（由 {@code WeaponModAttributeHandler}
 * 在主手事件中追加）；武器类型/枪型准入在安装时校验，属性只在武器位于主手时生效。</p>
 */
public class FerociousExtension extends TccWeaponModItem {

    public FerociousExtension(Item.Properties properties) {
        super(properties, "ferocious_extension");
    }

    @Override
    protected void collectModifiers(ItemStack stack, ItemVariantDefinition definition, WeaponModProfile profile,
                                    ModifierContext ctx, ModifierSink sink) {
        String variantId = profile.variantId();

        sink.add(AttributeHelper.EFFECTIVE_RANGE, AttributeModifier.Operation.ADD_MULTIPLIED_BASE, FusionData.from(stack)
                        .getActualValue(TccConfig.FEROCIOUS_EXTENSION_RANGE_BOOST.get()), "effective_range");
    }

    @Override
    protected void appendVariantTooltip(ItemStack stack, @Nullable Level level,
                                         List<Component> tooltip, TooltipFlag flag, ItemVariantDefinition definition) {
        double value = FusionData.from(stack)
                .getActualValue(TccConfig.FEROCIOUS_EXTENSION_RANGE_BOOST.get());

        tooltip.add(Component.literal(""));

        tooltip.add(WeaponModTooltips.formatModifierTooltip(value * 100, "%.0f%%",
                        Component.translatable(AttributeHelper.EFFECTIVE_RANGE.value().getDescriptionId()))
                .withStyle(ChatFormatting.AQUA));

        tooltip.add(Component.literal(""));
    }
}
