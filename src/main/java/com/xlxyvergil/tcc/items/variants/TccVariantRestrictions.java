package com.xlxyvergil.tcc.items.variants;

import com.xlxyvergil.tcclib.util.GunTypeChecker;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 变体 id → 枪型限制。合并后「一个互斥组 = 一个物品」，组内各变体的枪型限制并不同，
 * 因此限制不能再挂在物品类上，只能按变体查表。
 *
 * <p>数据来源：MERGE-PLAN §1.3 枪型限制全表（80 个变体逐条）。实测只有
 * {@code critical_delay}（ALL7）与同族 {@code lethal_crit}（FIVE）、{@code thunder_barrel*}
 * （SHOTGUN）、{@code pistol_mastery*}（PISTOL）不一致，其余 21 个互斥组组内完全一致。</p>
 *
 * <p>{@code null} 表示不设限（只覆写该变体的名单：{@code kikaku_ichijin}）。</p>
 */
public final class TccVariantRestrictions {

    /** 全部枪械（7 类）。与 {@code BaseCurioItem#matchesRestriction} 的等值判断同源。 */
    private static final List<String> ALL7 = GunTypeChecker.ALL_GUN_TYPES_LIST;

    /** 吃「伤害加成」类枪型：rifle / sniper / smg / mg / rpg。 */
    private static final List<String> FIVE = List.of("rifle", "sniper", "smg", "mg", "rpg");

    private static final List<String> MELEE = List.of("melee");
    private static final List<String> PISTOL = List.of("pistol");
    private static final List<String> SHOTGUN = List.of("shotgun");
    private static final List<String> SNIPER = List.of("sniper");
    private static final List<String> RPG_MG = List.of("rpg", "mg");

    private static final Map<String, List<String>> RESTRICTIONS = new HashMap<>();

    static {
        // ALL7（11）
        put(ALL7,
                "alloy_drill",
                "blaze_storm", "blaze_storm_prime",
                "critical_delay",
                "evil_accuracy",
                "ferocious_extension",
                "limit_speed",
                "red_movement_tag",
                "soldier_basic_tag", "soldier_specific_tag",
                "ural_wolf_tag");

        // FIVE（18）
        put(FIVE,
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
        put(MELEE,
                "condition_overload",
                "dismemberment",
                "oppression_point", "oppression_point_prime",
                "sacrifice_oppression",
                "steel_slash", "sacrifice_steel", "gilded_steel_slash",
                "sword_wind", "sword_wind_prime");

        // PISTOL（19）
        put(PISTOL,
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
        put(SHOTGUN,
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
        put(SNIPER,
                "chamber", "chamber_prime",
                "depleted_reload");

        // RPG + MG（1）
        put(RPG_MG, "careful_heart");

        // 裂罅（7 个类型各一条，与 {@code RivenItem#getWeaponTypeRestriction(ItemStack)} 同口径；
        // riven_general 故意不入表 = 通用裂罅不设限）。裂罅宿主只有 1 个物品、8 个变体，
        // 栈版覆写负责 tooltip 与开枪判定，这里补的是 matchesRestriction（战斗 Buff 等）路径。
        put(PISTOL, "riven_pistol");
        put(List.of("rifle"), "riven_rifle");
        put(SHOTGUN, "riven_shotgun");
        put(SNIPER, "riven_sniper");
        put(List.of("smg"), "riven_smg");
        put(List.of("mg"), "riven_mg");
        put(List.of("rpg"), "riven_rpg");

        // 不设限（2，故意不入表，restrictionOf 返回 null）：heiyuan_baihua / riven_general
    }

    private TccVariantRestrictions() {
    }

    private static void put(List<String> restriction, String... variantIds) {
        for (String variantId : variantIds) {
            List<String> previous = RESTRICTIONS.put(variantId, restriction);
            if (previous != null) {
                throw new IllegalStateException("变体枪型限制重复登记：" + variantId);
            }
        }
    }

    /**
     * 取该变体的枪型限制。
     *
     * @param variantId 变体 id 的 path 部分，例如 {@code chamber_prime}
     * @return 限制列表（不可变，顺序与 {@code BaseCurioItem#matchesRestriction} 的判等逻辑一致）；
     *         {@code null} 表示不设限，或该 id 未登记
     */
    @Nullable
    public static List<String> restrictionOf(String variantId) {
        return variantId == null ? null : RESTRICTIONS.get(variantId);
    }

    /** 已登记的变体数量（应与数据包变体 JSON 数量一致，实测 79 + 1 不设限 = 80）。 */
    public static int size() {
        return RESTRICTIONS.size();
    }
}
