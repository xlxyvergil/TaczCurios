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
 * 宿主物品 {@code hollow_point}：合并掉 1 个旧 id（{@code hollow_point}）。
 *
 * <p>变体（id / 稀有度 / 枪型限制 / 对应旧类）：</p>
 * <ul>
 *   <li>{@code hollow_point} / minecraft:rare / PISTOL / {@code HollowPoint}</li>
 * </ul>
 *
 * <p><b>属性</b>：{@code CRIT_DAMAGE} 与 {@code BULLET_GUNDAMAGE_PISTOL} 两条
 * {@code MULTIPLY_BASE}，随融合等级缩放；手枪伤害键默认负值（{@code -0.01}），
 * 即「用伤害换暴击伤害」，与原值同号。</p>
 *
 * <p><b>说明</b>：属性以原生物品属性修饰符输出（由 {@code WeaponModAttributeHandler}
 * 在主手事件中追加）；武器类型/枪型准入在安装时校验，属性只在武器位于主手时生效。</p>
 */
public class HollowPoint extends TccWeaponModItem {

    public HollowPoint(Item.Properties properties) {
        super(properties, "hollow_point");
    }

    @Override
    protected void collectModifiers(ItemStack stack, ItemVariantDefinition definition, WeaponModProfile profile,
                                    ModifierContext ctx, ModifierSink sink) {
        String variantId = profile.variantId();
        FusionData data = FusionData.from(stack);

        sink.add(AttributeHelper.CRIT_DAMAGE, AttributeModifier.Operation.ADD_MULTIPLIED_BASE, data.getActualValue(TccConfig.HOLLOW_POINT_CRIT_DAMAGE.get()), "crit_damage");

        sink.add(AttributeHelper.BULLET_GUNDAMAGE_PISTOL, AttributeModifier.Operation.ADD_MULTIPLIED_BASE, data.getActualValue(TccConfig.HOLLOW_POINT_PISTOL_DAMAGE_REDUCTION.get()), "pistol_damage");
    }

    @Override
    protected void appendVariantTooltip(ItemStack stack, @Nullable Level level,
                                         List<Component> tooltip, TooltipFlag flag, ItemVariantDefinition definition) {
        FusionData data = FusionData.from(stack);

        tooltip.add(Component.literal(""));

        tooltip.add(WeaponModTooltips.formatModifierTooltip(
                        data.getActualValue(TccConfig.HOLLOW_POINT_CRIT_DAMAGE.get()) * 100, "%.0f%%",
                        Component.translatable(AttributeHelper.CRIT_DAMAGE.value().getDescriptionId()))
                .withStyle(ChatFormatting.GOLD));
        tooltip.add(WeaponModTooltips.formatModifierTooltip(
                        data.getActualValue(TccConfig.HOLLOW_POINT_PISTOL_DAMAGE_REDUCTION.get()) * 100, "%.0f%%",
                        Component.translatable(AttributeHelper.BULLET_GUNDAMAGE_PISTOL.value().getDescriptionId()))
                .withStyle(ChatFormatting.GOLD));

        tooltip.add(Component.literal(""));
    }
}
