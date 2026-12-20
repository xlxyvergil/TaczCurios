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
 * 宿主物品 {@code deadly_surge}：合并掉 1 个旧 id（{@code deadly_surge}）。
 *
 * <p>变体（id / 稀有度 / 枪型限制 / 对应旧类）：</p>
 * <ul>
 *   <li>{@code deadly_surge} / minecraft:rare / PISTOL / {@code DeadlySurge}</li>
 * </ul>
 *
 * <p><b>属性</b>：手枪射速（{@code ROUNDS_PER_MINUTE}）与弹头数量（{@code BULLET_COUNT}），
 * 均 {@code ADDITION}，随融合等级缩放。
 * 属性由 {@code WeaponModAttributeHandler} 作为原生物品属性修饰符输出；武器类型/枪型准入在安装时校验，仅主手生效。</p>
 *
 * <p><b>有意变更</b>：modifier 名从旧的 {@code tcc.deadly_surge.*}_damage 系命名改为
 * {@code tcc.deadly_surge.<属性>} 统一后缀；tooltip 由手写行改为
 * {@link WeaponModTooltips#formatModifierTooltip}（数值与配色同旧实现：GOLD，{@code %.0f%%}）。</p>
 */
public class DeadlySurge extends TccWeaponModItem {

    public DeadlySurge(Item.Properties properties) {
        super(properties, "deadly_surge");
    }

    @Override
    protected void collectModifiers(ItemStack stack, ItemVariantDefinition definition, WeaponModProfile profile,
                                    ModifierContext ctx, ModifierSink sink) {
        String variantId = profile.variantId();
        FusionData data = FusionData.from(stack);

        double roundsPerMinuteBoost = data.getActualValue(TccConfig.DEADLY_SURGE_FIRE_RATE_BOOST.get());
        double bulletCountBoost = data.getActualValue(TccConfig.DEADLY_SURGE_BULLET_COUNT_BOOST.get());

        sink.add(AttributeHelper.ROUNDS_PER_MINUTE, AttributeModifier.Operation.ADD_VALUE, roundsPerMinuteBoost, "rounds_per_minute");

        sink.add(AttributeHelper.BULLET_COUNT, AttributeModifier.Operation.ADD_VALUE, bulletCountBoost, "bullet_count");
    }

    @Override
    protected void appendVariantTooltip(ItemStack stack, @Nullable Level level,
                                        List<Component> tooltip, TooltipFlag flag, ItemVariantDefinition definition) {
        FusionData data = FusionData.from(stack);

        double roundsPerMinuteBoost = data.getActualValue(TccConfig.DEADLY_SURGE_FIRE_RATE_BOOST.get()) * 100;
        double bulletCountBoost = data.getActualValue(TccConfig.DEADLY_SURGE_BULLET_COUNT_BOOST.get()) * 100;

        tooltip.add(Component.literal(""));

        tooltip.add(WeaponModTooltips.formatModifierTooltip(roundsPerMinuteBoost, "%.0f%%",
                        Component.translatable(AttributeHelper.ROUNDS_PER_MINUTE.value().getDescriptionId()))
                .withStyle(ChatFormatting.GOLD));

        tooltip.add(WeaponModTooltips.formatModifierTooltip(bulletCountBoost, "%.0f%%",
                        Component.translatable(AttributeHelper.BULLET_COUNT.value().getDescriptionId()))
                .withStyle(ChatFormatting.GOLD));

        tooltip.add(Component.literal(""));
    }

}
