package com.xlxyvergil.tcc.card;

import com.xlxyvergil.tcclib.compat.tacz.TaczWeaponModItem;
import com.xlxyvergil.tcclib.fusion.FusionData;
import com.xlxyvergil.tcclib.variant.plain.ItemVariantDefinition;
import com.xlxyvergil.tcclib.weapon.api.ModifierContext;
import com.xlxyvergil.tcclib.weapon.api.ModifierSink;
import com.xlxyvergil.tcclib.weapon.api.WeaponModProfile;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

/**
 * 泛型数据卡（GENERIC_STATIC_PLAN §4.1）：零卡名、零 key、零数值、零颜色、零格式、零 note。
 * display / hidden / 顺序全部来自 {@code tcclib_attribute_modifiers} JSON。
 */
public class TccDataCardItem extends TaczWeaponModItem {

    public TccDataCardItem(Item.Properties props, String... variantIds) {
        super(props, variantIds);
    }

    @Override
    protected void collectModifiers(ItemStack stack, ItemVariantDefinition def, WeaponModProfile profile,
                                    ModifierContext ctx, ModifierSink sink) {
        TccStaticModifiers.emit(def.id(), FusionData.from(stack), sink);
    }

    @Override
    protected void appendVariantTooltip(ItemStack stack, @Nullable Level level,
                                        List<Component> tooltip, TooltipFlag flag, ItemVariantDefinition def) {
        TccStaticModifiers.appendLines(def.id(), FusionData.from(stack), tooltip);
    }
}
