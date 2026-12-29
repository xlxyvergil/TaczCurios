package com.xlxyvergil.xlcc.items.mods.xlcc;

import com.xlxyvergil.xlcc.effect.SharpBulletEffect;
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

/** 尖刃弹头：枪械击杀后获得暴击伤害提升，触发定义在变体 JSON 的 {@code xlvlib_triggered_effects}（{@code xlcc:sharp_bullet}）。 */
public class SharpBullet extends TaczWeaponModItem {

    public SharpBullet(Item.Properties properties) {
        super(properties, "sharp_bullet");
    }

    @Override
    protected void appendVariantTooltip(ItemStack stack, @Nullable Level level,
                                        List<Component> tooltip, TooltipFlag flag, ItemVariantDefinition definition) {
        TriggeredTooltip.append(stack, definition, tooltip, "xlcc:sharp_bullet",
                SharpBulletEffect.DEFAULT_VALUE_PER_LEVEL, "item.xlcc.sharp_bullet.effect", ChatFormatting.AQUA);
    }
}
