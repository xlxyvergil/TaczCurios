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
 * 宿主物品 {@code corrupt_magazine}：合并掉 1 个旧 id（{@code corrupt_magazine}）。
 *
 * <p>变体（id / 稀有度 / 枪型限制 / 对应旧类）：</p>
 * <ul>
 *   <li>{@code corrupt_magazine} / minecraft:rare / FIVE / {@code CorruptMagazine}</li>
 * </ul>
 *
 * <p><b>属性</b>：{@code MAGAZINE_CAPACITY}（容量加成，正值）与 {@code RELOAD_TIME}
 * （装填时间增加，也是正值 = 更慢）均为 <b>{@code ADDITION}</b>，随融合等级缩放。</p>
 *
 * <p><b>设计</b>：本宿主只输出两条原生物品属性修饰符，由 {@code WeaponModAttributeHandler}
 * 在武器位于主手时追加到物品上；五类枪（rifle / sniper / smg / mg / rpg）的准入在安装时由
 * {@code TccShopMenu} / {@code TeshinModSession} 依据 {@code WeaponModProfile} 校验，本类不重复写。</p>
 */
public class CorruptMagazine extends TccWeaponModItem {

    public CorruptMagazine(Item.Properties properties) {
        super(properties, "corrupt_magazine");
    }

    @Override
    protected void collectModifiers(ItemStack stack, ItemVariantDefinition definition, WeaponModProfile profile,
                                    ModifierContext ctx, ModifierSink sink) {
        String variantId = profile.variantId();
        FusionData data = FusionData.from(stack);

        sink.add(AttributeHelper.MAGAZINE_CAPACITY, AttributeModifier.Operation.ADD_VALUE, data.getActualValue(TccConfig.CORRUPT_MAGAZINE_CAPACITY_BOOST.get()), "magazine_capacity");

        sink.add(AttributeHelper.RELOAD_TIME, AttributeModifier.Operation.ADD_VALUE, data.getActualValue(TccConfig.CORRUPT_MAGAZINE_RELOAD_SPEED_REDUCTION.get()), "reload");
    }

    @Override
    protected void appendVariantTooltip(ItemStack stack, @Nullable Level level,
                                         List<Component> tooltip, TooltipFlag flag, ItemVariantDefinition definition) {
        FusionData data = FusionData.from(stack);

        tooltip.add(Component.literal(""));

        tooltip.add(WeaponModTooltips.formatModifierTooltip(
                        data.getActualValue(TccConfig.CORRUPT_MAGAZINE_CAPACITY_BOOST.get()) * 100, "%.0f%%",
                        Component.translatable(AttributeHelper.MAGAZINE_CAPACITY.value().getDescriptionId()))
                .withStyle(ChatFormatting.GOLD));
        tooltip.add(WeaponModTooltips.formatModifierTooltip(
                        data.getActualValue(TccConfig.CORRUPT_MAGAZINE_RELOAD_SPEED_REDUCTION.get()) * 100, "%.0f%%",
                        Component.translatable(AttributeHelper.RELOAD_TIME.value().getDescriptionId()))
                .withStyle(ChatFormatting.GOLD));

        tooltip.add(Component.literal(""));
    }
}
