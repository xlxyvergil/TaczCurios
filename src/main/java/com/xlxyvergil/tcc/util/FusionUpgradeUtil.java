package com.xlxyvergil.tcc.util;

import com.xlxyvergil.tcc.config.TaczCuriosConfig;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;

import javax.annotation.Nullable;

/**
 * 集中管理饰品升级的 NBT 读写、公式计算与 Config 读取；被属性修饰符应用、Tooltip 显示、异况事件处理器统一调用。
 */
public class FusionUpgradeUtil {

    private static final String NBT_KEY_LEVEL = "tcc_fusion_level";

    // NBT 读写

    /**
     * 读取饰品当前等级；无 NBT 标签时返回 0（新饰品初始等级）。
     * 安全夹取：下限 0；上限为该物品稀有度的封顶等级（仅 maxLevel > 0 时夹）。
     */
    public static int getLevel(ItemStack stack) {
        if (stack.isEmpty()) return 0;
        CompoundTag tag = stack.getTag();
        int level = 0;
        if (tag != null && tag.contains(NBT_KEY_LEVEL)) {
            level = tag.getInt(NBT_KEY_LEVEL);
        }
        level = Math.max(0, level);
        int maxLevel = getMaxLevel(stack.getItem().getRarity(stack));
        if (maxLevel > 0) level = Math.min(level, maxLevel);
        return level;
    }

    public static void setLevel(ItemStack stack, int level) {
        stack.getOrCreateTag().putInt(NBT_KEY_LEVEL, Math.max(0, level));
    }

    // Config 读取

    /**
     * 指定稀有度的封顶等级；RIFT 及非 tcc_slot 稀有度返回 0（不参与升级）。
     */
    public static int getMaxLevel(Rarity rarity) {
        if (rarity == com.xlxyvergil.tcc.registries.TccItems.RIFT) {
            return TaczCuriosConfig.COMMON.fusionMaxLevelRift.get();
        }
        return switch (rarity) {
            case COMMON   -> TaczCuriosConfig.COMMON.fusionMaxLevelCommon.get();
            case UNCOMMON -> TaczCuriosConfig.COMMON.fusionMaxLevelUncommon.get();
            case RARE     -> TaczCuriosConfig.COMMON.fusionMaxLevelRare.get();
            case EPIC     -> TaczCuriosConfig.COMMON.fusionMaxLevelEpic.get();
            default       -> 0;
        };
    }

    /**
     * 指定稀有度的 EBC（基础内融核心消耗）。
     */
    public static int getEBC(Rarity rarity) {
        if (rarity == com.xlxyvergil.tcc.registries.TccItems.RIFT) {
            return TaczCuriosConfig.COMMON.fusionEbcRift.get();
        }
        return switch (rarity) {
            case COMMON   -> TaczCuriosConfig.COMMON.fusionEbcCommon.get();
            case UNCOMMON -> TaczCuriosConfig.COMMON.fusionEbcUncommon.get();
            case RARE     -> TaczCuriosConfig.COMMON.fusionEbcRare.get();
            case EPIC     -> TaczCuriosConfig.COMMON.fusionEbcEpic.get();
            default       -> 0;
        };
    }

    // 公式计算

    public static double getActualValue(double baseValue, FusionData data) {
        return getActualValue(baseValue, data.level(), data.rarity());
    }

    /**
     * 按等级计算实际值并截断到 4 位小数：实际值 = 0 级基础值 × (等级 + 1)。
     * Lv.0 为 0 级基础值；Lv.MAX 为 基础值 × (maxLevel + 1)。rarity 为 null（非可升级饰品）时直接返回基础值。
     * 截断而非四舍五入，保证 7.2% → 7%、-7.2% → -7%，与 tooltip 显示一致。
     */
    public static double getActualValue(double baseValue, int level, @Nullable Rarity rarity) {
        if (rarity == null) return baseValue;
        double raw = baseValue * (level + 1);
        return (int)(raw * 10000.0) / 10000.0;
    }

    /**
     * 带属性注册名的等级缩放：属性在 level_scale_blacklist 中时原样返回基础值，不参与等级缩放。
     */
    public static double getActualValue(double baseValue, int level, @Nullable Rarity rarity, @Nullable String attributeId) {
        if (attributeId != null && rarity != null && isLevelScaleExcluded(attributeId)) {
            return baseValue;
        }
        return getActualValue(baseValue, level, rarity);
    }

    public static boolean isLevelScaleExcluded(@Nullable String attributeId) {
        if (attributeId == null) return false;
        try {
            for (String id : TaczCuriosConfig.COMMON.levelScaleAttributeBlacklist.get()) {
                if (attributeId.equals(id)) return true;
            }
        } catch (Exception ignored) {
            // 配置未加载时按不排除处理
        }
        return false;
    }

    /**
     * 从 0 级升至 targetLevel 所需内融核心总数：Cost = EBC × (2^targetLevel - 1)；targetLevel ≤ 0 返回 0。
     */
    public static int getUpgradeCost(int targetLevel, Rarity rarity) {
        if (targetLevel <= 0) return 0;
        int ebc = getEBC(rarity);
        // 2^targetLevel - 1，使用位移避免浮点误差
        return ebc * ((1 << targetLevel) - 1);
    }

    /**
     * 分解产出 CoreFusion 数量：COMMON 为 (10/3)×等级+5，UNCOMMON 为 7.5×等级+10，RARE 为 12.5×等级+15，EPIC 为 (1+等级)×20。
     */
    public static int getDecompositionOutput(Rarity rarity, int level) {
        if (rarity == com.xlxyvergil.tcc.registries.TccItems.RIFT) {
            return (1 + level) * 20;
        }
        return switch (rarity) {
            case COMMON   -> (int) Math.floor((10.0 / 3.0) * level + 5);
            case UNCOMMON -> (int) Math.floor(7.5 * level + 10);
            case RARE     -> (int) Math.floor(12.5 * level + 15);
            case EPIC     -> (1 + level) * 20;
            default       -> 0;
        };
    }
}
