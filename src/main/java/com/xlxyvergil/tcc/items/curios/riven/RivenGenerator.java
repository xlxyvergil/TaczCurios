package com.xlxyvergil.tcc.items.curios.riven;

import com.xlxyvergil.tcc.config.TaczCuriosConfig;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 裂罅生成与刷新。
 *
 * <p>掷点分三步：先定词条数与哪一格是红（至多一条，几率可配），
 * 再掷这条红本身得到「红到多狠」的 severity，最后按 severity 在词条配置区间里
 * 取一段宽度只占 {@code 1 - 0.10 × 条数} 的连续窗口——红越狠，窗口越贴好的一端。
 */
public final class RivenGenerator {

    /** 每多一条词条，可落窗口再收窄 10%：2/3/4 条分别取到配置区间的 80/70/60%。 */
    private static final double WINDOW_SHRINK_PER_AFFIX = 0.10D;
    /** 窗口顶端固定让出的余量：红到顶也只会落在配置区间的 96% 处，压住顶级值的出率。 */
    private static final double TOP_GAP = 0.04D;

    /** 锁定词条里已有的极好绿越多，新掷的词条整体越往回退。 */
    private static final double GREEN_PULL = 0.30D;    private static final int MIN_AFFIXES = 2;
    private static final int MAX_AFFIXES = 4;

    private RivenGenerator() {
    }

    /** 在已识别为裂罅的 stack 上生成完整词条。 */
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
        int negativeIndex = rollNegativeIndex(count, random);

        List<RivenAffix> affixes = new ArrayList<>(Collections.nCopies(count, (RivenAffix) null));
        Set<String> used = new HashSet<>();
        double severity = 0.0D;

        // 红先掷：它的质量就是 severity，后面的绿按 severity 决定窗口位置。
        if (negativeIndex >= 0) {
            RivenAffixDef redDef = pick(defs, true, used, random);
            if (redDef == null) {
                return false;
            }
            used.add(redDef.id());
            severity = random.nextDouble();
            affixes.set(negativeIndex, redAffix(redDef, severity, type));
        }

        RivenLayout layout = RivenLayout.of(count, negativeIndex);
        for (int i = 0; i < count; i++) {
            if (i == negativeIndex) {
                continue;
            }
            RivenAffixDef def = pick(defs, false, used, random);
            if (def == null) {
                return false;
            }
            used.add(def.id());
            affixes.set(i, greenAffix(def, count, severity, 0.0D, type, random));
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
     * 锁定词条里已有红时不再产新红，直接用它反算 severity。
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
        for (int i = 0; i < oldCount; i++) {
            if (old.isLocked(i)) {
                maxLocked = i;
            }
        }
        int minCount = Math.max(MIN_AFFIXES, Math.max(lockedCount, maxLocked + 1));
        if (minCount > MAX_AFFIXES || defs.size() < minCount) {
            return false;
        }
        int count = Math.min(RivenLayout.rollCount(minCount, random), defs.size());

        // 锁定的红优先占掉本次唯一的红名额。
        int lockedHarmful = -1;
        for (int i = 0; i < Math.min(oldCount, count); i++) {
            if (old.isLocked(i) && !old.isBeneficial(i)) {
                lockedHarmful = i;
                break;
            }
        }
        List<Integer> freeSlots = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            if (i >= oldCount || !old.isLocked(i)) {
                freeSlots.add(i);
            }
        }
        int negativeIndex = lockedHarmful;
        if (negativeIndex < 0 && !freeSlots.isEmpty()) {
            int picked = rollNegativeIndex(freeSlots.size(), random);
            if (picked >= 0) {
                negativeIndex = freeSlots.get(picked);
            }
        }
        RivenLayout layout = RivenLayout.of(count, negativeIndex);

        double severity = 0.0D;
        if (lockedHarmful >= 0) {
            severity = harmfulSeverity(defs, old.affixes().get(lockedHarmful));
        } else if (negativeIndex >= 0) {
            severity = random.nextDouble();
        }

        Set<String> used = new HashSet<>();
        for (int i = 0; i < Math.min(oldCount, count); i++) {
            if (old.isLocked(i)) {
                used.add(old.affixes().get(i).id());
            }
        }

        double greenFactor = lockedGreenQuality(defs, old, count);

        List<RivenAffix> result = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            if (i < oldCount && old.isLocked(i)) {
                result.add(old.affixes().get(i));
                continue;
            }
            boolean harmful = layout.isNegativeSlot(i);
            RivenAffixDef def = pick(defs, harmful, used, random);
            if (def == null) {
                return false;
            }
            used.add(def.id());
            result.add(harmful
                    ? redAffix(def, severity, old.type())
                    : greenAffix(def, count, severity, greenFactor, old.type(), random));
        }

        RivenData data = new RivenData(old.type(), old.poolId(), layout, result,
                old.rolls() + 1, old.lockMask());
        data.write(stack);
        return true;
    }

    /**
     * 逐条判定是不是红，命中第一条就停（一张裂罅至多一条红）。
     *
     * @return 红的下标；全绿返回 -1
     */
    private static int rollNegativeIndex(int count, RandomSource random) {
        double chance = TaczCuriosConfig.COMMON.rivenNegativeChance.get();
        for (int i = 0; i < count; i++) {
            if (random.nextDouble() < chance) {
                return i;
            }
        }
        return -1;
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
     * 掷一条红：在「刚过 0」到配置区间最差那端之间取数。
     *
     * @param u 0 表示几乎没代价，1 表示顶到最差的一端；同一张裂罅里它也是 severity
     */
    private static RivenAffix redAffix(RivenAffixDef def, double u, RivenType type) {
        double lo = def.rangeMin();
        double hi = def.rangeMax();
        double weakEnd = clamp(0.0D, lo, hi);
        double badEnd = def.isNegativeSign() ? hi : lo;
        double value = weakEnd + (badEnd - weakEnd) * clamp(u, 0.0D, 1.0D);
        return build(def, clamp(value, lo, hi), type);
    }

    /**
     * 掷一条绿：在配置区间的好侧取一段长度 {@code 1 - 0.10 × 条数} 的连续窗口，
     * 窗口起点由 severity 决定，红越狠越贴好的一端。
     */
    private static RivenAffix greenAffix(RivenAffixDef def, int count, double severity,
                                         double greenFactor, RivenType type,
                                         RandomSource random) {
        double lo = def.rangeMin();
        double hi = def.rangeMax();
        double weakEnd = clamp(0.0D, lo, hi);
        double goodEnd = def.isNegativeSign() ? lo : hi;
        double span = Math.abs(goodEnd - weakEnd);
        double slack = clamp(WINDOW_SHRINK_PER_AFFIX * count, 0.0D, 0.9D);
        double pull = 1.0D - GREEN_PULL * clamp(greenFactor, 0.0D, 1.0D);
        double width = span * (1.0D - slack - TOP_GAP) * pull;
        double offset = span * slack * clamp(severity, 0.0D, 1.0D) * pull;
        double value = weakEnd + Math.signum(goodEnd - weakEnd) * (offset + random.nextDouble() * width);
        return build(def, clamp(value, lo, hi), type);
    }

    private static RivenAffix build(RivenAffixDef def, double value, RivenType type) {
        String attr = def.attrFor(type);
        if (attr == null) {
            attr = def.attr();
        }
        return new RivenAffix(def.id(), attr == null ? "minecraft:generic.max_health" : attr,
                value, value < 0.0D, def.compute(), def.sign());
    }

    /**
     * 把一条已经固化的红反算成 severity：{@code |value| / 区间坏侧长度}。
     * 词条定义在当前池里找不到（数据包被改过）时按 0 处理。
     */
    private static double harmfulSeverity(List<RivenAffixDef> defs, RivenAffix affix) {
        RivenAffixDef def = findDef(defs, affix.id());
        if (def == null) {
            return 0.0D;
        }
        double magnitude = def.isNegativeSign() ? Math.abs(def.rangeMax()) : Math.abs(def.rangeMin());
        if (magnitude <= 1.0E-9D) {
            return 0.0D;
        }
        return clamp(Math.abs(affix.value()) / magnitude, 0.0D, 1.0D);
    }

    @Nullable

    /**
     * 锁定词条里已有益的绿有多接近极好，取平均；没有锁定的绿返回 0。
     */
    private static double lockedGreenQuality(List<RivenAffixDef> defs, RivenData old, int count) {
        double sum = 0.0D;
        int found = 0;
        int size = Math.min(old.affixes().size(), count);
        for (int i = 0; i < size; i++) {
            if (!old.isLocked(i) || !old.isBeneficial(i)) {
                continue;
            }
            RivenAffix affix = old.affixes().get(i);
            RivenAffixDef def = findDef(defs, affix.id());
            if (def != null) {
                sum += greenQuality(def, affix);
                found++;
            }
        }
        return found == 0 ? 0.0D : sum / found;
    }

    /**
     * 一条绿的数值离好的一端有多近，0 是贴着 0 的最差，1 是顶格。
     */
    private static double greenQuality(RivenAffixDef def, RivenAffix affix) {
        double low = Math.min(def.rangeMin(), def.rangeMax());
        double high = Math.max(def.rangeMin(), def.rangeMax());
        double weakEnd = clamp(0.0D, low, high);
        double goodEnd = def.isNegativeSign() ? low : high;
        double span = Math.abs(goodEnd - weakEnd);
        if (span < 1.0E-9D) {
            return 0.0D;
        }
        return clamp(Math.abs(affix.value() - weakEnd) / span, 0.0D, 1.0D);
    }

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
