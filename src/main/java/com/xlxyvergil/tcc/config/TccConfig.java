package com.xlxyvergil.tcc.config;

import java.util.List;

import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

/**
 * 本 mod 的 COMMON 配置（文件名 {@code tcc-common.toml}）。
 *
 * <p><b>段结构</b>：旧工程 COMMON 配置的 96 个段、159 个键归 tcc（枪械配件、商店、方块、融合、
 * Riven 等），xlvb 拿走另外 76 段 214 键。合并后饰品从 80 件收成 57 件，因此配置也按
 * 「57 个宿主顶层段 + 23 个变体子段」重排：宿主 id 的段名与物品 id 完全一致，
 * 变体 id 的段只在「同族两个变体数值不同」时才存在（如 {@code chamber.chamber_prime.*}）。
 * 完整落位规则见 {@code MERGE-PLAN.md} §5。</p>
 *
 * <p><b>本类初始只含 {@code curio_conflicts} 一个段</b>：各宿主自己的数值键由搬运该宿主的切片在
 * 文件末尾按 {@code // ---------------------------------------------------------- <宿主 id>}
 * 注释块集中追加，追加时只允许在 {@code SPEC = builder.build();} 之前插入，不要打散到别处。</p>
 *
 * <p><b>不要在本类之外新建第二个 spec</b>：同一 mod 出现两份 common 配置会让迁移与键数校验失效。</p>
 */
public final class TccConfig {

    public static final ForgeConfigSpec SPEC;

    // ---------------------------------------------------------- curio_conflicts

    /**
     * 跨物品互斥规则，格式 {@code "a=b"}，两侧为物品注册名（可省略 {@code tcc:} 前缀）。
     *
     * <p>规则按<b>物品</b>生效，自动覆盖该物品的全部变体，所以
     * {@code critical_delay=thunder_barrel} 同时禁掉 {@code thunder_barrel} 与
     * {@code thunder_barrel_prime}。同宿主不同变体之间的互斥由 tcclib 的「同一 Item 全域判重」
     * 隐式提供，<b>不需要</b>写进这里。</p>
     *
     * <p>默认两条 = 旧工程配置 :2339-2340 的交集（旧 :2338
     * 的 {@code lethal_crit} 一行按裁决不迁移：{@code critical_delay} 已单飞，两者可共存）。</p>
     */
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> CONFLICT_RULES;

    // ---------------------------------------------------------- fusion_upgrade

    /** 融合等级消耗（EBC）与封顶等级：按稀有度一行，见 {@code util.FusionUpgradeUtil}。 */
    public static final ForgeConfigSpec.IntValue EBC_COMMON;
    public static final ForgeConfigSpec.IntValue EBC_UNCOMMON;
    public static final ForgeConfigSpec.IntValue EBC_RARE;
    public static final ForgeConfigSpec.IntValue EBC_EPIC;
    public static final ForgeConfigSpec.IntValue EBC_RIFT;
    public static final ForgeConfigSpec.IntValue MAX_LEVEL_COMMON;
    public static final ForgeConfigSpec.IntValue MAX_LEVEL_UNCOMMON;
    public static final ForgeConfigSpec.IntValue MAX_LEVEL_RARE;
    public static final ForgeConfigSpec.IntValue MAX_LEVEL_EPIC;
    public static final ForgeConfigSpec.IntValue MAX_LEVEL_RIFT;

    /** 不参与等级缩放的属性注册名（开关/阈值类属性）。 */
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> LEVEL_SCALE_BLACKLIST;

    // ---------------------------------------------------------- 饰品数值键（由搬运切片追加）

    public static final ForgeConfigSpec.DoubleValue CHAMBER_SNIPER_DAMAGE_BOOST;
    public static final ForgeConfigSpec.DoubleValue CHAMBER_PRIME_SNIPER_DAMAGE_BOOST;

    public static final ForgeConfigSpec.DoubleValue BLAZE_STORM_EXPLOSION_RADIUS_BOOST;
    public static final ForgeConfigSpec.DoubleValue BLAZE_STORM_EXPLOSION_DAMAGE_BOOST;
    public static final ForgeConfigSpec.DoubleValue BLAZE_STORM_EXPLOSION_ENABLED;
    public static final ForgeConfigSpec.DoubleValue BLAZE_STORM_PRIME_EXPLOSION_RADIUS_BOOST;
    public static final ForgeConfigSpec.DoubleValue BLAZE_STORM_PRIME_EXPLOSION_DAMAGE_BOOST;
    public static final ForgeConfigSpec.DoubleValue BLAZE_STORM_PRIME_EXPLOSION_ENABLED;

    public static final ForgeConfigSpec.IntValue ARGON_SCOPE_DURATION;
    public static final ForgeConfigSpec.IntValue GILDED_ARGON_SCOPE_DURATION;
    public static final ForgeConfigSpec.IntValue GILDED_ARGON_SCOPE_MAX_STACKS;

    public static final ForgeConfigSpec.DoubleValue BULLET_SPREAD_BULLET_COUNT_BOOST;
    public static final ForgeConfigSpec.DoubleValue GILDED_BULLET_SPREAD_BULLET_COUNT_BASE;
    public static final ForgeConfigSpec.IntValue GILDED_BULLET_SPREAD_DURATION;
    public static final ForgeConfigSpec.IntValue GILDED_BULLET_SPREAD_MAX_STACKS;

    public static final ForgeConfigSpec.DoubleValue BURST_RELOAD_RELOAD_SPEED_BOOST;
    public static final ForgeConfigSpec.DoubleValue BURST_RELOAD_PRIME_RELOAD_SPEED_BOOST;

    public static final ForgeConfigSpec.DoubleValue DESTRUCTION_CRIT_DAMAGE;
    public static final ForgeConfigSpec.DoubleValue DESTRUCTION_PRIME_CRIT_DAMAGE;

    public static final ForgeConfigSpec.DoubleValue CLOSE_RANGE_SHOT_DAMAGE_BOOST;
    public static final ForgeConfigSpec.DoubleValue CLOSE_COMBAT_PRIME_SHOTGUN_DAMAGE_BOOST;

    public static final ForgeConfigSpec.IntValue HYDRAULIC_CROSSHAIR_DURATION;
    public static final ForgeConfigSpec.IntValue GILDED_HYDRAULIC_CROSSHAIR_DURATION;
    public static final ForgeConfigSpec.IntValue GILDED_HYDRAULIC_CROSSHAIR_MAX_STACKS;

    public static final ForgeConfigSpec.DoubleValue INFERNAL_CHAMBER_BULLET_COUNT_BOOST;
    public static final ForgeConfigSpec.DoubleValue GILDED_INFERNAL_CHAMBER_BULLET_COUNT_BASE;
    public static final ForgeConfigSpec.IntValue GILDED_INFERNAL_CHAMBER_DURATION;
    public static final ForgeConfigSpec.IntValue GILDED_INFERNAL_CHAMBER_MAX_STACKS;

    public static final ForgeConfigSpec.DoubleValue MAGAZINE_BOOST_CAPACITY_BOOST;
    public static final ForgeConfigSpec.DoubleValue MAGAZINE_BOOST_PRIME_CAPACITY_BOOST;

    public static final ForgeConfigSpec.DoubleValue OPPRESSION_POINT_MELEE_DAMAGE_BOOST;
    public static final ForgeConfigSpec.DoubleValue OPPRESSION_POINT_PRIME_MELEE_DAMAGE_BOOST;

    public static final ForgeConfigSpec.DoubleValue PISTOL_MASTERY_CRIT_CHANCE;
    public static final ForgeConfigSpec.DoubleValue PISTOL_MASTERY_PRIME_CRIT_CHANCE;

    public static final ForgeConfigSpec.DoubleValue RIFLING_DAMAGE_BOOST;
    public static final ForgeConfigSpec.DoubleValue MERGED_RIFLING_DAMAGE_BOOST;
    public static final ForgeConfigSpec.DoubleValue MERGED_RIFLING_MOVEMENT_SPEED_BOOST;

    public static final ForgeConfigSpec.DoubleValue SHOTGUN_EXPANSION_CAPACITY_BOOST;
    public static final ForgeConfigSpec.DoubleValue SHOTGUN_EXPANSION_PRIME_CAPACITY_BOOST;

    public static final ForgeConfigSpec.DoubleValue SOLDIER_BASIC_TAG_DAMAGE_BOOST;
    public static final ForgeConfigSpec.DoubleValue SOLDIER_SPECIFIC_TAG_DAMAGE_BOOST;

    public static final ForgeConfigSpec.DoubleValue SPLIT_CHAMBER_BULLET_COUNT_BOOST;
    public static final ForgeConfigSpec.DoubleValue GILDED_SPLIT_CHAMBER_BULLET_COUNT_BASE;
    public static final ForgeConfigSpec.IntValue GILDED_SPLIT_CHAMBER_DURATION;
    public static final ForgeConfigSpec.IntValue GILDED_SPLIT_CHAMBER_MAX_STACKS;

    public static final ForgeConfigSpec.DoubleValue SWORD_WIND_MELEE_RANGE_BOOST;
    public static final ForgeConfigSpec.DoubleValue SWORD_WIND_PRIME_MELEE_RANGE_BOOST;

    public static final ForgeConfigSpec.DoubleValue TACTICAL_RELOAD_RELOAD_SPEED_BOOST;
    public static final ForgeConfigSpec.DoubleValue TACTICAL_RELOAD_PRIME_RELOAD_SPEED_BOOST;

    public static final ForgeConfigSpec.DoubleValue CONDITION_OVERLOAD_PER_HARMFUL;

    public static final ForgeConfigSpec.DoubleValue CRITICAL_DELAY_CRIT_CHANCE_BOOST;
    public static final ForgeConfigSpec.DoubleValue CRITICAL_DELAY_FIRE_RATE_REDUCTION;

    public static final ForgeConfigSpec.DoubleValue HOLLOW_POINT_CRIT_DAMAGE;
    public static final ForgeConfigSpec.DoubleValue HOLLOW_POINT_PISTOL_DAMAGE_REDUCTION;

    public static final ForgeConfigSpec.DoubleValue LETHAL_CRIT_CRIT_CHANCE;

    public static final ForgeConfigSpec.DoubleValue OVERLOADED_MAGAZINE_CAPACITY_BOOST;
    public static final ForgeConfigSpec.DoubleValue OVERLOADED_MAGAZINE_RELOAD_SPEED_REDUCTION;

    public static final ForgeConfigSpec.IntValue SHARP_AMMO_DURATION;
    public static final ForgeConfigSpec.IntValue SHARP_BULLET_DURATION;

    public static final ForgeConfigSpec.DoubleValue THUNDER_BARREL_CRIT_CHANCE;
    public static final ForgeConfigSpec.DoubleValue THUNDER_BARREL_PRIME_CRIT_CHANCE;

    public static final ForgeConfigSpec.DoubleValue CORRUPT_MAGAZINE_CAPACITY_BOOST;
    public static final ForgeConfigSpec.DoubleValue CORRUPT_MAGAZINE_RELOAD_SPEED_REDUCTION;

    public static final ForgeConfigSpec.DoubleValue INFECTED_MAGAZINE_CAPACITY_BOOST;
    public static final ForgeConfigSpec.DoubleValue INFECTED_MAGAZINE_RELOAD_SPEED_REDUCTION;

    public static final ForgeConfigSpec.DoubleValue TANDEM_MAGAZINE_CAPACITY_BOOST;
    public static final ForgeConfigSpec.DoubleValue TANDEM_MAGAZINE_PRIME_CAPACITY_BOOST;

    public static final ForgeConfigSpec.DoubleValue DEPLETED_RELOAD_MAGAZINE_CAPACITY_PENALTY;
    public static final ForgeConfigSpec.DoubleValue DEPLETED_RELOAD_RELOAD_SPEED_BOOST;

    public static final ForgeConfigSpec.DoubleValue SUSTAINED_FIRE_RELOAD_SPEED_BOOST;

    public static final ForgeConfigSpec.DoubleValue FEROCIOUS_EXTENSION_RANGE_BOOST;

    public static final ForgeConfigSpec.DoubleValue ALLOY_DRILL_ARMOR_PENETRATION_BOOST;

    public static final ForgeConfigSpec.DoubleValue CAREFUL_HEART_LAUNCHER_DAMAGE_BOOST;
    public static final ForgeConfigSpec.DoubleValue CAREFUL_HEART_EXPLOSION_DAMAGE_BOOST;
    public static final ForgeConfigSpec.DoubleValue CAREFUL_HEART_EXPLOSION_RADIUS_BOOST;
    public static final ForgeConfigSpec.DoubleValue CAREFUL_HEART_EXPLOSION_ENABLED;

    public static final ForgeConfigSpec.DoubleValue DEADLY_SURGE_FIRE_RATE_BOOST;
    public static final ForgeConfigSpec.DoubleValue DEADLY_SURGE_BULLET_COUNT_BOOST;

    public static final ForgeConfigSpec.DoubleValue DESPICABLE_ACCELERATION_FIRE_RATE_BOOST;
    public static final ForgeConfigSpec.DoubleValue DESPICABLE_ACCELERATION_DAMAGE_REDUCTION;

    public static final ForgeConfigSpec.DoubleValue DISMEMBERMENT_CRIT_DAMAGE;

    public static final ForgeConfigSpec.DoubleValue EVIL_ACCURACY_RECOIL_REDUCTION;
    public static final ForgeConfigSpec.DoubleValue EVIL_ACCURACY_FIRE_RATE_REDUCTION;

    public static final ForgeConfigSpec.IntValue FRAGMENT_SHOT_DURATION;

    public static final ForgeConfigSpec.DoubleValue GILDED_MARKSMAN_PER_HARMFUL;
    public static final ForgeConfigSpec.DoubleValue GILDED_RIFLE_APTITUDE_PER_HARMFUL;
    public static final ForgeConfigSpec.DoubleValue GILDED_SHOTGUN_SAVVY_PER_HARMFUL;

    static {
        final ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();

        builder.push("curio_conflicts");
        builder.comment(
                "跨物品互斥规则，格式 \"a=b\"（物品注册名，tcc: 前缀可省略）。",
                "规则按物品生效，自动包含该物品的全部变体。",
                "同宿主内不同变体的互斥由物品本身保证，不需要写在这里。");
        CONFLICT_RULES = builder.defineList("conflictRules",
                List.of("critical_delay=thunder_barrel", "critical_delay=pistol_mastery"),
                o -> o instanceof String s && s.contains("="));
        builder.pop();

        // ---------------------------------------------------------- fusion_upgrade

        builder.push("fusion_upgrade");
        builder.comment("融合升级系统配置（饰品等级升级）。键名照抄旧 fusion_upgrade 段，仅去掉 snake_case 与其他段统一为驼峰。");

        EBC_COMMON = builder.comment("COMMON 稀有度 EBC（基础内融核心消耗）(默认: 10)")
                .defineInRange("ebcCommon", 10, 1, 10000);
        EBC_UNCOMMON = builder.comment("UNCOMMON 稀有度 EBC (默认: 20)")
                .defineInRange("ebcUncommon", 20, 1, 10000);
        EBC_RARE = builder.comment("RARE 稀有度 EBC (默认: 30)")
                .defineInRange("ebcRare", 30, 1, 10000);
        EBC_EPIC = builder.comment("EPIC 稀有度 EBC (默认: 40)")
                .defineInRange("ebcEpic", 40, 1, 10000);
        EBC_RIFT = builder.comment("RIFT 稀有度（裂罅）EBC，与传说一致 (默认: 40)")
                .defineInRange("ebcRift", 40, 1, 10000);

        MAX_LEVEL_COMMON = builder.comment("COMMON 稀有度封顶等级 (默认: 10)")
                .defineInRange("maxLevelCommon", 10, 0, 100);
        MAX_LEVEL_UNCOMMON = builder.comment("UNCOMMON 稀有度封顶等级 (默认: 10)")
                .defineInRange("maxLevelUncommon", 10, 0, 100);
        MAX_LEVEL_RARE = builder.comment("RARE 稀有度封顶等级 (默认: 12)")
                .defineInRange("maxLevelRare", 12, 0, 100);
        MAX_LEVEL_EPIC = builder.comment("EPIC 稀有度封顶等级 (默认: 12)")
                .defineInRange("maxLevelEpic", 12, 0, 100);
        MAX_LEVEL_RIFT = builder.comment("RIFT 稀有度（裂罅）封顶等级 (默认: 12)")
                .defineInRange("maxLevelRift", 12, 0, 100);

        LEVEL_SCALE_BLACKLIST = builder
                .comment("不参与融合等级缩放的属性注册名（开关 / 阈值类属性，例如 taa:explosion_enabled 这种 > 2.0 视为开启的）",
                        "默认值：taa:explosion_enabled, taa:ignitefire, taa:silencenew, taa:explosion_knockbacknew, taa:explosion_destroy_blocknew")
                .defineListAllowEmpty("levelScaleBlacklist",
                        List.of("taa:explosion_enabled", "taa:ignitefire", "taa:silencenew",
                                "taa:explosion_knockbacknew", "taa:explosion_destroy_blocknew"),
                        o -> o instanceof String);
        builder.pop();

        // ---------------------------------------------------------- chamber

        builder.comment("Chamber 家族：狙击枪弹匣满时提供的子弹伤害加成（MULTIPLY_BASE，随融合等级缩放）。");
        builder.push("chamber");
        CHAMBER_SNIPER_DAMAGE_BOOST = builder
                .comment("chamber 变体的每级子弹伤害加成 (默认: 0.03 = +3%)")
                .defineInRange("sniperDamageBoost", 0.03D, -1.0D, 100.0D);

        builder.push("chamber_prime");
        CHAMBER_PRIME_SNIPER_DAMAGE_BOOST = builder
                .comment("chamber_prime 变体的每级子弹伤害加成 (默认: 0.08 = +8%)")
                .defineInRange("sniperDamageBoost", 0.08D, -1.0D, 100.0D);
        builder.pop();

        builder.pop();

        // ---------------------------------------------------------- blaze_storm

        builder.comment("BlazeStorm 家族：爆炸范围 / 爆炸伤害 / 爆炸启用阈值。");
        builder.push("blaze_storm");
        BLAZE_STORM_EXPLOSION_RADIUS_BOOST = builder
                .comment("blaze_storm 变体的每级爆炸范围加成 (默认: 0.02 = +2%)")
                .defineInRange("explosionRadiusBoost", 0.02D, -1.0D, 100.0D);
        BLAZE_STORM_EXPLOSION_DAMAGE_BOOST = builder
                .comment("blaze_storm 变体的每级爆炸伤害加成 (默认: 0.02 = +2%)")
                .defineInRange("explosionDamageBoost", 0.02D, -1.0D, 100.0D);
        BLAZE_STORM_EXPLOSION_ENABLED = builder
                .comment("blaze_storm 变体的爆炸启用阈值：不随融合等级缩放，属性 > 2.0 判定为开启 (默认: 2.0)")
                .defineInRange("explosionEnabled", 2.0D, -1.0D, 100.0D);

        builder.push("blaze_storm_prime");
        BLAZE_STORM_PRIME_EXPLOSION_RADIUS_BOOST = builder
                .comment("blaze_storm_prime 变体的每级爆炸范围加成 (默认: 0.05 = +5%)")
                .defineInRange("explosionRadiusBoost", 0.05D, -1.0D, 100.0D);
        BLAZE_STORM_PRIME_EXPLOSION_DAMAGE_BOOST = builder
                .comment("blaze_storm_prime 变体的每级爆炸伤害加成 (默认: 0.05 = +5%)")
                .defineInRange("explosionDamageBoost", 0.05D, -1.0D, 100.0D);
        BLAZE_STORM_PRIME_EXPLOSION_ENABLED = builder
                .comment("blaze_storm_prime 变体的爆炸启用阈值：不随融合等级缩放，属性 > 2.0 判定为开启 (默认: 2.0)")
                .defineInRange("explosionEnabled", 2.0D, -1.0D, 100.0D);
        builder.pop();

        builder.pop();

        // ---------------------------------------------------------- argon_scope

        builder.comment("ArgonScope 家族：暴击几率 Buff 的持续时长与叠加上限。");
        builder.push("argon_scope");
        ARGON_SCOPE_DURATION = builder
                .comment("argon_scope 变体爆头后暴击几率 Buff 的持续秒数 (默认: 9)")
                .defineInRange("duration", 9, 1, 300);

        builder.push("gilded_argon_scope");
        GILDED_ARGON_SCOPE_DURATION = builder
                .comment("gilded_argon_scope 变体 Buff 的持续秒数 (默认: 12)")
                .defineInRange("duration", 12, 1, 300);
        GILDED_ARGON_SCOPE_MAX_STACKS = builder
                .comment("gilded_argon_scope 变体 Buff 的最大总叠层数，按 EPIC 封顶等级换算成每级层数 (默认: 60)")
                .defineInRange("maxStacks", 60, 1, 200);
        builder.pop();

        builder.pop();

        // ---------------------------------------------------------- bullet_spread

        builder.comment("BulletSpread 家族：弹丸数量加成。");
        builder.push("bullet_spread");
        BULLET_SPREAD_BULLET_COUNT_BOOST = builder
                .comment("bullet_spread 变体的每级弹丸数量加成（ADDITION，默认: 0.09）")
                .defineInRange("bulletCountBoost", 0.09D, -1.0D, 100.0D);

        builder.push("gilded_bullet_spread");
        GILDED_BULLET_SPREAD_BULLET_COUNT_BASE = builder
                .comment("gilded_bullet_spread 变体的每级弹丸数量加成（MULTIPLY_BASE，默认: 0.09）")
                .defineInRange("bulletCountBase", 0.09D, -1.0D, 100.0D);
        GILDED_BULLET_SPREAD_DURATION = builder
                .comment("gilded_bullet_spread 击杀后弹丸数量 Buff 的持续秒数 (默认: 20)")
                .defineInRange("duration", 20, 1, 300);
        GILDED_BULLET_SPREAD_MAX_STACKS = builder
                .comment("gilded_bullet_spread Buff 的最大总叠层数，按 EPIC 封顶等级换算成每级层数 (默认: 48)")
                .defineInRange("maxStacks", 48, 1, 200);
        builder.pop();

        builder.pop();

        // ---------------------------------------------------------- burst_reload

        builder.comment("BurstReload 家族：装填速度加成（ADDITION，负值=更快）。");
        builder.push("burst_reload");
        BURST_RELOAD_RELOAD_SPEED_BOOST = builder
                .comment("burst_reload 变体的每级装填速度加成 (默认: -0.03)")
                .defineInRange("reloadSpeedBoost", -0.03D, -1.0D, 100.0D);

        builder.push("burst_reload_prime");
        BURST_RELOAD_PRIME_RELOAD_SPEED_BOOST = builder
                .comment("burst_reload_prime 变体的每级装填速度加成 (默认: -0.04)")
                .defineInRange("reloadSpeedBoost", -0.04D, -1.0D, 100.0D);
        builder.pop();

        builder.pop();

        // ---------------------------------------------------------- destruction

        builder.comment("Destruction 家族：霰弹枪暴击伤害加成（MULTIPLY_BASE，随融合等级缩放）。");
        builder.push("destruction");
        DESTRUCTION_CRIT_DAMAGE = builder
                .comment("destruction 变体的每级暴击伤害加成 (默认: 0.05 = +5%)")
                .defineInRange("critDamage", 0.05D, -1.0D, 100.0D);

        builder.push("destruction_prime");
        DESTRUCTION_PRIME_CRIT_DAMAGE = builder
                .comment("destruction_prime 变体的每级暴击伤害加成 (默认: 0.09 = +9%)")
                .defineInRange("critDamage", 0.09D, -1.0D, 100.0D);
        builder.pop();

        builder.pop();

        // ---------------------------------------------------------- close_range_shot

        builder.comment("CloseRangeShot 家族：霰弹枪伤害加成（ADDITION，随融合等级缩放）。");
        builder.push("close_range_shot");
        CLOSE_RANGE_SHOT_DAMAGE_BOOST = builder
                .comment("close_range_shot 变体的每级霰弹枪伤害加成 (默认: 0.08 = +8%)")
                .defineInRange("damageBoost", 0.08D, -1.0D, 100.0D);

        builder.push("close_combat_prime");
        CLOSE_COMBAT_PRIME_SHOTGUN_DAMAGE_BOOST = builder
                .comment("close_combat_prime 变体的每级霰弹枪伤害加成 (默认: 0.13 = +13%)")
                .defineInRange("shotgunDamageBoost", 0.13D, -1.0D, 100.0D);
        builder.pop();

        builder.pop();

        // ---------------------------------------------------------- hydraulic_crosshair

        builder.comment("HydraulicCrosshair 家族：装备期间无常驻属性，只有爆头/击杀 Buff 的持续与叠层。");
        builder.push("hydraulic_crosshair");
        HYDRAULIC_CROSSHAIR_DURATION = builder
                .comment("hydraulic_crosshair 爆头后暴击几率 Buff 的持续秒数 (默认: 9)")
                .defineInRange("duration", 9, 1, 300);

        builder.push("gilded_hydraulic_crosshair");
        GILDED_HYDRAULIC_CROSSHAIR_DURATION = builder
                .comment("gilded_hydraulic_crosshair 爆头/击杀 Buff 的持续秒数 (默认: 12)")
                .defineInRange("duration", 12, 1, 300);
        GILDED_HYDRAULIC_CROSSHAIR_MAX_STACKS = builder
                .comment("gilded_hydraulic_crosshair 击杀 Buff 的最大总叠层数，按 EPIC 封顶等级换算成每级层数 (默认: 60)")
                .defineInRange("maxStacks", 60, 1, 200);
        builder.pop();

        builder.pop();

        // ---------------------------------------------------------- infernal_chamber

        builder.comment("InfernalChamber 家族：霰弹枪弹头数量加成（随融合等级缩放）。");
        builder.push("infernal_chamber");
        INFERNAL_CHAMBER_BULLET_COUNT_BOOST = builder
                .comment("infernal_chamber 变体的每级弹头数量加成（ADDITION，默认: 0.09）")
                .defineInRange("bulletCountBoost", 0.09D, -1.0D, 100.0D);

        builder.push("gilded_infernal_chamber");
        GILDED_INFERNAL_CHAMBER_BULLET_COUNT_BASE = builder
                .comment("gilded_infernal_chamber 变体的每级弹头数量加成（MULTIPLY_BASE，默认: 0.09）")
                .defineInRange("bulletCountBase", 0.09D, -1.0D, 100.0D);
        GILDED_INFERNAL_CHAMBER_DURATION = builder
                .comment("gilded_infernal_chamber 击杀后弹头数量 Buff 的持续秒数 (默认: 20)")
                .defineInRange("duration", 20, 1, 300);
        GILDED_INFERNAL_CHAMBER_MAX_STACKS = builder
                .comment("gilded_infernal_chamber Buff 的最大总叠层数，按 EPIC 封顶等级换算成每级层数 (默认: 60)")
                .defineInRange("maxStacks", 60, 1, 200);
        builder.pop();

        builder.pop();

        // ---------------------------------------------------------- magazine_boost

        builder.comment("MagazineBoost 家族：弹匣容量加成（ADDITION，随融合等级缩放）。");
        builder.push("magazine_boost");
        MAGAZINE_BOOST_CAPACITY_BOOST = builder
                .comment("magazine_boost 变体的每级弹匣容量加成 (默认: 0.03 = +3%)")
                .defineInRange("capacityBoost", 0.03D, -1.0D, 100.0D);

        builder.push("magazine_boost_prime");
        MAGAZINE_BOOST_PRIME_CAPACITY_BOOST = builder
                .comment("magazine_boost_prime 变体的每级弹匣容量加成 (默认: 0.04 = +4%)")
                .defineInRange("capacityBoost", 0.04D, -1.0D, 100.0D);
        builder.pop();

        builder.pop();

        // ---------------------------------------------------------- oppression_point

        builder.comment("OppressionPoint 家族：近战攻击伤害加成（MULTIPLY_BASE，随融合等级缩放）。");
        builder.push("oppression_point");
        OPPRESSION_POINT_MELEE_DAMAGE_BOOST = builder
                .comment("oppression_point 变体的每级近战伤害加成 (默认: 0.11 = +11%)")
                .defineInRange("meleeDamageBoost", 0.11D, -1.0D, 100.0D);

        builder.push("oppression_point_prime");
        OPPRESSION_POINT_PRIME_MELEE_DAMAGE_BOOST = builder
                .comment("oppression_point_prime 变体的每级近战伤害加成 (默认: 0.13 = +13%)")
                .defineInRange("meleeDamageBoost", 0.13D, -1.0D, 100.0D);
        builder.pop();

        builder.pop();

        // ---------------------------------------------------------- pistol_mastery

        builder.comment("PistolMastery 家族：手枪暴击几率加成（MULTIPLY_BASE，随融合等级缩放）。");
        builder.push("pistol_mastery");
        PISTOL_MASTERY_CRIT_CHANCE = builder
                .comment("pistol_mastery 变体的每级暴击几率加成 (默认: 0.11 = +11%)")
                .defineInRange("critChance", 0.11D, -1.0D, 100.0D);

        builder.push("pistol_mastery_prime");
        PISTOL_MASTERY_PRIME_CRIT_CHANCE = builder
                .comment("pistol_mastery_prime 变体的每级暴击几率加成 (默认: 0.14 = +14%)")
                .defineInRange("critChance", 0.14D, -1.0D, 100.0D);
        builder.pop();

        builder.pop();

        // ---------------------------------------------------------- rifling

        builder.comment("Rifling 家族：步枪/狙击枪/冲锋枪/机枪/重型武器伤害加成（ADDITION，随融合等级缩放）。");
        builder.push("rifling");
        RIFLING_DAMAGE_BOOST = builder
                .comment("rifling 变体的每级伤害加成 (默认: 0.15 = +15%)")
                .defineInRange("damageBoost", 0.15D, -1.0D, 100.0D);

        builder.push("merged_rifling");
        MERGED_RIFLING_DAMAGE_BOOST = builder
                .comment("merged_rifling 变体的每级伤害加成 (默认: 0.12 = +12%)")
                .defineInRange("damageBoost", 0.12D, -1.0D, 100.0D);
        MERGED_RIFLING_MOVEMENT_SPEED_BOOST = builder
                .comment("merged_rifling 变体的每级持枪移动速度加成 (默认: 0.02 = +2%)")
                .defineInRange("movementSpeedBoost", 0.02D, -1.0D, 100.0D);
        builder.pop();

        builder.pop();

        // ---------------------------------------------------------- shotgun_expansion

        builder.comment("ShotgunExpansion 家族：霰弹枪弹匣容量加成（ADDITION，随融合等级缩放）。");
        builder.push("shotgun_expansion");
        SHOTGUN_EXPANSION_CAPACITY_BOOST = builder
                .comment("shotgun_expansion 变体的每级弹匣容量加成 (默认: 0.06 = +6%)")
                .defineInRange("capacityBoost", 0.06D, -1.0D, 100.0D);

        builder.push("shotgun_expansion_prime");
        SHOTGUN_EXPANSION_PRIME_CAPACITY_BOOST = builder
                .comment("shotgun_expansion_prime 变体的每级弹匣容量加成 (默认: 0.09 = +9%)")
                .defineInRange("capacityBoost", 0.09D, -1.0D, 100.0D);
        builder.pop();

        builder.pop();

        // ---------------------------------------------------------- soldier_basic_tag

        builder.comment("SoldierBasicTag 家族：全枪械伤害加成（MULTIPLY_BASE，随融合等级缩放）。");
        builder.push("soldier_basic_tag");
        SOLDIER_BASIC_TAG_DAMAGE_BOOST = builder
                .comment("soldier_basic_tag 变体的每级伤害加成 (默认: 0.03 = +3%)")
                .defineInRange("damageBoost", 0.03D, -1.0D, 100.0D);

        builder.push("soldier_specific_tag");
        SOLDIER_SPECIFIC_TAG_DAMAGE_BOOST = builder
                .comment("soldier_specific_tag 变体的每级伤害加成 (默认: 0.04 = +4%)")
                .defineInRange("damageBoost", 0.04D, -1.0D, 100.0D);
        builder.pop();

        builder.pop();

        // ---------------------------------------------------------- split_chamber

        builder.comment("SplitChamber 家族：弹头数量加成（base 档 ADDITION / 镀层档 MULTIPLY_BASE，随融合等级缩放）。");
        builder.push("split_chamber");
        SPLIT_CHAMBER_BULLET_COUNT_BOOST = builder
                .comment("split_chamber 变体的每级弹头数量加成（ADDITION，默认: 0.07）")
                .defineInRange("bulletCountBoost", 0.07D, -1.0D, 100.0D);

        builder.push("gilded_split_chamber");
        GILDED_SPLIT_CHAMBER_BULLET_COUNT_BASE = builder
                .comment("gilded_split_chamber 变体的每级弹头数量加成（MULTIPLY_BASE，默认: 0.06）")
                .defineInRange("bulletCountBase", 0.06D, -1.0D, 100.0D);
        GILDED_SPLIT_CHAMBER_DURATION = builder
                .comment("gilded_split_chamber 击杀后弹头数量 Buff 的持续秒数 (默认: 20)")
                .defineInRange("duration", 20, 1, 300);
        GILDED_SPLIT_CHAMBER_MAX_STACKS = builder
                .comment("gilded_split_chamber Buff 的最大总叠层数，按 EPIC 封顶等级换算成每级层数 (默认: 60)")
                .defineInRange("maxStacks", 60, 1, 200);
        builder.pop();

        builder.pop();

        // ---------------------------------------------------------- sword_wind

        builder.comment("SwordWind 家族：近战交互距离加成（ADDITION，随融合等级缩放）。");
        builder.push("sword_wind");
        SWORD_WIND_MELEE_RANGE_BOOST = builder
                .comment("sword_wind 变体的每级近战距离加成 (默认: 0.1)")
                .defineInRange("meleeRangeBoost", 0.1D, -1.0D, 100.0D);

        builder.push("sword_wind_prime");
        SWORD_WIND_PRIME_MELEE_RANGE_BOOST = builder
                .comment("sword_wind_prime 变体的每级近战距离加成 (默认: 0.23)")
                .defineInRange("meleeRangeBoost", 0.23D, -1.0D, 100.0D);
        builder.pop();

        builder.pop();

        // ---------------------------------------------------------- tactical_reload

        builder.comment("TacticalReload 家族：霰弹枪装填时间加成（ADDITION，负值=更快）。");
        builder.push("tactical_reload");
        TACTICAL_RELOAD_RELOAD_SPEED_BOOST = builder
                .comment("tactical_reload 变体的每级装填时间加成 (默认: -0.06 = -6%)")
                .defineInRange("reloadSpeedBoost", -0.06D, -1.0D, 100.0D);

        builder.push("tactical_reload_prime");
        TACTICAL_RELOAD_PRIME_RELOAD_SPEED_BOOST = builder
                .comment("tactical_reload_prime 变体的每级装填时间加成 (默认: -0.07 = -7%)")
                .defineInRange("reloadSpeedBoost", -0.07D, -1.0D, 100.0D);
        builder.pop();

        builder.pop();

        // ---------------------------------------------------------- condition_overload

        builder.comment("ConditionOverload 家族：目标每有一种负面效果就乘算一次伤害（LivingHurtEvent 内计算，宿主无常驻属性）。");
        builder.push("condition_overload");
        CONDITION_OVERLOAD_PER_HARMFUL = builder
                .comment("每负面效果种数增伤比例 (0 级基础值: 0.06 = 6.2%)")
                .defineInRange("perHarmful", 0.06D, -1.0D, 100.0D);
        builder.pop();

        // ---------------------------------------------------------- critical_delay

        builder.comment("CriticalDelay 家族：暴击几率加成（MULTIPLY_BASE）与射速降低（MULTIPLY_BASE，默认负值）。");
        builder.push("critical_delay");
        CRITICAL_DELAY_CRIT_CHANCE_BOOST = builder
                .comment("暴击几率加成 (0 级基础值: 0.15 = 15.4%)")
                .defineInRange("critChanceBoost", 0.15D, -1.0D, 100.0D);
        CRITICAL_DELAY_FIRE_RATE_REDUCTION = builder
                .comment("射速降低 (0 级基础值: -0.02 = -1.5%)")
                .defineInRange("fireRateReduction", -0.02D, -1.0D, 0.0D);
        builder.pop();

        // ---------------------------------------------------------- hollow_point

        builder.comment("HollowPoint 家族：暴击伤害加成（MULTIPLY_BASE）与手枪伤害降低（MULTIPLY_BASE，默认负值）。");
        builder.push("hollow_point");
        HOLLOW_POINT_CRIT_DAMAGE = builder
                .comment("暴击伤害加成 (0 级基础值: 0.05 = 4.6%)")
                .defineInRange("critDamage", 0.05D, -1.0D, 100.0D);
        HOLLOW_POINT_PISTOL_DAMAGE_REDUCTION = builder
                .comment("手枪伤害降低 (0 级基础值: -0.01 = -1.2%)")
                .defineInRange("pistolDamageReduction", -0.01D, -1.0D, 0.0D);
        builder.pop();

        // ---------------------------------------------------------- lethal_crit

        builder.comment("LethalCrit 家族：暴击几率加成（MULTIPLY_BASE，随融合等级缩放）。");
        builder.push("lethal_crit");
        LETHAL_CRIT_CRIT_CHANCE = builder
                .comment("暴击几率加成 (0 级基础值: 0.14 = 13.6%)")
                .defineInRange("critChance", 0.14D, -1.0D, 100.0D);
        builder.pop();

        // ---------------------------------------------------------- overloaded_magazine

        builder.comment("OverloadedMagazine 家族：霰弹枪弹匣容量加成与装填时间增加（均 ADDITION）。");
        builder.push("overloaded_magazine");
        OVERLOADED_MAGAZINE_CAPACITY_BOOST = builder
                .comment("霰弹枪弹匣容量加成 (0 级基础值: 0.046 = 4.6%)")
                .defineInRange("capacityBoost", 0.05D, -1.0D, 100.0D);
        OVERLOADED_MAGAZINE_RELOAD_SPEED_REDUCTION = builder
                .comment("装填时间增加 (0 级基础值: +0.014 = +1.4%)")
                .defineInRange("reloadSpeedReduction", 0.01D, -1.0D, 1.0D);
        builder.pop();

        // ---------------------------------------------------------- sharp_ammo

        builder.comment("SharpAmmo 家族：击杀后手枪暴击伤害 Buff 的持续秒数（数值由 tcc:sharp_ammo 效果提供）。");
        builder.push("sharp_ammo");
        SHARP_AMMO_DURATION = builder
                .comment("Buff持续时间(秒) (默认: 9)")
                .defineInRange("duration", 9, 1, 300);
        builder.pop();

        // ---------------------------------------------------------- sharp_bullet

        builder.comment("SharpBullet 家族：击杀后步枪暴击伤害 Buff 的持续秒数（数值由 tcc:sharp_bullet 效果提供）。");
        builder.push("sharp_bullet");
        SHARP_BULLET_DURATION = builder
                .comment("Buff持续时间(秒) (默认: 9)")
                .defineInRange("duration", 9, 1, 300);
        builder.pop();

        // ---------------------------------------------------------- thunder_barrel

        builder.comment("ThunderBarrel 家族：霰弹枪暴击几率加成（MULTIPLY_BASE，随融合等级缩放）。");
        builder.push("thunder_barrel");
        THUNDER_BARREL_CRIT_CHANCE = builder
                .comment("暴击几率加成 (0 级基础值: 0.08 = 8.2%)")
                .defineInRange("critChance", 0.08D, -1.0D, 100.0D);

        builder.push("thunder_barrel_prime");
        THUNDER_BARREL_PRIME_CRIT_CHANCE = builder
                .comment("暴击几率加成 (0 级基础值: 0.13 = 12.7%)")
                .defineInRange("critChance", 0.13D, -1.0D, 100.0D);
        builder.pop();

        builder.pop();

        // ---------------------------------------------------------- corrupt_magazine

        builder.comment("CorruptMagazine 家族：弹匣容量加成与装填时间增加（均 ADDITION）。");
        builder.push("corrupt_magazine");
        CORRUPT_MAGAZINE_CAPACITY_BOOST = builder
                .comment("弹匣容量加成 (0 级基础值: +0.051 = +5.1%)")
                .defineInRange("capacityBoost", 0.05D, -1.0D, 100.0D);
        CORRUPT_MAGAZINE_RELOAD_SPEED_REDUCTION = builder
                .comment("装填时间增加 (0 级基础值: +0.025 = +2.5%)")
                .defineInRange("reloadSpeedReduction", 0.03D, -1.0D, 1.0D);
        builder.pop();

        // ---------------------------------------------------------- infected_magazine

        builder.comment("InfectedMagazine 家族：手枪弹匣容量加成与装填时间增加（均 ADDITION）。");
        builder.push("infected_magazine");
        INFECTED_MAGAZINE_CAPACITY_BOOST = builder
                .comment("手枪弹匣容量加成 (0 级基础值: 0.046 = 4.6%)")
                .defineInRange("capacityBoost", 0.05D, -1.0D, 100.0D);
        INFECTED_MAGAZINE_RELOAD_SPEED_REDUCTION = builder
                .comment("装填时间增加 (0 级基础值: +0.023 = +2.3%)")
                .defineInRange("reloadSpeedReduction", 0.02D, -1.0D, 1.0D);
        builder.pop();

        // ---------------------------------------------------------- tandem_magazine

        builder.comment("TandemMagazine 家族：手枪弹匣容量加成（ADDITION，随融合等级缩放）。");
        builder.push("tandem_magazine");
        TANDEM_MAGAZINE_CAPACITY_BOOST = builder
                .comment("tandem_magazine 变体的每级弹匣容量加成 (0 级基础值: 0.027 = 2.7%)")
                .defineInRange("capacityBoost", 0.03D, -1.0D, 100.0D);

        builder.push("tandem_magazine_prime");
        TANDEM_MAGAZINE_PRIME_CAPACITY_BOOST = builder
                .comment("tandem_magazine_prime 变体的每级弹匣容量加成 (0 级基础值: 0.042 = 4.2%)")
                .defineInRange("capacityBoost", 0.04D, -1.0D, 100.0D);
        builder.pop();

        builder.pop();

        // ---------------------------------------------------------- depleted_reload

        builder.comment("DepletedReload 家族：弹匣容量减少与装填时间加成（均 ADDITION，负值=更快）。");
        builder.push("depleted_reload");
        DEPLETED_RELOAD_MAGAZINE_CAPACITY_PENALTY = builder
                .comment("弹匣容量减少 (0 级基础值: -0.046 = -4.6%)")
                .defineInRange("magazineCapacityPenalty", -0.05D, -1.0D, 0.0D);
        DEPLETED_RELOAD_RELOAD_SPEED_BOOST = builder
                .comment("装填时间加成 (0 级基础值: -0.037 = -3.7%)")
                .defineInRange("reloadSpeedBoost", -0.04D, -1.0D, 100.0D);
        builder.pop();

        // ---------------------------------------------------------- sustained_fire

        builder.comment("SustainedFire 家族：手枪装填时间加成（ADDITION，负值=更快）。");
        builder.push("sustained_fire");
        SUSTAINED_FIRE_RELOAD_SPEED_BOOST = builder
                .comment("手枪装填时间加成 (0 级基础值: -0.044 = -4.4%)")
                .defineInRange("reloadSpeedBoost", -0.04D, -1.0D, 100.0D);
        builder.pop();

        // ---------------------------------------------------------- ferocious_extension

        builder.comment("FerociousExtension 家族：子弹射程加成（MULTIPLY_BASE，随融合等级缩放）。");
        builder.push("ferocious_extension");
        FEROCIOUS_EXTENSION_RANGE_BOOST = builder
                .comment("子弹射程加成 (0 级基础值: 0.109 = 10.9%)")
                .defineInRange("rangeBoost", 0.11D, -1.0D, 100.0D);
        builder.pop();

        // ---------------------------------------------------------- alloy_drill

        builder.comment("AlloyDrill 家族：护甲穿透加成（MULTIPLY_BASE，随融合等级缩放）。");
        builder.push("alloy_drill");
        ALLOY_DRILL_ARMOR_PENETRATION_BOOST = builder
                .comment("护甲穿透加成 (0 级基础值: 0.154 = 15.4%)")
                .defineInRange("armorPenetrationBoost", 0.15D, -1.0D, 100.0D);
        builder.pop();

        // ---------------------------------------------------------- careful_heart

        builder.comment("CarefulHeart 家族：重型武器伤害 / 爆炸伤害 / 爆炸范围加成（均 ADDITION）与爆炸启用阈值。");
        builder.push("careful_heart");
        CAREFUL_HEART_LAUNCHER_DAMAGE_BOOST = builder
                .comment("重型武器伤害加成 (0 级基础值: 0.115 = 11.5%)")
                .defineInRange("launcherDamageBoost", 0.12D, -1.0D, 100.0D);
        CAREFUL_HEART_EXPLOSION_DAMAGE_BOOST = builder
                .comment("爆炸伤害加成 (0 级基础值: 0.115 = 11.5%)")
                .defineInRange("explosionDamageBoost", 0.12D, -1.0D, 100.0D);
        CAREFUL_HEART_EXPLOSION_RADIUS_BOOST = builder
                .comment("爆炸范围加成 (0 级基础值: 0.115 = 11.5%)")
                .defineInRange("explosionRadiusBoost", 0.12D, -1.0D, 100.0D);
        CAREFUL_HEART_EXPLOSION_ENABLED = builder
                .comment("爆炸启用属性：不随融合等级缩放，直接取原值 (默认: 2.0)")
                .defineInRange("explosionEnabled", 2.0D, -1.0D, 100.0D);
        builder.pop();

        // ---------------------------------------------------------- deadly_surge

        builder.comment("DeadlySurge 家族：手枪射速与弹头数量加成（均 ADDITION，随融合等级缩放）。");
        builder.push("deadly_surge");
        DEADLY_SURGE_FIRE_RATE_BOOST = builder
                .comment("手枪射速加成 (0 级基础值: 0.046 = 4.6%)")
                .defineInRange("fireRateBoost", 0.05D, -1.0D, 100.0D);
        DEADLY_SURGE_BULLET_COUNT_BOOST = builder
                .comment("弹头数量加成 (0 级基础值: 0.046 = 4.6%)")
                .defineInRange("bulletCountBoost", 0.05D, -1.0D, 100.0D);
        builder.pop();

        // ---------------------------------------------------------- despicable_acceleration

        builder.comment("DespicableAcceleration 家族：射速加成与伤害惩罚（均 ADDITION，随融合等级缩放）。");
        builder.push("despicable_acceleration");
        DESPICABLE_ACCELERATION_FIRE_RATE_BOOST = builder
                .comment("射击速度加成 (0 级基础值: 0.069 = 6.9%)")
                .defineInRange("fireRateBoost", 0.07D, -1.0D, 100.0D);
        DESPICABLE_ACCELERATION_DAMAGE_REDUCTION = builder
                .comment("伤害降低 (0 级基础值: -0.012 = -1.2%)")
                .defineInRange("damageReduction", -0.01D, -1.0D, 0.0D);
        builder.pop();

        // ---------------------------------------------------------- dismemberment

        builder.comment("Dismemberment 家族：暴击伤害加成（MULTIPLY_BASE，随融合等级缩放）。");
        builder.push("dismemberment");
        DISMEMBERMENT_CRIT_DAMAGE = builder
                .comment("暴击伤害加成 (0 级基础值: 0.08 = 8.2%)")
                .defineInRange("critDamage", 0.08D, -1.0D, 100.0D);
        builder.pop();

        // ---------------------------------------------------------- evil_accuracy

        builder.comment("EvilAccuracy 家族：后坐力降低与射速降低（均 ADDITION，随融合等级缩放）。");
        builder.push("evil_accuracy");
        EVIL_ACCURACY_RECOIL_REDUCTION = builder
                .comment("后坐力降低 (0 级基础值: -0.069 = -6.9%)")
                .defineInRange("recoilReduction", -0.07D, -1.0D, 1.0D);
        EVIL_ACCURACY_FIRE_RATE_REDUCTION = builder
                .comment("射速降低 (0 级基础值: -0.028 = -2.8%)")
                .defineInRange("fireRateReduction", -0.03D, -1.0D, 0.0D);
        builder.pop();

        // ---------------------------------------------------------- fragment_shot

        builder.comment("FragmentShot 家族：击杀后暴击伤害 Buff 的持续时间。");
        builder.push("fragment_shot");
        FRAGMENT_SHOT_DURATION = builder
                .comment("Buff持续时间(秒) (默认: 9)")
                .defineInRange("duration", 9, 1, 300);
        builder.pop();

        // ---------------------------------------------------------- gilded_marksman

        builder.comment("GildedMarksman 家族：每负面效果种数的增伤比例（LivingHurtEvent 乘算，随融合等级缩放）。");
        builder.push("gilded_marksman");
        GILDED_MARKSMAN_PER_HARMFUL = builder
                .comment("每负面效果种数增伤比例 (0 级基础值: 0.03 = 3.1%)")
                .defineInRange("perHarmful", 0.03D, -1.0D, 100.0D);
        builder.pop();

        // ---------------------------------------------------------- gilded_rifle_aptitude

        builder.comment("GildedRifleAptitude 家族：每负面效果种数的增伤比例（LivingHurtEvent 乘算，随融合等级缩放）。");
        builder.push("gilded_rifle_aptitude");
        GILDED_RIFLE_APTITUDE_PER_HARMFUL = builder
                .comment("每负面效果种数增伤比例 (0 级基础值: 0.03 = 3.1%)")
                .defineInRange("perHarmful", 0.03D, -1.0D, 100.0D);
        builder.pop();

        // ---------------------------------------------------------- gilded_shotgun_savvy

        builder.comment("GildedShotgunSavvy 家族：每负面效果种数的增伤比例（LivingHurtEvent 乘算，随融合等级缩放）。");
        builder.push("gilded_shotgun_savvy");
        GILDED_SHOTGUN_SAVVY_PER_HARMFUL = builder
                .comment("每负面效果种数增伤比例 (0 级基础值: 0.03 = 3.1%)")
                .defineInRange("perHarmful", 0.03D, -1.0D, 100.0D);
        builder.pop();

        SPEC = builder.build();
    }

    private TccConfig() {
    }

    /**
     * 注册 COMMON 配置。必须由主类在构造期调用（{@code ModConfig} 只允许在 mod 加载阶段登记）。
     */
    public static void register(FMLJavaModLoadingContext context) {
        context.registerConfig(ModConfig.Type.COMMON, SPEC);
    }
}
