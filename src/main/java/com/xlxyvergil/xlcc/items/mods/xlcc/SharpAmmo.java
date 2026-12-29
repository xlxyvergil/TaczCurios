package com.xlxyvergil.xlcc.items.mods.xlcc;

import com.xlxyvergil.xlcc.effect.SharpAmmoEffect;
import com.xlxyvergil.xlvlib.compat.tacz.TaczWeaponModItem;
import com.xlxyvergil.xlvlib.variant.plain.ItemVariantDefinition;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

/** 尖锐子弹：枪械击杀后获得暴击伤害提升，触发定义在变体 JSON 的 {@code xlvlib_triggered_effects}（{@code xlcc:sharp_ammo}）。 */
public class SharpAmmo extends TaczWeaponModItem {

    public SharpAmmo(Item.Properties properties) {
        super(properties, "sharp_ammo");
    }

    @Override
    protected void appendVariantTooltip(ItemStack stack, @Nullable Level level,
                                        List<Component> tooltip, TooltipFlag flag, ItemVariantDefinition definition) {
        TriggeredTooltip.append(stack, definition, tooltip, "xlcc:sharp_ammo",
                SharpAmmoEffect.DEFAULT_VALUE_PER_LEVEL, "item.xlcc.sharp_ammo.effect", ChatFormatting.AQUA);
    }
}
