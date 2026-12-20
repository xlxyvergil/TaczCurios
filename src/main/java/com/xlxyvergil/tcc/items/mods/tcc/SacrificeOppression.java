package com.xlxyvergil.tcc.items.mods.tcc;

import com.xlxyvergil.tcc.config.TccConfig;
import com.xlxyvergil.tcc.items.mods.TccWeaponModItem;
import com.xlxyvergil.tcc.registries.TccItems;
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
 * 宿主物品 {@code sacrifice_oppression}：合并掉 1 个变体。
 *
 * <p>变体（id / 稀有度 / 枪型限制）：</p>
 * <ul>
 *   <li>{@code sacrifice_oppression} / minecraft:epic / MELEE</li>
 * </ul>
 *
 * <p><b>属性</b>：近战伤害（{@code ATTACK_DAMAGE}）的 {@code MULTIPLY_BASE}，随融合等级缩放。
 * 属性由 {@code WeaponModAttributeHandler} 作为原生物品属性修饰符输出；武器类型/枪型准入在安装时校验，仅主手生效。</p>
 *
 * <p><b>套装</b>：与 {@code steel_slash} 的 {@code sacrifice_steel} 变体配对，同时佩戴时按
 * {@code sacrifice_set.setBonus} 放大近战伤害（Warframe 套装规则：所有等级统一 ×1.25，不随融合等级插值）。旧实现另加一个
 * {@code set_bonus} 修饰符，这里折进同一个值：两者都是同一属性上的 {@code MULTIPLY_BASE}，
 * 系数线性相加，{@code base * setBonus} 与旧实现数值等价，且不额外造 UUID。</p>
 */
public class SacrificeOppression extends TccWeaponModItem {

    public SacrificeOppression(Item.Properties properties) {
        super(properties, "sacrifice_oppression");
    }

    /** 近战伤害加成基础值（0 级）。 */
    private static double meleeDamageBoost() {
        return TccConfig.SACRIFICE_OPPRESSION_MELEE_DAMAGE.get();
    }

    /** 同一把武器上是否还安装了 {@code steel_slash} 的 {@code sacrifice_steel} 变体。 */
    private static boolean hasSacrificeSteel(ModifierContext ctx) {
        return ctx.has(TccItems.STEEL_SLASH.get(), "sacrifice_steel");
    }

    /**
     * 套装倍率：直接返回 {@code sacrifice_set.setBonus}（默认 1.25）。
     *
     * <p>Warframe Wiki（Sacrificial Steel / Sacrificial Pressure）：牺牲套装组合效果为
     * 「提升 25% 组合 MOD 数值」，各等级均按 ×1.25 生效（0 级同样生效）。因此这里不再按融合等级
     * 从 1.0 线性插值——否则 0 级套装加成会变成 +0%，与本体规则不符。</p>
     */
    private static double setBonusMultiplier() {
        return TccConfig.SACRIFICE_SET_BONUS.get();
    }

    @Override
    protected void collectModifiers(ItemStack stack, ItemVariantDefinition definition, WeaponModProfile profile,
                                    ModifierContext ctx, ModifierSink sink) {
        String variantId = profile.variantId();
        double value = FusionData.from(stack).getActualValue(meleeDamageBoost());
        if (hasSacrificeSteel(ctx)) {
            value *= setBonusMultiplier();
        }

        sink.add(AttributeHelper.ATTACK_DAMAGE, AttributeModifier.Operation.ADD_MULTIPLIED_BASE, value, "melee_damage");
    }

    @Override
    protected void appendVariantTooltip(ItemStack stack, @Nullable Level level,
                                        List<Component> tooltip, TooltipFlag flag, ItemVariantDefinition definition) {
        FusionData fusion = FusionData.from(stack);
        double meleeDamage = fusion.getActualValue(meleeDamageBoost()) * 100;
        double setBonus = setBonusMultiplier() - 1.0D;

        tooltip.add(Component.literal(""));
        tooltip.add(WeaponModTooltips.formatModifierTooltip(meleeDamage, "%.0f%%",
                        Component.translatable(AttributeHelper.ATTACK_DAMAGE.value().getDescriptionId()))
                .withStyle(ChatFormatting.WHITE));
        tooltip.add(Component.translatable("item.tcc.sacrifice_oppression.set_bonus",
                        String.format("%+.0f", setBonus * 100))
                .withStyle(ChatFormatting.LIGHT_PURPLE));
        tooltip.add(Component.literal(""));
    }

}
