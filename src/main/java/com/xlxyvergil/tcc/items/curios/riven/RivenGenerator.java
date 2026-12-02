package com.xlxyvergil.tcc.items.curios.riven;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * 裂隙生成与刷新。
 */
public final class RivenGenerator {

    private RivenGenerator() {
    }

    /** 在已识别为裂隙的 stack 上生成完整词条。 */
    public static boolean generate(net.minecraft.world.item.ItemStack stack, RandomSource random) {
        RivenType type = RivenPoolManager.rollType(random);
        if (type == null) {
            return false;
        }
        RivenPool pool = RivenPoolManager.poolFor(type);
        if (pool == null) {
            return false;
        }
        List<RivenAffixDef> defs = pool.affixesFor(type);
        if (defs.size() < 3) {
            return false;
        }
        RivenLayout layout = RivenLayout.roll(random);
        while (layout.total() > defs.size()) {
            RivenLayout downgraded = layout.downgrade();
            if (downgraded == null) {
                return false;
            }
            layout = downgraded;
        }
        List<RivenAffixDef> shuffled = new ArrayList<>(defs);
        Collections.shuffle(shuffled, new Random(random.nextLong()));

        List<RivenAffix> affixes = new ArrayList<>();
        int cursor = 0;
        for (int i = 0; i < layout.positives(); i++) {
            RivenAffixDef def = shuffled.get(cursor++);
            double coefficient = layout.positiveCoefficients()[i];
            affixes.add(rollAffix(def, coefficient, false, pool, type, random));
        }
        for (int i = 0; i < layout.negatives(); i++) {
            RivenAffixDef def = shuffled.get(cursor++);
            double coefficient = layout.negativeCoefficient();
            affixes.add(rollAffix(def, coefficient, true, pool, type, random));
        }

        RivenData data = new RivenData(type, pool.id(), layout, affixes, 0, 0);
        data.write(stack);
        return true;
    }

    /** 刷新：保留类型/布局/已锁定词条，未锁定的重新抽取。 */
    public static boolean reroll(net.minecraft.world.item.ItemStack stack, RandomSource random) {
        RivenData old = RivenData.from(stack);
        if (old == null) {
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
        if (defs.size() < old.affixes().size()) {
            return false;
        }
        List<RivenAffixDef> shuffled = new ArrayList<>(defs);
        Collections.shuffle(shuffled, new Random(random.nextLong()));

        List<String> used = new ArrayList<>();
        for (int i = 0; i < old.affixes().size(); i++) {
            if (old.isLocked(i)) {
                used.add(old.affixes().get(i).id());
            }
        }

        List<RivenAffix> result = new ArrayList<>();
        int cursor = 0;
        for (int i = 0; i < old.affixes().size(); i++) {
            boolean negativeSlot = old.layout().isNegativeSlot(i);
            if (old.isLocked(i)) {
                result.add(old.affixes().get(i));
                continue;
            }
            RivenAffixDef def = null;
            while (cursor < shuffled.size()) {
                RivenAffixDef candidate = shuffled.get(cursor++);
                if (!used.contains(candidate.id())) {
                    def = candidate;
                    break;
                }
            }
            if (def == null) {
                result.add(old.affixes().get(i));
                continue;
            }
            used.add(def.id());
            double coefficient = negativeSlot
                    ? old.layout().negativeCoefficient()
                    : old.layout().positiveCoefficients()[i];
            result.add(rollAffix(def, coefficient, negativeSlot, pool, old.type(), random));
        }

        RivenData data = new RivenData(old.type(), old.poolId(), old.layout(), result,
                old.rolls() + 1, old.lockMask());
        data.write(stack);
        return true;
    }

    private static RivenAffix rollAffix(RivenAffixDef def, double layoutCoefficient, boolean negativeSlot,
                                        RivenPool pool, RivenType type, RandomSource random) {
        double cap = def.cap();
        double anchor;
        if (!Double.isNaN(def.anchor())) {
            anchor = def.anchor();
        } else if (cap > 0.0D) {
            anchor = cap / (def.weight() * 1.2375D * 1.1D);
        } else {
            // cap 缺省（<=0）时不反推 anchor，由 JSON 的 value_range 兜底
            anchor = 1.0D;
        }
        double magnitude = anchor * def.weight() * pool.valueScale()
                * Math.abs(layoutCoefficient) * (0.9D + random.nextDouble() * 0.2D);
        magnitude = Math.max(0.0D, magnitude);
        if (cap > 0.0D) {
            magnitude = Math.min(magnitude, cap);
        }

        // 正词条 = 有益，负词条 = 有害；lower_better 属性（后坐力/换弹/扩散/开镜）有益时取负值。
        // 因此只有当「负词条」与「lower_better」相反时才是减益：负词条 + lower_better 应该是 +（延长换弹）。
        boolean harmful = negativeSlot != def.lowerBetter();
        double signed = harmful ? -magnitude : magnitude;
        signed = Math.max(pool.valueRangeMin(), Math.min(signed, pool.valueRangeMax()));

        String attr = def.attrFor(type);
        if (attr == null) {
            attr = def.attr();
        }
        return new RivenAffix(def.id(), attr == null ? "minecraft:generic.max_health" : attr,
                def.operation(), signed, signed < 0.0D);
    }
}
