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
 * 宿主物品 {@code overloaded_magazine}：合并掉 1 个旧 id（{@code overloaded_magazine}）。
 *
 * <p>变体（id / 稀有度 / 枪型限制 / 对应旧类）：</p>
 * <ul>
 *   <li>{@code overloaded_magazine} / minecraft:rare / SHOTGUN / {@code OverloadedMagazine}</li>
 * </ul>
 *
 * <p><b>属性</b>：{@code MAGAZINE_CAPACITY} 与 {@code RELOAD_TIME} 均为
 * <b>{@code ADDITION}</b>（弹匣格数 / 装填秒数的线性加减，不是百分比），随融合等级缩放；
 * 装填时间键默认正值（{@code +0.01}），即装填更慢，与原值同号。
 * 注意 tooltip 仍按 {@code *100 + %.0f%%} 显示（旧实现即如此），属展示口径而非属性口径。</p>
 *
 * <p><b>说明</b>：属性以原生物品属性修饰符输出（由 {@code WeaponModAttributeHandler}
 * 在主手事件中追加）；武器类型/枪型准入在安装时校验，属性只在武器位于主手时生效。</p>
 */
public class OverloadedMagazine extends TccWeaponModItem {

    public OverloadedMagazine(Item.Properties properties) {
        super(properties, "overloaded_magazine");
    }

    @Override
    protected void collectModifiers(ItemStack stack, ItemVariantDefinition definition, WeaponModProfile profile,
                                    ModifierContext ctx, ModifierSink sink) {
        String variantId = profile.variantId();
        FusionData data = FusionData.from(stack);

        sink.add(AttributeHelper.MAGAZINE_CAPACITY, AttributeModifier.Operation.ADD_VALUE, data.getActualValue(TccConfig.OVERLOADED_MAGAZINE_CAPACITY_BOOST.get()), "magazine_capacity");

        sink.add(AttributeHelper.RELOAD_TIME, AttributeModifier.Operation.ADD_VALUE, data.getActualValue(TccConfig.OVERLOADED_MAGAZINE_RELOAD_SPEED_REDUCTION.get()), "reload");
    }

    @Override
    protected void appendVariantTooltip(ItemStack stack, @Nullable Level level,
                                         List<Component> tooltip, TooltipFlag flag, ItemVariantDefinition definition) {
        FusionData data = FusionData.from(stack);

        tooltip.add(Component.literal(""));

        tooltip.add(WeaponModTooltips.formatModifierTooltip(
                        data.getActualValue(TccConfig.OVERLOADED_MAGAZINE_CAPACITY_BOOST.get()) * 100, "%.0f%%",
                        Component.translatable(AttributeHelper.MAGAZINE_CAPACITY.value().getDescriptionId()))
                .withStyle(ChatFormatting.GOLD));
        tooltip.add(WeaponModTooltips.formatModifierTooltip(
                        data.getActualValue(TccConfig.OVERLOADED_MAGAZINE_RELOAD_SPEED_REDUCTION.get()) * 100, "%.0f%%",
                        Component.translatable(AttributeHelper.RELOAD_TIME.value().getDescriptionId()))
                .withStyle(ChatFormatting.GOLD));

        tooltip.add(Component.literal(""));
    }
}
