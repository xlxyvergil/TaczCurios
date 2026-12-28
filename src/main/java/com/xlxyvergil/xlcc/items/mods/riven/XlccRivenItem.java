package com.xlxyvergil.xlcc.items.mods.riven;

import com.xlxyvergil.xlvlib.riven.RivenItem;
import com.xlxyvergil.xlvlib.weapon.api.WeaponRestriction;
import com.xlxyvergil.xlvlib.modding.ModdingMetadata;
import com.xlxyvergil.xlvlib.modding.ModdingMetadataResolver;
import com.xlxyvergil.xlvlib.modding.ModdingPolarity;
import com.xlxyvergil.xlcc.modding.RivenPolarityNbt;
import com.xlxyvergil.xlcc.items.mods.WeaponModRestrictions;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.util.RandomSource;

/**
 * XLCC 自己的裂罅宿主物品 {@code xlcc:riven}（8 个变体 {@code xlcc:riven_pistol … riven_general}）。
 *
 * <p>揭示 / 重 roll / 锁定 / 权重 / 词条生成 / 属性输出等全部引擎实现已在 XLVLib 的
 * {@link RivenItem}（本类直接继承，不加任何规则算法）；武器类型准入由 XLCC 在入口经
 * {@code WeaponModRules} 注册的静态表提供（riven_* 变体在 {@code WeaponModRestrictions} 中），
 * 槽位归属由 riven_* 变体数据包的 {@code slotGroups} 声明。</p>
 */
public class XlccRivenItem extends RivenItem {

    public XlccRivenItem(Item.Properties properties) {
        super(properties);
    }

    /** 裂罅各类型的武器限制直接走 XLCC 内容静态表（riven_general 通用；其余按枪型）。 */
    @Override
    protected WeaponRestriction restrictionFor(String variantId) {
        return WeaponModRestrictions.of(variantId);
    }

    /**
     * 每次成功循环必定更改这张裂罅的极性：只从五种常规极性中排除当前极性后等概率选择，永不含 Umbra。
     * 只写实例覆盖标签，不改词条/次数/锁定掩码；失败循环不会走到这里。
     */
    @Override
    protected void onRivenRerolled(ItemStack stack, RandomSource random) {
        ModdingPolarity current = RivenPolarityNbt.read(stack);
        if (current == null) {
            ModdingMetadata metadata = ModdingMetadataResolver.metadataOf(stack);
            current = metadata == null ? ModdingPolarity.MADURAI : metadata.polarity();
        }
        RivenPolarityNbt.write(stack, RivenPolarityNbt.rollDifferent(current, random));
    }
}
