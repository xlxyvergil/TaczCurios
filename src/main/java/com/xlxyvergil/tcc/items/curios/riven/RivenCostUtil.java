package com.xlxyvergil.tcc.items.curios.riven;

import com.xlxyvergil.tcc.config.TaczCuriosConfig;

/**
 * 裂罅循环费用：固定步进累加到上限，锁定词条在上限之外整体翻倍。
 */
public final class RivenCostUtil {

    /** 揭秘一次消耗的赤毒。 */
    public static final int REVEAL_COST = 10;

    private RivenCostUtil() {
    }

    /**
     * 单次循环费用。
     * <p>x = min(上限, 基础价 + 步进 * min(已循环次数, 最大步进数))，随后每多锁一个词条左移一位。</p>
     *
     * @param rolls 该裂罅已经循环过的次数（未揭秘时为 0）
     * @param locks 当前锁定的词条数（0..3）
     * @return 本次循环应扣除的赤毒
     */
    public static int cost(int rolls, int locks) {
        int base = TaczCuriosConfig.COMMON.rivenCostBase.get();
        int increment = TaczCuriosConfig.COMMON.rivenCostIncrement.get();
        int maxIncrements = Math.max(0, TaczCuriosConfig.COMMON.rivenCostMaxIncrements.get());
        int cap = Math.max(1, TaczCuriosConfig.COMMON.rivenCostCap.get());
        int steps = Math.max(0, Math.min(rolls, maxIncrements));
        long x = Math.max(0L, Math.min((long) cap, (long) base + (long) increment * steps));
        // 锁定数最多 3，钳制后左移不会溢出。
        int effectiveLocks = Math.max(0, Math.min(locks, 3));
        return (int) Math.min(Integer.MAX_VALUE, x << effectiveLocks);
    }

    /** 配置允许同时锁定的词条数，读取时钳制到 [1,3]。 */
    public static int maxLocks() {
        return Math.max(1, Math.min(3, TaczCuriosConfig.COMMON.rivenMaxLocks.get()));
    }
}
