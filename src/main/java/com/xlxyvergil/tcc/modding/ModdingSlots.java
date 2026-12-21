package com.xlxyvergil.tcc.modding;

import com.xlxyvergil.tcclib.weapon.WeaponModSlotGroup;
import com.xlxyvergil.tcclib.weapon.WeaponModSlots;
import net.minecraft.resources.ResourceLocation;

import javax.annotation.Nullable;

/**
 * TCC 三个已知槽组与 TCCLib 动态槽组注册表之间的薄桥（C2 内部 helper）。
 *
 * <p>只读查询，不注册/不修改任何槽组，不写 NBT。全局 ordinal 永远由
 * {@link WeaponModSlots#ordinalOf(ResourceLocation, int)} 解析，不把 0..7 / 8 / 9 写死；
 * 某组未在当前数据包注册时计数为 0。</p>
 */
public final class ModdingSlots {

    /** {@code tcclib:normal}：普通改装槽（计入容量）。 */
    public static final ResourceLocation NORMAL_ID = parseId(WeaponModdingState.GROUP_NORMAL);
    /** {@code tcc:special}：特殊功能槽（计入容量）。 */
    public static final ResourceLocation SPECIAL_ID = parseId(WeaponModdingState.GROUP_SPECIAL);
    /** {@code tcc:arcane}：赋能槽（没有极性、不可极化，也不计入容量）。 */
    public static final ResourceLocation ARCANE_ID = parseId(WeaponModdingState.GROUP_ARCANE);

    private static final ResourceLocation[] KNOWN_IDS = {NORMAL_ID, SPECIAL_ID, ARCANE_ID};

    private ModdingSlots() {
    }

    private static ResourceLocation parseId(String id) {
        ResourceLocation parsed = ResourceLocation.tryParse(id);
        if (parsed == null) {
            throw new IllegalStateException("Invalid TCC modding group id constant: " + id);
        }
        return parsed;
    }

    /** 状态组下标（0..2）→ 槽组 id；越界返回 {@code null}。 */
    @Nullable
    public static ResourceLocation idOf(int groupIndex) {
        return groupIndex >= 0 && groupIndex < KNOWN_IDS.length ? KNOWN_IDS[groupIndex] : null;
    }

    /** TCC 已知组 id → 状态组下标（0..2）；未知/第三方组或 {@code null} 返回 -1。 */
    public static int groupIndex(@Nullable ResourceLocation groupId) {
        if (groupId == null) {
            return -1;
        }
        for (int i = 0; i < KNOWN_IDS.length; i++) {
            if (KNOWN_IDS[i].equals(groupId)) {
                return i;
            }
        }
        return -1;
    }

    /** 是否为 TCC 三个已知组之一（normal / special / arcane）。 */
    public static boolean isKnownGroup(@Nullable ResourceLocation groupId) {
        return groupIndex(groupId) >= 0;
    }

    /** 是否计入容量的槽组：{@code tcclib:normal} 或 {@code tcc:special}。赋能槽与第三方组返回 false。 */
    public static boolean isCountedGroup(@Nullable ResourceLocation groupId) {
        return NORMAL_ID.equals(groupId) || SPECIAL_ID.equals(groupId);
    }

    /** 当前已注册的三个已知组格数（normal, special, arcane；未注册为 0）。 */
    public static int[] registeredCounts() {
        int[] counts = new int[KNOWN_IDS.length];
        for (int i = 0; i < KNOWN_IDS.length; i++) {
            WeaponModSlotGroup group = WeaponModSlots.get(KNOWN_IDS[i]);
            counts[i] = group == null ? 0 : Math.max(0, group.count());
        }
        return counts;
    }

    /** 某已知组当前已注册的格数；未知组或未注册返回 0。 */
    public static int registeredCount(int groupIndex) {
        int[] counts = registeredCounts();
        return groupIndex >= 0 && groupIndex < counts.length ? counts[groupIndex] : 0;
    }

    /**
     * 解析目标槽的全局 ordinal：组必须是已注册槽组且 index 在 {@code 0..count-1}；否则返回 -1。
     */
    public static int ordinalOf(@Nullable ResourceLocation groupId, int index) {
        if (groupId == null || index < 0) {
            return -1;
        }
        WeaponModSlotGroup group = WeaponModSlots.get(groupId);
        if (group == null || index >= group.count()) {
            return -1;
        }
        int ordinal = WeaponModSlots.ordinalOf(groupId, index);
        return ordinal >= 0 && ordinal < WeaponModSlots.totalSlots() ? ordinal : -1;
    }

    /** 全局 ordinal 所属槽组的稳定 id 字符串；越界返回 {@code null}。 */
    @Nullable
    public static String groupIdOfOrdinal(int ordinal) {
        WeaponModSlotGroup group = WeaponModSlots.groupOfOrdinal(ordinal);
        return group == null ? null : group.id().toString();
    }

    /**
     * 读取某全局 ordinal 槽位当前极性（依据已注册槽组映射到状态；损坏态/越界/未知组返回 none）。
     */
    public static ModdingPolarity slotPolarity(@Nullable WeaponModdingState state, int ordinal) {
        if (state == null || !state.isValid()) {
            return ModdingPolarity.NONE;
        }
        WeaponModSlotGroup group = WeaponModSlots.groupOfOrdinal(ordinal);
        if (group == null) {
            return ModdingPolarity.NONE;
        }
        int groupIndex = groupIndex(group.id());
        if (groupIndex < 0) {
            return ModdingPolarity.NONE;
        }
        return state.polarity(groupIndex, WeaponModSlots.indexInGroup(ordinal));
    }
}
