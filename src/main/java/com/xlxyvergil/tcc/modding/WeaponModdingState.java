package com.xlxyvergil.tcc.modding;

import javax.annotation.Nullable;
import java.util.Arrays;

/**
 * 单把武器实例的 TCC 改装状态（不可变值对象；纯 Java，不依赖 Minecraft / TCCLib 注册表）。
 *
 * <p>只保存三样事实：状态是否合法、是否已永久催化、三个已知槽组每格当前极性。已用容量永远不存盘，
 * 由 {@link ModdingCapacity} 按实时视图计算。</p>
 *
 * <ul>
 *   <li>合法状态：{@code valid=true}，极性数组长度严格等于读取时各注册组的 {@code count}；
 *       新武器（无 NBT 键）即合法初始状态：未催化、全部 {@link ModdingPolarity#NONE}。</li>
 *   <li>损坏/未知版本状态：{@code valid=false}，对外呈现默认值（未催化、全空），所有写操作都是无效的
 *       空操作，由 {@link ModdingStateNbt} 与服务器事务拒绝落盘。</li>
 *   <li>三个已知组：{@code tcclib:normal}、{@code tcc:special}、{@code tcc:arcane}；未知组不进入本状态。</li>
 * </ul>
 */
public final class WeaponModdingState {

    /** 普通改装槽组 id（TCCLib 自带数据包定义）。 */
    public static final String GROUP_NORMAL = "tcclib:normal";
    /** 特殊功能槽组 id（TCC 数据包定义）。 */
    public static final String GROUP_SPECIAL = "tcc:special";
    /** 赋能槽组 id（TCC 数据包定义）。 */
    public static final String GROUP_ARCANE = "tcc:arcane";

    /** 普通槽组在状态内的下标。 */
    public static final int GROUP_NORMAL_INDEX = 0;
    /** 特殊槽组在状态内的下标。 */
    public static final int GROUP_SPECIAL_INDEX = 1;
    /** 赋能槽组在状态内的下标。 */
    public static final int GROUP_ARCANE_INDEX = 2;
    /** 已知槽组数量。 */
    public static final int GROUP_COUNT = 3;

    /** 当前数据包下普通槽组的默认格数（仅用于无注册表上下文的纯构造/离线校验）。 */
    public static final int DEFAULT_NORMAL_COUNT = 8;
    /** 当前数据包下特殊槽组的默认格数。 */
    public static final int DEFAULT_SPECIAL_COUNT = 1;
    /** 当前数据包下赋能槽组的默认格数。 */
    public static final int DEFAULT_ARCANE_COUNT = 1;

    private static final String[] GROUP_IDS = {GROUP_NORMAL, GROUP_SPECIAL, GROUP_ARCANE};

    private final boolean valid;
    private final boolean catalyzed;
    /** [3][count]，每行长度 = 该组格数，元素永不为 null。 */
    private final ModdingPolarity[][] polarities;

    private WeaponModdingState(boolean valid, boolean catalyzed, ModdingPolarity[][] polarities) {
        this.valid = valid;
        this.catalyzed = catalyzed;
        ModdingPolarity[][] copy = new ModdingPolarity[GROUP_COUNT][];
        for (int group = 0; group < GROUP_COUNT; group++) {
            ModdingPolarity[] row = polarities[group];
            copy[group] = row == null ? new ModdingPolarity[0] : row.clone();
        }
        this.polarities = copy;
    }

    // ------------------------------------------------------------------ 构造

    /** 合法初始状态：未催化、全部空；格数按参数给定（负数按 0 处理）。 */
    public static WeaponModdingState empty(int normalCount, int specialCount, int arcaneCount) {
        return create(true, false, normalCount, specialCount, arcaneCount);
    }

    /** 合法初始状态：使用当前数据包的默认格数 8 / 1 / 1（仅离线或纯逻辑上下文；运行时用 NBT 读取）。 */
    public static WeaponModdingState initial() {
        return empty(DEFAULT_NORMAL_COUNT, DEFAULT_SPECIAL_COUNT, DEFAULT_ARCANE_COUNT);
    }

    /** 损坏/未知版本的只读状态：presentation 为默认值，{@link #isValid()} 为 false。 */
    public static WeaponModdingState damaged(int normalCount, int specialCount, int arcaneCount) {
        return create(false, false, normalCount, specialCount, arcaneCount);
    }

    private static WeaponModdingState create(boolean valid, boolean catalyzed,
                                             int normalCount, int specialCount, int arcaneCount) {
        int[] counts = {Math.max(0, normalCount), Math.max(0, specialCount), Math.max(0, arcaneCount)};
        ModdingPolarity[][] rows = new ModdingPolarity[GROUP_COUNT][];
        for (int group = 0; group < GROUP_COUNT; group++) {
            rows[group] = new ModdingPolarity[counts[group]];
            Arrays.fill(rows[group], ModdingPolarity.NONE);
        }
        return new WeaponModdingState(valid, catalyzed, rows);
    }

    /**
     * 由显式极性矩阵构造（{@link ModdingStateNbt} 解码用）。矩阵必须有 3 行；每行长度即该组格数；
     * {@code null} 行视为 0 格，{@code null} 元素归为 {@link ModdingPolarity#NONE}。构造时深拷贝。
     */
    public static WeaponModdingState of(boolean valid, boolean catalyzed, @Nullable ModdingPolarity[][] polarities) {
        if (polarities == null || polarities.length != GROUP_COUNT) {
            throw new IllegalArgumentException("polarities must have " + GROUP_COUNT + " group rows");
        }
        ModdingPolarity[][] rows = new ModdingPolarity[GROUP_COUNT][];
        for (int group = 0; group < GROUP_COUNT; group++) {
            ModdingPolarity[] source = polarities[group];
            if (source == null) {
                rows[group] = new ModdingPolarity[0];
                continue;
            }
            ModdingPolarity[] row = new ModdingPolarity[source.length];
            for (int i = 0; i < source.length; i++) {
                row[i] = source[i] == null ? ModdingPolarity.NONE : source[i];
            }
            rows[group] = row;
        }
        return new WeaponModdingState(valid, catalyzed, rows);
    }

    // ------------------------------------------------------------------ 组 id 映射

    /** 状态组下标（0..2）→ 稳定组 id；越界返回 {@code null}。 */
    @Nullable
    public static String groupId(int groupIndex) {
        return groupIndex >= 0 && groupIndex < GROUP_COUNT ? GROUP_IDS[groupIndex] : null;
    }

    /** 稳定组 id → 状态组下标（0..2）；未知/大小写不符/非字符串返回 -1。 */
    public static int groupIndex(@Nullable String groupId) {
        if (groupId == null) {
            return -1;
        }
        for (int i = 0; i < GROUP_IDS.length; i++) {
            if (GROUP_IDS[i].equals(groupId)) {
                return i;
            }
        }
        return -1;
    }

    // ------------------------------------------------------------------ 读取

    /** 是否为合法（可写、可参与校验）状态；损坏/未知版本为 false（只读、呈现默认值）。 */
    public boolean isValid() {
        return this.valid;
    }

    /** 是否已永久催化（容量 60）。 */
    public boolean isCatalyzed() {
        return this.catalyzed;
    }

    /** 某已知组的格数；组下标非法返回 0。 */
    public int count(int groupIndex) {
        return groupIndex >= 0 && groupIndex < GROUP_COUNT ? this.polarities[groupIndex].length : 0;
    }

    /** 三个已知组的总格数。 */
    public int totalSlots() {
        int total = 0;
        for (ModdingPolarity[] row : this.polarities) {
            total += row.length;
        }
        return total;
    }

    /**
     * 读取某组某格的极性。组下标非法、格越界、或状态为损坏态时返回 {@link ModdingPolarity#NONE}（绝不抛异常）。
     */
    public ModdingPolarity polarity(int groupIndex, int slotIndex) {
        if (!this.valid || groupIndex < 0 || groupIndex >= GROUP_COUNT) {
            return ModdingPolarity.NONE;
        }
        ModdingPolarity[] row = this.polarities[groupIndex];
        if (slotIndex < 0 || slotIndex >= row.length) {
            return ModdingPolarity.NONE;
        }
        return row[slotIndex];
    }

    /** 按稳定组 id + 组内下标读取极性；未知组或越界返回 {@link ModdingPolarity#NONE}。 */
    public ModdingPolarity polarityByGroupId(@Nullable String groupId, int slotIndex) {
        return this.polarity(groupIndex(groupId), slotIndex);
    }

    /** 该已知组是否至少有一格为非 none 极性（全空组在写回时可省略）。 */
    public boolean hasAnyPolarity(int groupIndex) {
        if (!this.valid || groupIndex < 0 || groupIndex >= GROUP_COUNT) {
            return false;
        }
        for (ModdingPolarity polarity : this.polarities[groupIndex]) {
            if (polarity != ModdingPolarity.NONE) {
                return true;
            }
        }
        return false;
    }

    // ------------------------------------------------------------------ 写入（返回新实例）

    /**
     * 返回催化后的新状态（保留全部极性）。损坏态或已催化时返回自身（幂等，不产生新事实）。
     */
    public WeaponModdingState withCatalyzed() {
        if (!this.valid || this.catalyzed) {
            return this;
        }
        return new WeaponModdingState(true, true, this.polarities);
    }

    /**
     * 返回把某组某格设置为指定极性的新状态（version/catalyzed 及其余格保留）。
     * 损坏态、组下标/格越界或极性为 {@code null} 时返回自身（不抛异常、不修改原实例）。
     */
    public WeaponModdingState withPolarity(int groupIndex, int slotIndex, @Nullable ModdingPolarity polarity) {
        if (!this.valid || polarity == null || groupIndex < 0 || groupIndex >= GROUP_COUNT) {
            return this;
        }
        ModdingPolarity[] currentRow = this.polarities[groupIndex];
        if (slotIndex < 0 || slotIndex >= currentRow.length) {
            return this;
        }
        if (currentRow[slotIndex] == polarity) {
            return this;
        }
        ModdingPolarity[][] rows = new ModdingPolarity[GROUP_COUNT][];
        for (int group = 0; group < GROUP_COUNT; group++) {
            rows[group] = this.polarities[group].clone();
        }
        rows[groupIndex][slotIndex] = polarity;
        return new WeaponModdingState(true, this.catalyzed, rows);
    }

    /** 按稳定组 id 设置极性；未知组返回自身。 */
    public WeaponModdingState withPolarity(@Nullable String groupId, int slotIndex, @Nullable ModdingPolarity polarity) {
        return this.withPolarity(groupIndex(groupId), slotIndex, polarity);
    }

    // ------------------------------------------------------------------ 值语义

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof WeaponModdingState that)) {
            return false;
        }
        return this.valid == that.valid && this.catalyzed == that.catalyzed
                && Arrays.deepEquals(this.polarities, that.polarities);
    }

    @Override
    public int hashCode() {
        int result = Boolean.hashCode(this.valid);
        result = 31 * result + Boolean.hashCode(this.catalyzed);
        result = 31 * result + Arrays.deepHashCode(this.polarities);
        return result;
    }

    @Override
    public String toString() {
        return "WeaponModdingState{valid=" + this.valid + ", catalyzed=" + this.catalyzed
                + ", normal=" + Arrays.toString(this.polarities[GROUP_NORMAL_INDEX])
                + ", special=" + Arrays.toString(this.polarities[GROUP_SPECIAL_INDEX])
                + ", arcane=" + Arrays.toString(this.polarities[GROUP_ARCANE_INDEX]) + '}';
    }
}
