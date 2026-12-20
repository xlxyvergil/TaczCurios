package com.xlxyvergil.tcc.items.mods.riven;

import com.xlxyvergil.tcclib.riven.RivenItem;
import com.xlxyvergil.tcclib.weapon.api.WeaponRestriction;
import com.xlxyvergil.tcc.items.mods.WeaponModRestrictions;
import com.xlxyvergil.tcc.items.mods.WeaponModSlotRules;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

import java.util.Set;

/**
 * TCC 自己的裂罅宿主物品 {@code tcc:riven}（8 个变体 {@code tcc:riven_pistol … riven_general}）。
 *
 * <p>揭示 / 重 roll / 锁定 / 权重 / 词条生成 / 属性输出等全部引擎实现已在 TCCLib 的
 * {@link RivenItem}（本类直接继承，不加任何规则算法）；武器类型准入与槽组由 TCC 在入口经
 * {@code WeaponModRules} 注册的静态表提供（riven_* 变体在 {@code WeaponModRestrictions} 中）。</p>
 */
public class TccRivenItem extends RivenItem {

    public TccRivenItem(Item.Properties properties) {
        super(properties);
    }

    /** 裂罅各类型的武器限制直接走 TCC 内容静态表（riven_general 通用；其余按枪型）。 */
    @Override
    protected WeaponRestriction restrictionFor(String variantId) {
        return WeaponModRestrictions.of(variantId);
    }

    /** 裂罅属于普通槽组；TCC 规则表对未列出的 riven_* 返回 tcclib:normal。 */
    @Override
    protected Set<ResourceLocation> slotGroupsFor(String variantId) {
        return WeaponModSlotRules.kindsOf(variantId);
    }
}
