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
 * 宿主物品 {@code evil_accuracy}：合并掉 1 个旧 id（{@code evil_accuracy}）。
 *
 * <p>变体（id / 稀有度 / 枪型限制 / 对应旧类）：</p>
 * <ul>
 *   <li>{@code evil_accuracy} / minecraft:rare / ALL7 / {@code EvilAccuracy}</li>
 * </ul>
 *
 * <p><b>属性</b>（均 {@code ADDITION}，随融合等级缩放）：后坐力 {@code RECOIL}
 * （配置值为负，即降低后坐力）与射速 {@code ROUNDS_PER_MINUTE}（配置值为负，即降低射速）。
 * 属性由 {@code WeaponModAttributeHandler} 作为原生物品属性修饰符输出；武器类型/枪型准入在安装时校验，仅主手生效。</p>
 *
 * <p><b>说明</b>：属性以原生物品属性修饰符输出（由 {@code WeaponModAttributeHandler}
 * 在主手事件中追加）；武器类型/枪型准入在安装时校验，属性只在武器位于主手时生效。</p>
 */
public class EvilAccuracy extends TccWeaponModItem {

    public EvilAccuracy(Item.Properties properties) {
        super(properties, "evil_accuracy");
    }

    @Override
    protected void collectModifiers(ItemStack stack, ItemVariantDefinition definition, WeaponModProfile profile,
                                    ModifierContext ctx, ModifierSink sink) {
        String variantId = profile.variantId();
        FusionData data = FusionData.from(stack);

        double recoilReduction = data.getActualValue(TccConfig.EVIL_ACCURACY_RECOIL_REDUCTION.get());
        double fireRateReduction = data.getActualValue(TccConfig.EVIL_ACCURACY_FIRE_RATE_REDUCTION.get());

        sink.add(AttributeHelper.RECOIL, AttributeModifier.Operation.ADD_VALUE, recoilReduction, "recoil");

        sink.add(AttributeHelper.ROUNDS_PER_MINUTE, AttributeModifier.Operation.ADD_VALUE, fireRateReduction, "rounds_per_minute");
    }

    @Override
    protected void appendVariantTooltip(ItemStack stack, @Nullable Level level,
                                        List<Component> tooltip, TooltipFlag flag, ItemVariantDefinition definition) {
        FusionData data = FusionData.from(stack);

        double recoilReduction = data.getActualValue(TccConfig.EVIL_ACCURACY_RECOIL_REDUCTION.get()) * 100;
        double fireRateReduction = data.getActualValue(TccConfig.EVIL_ACCURACY_FIRE_RATE_REDUCTION.get()) * 100;

        tooltip.add(Component.literal(""));

        tooltip.add(WeaponModTooltips.formatModifierTooltip(recoilReduction, "%.0f%%",
                        Component.translatable(AttributeHelper.RECOIL.value().getDescriptionId()))
                .withStyle(ChatFormatting.GOLD));

        tooltip.add(WeaponModTooltips.formatModifierTooltip(fireRateReduction, "%.0f%%",
                        Component.translatable(AttributeHelper.ROUNDS_PER_MINUTE.value().getDescriptionId()))
                .withStyle(ChatFormatting.GOLD));

        tooltip.add(Component.literal(""));
    }

}
