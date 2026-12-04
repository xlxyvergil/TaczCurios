package com.xlxyvergil.tcc.items.curios.riven;

import com.xlxyvergil.tcc.config.TaczCuriosConfig;

/** 裂罅循环费用：步进累加到上限，每多锁一条翻倍。 */
public final class RivenCostUtil {

    private RivenCostUtil() {
    }

    /** 单次循环费用，每多锁一条左移一位。 */
    public static int cost(int rolls, int locks) {
        int base = TaczCuriosConfig.COMMON.rivenCostBase.get();
        int increment = TaczCuriosConfig.COMMON.rivenCostIncrement.get();
        int maxIncrements = Math.max(0, TaczCuriosConfig.COMMON.rivenCostMaxIncrements.get());
        int cap = Math.max(1, TaczCuriosConfig.COMMON.rivenCostCap.get());
        int steps = Math.max(0, Math.min(rolls, maxIncrements));
        long x = Math.max(0L, Math.min((long) cap, (long) base + (long) increment * steps));
        // 锁定数最多 3，左移不溢出
        int effectiveLocks = Math.max(0, Math.min(locks, 3));
        return (int) Math.min(Integer.MAX_VALUE, x << effectiveLocks);
    }

    /** 允许同时锁定的词条数，钳制到 [1,3]。 */
    public static int maxLocks() {
        return Math.max(1, Math.min(3, TaczCuriosConfig.COMMON.rivenMaxLocks.get()));
    }
}
