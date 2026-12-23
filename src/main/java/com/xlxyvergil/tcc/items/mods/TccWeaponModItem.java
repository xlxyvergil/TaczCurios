package com.xlxyvergil.tcc.items.mods;

import com.xlxyvergil.tcclib.compat.tacz.TaczWeaponModItem;
import com.xlxyvergil.tcclib.weapon.api.WeaponRestriction;
import net.minecraft.world.item.Item;

/**
 * TCC 内置宿主（57 个 {@code items.mods.tcc.*}）的便捷基类：在 TCCLib 公开基类 {@link WeaponModItem}
 * 之上把武器类型准入限制接到 {@link WeaponModRestrictions} 静态表；槽位归属由变体数据包声明。
 *
 * <p>通用引擎在 TCCLib；本类只是 TCC 内容侧的规则接线。</p>
 */
public class TccWeaponModItem extends TaczWeaponModItem {

    public TccWeaponModItem(Item.Properties properties, String... variantIds) {
        super(properties, variantIds);
    }

    @Override
    protected WeaponRestriction restrictionFor(String variantId) {
        return WeaponModRestrictions.of(variantId);
    }
}
