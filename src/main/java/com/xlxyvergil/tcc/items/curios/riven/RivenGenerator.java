package com.xlxyvergil.tcc.items.curios.riven;

import com.xlxyvergil.tcc.config.TaczCuriosConfig;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 裂罅生成与刷新。
 *
 * <p>掷点先掷这张裂罅的<b>质量基数</b> {@code a}，再给每条词条掷自己的<b>质量落点</b> {@code D}，
 * 最后按 {@code t = (D - 0.11) / 0.89} 在词条自己的 {@code buff} / {@code debuff} 区间里插值：
 *
 * <pre>
 * a    = 0.1 + 0.1 × nextInt(10) + chanceOf(count)      // 0.1+P … 1.0+P，整张裂罅掷一次
 * b    = 有红 ? 0.2 : 0.1                               // 红条先付掉一半质量
 * c    = 0.1 + 0.4 × nextInt(20) / 19                   // 每条词条独立掷，0.1000 … 0.5000
 * e    = 有红 ? band(bucket(t_red)) : 0                 // 这张裂罅的红有多狠
 * f    = 有锁绿 ? band(bucket(mean(t_lockedGreens))) : 0 // 已锁绿条的均值量化
 * D    = clamp(a×b + e/2 - f/2 + c, 0.11, 1.0)          // 只 clamp，不归一化
 * t    = (D - 0.11) / 0.89                              // t ∈ [0, 1]
 * 幅度  = 区间弱端 + 区间跨度 × t
 * Y    = 绿 ? +幅度 : -幅度
 * X    = sign 为 negative ? -Y : Y                      // sign 只在最后一步折进方向
 * </pre>
 *
 * <p>{@code band(k) = 0.1 + 0.4 × k / 9}（k = 0..9），{@code bucket(t) = round(clamp01(t) × 9)}：
 * 红与已锁绿的质量都先量化成 10 档再参与计算。
 *
 * <p>红条永远先掷——绿条要拿它的 {@code e}；红条自己不吃自己的 {@code e}，只吃已锁绿的 {@code f}。
 * {@code e} 与 {@code f} 缺省都是 {@code 0.0}。
 *
 * <p>刷新时<b>已锁定的槽位完全跳过掷点</b>：不掷属性、不掷数值、也不掷 {@code c}，
 * 只把它已经固化的质量折算成 {@code e}（锁红）或 {@code f}（锁绿）参与加权。
 */
public final class RivenGenerator {

    /** 质量落点 D 的下界：最差的一档也要留一点数值。 */
    private static final double LANDING_MIN = 0.11D;
    /** 质量落点 D 的窗口 {@code [0.11, 1.0]} 的跨度，用来把 D 折算成 t。 */
    private static final double LANDING_SPAN = 0.89D;
    /** {@code a} 的步数：{@code 0.1 + 0.1 × nextInt(10)} 共 10 档。 */
    private static final int A_STEPS = 10;
    /** {@code c} 的步数：{@code 0.1 + 0.4 × nextInt(20) / 19} 共 20 档，两端都取得到。 */
    private static final int C_STEPS = 20;
    /** 质量量化成 10 档（0..9），所以分母是 9。 */
    private static final int BUCKET_STEPS = 9;
    /** 有红条时 {@code b} 取这个值：红条先付掉一部分质量。 */
    private static final double B_ON = 0.2D;
    /** 没有红条时 {@code b} 取这个值。 */
    private static final double B_OFF = 0.1D;
    /** D 落进下窄带（{@code ≤ 0.10}）时进入跳极值判定。 */
    private static final double EXTREME_LOW = 0.10D;
    /** D 落进上窄带（{@code ≥ 0.91}）时进入跳极值判定。 */
    private static final double EXTREME_HIGH = 0.91D;
    /** 跳极值判定的成功率：独立掷一个 {@code [0, 1)}，大于 0.5 才把 D 推到 0 或 1。 */
    private static final double EXTREME_SNAP = 0.5D;

    private static final int MIN_AFFIXES = 2;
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

        // 词条数先按 45/35/20 抽，池子不够时退到能凑满的最大条数。
        int count = Math.min(RivenLayout.rollCount(random), defs.size());
        // 质量基数每张裂罅掷一次，之后再定红槽位置。
        double a = rollA(count, random);
        int negativeIndex = rollNegativeIndex(count, random);
        double b = negativeIndex >= 0 ? B_ON : B_OFF;

        Set<String> used = new HashSet<>();
        RivenAffix redAffix = null;
        double e = 0.0D;
        // 红先掷：它的落点反过来定出 e，后面的绿条都吃这个 e。
        if (negativeIndex >= 0) {
            RivenAffixDef redDef = pick(defs, used, random);
            if (redDef == null) {
                // 池里抽不到红词条（正常数据包不会发生）：这一槽按绿条处理，b 也回到无红档位。
                negativeIndex = -1;
                b = B_OFF;
            } else {
                used.add(redDef.id());
                redAffix = redAffix(redDef, a, b, 0.0D, type, random);
                e = band(bucket(harmfulSeverity(defs, redAffix)));
            }
        }

        List<RivenAffix> affixes = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            if (i == negativeIndex) {
                affixes.add(redAffix);
                continue;
            }
            RivenAffixDef def = pick(defs, used, random);
            if (def == null) {
                return false;
            }
            used.add(def.id());
            affixes.add(greenAffix(def, a, b, e, 0.0D, type, random));
        }

        RivenData data = new RivenData(type, pool.id(), RivenLayout.of(count, negativeIndex), affixes, 0, 0);
        data.write(stack);
        return true;
    }

    /**
     * 刷新：保留已锁定词条与它们的位置，未锁定槽重抽；词条数可以变成 2/3/4。
     *
     * <p>锁定数达到当前词条数时直接返回 false（不写 NBT；调用方负责退费）。
     * 新条数下界是 {@code max(2, 锁定数, 最大锁定下标 + 1)}，保证锁定词条不被挤掉。
     * 锁定词条里已有红时不再产新红，直接用它反算 {@code e}；已锁绿只贡献 {@code f}，
     * 两者本身一条都不重掷。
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
        double a = rollA(count, random);

        // 已锁绿：只把它们的均值折算成 f，不重掷。没有锁绿时 f = 0。
        double lockedGreen = lockedGreenQuality(defs, old, count);
        double f = lockedGreen < 0.0D ? 0.0D : band(bucket(lockedGreen));

        // 锁定的红优先占掉本次唯一的红名额，并把它的狠度折算成 e。
        int lockedHarmful = -1;
        for (int i = 0; i < Math.min(oldCount, count); i++) {
            if (old.isLocked(i) && !old.isBeneficial(i)) {
                lockedHarmful = i;
                break;
            }
        }
        double e = lockedHarmful < 0
                ? 0.0D
                : band(bucket(harmfulSeverity(defs, old.affixes().get(lockedHarmful))));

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
        double b = negativeIndex >= 0 ? B_ON : B_OFF;

        // 锁定的词条先占住 id，新掷的词条不能和它们重复。
        Set<String> used = new HashSet<>();
        for (int i = 0; i < Math.min(oldCount, count); i++) {
            if (old.isLocked(i)) {
                used.add(old.affixes().get(i).id());
            }
        }

        // 红条先预掷：绿条的落点要用它的 e，最后再按布局写回。
        RivenAffix redAffix = null;
        if (negativeIndex >= 0 && lockedHarmful < 0) {
            RivenAffixDef redDef = pick(defs, used, random);
            if (redDef == null) {
                // 抽不到红（池里没有可发红的词条，或候选全被锁定词条占完）：
                // 这一槽直接当绿条处理，b 回到无红档位。
                negativeIndex = -1;
                b = B_OFF;
            } else {
                used.add(redDef.id());
                // 新红按 e = 0 掷（红条不吃自己的 e），掷完再把它自己的狠度折算成 e 给本轮的绿条。
                redAffix = redAffix(redDef, a, b, f, old.type(), random);
                e = band(bucket(harmfulSeverity(defs, redAffix)));
            }
        }

        RivenLayout layout = RivenLayout.of(count, negativeIndex);

        List<RivenAffix> result = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            if (i < oldCount && old.isLocked(i)) {
                result.add(old.affixes().get(i));
                continue;
            }
            if (i == negativeIndex) {
                result.add(redAffix);
                continue;
            }
            RivenAffixDef def = pick(defs, used, random);
            if (def == null) {
                return false;
            }
            used.add(def.id());
            result.add(greenAffix(def, a, b, e, f, old.type(), random));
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

    /** 质量基数 {@code a}：{@code 0.1 + 0.1 × nextInt(10) + chanceOf(count)}，每次掷点掷一次。 */
    private static double rollA(int count, RandomSource random) {
        return 0.1D + 0.1D * random.nextInt(A_STEPS) + RivenLayout.chanceOf(count);
    }

    /** 单条词条的抖动 {@code c}：20 档，{@code 0.1000 … 0.5000}，两端都取得到。 */
    private static double rollC(RandomSource random) {
        return 0.1D + 0.4D * random.nextInt(C_STEPS) / (double) (C_STEPS - 1);
    }

    /** 把 0..9 的档位映射回 {@code 0.1 … 0.5} 的幅度。 */
    private static double band(int k) {
        return 0.1D + 0.4D * k / (double) BUCKET_STEPS;
    }

    /** 把 {@code [0, 1]} 的质量 t 四舍五入量化成 0..9 的档位。 */
    private static int bucket(double t) {
        return (int) Math.round(clamp01(t) * BUCKET_STEPS);
    }

    /** 质量落点 {@code D}：只做 clamp，不做归一化（数学上限到不了 1.0 也照实保留）。 */
    private static double landing(double a, double b, double e, double f, double c) {
        return clamp(a * b + e * 0.5D - f * 0.5D + c, LANDING_MIN, 1.0D);
    }

    /** 由落点 {@code D} 反算质量档位 {@code t}；跳极值时 D 会到 0 或 1，这里夹回 {@code [0, 1]}。 */
    private static double toT(double d) {
        return clamp01((d - LANDING_MIN) / LANDING_SPAN);
    }

    /**
     * 跳极值判定：D 落在 {@code [0.05, 0.10]} 或 {@code [0.91, 0.95]} 两个窄带里时，
     * 独立掷一个随机数，大于 0.5 就把 D 直接推到绝对极值（0 或 1），否则原样返回。
     *
     * <p>必须<b>在换算 t 之前</b>调用：红条的 D 决定它的 t，而 t 又决定给绿条用的 {@code e}，
     * 顺序错了绿条会按没跳之前的红来算。
     */
    private static double snapToExtreme(double d, RandomSource random) {
        if (d > EXTREME_LOW && d < EXTREME_HIGH) {
            return d;
        }
        if (random.nextDouble() > EXTREME_SNAP) {
            return d >= EXTREME_HIGH ? 1.0D : 0.0D;
        }
        return d;
    }

    /** 抽一条本次 roll 还没用过的词条：红槽绿槽候选集相同，区别只在后面取哪一段区间。 */
    @Nullable
    private static RivenAffixDef pick(List<RivenAffixDef> defs, Set<String> used, RandomSource random) {
        return pickWeighted(defs, used, random);
    }

    /**
     * 按 {@code chance} 加权抽一条本次 roll 还没用过的词条。
     */
    @Nullable
    private static RivenAffixDef pickWeighted(List<RivenAffixDef> defs, Set<String> used,
                                              RandomSource random) {
        List<RivenAffixDef> candidates = new ArrayList<>();
        double total = 0.0D;
        for (RivenAffixDef def : defs) {
            if (used.contains(def.id())) {
                continue;
            }
            double chance = def.chance();
            if (chance <= 0.0D) {
                continue;
            }
            candidates.add(def);
            total += chance;
        }
        if (candidates.isEmpty() || total <= 0.0D) {
            return null;
        }
        double roll = random.nextDouble() * total;
        for (RivenAffixDef candidate : candidates) {
            roll -= candidate.chance();
            if (roll <= 0.0D) {
                return candidate;
            }
        }
        return candidates.get(candidates.size() - 1);
    }

    /**
     * 掷一条绿：自己掷 {@code c}，落点 {@code D = clamp(a×b + e/2 - f/2 + c)}，两端窄带里再掷一次跳极值，
     * 最后按 {@code t = (D - 0.11) / 0.89} 在 {@code buff} 区间里插值。
     *
     * @return 按 {@code sign} 折好方向的 X；{@code Y}（幅度）恒为正
     */
    private static RivenAffix greenAffix(RivenAffixDef def, double a, double b, double e, double f,
                                         RivenType type, RandomSource random) {
        double c = rollC(random);
        double d = snapToExtreme(landing(a, b, e, f, c), random);
        double t = toT(d);
        double magnitude = def.buffMin() + def.buffSpan() * t;
        return build(def, def.isNegativeSign() ? -magnitude : magnitude, true, type);
    }

    /**
     * 掷一条红：自己掷 {@code c}，落点里<b>不含 e</b>（红条不该吃自己的 e），只用已锁绿的 {@code f}；
     * 同样会做跳极值判定，且必须在反算 {@code e} 之前完成。
     * 幅度取负（{@code Y = -幅度}），再按 {@code sign} 折方向。
     */
    private static RivenAffix redAffix(RivenAffixDef def, double a, double b, double f,
                                       RivenType type, RandomSource random) {
        double c = rollC(random);
        double d = snapToExtreme(landing(a, b, 0.0D, f, c), random);
        double t = toT(d);
        double magnitude = def.debuffMin() + def.debuffSpan() * t;
        // 红的 Y 恒为负幅度：positive 输出 -幅度，negative（越小越好，如后坐力）输出 +幅度。
        return build(def, def.isNegativeSign() ? magnitude : -magnitude, false, type);
    }

    private static RivenAffix build(RivenAffixDef def, double value, boolean beneficial, RivenType type) {
        String attr = def.attrFor(type);
        if (attr == null) {
            attr = def.attr();
        }
        return new RivenAffix(def.id(), attr == null ? "minecraft:generic.max_health" : attr,
                value, beneficial, def.compute());
    }

    /**
     * 把一条已经固化的红反算成质量档位 {@code t}：{@code (|value| - 轻端) / 幅度跨度}。
     * 词条定义在当前池里找不到（数据包被改过）时按 0 处理。
     */
    private static double harmfulSeverity(List<RivenAffixDef> defs, RivenAffix affix) {
        RivenAffixDef def = findDef(defs, affix.id());
        if (def == null) {
            return 0.0D;
        }
        double span = def.debuffSpan();
        if (span < 1.0E-9D) {
            return 0.0D;
        }
        return clamp01((Math.abs(affix.value()) - def.debuffMin()) / span);
    }

    /**
     * 锁定词条里已有的绿条平均质量 {@code t}；没有锁定的绿条时返回 {@code -1}（调用方据此把 f 置 0）。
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
        return found == 0 ? -1.0D : sum / found;
    }

    /**
     * 一条绿的数值离强端有多近：{@code (|value| - 弱端) / 幅度跨度}，0 是贴着弱端，1 是顶格。
     */
    private static double greenQuality(RivenAffixDef def, RivenAffix affix) {
        double span = def.buffSpan();
        if (span < 1.0E-9D) {
            return 0.0D;
        }
        return clamp01((Math.abs(affix.value()) - def.buffMin()) / span);
    }

    private static RivenAffixDef findDef(List<RivenAffixDef> defs, String id) {
        for (RivenAffixDef def : defs) {
            if (def.id().equals(id)) {
                return def;
            }
        }
        return null;
    }

    private static double clamp01(double value) {
        return clamp(value, 0.0D, 1.0D);
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(value, max));
    }
}
