package com.xlxyvergil.tcc.items.curios.riven;

import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 裂隙生成与刷新。
 *
 * <p>0 级数值走「窗口落点」模型：词条数 N 决定窗口宽度
 * {@code w(N) = 0.10 + 0.25 * (N - 2)}，先抽窗口上沿 {@code y ∈ [w, 1]}，
 * 再在下沿 {@code x = y - w} 与上沿之间取 {@code v}，最后按词条的 {@code sign}
 * 乘目标方向端点。负面不削弱后续槽的窗口，而是通过 {@code severity}（负面自身的 v）
 * 提高其后槽的「靠边」概率；负面之前的槽不受影响。
 */
public final class RivenGenerator {

    private static final double WINDOW_BASE = 0.10D;
    private static final double WINDOW_STEP = 0.25D;
    /** 带一条负面的概率（全局至多一条）。 */
    private static final double NEGATIVE_CHANCE = 0.30D;
    private static final int MIN_AFFIXES = 2;
    private static final int MAX_AFFIXES = 4;

    private RivenGenerator() {
    }

    /** 在已识别为裂隙的 stack 上生成完整词条。 */
    public static boolean generate(ItemStack stack, RandomSource random) {
        RivenType type = RivenPoolManager.rollType(random);
        if (type == null) {
            return false;
        }
        RivenPool pool = RivenPoolManager.poolFor(type);
        if (pool == null) {
            return false;
        }
        List<RivenAffixDef> defs = pool.affixesFor(type);
        if (defs.size() < MIN_AFFIXES) {
            return false;
        }

        // 词条数先按 35/35/30 抽，池子不够时退到能凑满的最大条数。
        int count = Math.min(RivenLayout.rollCount(random), defs.size());
        int negativeIndex = random.nextDouble() < NEGATIVE_CHANCE ? random.nextInt(count) : -1;
        RivenLayout layout = RivenLayout.of(count, negativeIndex);

        List<RivenAffix> affixes = new ArrayList<>();
        Set<String> used = new HashSet<>();
        // 负面之前的槽 severity=0；负面之后的槽吃负面自身的 v。
        double severity = 0.0D;
        for (int i = 0; i < count; i++) {
            boolean negativeSlot = layout.isNegativeSlot(i);
            RivenAffixDef def = pick(defs, negativeSlot, used, random);
            if (def == null) {
                return false;
            }
            used.add(def.id());
            double normalized = rollNormalized(count, severity, negativeSlot, random);
            affixes.add(rollAffix(def, normalized, negativeSlot, type));
            if (negativeSlot) {
                severity = normalized;
            }
        }

        RivenData data = new RivenData(type, pool.id(), layout, affixes, 0, 0);
        data.write(stack);
        return true;
    }

    /**
     * 刷新：保留已锁定词条与它们的位置，未锁定槽重抽；词条数可以变成 2/3/4。
     *
     * <p>锁定数达到当前词条数时直接返回 false（不写 NBT；调用方负责退费）。
     * 新条数下界是 {@code max(2, 锁定数, 最大锁定下标 + 1)}，保证锁定词条不被挤掉。
     * 锁定词条里已有负面时不再产新负面；否则按 30% 概率在未锁定下标里重新选负面位置。
     */
    public static boolean reroll(ItemStack stack, RandomSource random) {
        RivenData old = RivenData.from(stack);
        if (old == null) {
            return false;
        }
        int oldCount = old.affixes().size();
        int lockedCount = old.lockCount();
        if (lockedCount >= oldCount) {
            return false;
        }

        RivenPool pool = RivenPoolManager.byId(old.poolId());
        if (pool == null) {
            pool = RivenPoolManager.poolFor(old.type());
        }
        if (pool == null) {
            return false;
        }
        List<RivenAffixDef> defs = pool.affixesFor(old.type());

        int maxLocked = -1;
        int lockedNegative = -1;
        for (int i = 0; i < oldCount; i++) {
            if (!old.isLocked(i)) {
                continue;
            }
            maxLocked = i;
            if (old.layout().isNegativeSlot(i)) {
                lockedNegative = i;
            }
        }
        int minCount = Math.max(MIN_AFFIXES, Math.max(lockedCount, maxLocked + 1));
        if (minCount > MAX_AFFIXES || defs.size() < minCount) {
            return false;
        }
        int count = Math.min(RivenLayout.rollCount(minCount, random), defs.size());

        int negativeIndex = lockedNegative;
        if (negativeIndex < 0 && random.nextDouble() < NEGATIVE_CHANCE) {
            List<Integer> freeSlots = new ArrayList<>();
            for (int i = 0; i < count; i++) {
                if (!old.isLocked(i)) {
                    freeSlots.add(i);
                }
            }
            if (!freeSlots.isEmpty()) {
                negativeIndex = freeSlots.get(random.nextInt(freeSlots.size()));
            }
        }
        RivenLayout layout = RivenLayout.of(count, negativeIndex);

        Set<String> used = new HashSet<>();
        for (int i = 0; i < oldCount; i++) {
            if (!old.isLocked(i)) {
                continue;
            }
            RivenAffix locked = old.affixes().get(i);
            used.add(locked.id());
        }

        // severity 只在走过负面槽之后才生效；锁定负面走到它时用存档里固化的值反算。
        double severity = 0.0D;
        List<RivenAffix> result = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            boolean negativeSlot = layout.isNegativeSlot(i);
            if (i < oldCount && old.isLocked(i)) {
                result.add(old.affixes().get(i));
                if (negativeSlot) {
                    severity = normalizedHarmfulValue(defs, old.affixes().get(i));
                }
                continue;
            }
            RivenAffixDef def = pick(defs, negativeSlot, used, random);
            if (def == null) {
                return false;
            }
            used.add(def.id());
            double normalized = rollNormalized(count, severity, negativeSlot, random);
            result.add(rollAffix(def, normalized, negativeSlot, old.type()));
            if (negativeSlot) {
                severity = normalized;
            }
        }

        RivenData data = new RivenData(old.type(), old.poolId(), layout, result,
                old.rolls() + 1, old.lockMask());
        data.write(stack);
        return true;
    }

    /**
     * 抽一条本次 roll 还没用过的词条。
     *
     * <p>负向槽优先只从能产生「有害」数值的词条里抽
     * （{@code positive} 且 {@code rangeMin < 0}）；池里没有可用候选时退回全体，
     * 保证老池子 / 极端数据包也能生成。
     */
    @Nullable
    private static RivenAffixDef pick(List<RivenAffixDef> defs, boolean negativeSlot,
                                      Set<String> used, RandomSource random) {
        if (negativeSlot) {
            RivenAffixDef harmful = pickWeighted(defs, used, true, random);
            if (harmful != null) {
                return harmful;
            }
        }
        return pickWeighted(defs, used, false, random);
    }

    @Nullable
    private static RivenAffixDef pickWeighted(List<RivenAffixDef> defs, Set<String> used,
                                              boolean harmfulOnly, RandomSource random) {
        List<RivenAffixDef> candidates = new ArrayList<>();
        double total = 0.0D;
        for (RivenAffixDef def : defs) {
            if (used.contains(def.id())) {
                continue;
            }
            if (harmfulOnly && !def.canBeHarmful()) {
                continue;
            }
            double weight = def.weight();
            if (weight <= 0.0D) {
                continue;
            }
            candidates.add(def);
            total += weight;
        }
        if (candidates.isEmpty() || total <= 0.0D) {
            return null;
        }
        double roll = random.nextDouble() * total;
        for (RivenAffixDef candidate : candidates) {
            roll -= candidate.weight();
            if (roll <= 0.0D) {
                return candidate;
            }
        }
        return candidates.get(candidates.size() - 1);
    }

    /**
     * 窗口落点：返回归一化值 {@code v ∈ [0, 1]}。
     *
     * <p>{@code pEdge} 控制「靠边」分支的概率；落进靠边分支时
     * {@code t = rand^0.15} 把质量压向 1（词条的增长端），否则聚在中间。
     * 负面槽单独用固定的 0.35，不参与下面的公式。
     */
    private static double rollNormalized(int count, double severity, boolean negativeSlot,
                                         RandomSource random) {
        double width = WINDOW_BASE + WINDOW_STEP * (count - 2);
        // 负面槽专用：固定 0.35。若套用下面的公式，2 条裂罅的负面几乎必满。
        // 0.90：基础偏置；-0.15：每多一条词条降一档；+0.30：负面强度补偿（只作用于其后的槽）。
        double pEdge = negativeSlot
                ? 0.35D
                : Math.max(0.05D, Math.min(0.98D,
                        0.90D - 0.15D * (count - 2) + 0.30D * severity));
        double t;
        if (random.nextDouble() < pEdge) {
            // 边缘分支：pow 0.15 把 U(0,1) 拉伸向 1，中位数约 0.90。
            t = Math.pow(random.nextDouble(), 0.15D);
        } else {
            // 中间分支：0.20..0.80，均值 0.5。
            t = 0.5D + (random.nextDouble() - 0.5D) * 0.6D;
        }
        double y = width + t * (1.0D - width);
        double x = y - width;
        double roll = x + random.nextDouble() * (y - x);
        return clamp(roll, 0.0D, 1.0D);
    }

    /**
     * 掷一条词条的实际值。
     *
     * <p>方向：负向槽固定取 {@code rangeMin}（必须有害）；正常槽按词条的
     * {@code sign} 取 {@code range} 的正半边，negative 词条则按 {@code rangeMax → rangeMin}
     * 线性映射（低品质时会出现轻微负收益）。
     * 幅度：目标端点的绝对值 × v，最后钳在 range 内。
     */
    private static RivenAffix rollAffix(RivenAffixDef def, double normalized, boolean negativeSlot,
                                        RivenType type) {
        double v = clamp(normalized, 0.0D, 1.0D);
        double value;
        if (negativeSlot) {
            value = def.rangeMin() * v;
        } else if (def.isNegativeSign()) {
            // negative 词条：v=1 取 rangeMin（最有益），v=0 取 rangeMax（轻微负收益）
            value = def.rangeMax() + v * (def.rangeMin() - def.rangeMax());
        } else {
            value = def.rangeMax() * v;
        }
        value = Math.max(def.rangeMin(), Math.min(value, def.rangeMax()));

        String attr = def.attrFor(type);
        if (attr == null) {
            attr = def.attr();
        }
        return new RivenAffix(def.id(), attr == null ? "minecraft:generic.max_health" : attr,
                value, value < 0.0D, def.compute(), def.sign());
    }

    /**
     * 把一条已经固化的负面词条反算成归一化值：{@code |value| / |rangeMin|}。
     * 负面槽（以及 negative 词条）的幅度都对齐 {@code rangeMin}。
     * 词条定义在当前池里找不到（数据包被改过）时按 0 处理。
     */
    private static double normalizedHarmfulValue(List<RivenAffixDef> defs, RivenAffix affix) {
        RivenAffixDef def = findDef(defs, affix.id());
        if (def == null) {
            return 0.0D;
        }
        double magnitude = Math.abs(def.rangeMin());
        if (magnitude <= 1.0E-9D) {
            return 0.0D;
        }
        return clamp(Math.abs(affix.value()) / magnitude, 0.0D, 1.0D);
    }

    @Nullable
    private static RivenAffixDef findDef(List<RivenAffixDef> defs, String id) {
        for (RivenAffixDef def : defs) {
            if (def.id().equals(id)) {
                return def;
            }
        }
        return null;
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(value, max));
    }
}
