package com.xlxyvergil.tcc.items.curios.riven;

import net.minecraft.util.RandomSource;

import javax.annotation.Nullable;
import java.util.List;

/**
 * 词条布局：正/负词条数量与逐条系数。权重 40/30/20/10。
 */
public enum RivenLayout {
    POS2("pos2", 2, 0, new double[]{0.99D, 0.99D}),
    POS3("pos3", 3, 0, new double[]{0.75D, 0.75D, 0.75D}),
    POS2_NEG1("pos2neg1", 2, 1, new double[]{1.2375D, 1.2375D, -0.495D}),
    POS3_NEG1("pos3neg1", 3, 1, new double[]{0.9375D, 0.9375D, 0.9375D, -0.75D});

    private static final int[] WEIGHTS = {40, 30, 20, 10};
    private static final RivenLayout[] VALUES = values();

    private final String id;
    private final int positives;
    private final int negatives;
    private final double[] coefficients;

    RivenLayout(String id, int positives, int negatives, double[] coefficients) {
        this.id = id;
        this.positives = positives;
        this.negatives = negatives;
        this.coefficients = coefficients;
    }

    public String id() {
        return this.id;
    }

    public int positives() {
        return this.positives;
    }

    public int negatives() {
        return this.negatives;
    }

    public int size() {
        return this.coefficients.length;
    }

    public int total() {
        return this.coefficients.length;
    }

    public double[] positiveCoefficients() {
        return java.util.Arrays.copyOf(this.coefficients, this.positives);
    }

    public double negativeCoefficient() {
        return this.negatives > 0 ? this.coefficients[this.positives] : 0.0D;
    }

    @Nullable
    public RivenLayout downgrade() {
        return switch (this) {
            case POS3_NEG1 -> POS3;
            case POS3 -> POS2;
            case POS2_NEG1 -> POS2;
            case POS2 -> null;
        };
    }

    public double coefficient(int index) {
        return this.coefficients[index];
    }

    public boolean isNegativeSlot(int index) {
        return index >= this.positives;
    }

    @Nullable
    public static RivenLayout byId(String id) {
        for (RivenLayout layout : VALUES) {
            if (layout.id.equals(id)) {
                return layout;
            }
        }
        return null;
    }

    /** 降级到能满足可用词条数量的最大布局。 */
    @Nullable
    public static RivenLayout fit(int usableAffixes) {
        if (usableAffixes >= 4) {
            return POS3_NEG1;
        }
        if (usableAffixes >= 3) {
            return POS3;
        }
        if (usableAffixes >= 2) {
            return POS2;
        }
        return null;
    }

    public static RivenLayout roll(RandomSource random) {
        int total = 0;
        for (int weight : WEIGHTS) {
            total += weight;
        }
        int roll = random.nextInt(total);
        for (int i = 0; i < VALUES.length; i++) {
            roll -= WEIGHTS[i];
            if (roll < 0) {
                return VALUES[i];
            }
        }
        return POS2;
    }

    public static List<RivenLayout> all() {
        return List.of(VALUES);
    }
}
