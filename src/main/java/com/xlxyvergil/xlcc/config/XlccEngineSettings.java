package com.xlxyvergil.xlcc.config;

import com.xlxyvergil.xlvlib.fusion.EngineSettings;
import com.xlxyvergil.xlvlib.registry.LibRarities;
import net.minecraft.world.item.Rarity;

import javax.annotation.Nullable;
import java.util.List;

/**
 * XLCC 配置适配器：把 XLVLib 引擎的经济数值面接到 {@link XlccConfig} 配置键上
 * （fusion_upgrade.ebc* / levelScaleBlacklist、riven_cost.*、riven_roll.negativeChance、
 * fusion_vessel.capacity）。算法全部在 XLVLib，XLCC 只提供数值。
 * 融合等级上限已与 TOML 完全解耦，只由变体定义 JSON 的 maxLevel 决定，因此这里不再提供 maxLevel。
 */
public final class XlccEngineSettings implements EngineSettings.Provider {

    public static final XlccEngineSettings INSTANCE = new XlccEngineSettings();

    private XlccEngineSettings() {
    }

    @Override
    public int ebc(@Nullable Rarity rarity, int defaultEbc) {
        if (rarity == null) {
            return 0;
        }
        if (rarity == LibRarities.RIFT) {
            return XlccConfig.EBC_RIFT.get();
        }
        if (rarity == Rarity.COMMON) {
            return XlccConfig.EBC_COMMON.get();
        }
        if (rarity == Rarity.UNCOMMON) {
            return XlccConfig.EBC_UNCOMMON.get();
        }
        if (rarity == Rarity.RARE) {
            return XlccConfig.EBC_RARE.get();
        }
        if (rarity == Rarity.EPIC) {
            return XlccConfig.EBC_EPIC.get();
        }
        return 0;
    }

    @Override
    public List<? extends String> levelScaleBlacklist() {
        return XlccConfig.LEVEL_SCALE_BLACKLIST.get();
    }

    @Override
    public int rivenCostBase() {
        return XlccConfig.RIVEN_COST_BASE.get();
    }

    @Override
    public int rivenCostIncrement() {
        return XlccConfig.RIVEN_COST_INCREMENT.get();
    }

    @Override
    public int rivenCostMaxIncrements() {
        return XlccConfig.RIVEN_COST_MAX_INCREMENTS.get();
    }

    @Override
    public int rivenCostCap() {
        return XlccConfig.RIVEN_COST_CAP.get();
    }

    @Override
    public int rivenMaxLocks() {
        return XlccConfig.RIVEN_MAX_LOCKS.get();
    }

    @Override
    public double rivenRollNegativeChance() {
        return XlccConfig.RIVEN_ROLL_NEGATIVE_CHANCE.get();
    }

    @Override
    public int fusionVesselCapacity() {
        return XlccConfig.FUSION_VESSEL_CAPACITY.get();
    }

}
