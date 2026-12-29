package com.xlxyvergil.xlcc.items.mods.xlcc;

import com.xlxyvergil.xlcc.effect.GildedInfernalChamberEffect;
import com.xlxyvergil.xlcc.card.XlccStaticModifiers;
import com.xlxyvergil.xlvlib.compat.tacz.TaczWeaponModItem;
import com.xlxyvergil.xlvlib.weapon.api.WeaponModProfile;
import com.xlxyvergil.xlvlib.fusion.FusionData;
import com.xlxyvergil.xlvlib.variant.plain.ItemVariantDefinition;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;
import com.xlxyvergil.xlvlib.weapon.api.ModifierContext;
import com.xlxyvergil.xlvlib.weapon.api.ModifierSink;

/**
 * 宿主物品 {@code infernal_chamber}。
 *
 * <p>变体（id / 稀有度 / 枪型限制）：</p>
 * <ul>
 *   <li>{@code infernal_chamber} / minecraft:common / SHOTGUN</li>
 *   <li>{@code gilded_infernal_chamber} / minecraft:epic / SHOTGUN</li>
 * </ul>
 *
 * <p><b>属性</b>：霰弹枪弹头数量（{@code BULLET_COUNT}）。静态条目由
 * {@code xlvlib_attribute_modifiers} 数据驱动；镀层变体的击杀叠层 Buff 由变体 JSON 的
 * {@code xlvlib_stack_effects} 经 XLVLib 施加，tooltip 也由同一份定义驱动。</p>
 */
public class InfernalChamber extends TaczWeaponModItem {

    public InfernalChamber(Item.Properties properties) {
        super(properties, "infernal_chamber", "gilded_infernal_chamber");
    }

    /** 第二档（gilded）。 */
    private static boolean gilded(String variantId) {
        return "gilded_infernal_chamber".equals(variantId);
    }

    @Override
    protected void collectModifiers(ItemStack stack, ItemVariantDefinition definition, WeaponModProfile profile,
                                    ModifierContext ctx, ModifierSink sink) {
        XlccStaticModifiers.emit(definition.id(), FusionData.from(stack), sink);
    }

    @Override
    protected void appendVariantTooltip(ItemStack stack, @Nullable Level level,
                                         List<Component> tooltip, TooltipFlag flag, ItemVariantDefinition definition) {
        String variantId = definition.id().getPath();
        FusionData data = FusionData.from(stack);
        boolean isGilded = gilded(variantId);

        tooltip.add(Component.literal(""));

        XlccStaticModifiers.appendStaticLines(definition.id(), data, tooltip);

        if (isGilded) {
            TriggeredTooltip.appendStack(stack, definition, tooltip, "xlcc:gilded_infernal_chamber",
                    GildedInfernalChamberEffect.DEFAULT_VALUE_PER_LEVEL, "item.xlcc.gilded_infernal_chamber.effect_kill",
                    ChatFormatting.WHITE);
        }

        tooltip.add(Component.literal(""));
    }

}
