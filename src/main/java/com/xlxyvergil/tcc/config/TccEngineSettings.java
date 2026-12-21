package com.xlxyvergil.tcc.config;

import com.xlxyvergil.tcclib.fusion.EngineSettings;
import com.xlxyvergil.tcclib.registry.LibRarities;
import net.minecraft.world.item.Rarity;

import javax.annotation.Nullable;
import java.util.List;

/**
 * TCC 配置适配器：把 TCCLib 引擎的经济数值面接到 {@link TccConfig} 配置键上
 * （fusion_upgrade.ebc* / levelScaleBlacklist、riven_cost.*、riven_roll.negativeChance、
 * fusion_vessel.capacity）。算法全部在 TCCLib，TCC 只提供数值。
 * 融合等级上限已与 TOML 完全解耦，只由变体定义 JSON 的 maxLevel 决定，因此这里不再提供 maxLevel。
 */
public final class TccEngineSettings implements EngineSettings.Provider {

    public static final TccEngineSettings INSTANCE = new TccEngineSettings();

    private TccEngineSettings() {
    }

    @Override
    public int ebc(@Nullable Rarity rarity, int defaultEbc) {
        if (rarity == null) {
            return 0;
        }
        if (rarity == LibRarities.RIFT) {
            return TccConfig.EBC_RIFT.get();
        }
        if (rarity == Rarity.COMMON) {
            return TccConfig.EBC_COMMON.get();
        }
        if (rarity == Rarity.UNCOMMON) {
            return TccConfig.EBC_UNCOMMON.get();
        }
        if (rarity == Rarity.RARE) {
            return TccConfig.EBC_RARE.get();
        }
        if (rarity == Rarity.EPIC) {
            return TccConfig.EBC_EPIC.get();
        }
        return 0;
    }

    @Override
    public List<? extends String> levelScaleBlacklist() {
        return TccConfig.LEVEL_SCALE_BLACKLIST.get();
    }

    @Override
    public int rivenCostBase() {
        return TccConfig.RIVEN_COST_BASE.get();
    }

    @Override
    public int rivenCostIncrement() {
        return TccConfig.RIVEN_COST_INCREMENT.get();
    }

    @Override
    public int rivenCostMaxIncrements() {
        return TccConfig.RIVEN_COST_MAX_INCREMENTS.get();
    }

    @Override
    public int rivenCostCap() {
        return TccConfig.RIVEN_COST_CAP.get();
    }

    @Override
    public int rivenMaxLocks() {
        return TccConfig.RIVEN_MAX_LOCKS.get();
    }

    @Override
    public double rivenRollNegativeChance() {
        return TccConfig.RIVEN_ROLL_NEGATIVE_CHANCE.get();
    }

    @Override
    public int fusionVesselCapacity() {
        return TccConfig.FUSION_VESSEL_CAPACITY.get();
    }

}
