package com.xlxyvergil.tcc.items.mods;

import com.xlxyvergil.tcclib.weapon.WeaponModSlots;
import com.xlxyvergil.tcc.registries.TccSlotGroups;
import net.minecraft.resources.ResourceLocation;

import javax.annotation.Nullable;
import java.util.Set;

/**
 * TCC 内置变体 id → 允许的槽组（命名空间 id）静态表。
 *
 * <p>默认所有 TCC 变体只允许普通槽 {@code tcclib:normal}；只有列在 {@code SPECIAL_VARIANTS}
 * 的变体改属 {@code tcc:special}，{@code ARCANE_VARIANTS}（当前为空，赋能槽无可用道具）属
 * {@code tcc:arcane}。槽组与 {@link WeaponModRestrictions} 的武器类型准入互相独立。</p>
 */
public final class WeaponModSlotRules {

    /** 特殊槽变体：凶恶延伸、极限速度。 */
    private static final Set<String> SPECIAL_VARIANTS = Set.of(
            "ferocious_extension",
            "limit_speed");

    /** 赋能槽变体：用户尚未提供清单，目前为空（赋能槽只显示、不接受任何现有道具）。 */
    private static final Set<String> ARCANE_VARIANTS = Set.of();

    private WeaponModSlotRules() {
    }

    /** 该变体允许安装到哪些槽组；未登记的普通变体一律只允许普通槽。 */
    public static Set<ResourceLocation> kindsOf(@Nullable String variantId) {
        if (variantId == null) {
            return Set.of(WeaponModSlots.NORMAL_ID);
        }
        if (SPECIAL_VARIANTS.contains(variantId)) {
            return Set.of(TccSlotGroups.SPECIAL_ID);
        }
        if (ARCANE_VARIANTS.contains(variantId)) {
            return Set.of(TccSlotGroups.ARCANE_ID);
        }
        return Set.of(WeaponModSlots.NORMAL_ID);
    }

    /** 注册给 TCCLib 的解析器：只认领 TCC 登记的特殊/赋能变体，其余返回 null 走库默认的普通槽。 */
    @Nullable
    public static Set<ResourceLocation> groupsOrNull(@Nullable String variantId) {
        if (variantId == null) {
            return null;
        }
        if (SPECIAL_VARIANTS.contains(variantId)) {
            return Set.of(TccSlotGroups.SPECIAL_ID);
        }
        if (ARCANE_VARIANTS.contains(variantId)) {
            return Set.of(TccSlotGroups.ARCANE_ID);
        }
        return null;
    }

    /** 该变体是否属于特殊槽。 */
    public static boolean isSpecial(@Nullable String variantId) {
        return variantId != null && SPECIAL_VARIANTS.contains(variantId);
    }

    /** 该变体是否属于赋能槽。 */
    public static boolean isArcane(@Nullable String variantId) {
        return variantId != null && ARCANE_VARIANTS.contains(variantId);
    }
}
