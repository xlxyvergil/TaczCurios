package com.xlxyvergil.xlcc.card;

import com.xlxyvergil.xlcc.firearms.shard.cards.CardsEntrypoint;
import com.xlxyvergil.xlcc.firearms.shard.cards.JsonWeaponRestrictions;
import com.xlxyvergil.xlvlib.compat.tacz.TaczWeaponModItem;
import com.xlxyvergil.xlvlib.fusion.FusionData;
import com.xlxyvergil.xlvlib.variant.plain.ItemVariantDefinition;
import com.xlxyvergil.xlvlib.weapon.api.ModifierContext;
import com.xlxyvergil.xlvlib.weapon.api.ModifierSink;
import com.xlxyvergil.xlvlib.weapon.api.WeaponModProfile;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

/**
 * 泛型数据卡（GENERIC_STATIC_PLAN §4.1）：零卡名、零 key、零数值、零颜色、零格式、零 note。
 * display / hidden / 顺序全部来自 {@code xlvlib_attribute_modifiers} JSON。
 */
public class XlccDataCardItem extends TaczWeaponModItem {

    public XlccDataCardItem(Item.Properties props, String... variantIds) {
        super(props, variantIds);
    }

    @Override
    protected void collectModifiers(ItemStack stack, ItemVariantDefinition def, WeaponModProfile profile,
                                    ModifierContext ctx, ModifierSink sink) {
        XlccStaticModifiers.emit(def.id(), FusionData.from(stack), sink);
    }

    @Override
    protected void appendVariantTooltip(ItemStack stack, @Nullable Level level,
                                        List<Component> tooltip, TooltipFlag flag, ItemVariantDefinition def) {
        FusionData data = FusionData.from(stack);
        XlccStaticModifiers.appendLines(def.id(), data, tooltip);
        CardsEntrypoint.appendEffectTooltip(def.id().getPath(), data, tooltip);
    }

    /** 读取变体 JSON 的 {@code xlcc_weapon_types.fire_modes} 做扳机准入；未声明的旧卡直接放行。 */
    @Override
    public boolean canBeInstalledOn(ItemStack self, ItemStack weapon) {
        return super.canBeInstalledOn(self, weapon) && JsonWeaponRestrictions.acceptsTrigger(self, weapon);
    }
}
