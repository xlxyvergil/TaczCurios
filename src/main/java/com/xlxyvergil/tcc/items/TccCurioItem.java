package com.xlxyvergil.tcc.items;

import com.xlxyvergil.tcc.util.FusionData;
import net.minecraft.world.item.ItemStack;

/**
 * tcc 饰品基类，处理可升级（融合等级）饰品的等级效果换算：0 级返回 0 级基础配置值，等级线性增长。
 */
public abstract class TccCurioItem extends BaseCurioItem {
    public TccCurioItem(Properties properties) {
        super(properties);
    }

    /**
     * 按当前融合等级换算 0 级基础配置值。
     */
    protected final double fusedValue(double baseValue, ItemStack stack) {
        return FusionData.from(stack).getActualValue(baseValue);
    }
}
