package com.xlxyvergil.tcc.items.mods;

import com.xlxyvergil.tcclib.weapon.api.WeaponModItem;
import com.xlxyvergil.tcclib.weapon.api.WeaponRestriction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

import java.util.Set;

/**
 * TCC 内置宿主（57 个 {@code items.mods.tcc.*}）的便捷基类：在 TCCLib 公开基类 {@link WeaponModItem}
 * 之上把武器类型准入限制接到 {@link WeaponModRestrictions} 静态表、槽组接到 {@link WeaponModSlotRules}。
 *
 * <p>通用引擎在 TCCLib；本类只是 TCC 内容侧的规则接线。</p>
 */
public class TccWeaponModItem extends WeaponModItem {

    public TccWeaponModItem(Item.Properties properties, String... variantIds) {
        super(properties, variantIds);
    }

    @Override
    protected WeaponRestriction restrictionFor(String variantId) {
        return WeaponModRestrictions.of(variantId);
    }

    @Override
    protected Set<ResourceLocation> slotGroupsFor(String variantId) {
        return WeaponModSlotRules.kindsOf(variantId);
    }
}
