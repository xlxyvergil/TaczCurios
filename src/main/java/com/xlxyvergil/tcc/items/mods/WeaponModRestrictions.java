package com.xlxyvergil.tcc.items.mods;

import com.xlxyvergil.tcclib.weapon.api.WeaponRestriction;
import com.xlxyvergil.tcclib.util.GunTypeChecker;

import javax.annotation.Nullable;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 内置变体 id → 武器类型准入限制的静态表（由旧 {@code WeaponModRestrictions} 迁移而来）。
 *
 * <p>普通变体 80 条（含全通用的 {@code kikaku_ichijin}）+ 裂罅 8 条（其中 {@code riven_general} 归近战限定），
 * 共 88 条登记；重复登记在静态初始化时抛 {@link IllegalStateException}。
 * {@link #of(String)} 对 {@code null} 或未登记 id 回退 {@link WeaponRestriction#any()}。</p>
 */
public final class WeaponModRestrictions {

    /** 全部枪械（7 类），顺序取 tcclib 常量。 */
    private static final List<String> ALL7 = GunTypeChecker.ALL_GUN_TYPES_LIST;
    /** 吃「伤害加成」类枪型。 */
    private static final List<String> FIVE = List.of("rifle", "sniper", "smg", "mg", "rpg");
    private static final List<String> PISTOL = List.of("pistol");
    private static final List<String> SHOTGUN = List.of("shotgun");
    private static final List<String> SNIPER = List.of("sniper");
    private static final List<String> RPG_MG = List.of("rpg", "mg");

    private static final Map<String, WeaponRestriction> RESTRICTIONS = new LinkedHashMap<>();
    // 公开 API WeaponRestriction.gunTypes 只提供 (String...) 与 (Set<String>) 两个工厂；这里用保序 Set 传入。
    private static final WeaponRestriction ALL_GUNS_RULE = WeaponRestriction.gunTypes(new java.util.LinkedHashSet<>(ALL7));
    private static final WeaponRestriction FIVE_RULE = WeaponRestriction.gunTypes(new java.util.LinkedHashSet<>(FIVE));
    private static final WeaponRestriction MELEE_RULE = WeaponRestriction.meleeOnly();
    private static final WeaponRestriction PISTOL_RULE = WeaponRestriction.gunTypes(new java.util.LinkedHashSet<>(PISTOL));
    private static final WeaponRestriction SHOTGUN_RULE = WeaponRestriction.gunTypes(new java.util.LinkedHashSet<>(SHOTGUN));
    private static final WeaponRestriction SNIPER_RULE = WeaponRestriction.gunTypes(new java.util.LinkedHashSet<>(SNIPER));
    private static final WeaponRestriction RPG_MG_RULE = WeaponRestriction.gunTypes(new java.util.LinkedHashSet<>(RPG_MG));

    /** 普通变体登记条数（含全通用的 kikaku_ichijin）。 */
    private static final int NORMAL_COUNT;

    static {
        int beforeRiven;
        // 全通用（普通变体 1）：任何武器类型（枪械/弓弩/近战）都可安装
        put(WeaponRestriction.any(), "kikaku_ichijin");

        // ALL7（11）
        put(ALL_GUNS_RULE,
                "alloy_drill",
                "blaze_storm", "blaze_storm_prime",
                "critical_delay",
                "evil_accuracy",
                "ferocious_extension",
                "limit_speed",
                "soldier_basic_tag", "soldier_specific_tag",
                "ural_wolf_tag");

        // FIVE（18）
        put(FIVE_RULE,
                "argon_scope", "gilded_argon_scope",
                "burst_reload", "burst_reload_prime",
                "corrupt_magazine",
                "despicable_acceleration",
                "gilded_rifle_aptitude",
                "heavy_caliber_tag",
                "lethal_crit",
                "magazine_boost", "magazine_boost_prime",
                "rifling", "merged_rifling",
                "ripping_prime",
                "sharp_bullet",
                "split_chamber", "gilded_split_chamber",
                "weakness_sense");

        // MELEE（10）
        put(MELEE_RULE,
                "condition_overload",
                "dismemberment",
                "oppression_point", "oppression_point_prime",
                "sacrifice_oppression",
                "steel_slash", "sacrifice_steel", "gilded_steel_slash",
                "sword_wind", "sword_wind_prime");

        // PISTOL（19）
        put(PISTOL_RULE,
                "bullet_spread", "gilded_bullet_spread",
                "deadly_surge",
                "gilded_marksman",
                "heavy_firepower",
                "hollow_point",
                "hydraulic_crosshair", "gilded_hydraulic_crosshair",
                "infected_magazine",
                "pistol_mastery", "pistol_mastery_prime",
                "prophecy_pact",
                "sharp_ammo",
                "sustained_fire",
                "tandem_magazine", "tandem_magazine_prime",
                "wasp_stinger",
                "weakness_mastery", "weakness_mastery_prime");

        // SHOTGUN（17）
        put(SHOTGUN_RULE,
                "close_range_shot", "close_combat_prime",
                "destruction", "destruction_prime",
                "fragment_shot",
                "gilded_shotgun_savvy",
                "infernal_chamber", "gilded_infernal_chamber",
                "laser_scope",
                "malignant_spread",
                "overloaded_magazine",
                "shotgun_expansion", "shotgun_expansion_prime",
                "tactical_reload", "tactical_reload_prime",
                "thunder_barrel", "thunder_barrel_prime");

        // SNIPER（3）
        put(SNIPER_RULE,
                "chamber", "chamber_prime",
                "depleted_reload");

        // RPG + MG（1）
        put(RPG_MG_RULE, "careful_heart");

        beforeRiven = RESTRICTIONS.size();

        // 裂罅（7 单枪型 + 1 通用不设限）
        put(PISTOL_RULE, "riven_pistol");
        put(WeaponRestriction.gunTypes("rifle"), "riven_rifle");
        put(SHOTGUN_RULE, "riven_shotgun");
        put(SNIPER_RULE, "riven_sniper");
        put(WeaponRestriction.gunTypes("smg"), "riven_smg");
        put(WeaponRestriction.gunTypes("mg"), "riven_mg");
        put(WeaponRestriction.gunTypes("rpg"), "riven_rpg");
        put(MELEE_RULE, "riven_general");

        NORMAL_COUNT = beforeRiven;
    }

    private WeaponModRestrictions() {
    }

    private static void put(WeaponRestriction restriction, String... variantIds) {
        for (String variantId : variantIds) {
            WeaponRestriction previous = RESTRICTIONS.put(variantId, restriction);
            if (previous != null) {
                throw new IllegalStateException("变体武器类型限制重复登记：" + variantId);
            }
        }
    }

    /**
     * 取该变体的武器类型限制。
     *
     * @param variantId 变体 id 的 path 部分，如 {@code chamber_prime}
     * @return 限制；{@code null} 或未登记 id 回退 {@link WeaponRestriction#any()}
     */
    public static WeaponRestriction of(@Nullable String variantId) {
        if (variantId == null) {
        return WeaponRestriction.any();
        }
        WeaponRestriction restriction = RESTRICTIONS.get(variantId);
        return restriction == null ? WeaponRestriction.any() : restriction;
    }

    /** 查登记表：仅登记过的变体返回非 null（供 TCCLib 规则解析器认领自己的变体）。 */
    @Nullable
    public static WeaponRestriction find(@Nullable String variantId) {
        return variantId == null ? null : RESTRICTIONS.get(variantId);
    }

    /** 普通变体登记条数（80，含全通用的 {@code kikaku_ichijin}；另有 8 条裂罅登记，其中 riven_general 为近战限定）。 */
    public static int size() {
        return NORMAL_COUNT;
    }

    /** 全部登记条数（88 = 普通 80 + 裂罅 8）。 */
    public static int totalSize() {
        return RESTRICTIONS.size();
    }
}
