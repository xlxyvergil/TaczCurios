package com.xlxyvergil.tcc.modding;

import com.xlxyvergil.tcclib.util.ItemNbtHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;

/**
 * 武器根 NBT {@code tcc_modding_state} 的编解码与清洗（PLAN 6.1）。
 *
 * <p>1.21.1：武器的「根 NBT」是 {@code minecraft:custom_data} 组件（经 TCCLib {@link ItemNbtHelper}
 * 读写），与 {@code tcclib_mods} 同处该组件内、互不覆盖。</p>
 *
 * <pre>
 * tcc_modding_state: {                    // Compound，与 tcclib_mods 完全独立
 *   version: 1 (int)
 *   catalyzed: 1b                         // 0/1；永久保留，不随空卡清除
 *   polarities: {                         // Compound；全空可省略
 *     "tcclib:normal": ["madurai","none", ...],   // ListTag&lt;String&gt;，长度 = 该组 count
 *     "tcc:special": ["naramon"],
 *     "tcc:arcane": ["none"]
 *   }
 * }
 * </pre>
 *
 * <ul>
 *   <li>缺失键 = 合法初始状态（未催化、全空）；只读路径绝不创建/改写任何 NBT。</li>
 *   <li>键存在但非 Compound、{@code version} 缺失/非 int/不等于 1 = 只读损坏态：呈现默认值，
 *       所有写入被 {@link #write} 拒绝，绝不覆盖。</li>
 *   <li>规范化：只遍历三个已知组 id，未知组忽略；每组只读取 {@code 0..min(数组长度, 注册 count)-1}，
 *       其余视为 none；非字符串/未知枚举值 → none；数组/极性容器类型不对 → 跳过该组/按空处理。
 *       绝不为未知组或未知长度分配数组。</li>
 *   <li>写回：只替换根键 {@code tcc_modding_state}，按合法状态重建三个已知组的完整数组
 *       （全 none 的组省略），不把未知组/垃圾条目复制回去，保留武器根上其它所有键。</li>
 *   <li>写入口只供服务端事务调用；客户端渲染/工具提示只调用 {@link #read}。</li>
 * </ul>
 */
public final class ModdingStateNbt {

    /** 武器根 NBT 键名。 */
    public static final String KEY = "tcc_modding_state";
    /** 当前唯一受支持的状态格式版本。 */
    public static final int VERSION = 1;
    public static final String TAG_VERSION = "version";
    public static final String TAG_CATALYZED = "catalyzed";
    public static final String TAG_POLARITIES = "polarities";

    private ModdingStateNbt() {
    }

    // ------------------------------------------------------------------ 读取（永不修改 NBT）

    /** 用当前已注册槽组格数读取武器状态；缺失键/空武器 = 合法初始状态，只读不创建键。 */
    public static WeaponModdingState read(@Nullable ItemStack weapon) {
        int[] counts = ModdingSlots.registeredCounts();
        return read(weapon, counts[0], counts[1], counts[2]);
    }

    /** 按显式格数读取武器状态（离线校验/解码用；不访问注册表）。 */
    public static WeaponModdingState read(@Nullable ItemStack weapon, int normalCount, int specialCount, int arcaneCount) {
        if (weapon == null || weapon.isEmpty()) {
            return WeaponModdingState.empty(normalCount, specialCount, arcaneCount);
        }
        return fromRootTag(ItemNbtHelper.getTag(weapon), normalCount, specialCount, arcaneCount);
    }

    /**
     * 从武器根 Compound 解码（{@code root == null} 等价于缺失键）。只读，绝不修改 {@code root}。
     */
    public static WeaponModdingState fromRootTag(@Nullable CompoundTag root,
                                                 int normalCount, int specialCount, int arcaneCount) {
        int n = Math.max(0, normalCount);
        int s = Math.max(0, specialCount);
        int a = Math.max(0, arcaneCount);
        if (root == null) {
            return WeaponModdingState.empty(n, s, a);
        }
        Tag raw = root.get(KEY);
        if (raw == null) {
            return WeaponModdingState.empty(n, s, a);
        }
        if (!(raw instanceof CompoundTag stateTag)) {
            return WeaponModdingState.damaged(n, s, a);
        }
        if (!stateTag.contains(TAG_VERSION, Tag.TAG_INT) || stateTag.getInt(TAG_VERSION) != VERSION) {
            return WeaponModdingState.damaged(n, s, a);
        }
        boolean catalyzed = stateTag.getBoolean(TAG_CATALYZED);
        int[] counts = {n, s, a};
        ModdingPolarity[][] rows = new ModdingPolarity[WeaponModdingState.GROUP_COUNT][];
        for (int group = 0; group < WeaponModdingState.GROUP_COUNT; group++) {
            rows[group] = new ModdingPolarity[counts[group]];
            java.util.Arrays.fill(rows[group], ModdingPolarity.NONE);
        }
        Tag polaritiesRaw = stateTag.get(TAG_POLARITIES);
        if (polaritiesRaw instanceof CompoundTag polaritiesTag) {
            for (int group = 0; group < WeaponModdingState.GROUP_COUNT; group++) {
                String groupId = WeaponModdingState.groupId(group);
                Tag groupRaw = polaritiesTag.get(groupId);
                if (!(groupRaw instanceof ListTag list)) {
                    continue;
                }
                int limit = Math.min(list.size(), counts[group]);
                for (int i = 0; i < limit; i++) {
                    Tag element = list.get(i);
                    if (!(element instanceof StringTag text)) {
                        continue;
                    }
                    ModdingPolarity polarity = ModdingPolarity.byId(text.getAsString());
                    if (polarity != null) {
                        rows[group][i] = polarity;
                    }
                }
            }
        }
        return WeaponModdingState.of(true, catalyzed, rows);
    }

    /** 武器根上是否存在 {@code tcc_modding_state} 键（不关心类型/内容）。 */
    public static boolean hasStateKey(@Nullable ItemStack weapon) {
        if (weapon == null || weapon.isEmpty()) {
            return false;
        }
        CompoundTag root = ItemNbtHelper.getTag(weapon);
        return root.contains(KEY);
    }

    /** 武器当前 TCC 状态是否合法（缺失键视为合法初始状态；损坏/未知版本为 false）。 */
    public static boolean isValid(@Nullable ItemStack weapon) {
        return read(weapon).isValid();
    }

    // ------------------------------------------------------------------ 编码 / 写入（仅服务端事务）

    /**
     * 把合法状态编码为独立 Compound（不含根键名）。损坏态或 {@code null} 返回 {@code null}。
     * 只输出 version / catalyzed / polarities（polarities 仅包含至少一格非 none 的已知组）。
     */
    @Nullable
    public static CompoundTag encode(@Nullable WeaponModdingState state) {
        if (state == null || !state.isValid()) {
            return null;
        }
        CompoundTag tag = new CompoundTag();
        tag.putInt(TAG_VERSION, VERSION);
        tag.putBoolean(TAG_CATALYZED, state.isCatalyzed());
        CompoundTag polaritiesTag = new CompoundTag();
        boolean anyGroup = false;
        for (int group = 0; group < WeaponModdingState.GROUP_COUNT; group++) {
            int count = state.count(group);
            if (count <= 0 || !state.hasAnyPolarity(group)) {
                continue;
            }
            ListTag list = new ListTag();
            for (int i = 0; i < count; i++) {
                list.add(StringTag.valueOf(state.polarity(group, i).id()));
            }
            polaritiesTag.put(WeaponModdingState.groupId(group), list);
            anyGroup = true;
        }
        if (anyGroup) {
            tag.put(TAG_POLARITIES, polaritiesTag);
        }
        return tag;
    }

    /**
     * 把合法状态写入武器根键 {@code tcc_modding_state}：只替换这一个键，保留其它一切键
     * （{@code tcclib_mods}、融合等级、自定义名等），不修改其它数据。
     *
     * <p>拒绝条件（返回 false 且不触碰 NBT）：武器为空、状态为 null/损坏态、或武器上已有的
     * {@code tcc_modding_state} 是只读损坏态（绝不覆盖）。</p>
     *
     * @return 是否写入成功
     */
    public static boolean write(@Nullable ItemStack weapon, @Nullable WeaponModdingState state) {
        if (weapon == null || weapon.isEmpty() || state == null || !state.isValid()) {
            return false;
        }
        if (hasStateKey(weapon) && !read(weapon).isValid()) {
            return false;
        }
        CompoundTag encoded = encode(state);
        if (encoded == null) {
            return false;
        }
        ItemNbtHelper.updateTag(weapon, root -> root.put(KEY, encoded));
        return true;
    }
}
