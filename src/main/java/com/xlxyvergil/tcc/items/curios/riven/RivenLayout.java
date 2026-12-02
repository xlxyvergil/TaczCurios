package com.xlxyvergil.tcc.items.curios.riven;

import net.minecraft.util.RandomSource;

import javax.annotation.Nullable;
import java.util.List;

/**
 * 词条布局：词条数量 2/3/4 与「是否带一条负面」。
 *
 * <p>数值强度不再由布局系数决定：窗口宽度只跟词条数量有关（{@code w(N)}），
 * 负面只通过 severity 影响其后的槽。布局只回答三件事：几条、有没有负面、负面在第几槽。
 * 负面下标与布局一起写入 NBT（{@link RivenData#KEY_NEG}），
 * {@code tcc_riven_layout} 本身仍是 {@code "N_H"} 形式（H=1 表示带负面）。
 */
public final class RivenLayout {

    public static final RivenLayout C2N0 = new RivenLayout(2, false, -1);
    public static final RivenLayout C3N0 = new RivenLayout(3, false, -1);
    public static final RivenLayout C4N0 = new RivenLayout(4, false, -1);
    public static final RivenLayout C2N1 = new RivenLayout(2, true, 1);
    public static final RivenLayout C3N1 = new RivenLayout(3, true, 2);
    public static final RivenLayout C4N1 = new RivenLayout(4, true, 3);

    private static final RivenLayout[] VALUES = {C2N0, C3N0, C4N0, C2N1, C3N1, C4N1};
    private static final int MIN_COUNT = 2;
    private static final int MAX_COUNT = 4;
    /** 词条数量权重：2 条 35、3 条 35、4 条 30。 */
    private static final int[] COUNT_WEIGHTS = {35, 35, 30};

    private final int count;
    private final boolean hasNegative;
    private final int negativeIndex;

    private RivenLayout(int count, boolean hasNegative, int negativeIndex) {
        this.count = count;
        this.hasNegative = hasNegative;
        this.negativeIndex = hasNegative ? negativeIndex : -1;
    }

    /** 抽词条数量：2/3/4 分别 35/35/30。 */
    public static int rollCount(RandomSource random) {
        return rollCount(MIN_COUNT, random);
    }

    /**
     * 在 {@code [minCount, 4]} 内按 35/35/30 重新归一化后抽词条数量。
     * 供刷新时排除不可行的条数使用。
     */
    public static int rollCount(int minCount, RandomSource random) {
        int low = Math.max(MIN_COUNT, Math.min(minCount, MAX_COUNT));
        int total = 0;
        for (int count = low; count <= MAX_COUNT; count++) {
            total += COUNT_WEIGHTS[count - MIN_COUNT];
        }
        int roll = random.nextInt(total);
        for (int count = low; count <= MAX_COUNT; count++) {
            roll -= COUNT_WEIGHTS[count - MIN_COUNT];
            if (roll < 0) {
                return count;
            }
        }
        return MAX_COUNT;
    }

    /**
     * 按数量与「是否带负面」取布局。带负面时负面默认落在最后一槽；
     * 生成器会用 {@link #withNegativeIndex(int)} 换成随机下标。
     */
    public static RivenLayout of(int count, boolean hasNegative) {
        int safeCount = clampCount(count);
        return hasNegative
                ? new RivenLayout(safeCount, true, safeCount - 1)
                : new RivenLayout(safeCount, false, -1);
    }

    /** 按数量与负面下标取布局；下标为负表示不带负面。 */
    public static RivenLayout of(int count, int negativeIndex) {
        int safeCount = clampCount(count);
        if (negativeIndex < 0) {
            return of(safeCount, false);
        }
        return new RivenLayout(safeCount, true, Math.min(negativeIndex, safeCount - 1));
    }

    /** 换负面下标（只对带负面的布局有效）；下标越界时钳到最后一槽。 */
    public RivenLayout withNegativeIndex(int index) {
        if (!this.hasNegative) {
            return this;
        }
        if (index < 0) {
            return of(this.count, true);
        }
        int safeIndex = Math.min(index, this.count - 1);
        return safeIndex == this.negativeIndex ? this : new RivenLayout(this.count, true, safeIndex);
    }

    public String id() {
        return this.count + (this.hasNegative ? "_1" : "_0");
    }

    public int count() {
        return this.count;
    }

    /** {@link #count()} 的别名。 */
    public int size() {
        return this.count;
    }

    public boolean hasNegative() {
        return this.hasNegative;
    }

    /** 负面词条的存储下标；没有负面时返回 -1。 */
    public int negativeIndex() {
        return this.negativeIndex;
    }

    public boolean isNegativeSlot(int index) {
        return this.hasNegative && index == this.negativeIndex;
    }

    @Nullable
    public static RivenLayout byId(String id) {
        if (id == null) {
            return null;
        }
        // v4.3 及更早的存档：旧布局映射到等价的新组合（负面都在最后一槽）。
        switch (id) {
            case "pos2":
                return C2N0;
            case "pos3":
                return C3N0;
            case "pos2neg1":
                return of(3, 2);
            case "pos3neg1":
                return of(4, 3);
            default:
                break;
        }
        int underscore = id.indexOf('_');
        if (underscore <= 0 || underscore == id.length() - 1) {
            return null;
        }
        try {
            int count = Integer.parseInt(id.substring(0, underscore));
            int flag = Integer.parseInt(id.substring(underscore + 1));
            if (count < MIN_COUNT || count > MAX_COUNT) {
                return null;
            }
            return of(count, flag == 1);
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    public static List<RivenLayout> all() {
        return List.of(VALUES);
    }

    private static int clampCount(int count) {
        return Math.max(MIN_COUNT, Math.min(count, MAX_COUNT));
    }
}
