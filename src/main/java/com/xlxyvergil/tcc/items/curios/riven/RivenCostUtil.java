package com.xlxyvergil.tcc.items.curios.riven;

/**
 * 解密/刷新的赤毒消耗曲线。
 */
public final class RivenCostUtil {

    public static final int REVEAL_COST = 10;
    public static final int KUVA_CAPACITY = 3456;

    private RivenCostUtil() {
    }

    public static int cost(int rolls, int locks) {
        double raw = 20.0D * Math.pow(1.3D, rolls) * Math.pow(1.5D, locks);
        return Math.min(KUVA_CAPACITY, (int) Math.ceil(raw));
    }
}
