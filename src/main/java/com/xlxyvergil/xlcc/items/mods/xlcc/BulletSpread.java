package com.xlxyvergil.xlcc.items.mods.xlcc;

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
 * 宿主物品 {@code bullet_spread}。
 *
 * <p>变体（id / 稀有度 / 枪型限制）：</p>
 * <ul>
 *   <li>{@code bullet_spread} / minecraft:rare / PISTOL —— {@code ADDITION}</li>
 *   <li>{@code gilded_bullet_spread} / minecraft:epic / PISTOL —— {@code MULTIPLY_BASE}</li>
 *   <li>{@code amalgam_barrel_diffusion} / minecraft:epic / PISTOL —— 并合 弹头扩散（与弹头扩散、镀层弹头扩散
 *       同属 Warframe 冲突组，共用一个物品 id 以阻断同时安装）</li>
 * </ul>
 *
 * <p><b>属性</b>：弹丸数量（{@code BULLET_COUNT}）。各变体的静态属性条目都走 {@code xlvlib_attribute_modifiers}
 * 数据驱动，变体的运算方式不同因此各自一套修饰符键。
 * 静态条目由 {@code xlvlib_attribute_modifiers} 数据驱动；镀层变体的击杀叠层 Buff 由变体 JSON 的
 * {@code xlvlib_stack_effects} 经 XLVLib 施加，tooltip 也由同一份定义驱动。</p>
 */
public class BulletSpread extends TaczWeaponModItem {

    public BulletSpread(Item.Properties properties) {
        super(properties, "bullet_spread", "gilded_bullet_spread", "amalgam_barrel_diffusion");
    }

    private static boolean gilded(String variantId) {
        return "gilded_bullet_spread".equals(variantId);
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
            TriggeredTooltip.appendStack(stack, definition, tooltip, "xlcc:gilded_bullet_spread",
                    "item.xlcc.gilded_bullet_spread.effect_kill", ChatFormatting.WHITE);
        }

        tooltip.add(Component.literal(""));
    }

}
