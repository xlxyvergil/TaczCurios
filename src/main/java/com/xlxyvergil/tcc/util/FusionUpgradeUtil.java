package com.xlxyvergil.tcc.util;

import com.xlxyvergil.tcc.config.TccConfig;
import com.xlxyvergil.tcc.items.materials.FusionVesselItem;
import com.xlxyvergil.tcclib.items.BaseCurioItem;
import com.xlxyvergil.tcclib.registry.LibRarities;
import com.xlxyvergil.tcclib.util.ItemNbtHelper;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;

import javax.annotation.Nullable;

/**
 * 集中管理饰品升级的 NBT 读写、公式计算与 Config 读取；被属性修饰符应用、Tooltip 显示、异况事件处理器统一调用。
 *
 * <p>从旧工程的 COMMON 配置迁移到 {@link TccConfig}：稀有度键名改为
 * {@code fusion_upgrade} 段下的 {@code ebc*} / {@code maxLevel*}。</p>
 */
public class FusionUpgradeUtil {

    private static final String NBT_KEY_LEVEL = "tcc_fusion_level";

    /** 「tcc 饰品」权威清单的标签；构造方式与 {@code FusionVesselItem} 原来的写法一致。 */
    private static final TagKey<Item> TCC_SLOT_TAG = TagKey.create(Registries.ITEM,
            ResourceLocation.fromNamespaceAndPath("curios", "tcc_slot"));

    // NBT 读写

    /**
     * 读取饰品当前等级；无 NBT 标签时返回 0（新饰品初始等级）。
     * 安全夹取：下限 0；上限为该物品稀有度的封顶等级（仅 maxLevel > 0 时夹）。
     */
    public static int getLevel(ItemStack stack) {
        if (stack.isEmpty()) return 0;
        CompoundTag tag = ItemNbtHelper.getTag(stack);
        int level = 0;
        if (tag != null && tag.contains(NBT_KEY_LEVEL)) {
            level = tag.getInt(NBT_KEY_LEVEL);
        }
        level = Math.max(0, level);
        int maxLevel = getMaxLevel(stack.getRarity());
        if (maxLevel > 0) level = Math.min(level, maxLevel);
        return level;
    }

    public static void setLevel(ItemStack stack, int level) {
        ItemNbtHelper.updateTag(stack, tag -> tag.putInt(NBT_KEY_LEVEL, Math.max(0, level)));
    }

    // Config 读取

    /**
     * 指定稀有度的封顶等级；RIFT 读 {@code fusion_upgrade.maxLevelRift}，
     * 其余凡不是 COMMON/UNCOMMON/RARE/EPIC 的自定义稀有度返回 0（不参与升级）。
     *
     * <p>旧实现比较 {@code TccItems.RIFT}（旧工程自己的 {@code tcc_rift}），那个常量已随合并消失；
     * 现在 RIFT 由 tcclib 的 {@link LibRarities#RIFT} 提供。</p>
     *
     * <p><b>不认 {@link LibRarities#RIFT_LEGACY}</b>：旧工程星辉档 {@code kikaku_ichijin} 用的是
     * {@code tcc_rift_legacy}，而旧 {@code getMaxLevel} 只比较 {@code TccItems.RIFT} —— 也就是说
     * 星辉档在旧版不可升级、EBC 与分解产出都是 0。这里照旧，不由「看起来都是裂罅色」来放宽。</p>
     */
    public static int getMaxLevel(@Nullable Rarity rarity) {
        if (rarity == null) return 0;
        if (isRift(rarity)) {
            return TccConfig.MAX_LEVEL_RIFT.get();
        }
        // 用等值比较而非 switch：Rarity 在 1.20.1 是带 create() 的类，不是枚举。
        if (rarity == Rarity.COMMON) return TccConfig.MAX_LEVEL_COMMON.get();
        if (rarity == Rarity.UNCOMMON) return TccConfig.MAX_LEVEL_UNCOMMON.get();
        if (rarity == Rarity.RARE) return TccConfig.MAX_LEVEL_RARE.get();
        if (rarity == Rarity.EPIC) return TccConfig.MAX_LEVEL_EPIC.get();
        return 0;
    }

    /**
     * 指定稀有度的 EBC（基础内融核心消耗）。
     */
    public static int getEBC(@Nullable Rarity rarity) {
        if (rarity == null) return 0;
        if (isRift(rarity)) {
            return TccConfig.EBC_RIFT.get();
        }
        if (rarity == Rarity.COMMON) return TccConfig.EBC_COMMON.get();
        if (rarity == Rarity.UNCOMMON) return TccConfig.EBC_UNCOMMON.get();
        if (rarity == Rarity.RARE) return TccConfig.EBC_RARE.get();
        if (rarity == Rarity.EPIC) return TccConfig.EBC_EPIC.get();
        return 0;
    }

    /** 只有 {@link LibRarities#RIFT}（裂罅，含裂罅饰品）算裂罅档；RIFT_LEGACY 是星辉档，旧版不参与升级。 */
    private static boolean isRift(Rarity rarity) {
        return rarity == LibRarities.RIFT;
    }

    // 分解判定

    /**
     * 是否可作为内融核心分解对象：tcc_slot 标签 + {@link BaseCurioItem} + 稀有度在升级体系内。
     *
     * <p>分解规则只允许存在这一份：{@code FusionVesselItem} 的「饰品格子右键分解」与泰辛商店的
     * 「出售」都走这里，避免两处判定各自演化后价格与可分解范围对不上。</p>
     *
     * <p>附加 {@code BaseCurioItem} 判断是为了把偶尔出现在 tcc_slot 标签里、但没有升级体系的
     * 普通物品挡在外面；星辉档（{@code getMaxLevel} 返回 0）天然不满足 {@code isUpgradeable()}，
     * 因此不可分解——与旧实现一致，不要为了「看着像裂罅」而放宽。</p>
     */
    public static boolean isDecomposable(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return false;
        if (!stack.is(TCC_SLOT_TAG)) return false;
        if (!(stack.getItem() instanceof BaseCurioItem)) return false;
        return FusionData.from(stack).isUpgradeable();
    }

    /**
     * 单件分解产出（{@code <= 0} 视为不可出售）。
     *
     * <p>泰辛商店「出售」页按这个值计价，绝不由客户端传价格：客户端只发「第几格」，
     * 服务端每次都用这里重算，改包也换不到更多内融核心。</p>
     */
    public static int sellValue(ItemStack stack) {
        if (stack.isEmpty()) return 0;
        // 内融容器：本身就是个存钱罐，卖掉等于把里面的核心倒回工作台池；
        // 空容器不值钱（返回 0，出售页会拒绝放入）。
        if (stack.getItem() instanceof FusionVesselItem) {
            return Math.max(0, FusionVesselItem.getFusionCount(stack));
        }
        if (!isDecomposable(stack)) return 0;
        FusionData data = FusionData.from(stack);
        return Math.max(0, getDecompositionOutput(data.rarity(), data.level()));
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
            for (String id : TccConfig.LEVEL_SCALE_BLACKLIST.get()) {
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
    public static int getDecompositionOutput(@Nullable Rarity rarity, int level) {
        if (rarity == null) return 0;
        if (isRift(rarity)) {
            return (1 + level) * 20;
        }
        if (rarity == Rarity.COMMON) return (int) Math.floor((10.0 / 3.0) * level + 5);
        if (rarity == Rarity.UNCOMMON) return (int) Math.floor(7.5 * level + 10);
        if (rarity == Rarity.RARE) return (int) Math.floor(12.5 * level + 15);
        if (rarity == Rarity.EPIC) return (1 + level) * 20;
        return 0;
    }
}
