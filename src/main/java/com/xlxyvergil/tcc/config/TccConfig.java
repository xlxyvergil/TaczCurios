package com.xlxyvergil.tcc.config;

import java.util.List;

import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.ModContainer;

/**
 * 本 mod 的 COMMON 配置（文件名 {@code tcc-common.toml}）。
 *
 * <p><b>段结构</b>：配置覆盖枪械配件、商店、方块、融合、Riven 与改装件。改装件按
 * 「57 个宿主顶层段 + 23 个变体子段」组织：宿主 id 的段名与物品 id 完全一致，
 * 变体 id 的段只在「同族两个变体数值不同」时才存在（如 {@code chamber.chamber_prime.*}）。
</p>
 *
 * <p><b>段落组织</b>：开头是 {@code curio_conflicts} 与 {@code fusion_upgrade} 两个全局段，其后的
 * 各宿主数值键按 {@code // ---------------------------------------------------------- <宿主 id>}
 * 注释块集中排列在文件末尾；新增键时只允许在 {@code SPEC = builder.build();} 之前插入，不要打散到别处。</p>
 *
 * <p><b>不要在本类之外新建第二个 spec</b>：同一 mod 出现两份 common 配置会让配置同步与键数校验失效。</p>
 */
public final class TccConfig {

    public static final ModConfigSpec SPEC;

    // ---------------------------------------------------------- curio_conflicts

    /**
     * 跨物品互斥规则，格式 {@code "a=b"}，两侧为物品注册名（可省略 {@code tcc:} 前缀）。
     *
     * <p>规则按<b>物品</b>生效，自动覆盖该物品的全部变体，所以
     * {@code critical_delay=thunder_barrel} 同时禁掉 {@code thunder_barrel} 与
     * {@code thunder_barrel_prime}。同宿主不同变体之间的互斥由 tcclib 的「同一 Item 全域判重」
     * 隐式提供，<b>不需要</b>写进这里。</p>
     */
    public static final ModConfigSpec.ConfigValue<List<? extends String>> CONFLICT_RULES;

    // ---------------------------------------------------------- fusion_upgrade

    /** 融合升级经济（EBC）与等级缩放黑名单；封顶等级只由各变体 JSON 的 maxLevel 决定，不再有 TOML 键。 */
    public static final ModConfigSpec.IntValue EBC_COMMON;
    public static final ModConfigSpec.IntValue EBC_UNCOMMON;
    public static final ModConfigSpec.IntValue EBC_RARE;
    public static final ModConfigSpec.IntValue EBC_EPIC;
    public static final ModConfigSpec.IntValue EBC_RIFT;

    /** 不参与等级缩放的属性注册名（开关/阈值类属性）。 */
    public static final ModConfigSpec.ConfigValue<List<? extends String>> LEVEL_SCALE_BLACKLIST;

        // ---------------------------------------------------------- 改装件数值键

    public static final ModConfigSpec.DoubleValue CHAMBER_SNIPER_DAMAGE_BOOST;
    public static final ModConfigSpec.DoubleValue CHAMBER_PRIME_SNIPER_DAMAGE_BOOST;

    public static final ModConfigSpec.IntValue ARGON_SCOPE_DURATION;
    public static final BuffLevels ARGON_SCOPE_BUFF_LEVELS;
    public static final ModConfigSpec.IntValue GILDED_ARGON_SCOPE_DURATION;
    public static final ModConfigSpec.IntValue GILDED_ARGON_SCOPE_MAX_STACKS;

    public static final ModConfigSpec.IntValue GILDED_BULLET_SPREAD_DURATION;
    public static final ModConfigSpec.IntValue GILDED_BULLET_SPREAD_MAX_STACKS;

    public static final ModConfigSpec.IntValue HYDRAULIC_CROSSHAIR_DURATION;
    public static final BuffLevels HYDRAULIC_CROSSHAIR_BUFF_LEVELS;
    public static final ModConfigSpec.IntValue GILDED_HYDRAULIC_CROSSHAIR_DURATION;
    public static final ModConfigSpec.IntValue GILDED_HYDRAULIC_CROSSHAIR_MAX_STACKS;

    public static final ModConfigSpec.IntValue GILDED_INFERNAL_CHAMBER_DURATION;
    public static final ModConfigSpec.IntValue GILDED_INFERNAL_CHAMBER_MAX_STACKS;

    public static final ModConfigSpec.IntValue GILDED_SPLIT_CHAMBER_DURATION;
    public static final ModConfigSpec.IntValue GILDED_SPLIT_CHAMBER_MAX_STACKS;

    public static final ModConfigSpec.DoubleValue CONDITION_OVERLOAD_PER_HARMFUL;

    public static final ModConfigSpec.IntValue SHARP_AMMO_DURATION;
    public static final BuffLevels SHARP_AMMO_BUFF_LEVELS;
    public static final ModConfigSpec.IntValue SHARP_BULLET_DURATION;
    public static final BuffLevels SHARP_BULLET_BUFF_LEVELS;

    public static final ModConfigSpec.IntValue FRAGMENT_SHOT_DURATION;
    public static final BuffLevels FRAGMENT_SHOT_BUFF_LEVELS;

    public static final ModConfigSpec.DoubleValue GILDED_MARKSMAN_PER_HARMFUL;
    public static final ModConfigSpec.DoubleValue GILDED_RIFLE_APTITUDE_PER_HARMFUL;
    public static final ModConfigSpec.DoubleValue GILDED_SHOTGUN_SAVVY_PER_HARMFUL;

    public static final ModConfigSpec.DoubleValue KIKAKU_ICHIJIN_HEALTH_MULTIPLIER;
    public static final ModConfigSpec.BooleanValue KIKAKU_ICHIJIN_DESTROY_UNBREAKABLE_BLOCKS;
    public static final ModConfigSpec.BooleanValue KIKAKU_ICHIJIN_DESTROY_NORMAL_BLOCKS;

    public static final ModConfigSpec.IntValue LASER_SCOPE_DURATION;
    public static final BuffLevels LASER_SCOPE_BUFF_LEVELS;

    public static final ModConfigSpec.DoubleValue SACRIFICE_OPPRESSION_MELEE_DAMAGE;

    public static final ModConfigSpec.IntValue FUSION_VESSEL_LOOT_NETHER_MIN;
    public static final ModConfigSpec.IntValue FUSION_VESSEL_LOOT_NETHER_MAX;
    public static final ModConfigSpec.IntValue FUSION_VESSEL_LOOT_END_MIN;
    public static final ModConfigSpec.IntValue FUSION_VESSEL_LOOT_END_MAX;
    public static final ModConfigSpec.DoubleValue FUSION_VESSEL_LOOT_NETHER_CHANCE;
    public static final ModConfigSpec.DoubleValue FUSION_VESSEL_LOOT_END_CHANCE;

    public static final ModConfigSpec.DoubleValue RIVEN_LOOT_NETHER_CHANCE;
    public static final ModConfigSpec.DoubleValue RIVEN_LOOT_END_CHANCE;
    public static final ModConfigSpec.DoubleValue RIVEN_LOOT_ANCIENT_CITY_CHANCE;
    public static final ModConfigSpec.BooleanValue RIVEN_LOOT_ANCIENT_CITY_IS_NETHER_RATIO;

    public static final ModConfigSpec.DoubleValue RIVEN_ROLL_NEGATIVE_CHANCE;

    public static final ModConfigSpec.IntValue RIVEN_COST_BASE;
    public static final ModConfigSpec.IntValue RIVEN_COST_INCREMENT;
    public static final ModConfigSpec.IntValue RIVEN_COST_MAX_INCREMENTS;
    public static final ModConfigSpec.IntValue RIVEN_COST_CAP;
    public static final ModConfigSpec.IntValue RIVEN_MAX_LOCKS;

    public static final ModConfigSpec.DoubleValue SACRIFICE_STEEL_CRIT_CHANCE;

    public static final ModConfigSpec.IntValue GILDED_STEEL_SLASH_DURATION;
    public static final ModConfigSpec.IntValue GILDED_STEEL_SLASH_MAX_STACKS;

    public static final ModConfigSpec.DoubleValue SACRIFICE_SET_BONUS;

    // ---------------------------------------------------------- fusion_vessel

    /** 融合容器（存内融核心数值）容量上限，见 {@code items.materials.FusionVesselItem}。 */
    public static final ModConfigSpec.IntValue FUSION_VESSEL_CAPACITY;

    static {
        final ModConfigSpec.Builder builder = new ModConfigSpec.Builder();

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
        builder.comment("融合升级经济配置（EBC 与等级缩放黑名单）。",
                "改装件等级上限不在这里配置：完全由各变体定义 JSON 的 maxLevel 决定；",
                "未配置 maxLevel 的变体没有等级系统（不能融合升级、不显示等级行）。",
                "升级消耗仍为 EBC×(2^L-1)，用 long 计算并在高位饱和到 int 上限。");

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
                .comment("chamber 变体的每级子弹伤害加成 (Rank 0: 0.1 = +10%)")
                .defineInRange("sniperDamageBoost", 0.1D, -1.0D, 100.0D);

        builder.push("chamber_prime");
        CHAMBER_PRIME_SNIPER_DAMAGE_BOOST = builder
                .comment("chamber_prime 变体的每级子弹伤害加成 (Rank 0: 0.25 = +25%)")
                .defineInRange("sniperDamageBoost", 0.25D, -1.0D, 100.0D);
        builder.pop();

        builder.pop();

        // ---------------------------------------------------------- argon_scope

        builder.comment("ArgonScope 家族：暴击几率 Buff 的持续时长与叠加上限。");
        builder.push("argon_scope");
        ARGON_SCOPE_DURATION = builder
                .comment("argon_scope 变体爆头后暴击几率 Buff 的持续秒数 (默认: 9)")
                .defineInRange("duration", 9, 1, 300);
        ARGON_SCOPE_BUFF_LEVELS = defineBuffLevels(builder);

        builder.push("gilded_argon_scope");
        GILDED_ARGON_SCOPE_DURATION = builder
                .comment("gilded_argon_scope 变体 Buff 的持续秒数 (默认: 12)")
                .defineInRange("duration", 12, 1, 300);
        GILDED_ARGON_SCOPE_MAX_STACKS = builder
                .comment("gilded_argon_scope 变体 Buff 的最大总叠层数，按该卡变体 JSON 的 maxLevel 换算成每级层数 (默认: 60)")
                .defineInRange("maxStacks", 60, 1, 200);
        builder.pop();

        builder.pop();

        // ---------------------------------------------------------- bullet_spread

        builder.comment("BulletSpread 家族：弹丸数量加成。");
        builder.push("bullet_spread");

        builder.push("gilded_bullet_spread");
        GILDED_BULLET_SPREAD_DURATION = builder
                .comment("gilded_bullet_spread 击杀后弹丸数量 Buff 的持续秒数 (默认: 20)")
                .defineInRange("duration", 20, 1, 300);
        GILDED_BULLET_SPREAD_MAX_STACKS = builder
                .comment("gilded_bullet_spread Buff 的最大总叠层数，按该卡变体 JSON 的 maxLevel 换算成每级层数 (默认: 48)")
                .defineInRange("maxStacks", 48, 1, 200);
        builder.pop();

        builder.pop();

        // ---------------------------------------------------------- hydraulic_crosshair

        builder.comment("HydraulicCrosshair 家族：装备期间无常驻属性，只有爆头/击杀 Buff 的持续与叠层。");
        builder.push("hydraulic_crosshair");
        HYDRAULIC_CROSSHAIR_DURATION = builder
                .comment("hydraulic_crosshair 爆头后暴击几率 Buff 的持续秒数 (默认: 9)")
                .defineInRange("duration", 9, 1, 300);
        HYDRAULIC_CROSSHAIR_BUFF_LEVELS = defineBuffLevels(builder);

        builder.push("gilded_hydraulic_crosshair");
        GILDED_HYDRAULIC_CROSSHAIR_DURATION = builder
                .comment("gilded_hydraulic_crosshair 爆头/击杀 Buff 的持续秒数 (默认: 12)")
                .defineInRange("duration", 12, 1, 300);
        GILDED_HYDRAULIC_CROSSHAIR_MAX_STACKS = builder
                .comment("gilded_hydraulic_crosshair 击杀 Buff 的最大总叠层数，按该卡变体 JSON 的 maxLevel 换算成每级层数 (默认: 60)")
                .defineInRange("maxStacks", 60, 1, 200);
        builder.pop();

        builder.pop();

        // ---------------------------------------------------------- infernal_chamber

        builder.comment("InfernalChamber 家族：霰弹枪弹头数量加成（随融合等级缩放）。");
        builder.push("infernal_chamber");

        builder.push("gilded_infernal_chamber");
        GILDED_INFERNAL_CHAMBER_DURATION = builder
                .comment("gilded_infernal_chamber 击杀后弹头数量 Buff 的持续秒数 (默认: 20)")
                .defineInRange("duration", 20, 1, 300);
        GILDED_INFERNAL_CHAMBER_MAX_STACKS = builder
                .comment("gilded_infernal_chamber Buff 的最大总叠层数，按该卡变体 JSON 的 maxLevel 换算成每级层数 (默认: 60)")
                .defineInRange("maxStacks", 60, 1, 200);
        builder.pop();

        builder.pop();

        // ---------------------------------------------------------- split_chamber

        builder.comment("SplitChamber 家族：弹头数量加成（base 档 ADDITION / 镀层档 MULTIPLY_BASE，随融合等级缩放）。");
        builder.push("split_chamber");

        builder.push("gilded_split_chamber");
        GILDED_SPLIT_CHAMBER_DURATION = builder
                .comment("gilded_split_chamber 击杀后弹头数量 Buff 的持续秒数 (默认: 20)")
                .defineInRange("duration", 20, 1, 300);
        GILDED_SPLIT_CHAMBER_MAX_STACKS = builder
                .comment("gilded_split_chamber Buff 的最大总叠层数，按该卡变体 JSON 的 maxLevel 换算成每级层数 (默认: 60)")
                .defineInRange("maxStacks", 60, 1, 200);
        builder.pop();

        builder.pop();

        // ---------------------------------------------------------- condition_overload

        builder.comment("ConditionOverload 家族：目标每有一种负面效果就乘算一次伤害（LivingIncomingDamageEvent 内计算，宿主无常驻属性）。");
        builder.push("condition_overload");
        CONDITION_OVERLOAD_PER_HARMFUL = builder
                .comment("每负面效果种数增伤比例 (Rank 0: 0.133 = +13.3%)")
                .defineInRange("perHarmful", 0.133D, -1.0D, 100.0D);
        builder.pop();

        // ---------------------------------------------------------- sharp_ammo

        builder.comment("SharpAmmo 家族：击杀后手枪暴击伤害 Buff 的持续秒数（数值由 tcclib:sharp_ammo 效果提供）。");
        builder.push("sharp_ammo");
        SHARP_AMMO_DURATION = builder
                .comment("Buff持续时间(秒) (默认: 9)")
                .defineInRange("duration", 9, 1, 300);
        SHARP_AMMO_BUFF_LEVELS = defineBuffLevels(builder);
        builder.pop();

        // ---------------------------------------------------------- sharp_bullet

        builder.comment("SharpBullet 家族：击杀后步枪暴击伤害 Buff 的持续秒数（数值由 tcclib:sharp_bullet 效果提供）。");
        builder.push("sharp_bullet");
        SHARP_BULLET_DURATION = builder
                .comment("Buff持续时间(秒) (默认: 9)")
                .defineInRange("duration", 9, 1, 300);
        SHARP_BULLET_BUFF_LEVELS = defineBuffLevels(builder);
        builder.pop();

        // ---------------------------------------------------------- fragment_shot

        builder.comment("FragmentShot 家族：击杀后暴击伤害 Buff 的持续时间。");
        builder.push("fragment_shot");
        FRAGMENT_SHOT_DURATION = builder
                .comment("Buff持续时间(秒) (默认: 9)")
                .defineInRange("duration", 9, 1, 300);
        FRAGMENT_SHOT_BUFF_LEVELS = defineBuffLevels(builder);
        builder.pop();

        // ---------------------------------------------------------- gilded_marksman

        builder.comment("GildedMarksman 家族：每负面效果种数的增伤比例（LivingIncomingDamageEvent 乘算，随融合等级缩放）。");
        builder.push("gilded_marksman");
        GILDED_MARKSMAN_PER_HARMFUL = builder
                .comment("每负面效果种数增伤比例 (Rank 0: 0.036 = +3.6%)")
                .defineInRange("perHarmful", 0.036D, -1.0D, 100.0D);
        builder.pop();

        // ---------------------------------------------------------- gilded_rifle_aptitude

        builder.comment("GildedRifleAptitude 家族：每负面效果种数的增伤比例（LivingIncomingDamageEvent 乘算，随融合等级缩放）。");
        builder.push("gilded_rifle_aptitude");
        GILDED_RIFLE_APTITUDE_PER_HARMFUL = builder
                .comment("每负面效果种数增伤比例 (Rank 0: 0.036 = +3.6%)")
                .defineInRange("perHarmful", 0.036D, -1.0D, 100.0D);
        builder.pop();

        // ---------------------------------------------------------- gilded_shotgun_savvy

        builder.comment("GildedShotgunSavvy 家族：每负面效果种数的增伤比例（LivingIncomingDamageEvent 乘算，随融合等级缩放）。");
        builder.push("gilded_shotgun_savvy");
        GILDED_SHOTGUN_SAVVY_PER_HARMFUL = builder
                .comment("每负面效果种数增伤比例 (Rank 0: 0.036 = +3.6%)")
                .defineInRange("perHarmful", 0.036D, -1.0D, 100.0D);
        builder.pop();

        // ---------------------------------------------------------- kikaku_ichijin

        builder.comment("KikakuIchijin：命中时献祭一名同伴换取本次伤害倍率，并摧毁受害者周围方块。");
        builder.push("kikaku_ichijin");

        KIKAKU_ICHIJIN_HEALTH_MULTIPLIER = builder
                .comment("祭品最大生命值转化为伤害的倍率 (默认: 0.2 = 20%)")
                .defineInRange("healthMultiplier", 0.2D, 0.2D, 1.0D);

        KIKAKU_ICHIJIN_DESTROY_UNBREAKABLE_BLOCKS = builder
                .comment("是否摧毁不可破坏方块（硬度 < 0）")
                .define("destroyUnbreakableBlocks", false);

        KIKAKU_ICHIJIN_DESTROY_NORMAL_BLOCKS = builder
                .comment("是否摧毁普通方块")
                .define("destroyNormalBlocks", false);

        builder.pop();

        // ---------------------------------------------------------- laser_scope

        builder.comment("LaserScope：爆头后获得的暴击几率 Buff 持续时间（每级数值走 tcclib 的 laser_scope 配置）。");
        builder.push("laser_scope");

        LASER_SCOPE_DURATION = builder
                .comment("Buff 持续时间（刻）")
                .defineInRange("duration", 9, 1, 300);
        LASER_SCOPE_BUFF_LEVELS = defineBuffLevels(builder);

        builder.pop();

        // ---------------------------------------------------------- sacrifice_oppression

        builder.comment("SacrificeOppression：牺牲压迫的近战伤害加成（随融合等级缩放）。");
        builder.push("sacrifice_oppression");

        SACRIFICE_OPPRESSION_MELEE_DAMAGE = builder
                .comment("近战伤害加成 (Rank 0: 0.1 = +10%)")
                .defineInRange("meleeDamage", 0.1D, -1.0D, 100.0D);

        builder.pop();

        // ---------------------------------------------------------- fusion_vessel_loot

        builder.comment("FusionVesselLoot：融合容器战利品（内融核心数量与出现几率）。");
        builder.push("fusion_vessel_loot");

        FUSION_VESSEL_LOOT_NETHER_MIN = builder
                .comment("下界要塞/堡垒遗迹中融合容器包含的内融核心最小数量（默认: 10000）")
                .defineInRange("netherMin", 10000, 1, Integer.MAX_VALUE);

        FUSION_VESSEL_LOOT_NETHER_MAX = builder
                .comment("下界要塞/堡垒遗迹中融合容器包含的内融核心最大数量（默认: 22760）")
                .defineInRange("netherMax", 22760, 1, Integer.MAX_VALUE);

        FUSION_VESSEL_LOOT_END_MIN = builder
                .comment("末地城中融合容器包含的内融核心最小数量（默认: 10000）")
                .defineInRange("endMin", 10000, 1, Integer.MAX_VALUE);

        FUSION_VESSEL_LOOT_END_MAX = builder
                .comment("末地城中融合容器包含的内融核心最大数量（默认: 55520）")
                .defineInRange("endMax", 55520, 1, Integer.MAX_VALUE);

        FUSION_VESSEL_LOOT_NETHER_CHANCE = builder
                .comment("下界要塞/堡垒遗迹中出现融合容器的几率（0~1，默认: 0.05 = 5%）")
                .defineInRange("netherChance", 0.05D, 0.0D, 1.0D);

        FUSION_VESSEL_LOOT_END_CHANCE = builder
                .comment("末地城战利品箱中出现融合容器的几率（0~1，默认: 0.05 = 5%）")
                .defineInRange("endChance", 0.05D, 0.0D, 1.0D);

        builder.pop();

        // ---------------------------------------------------------- riven_loot

        builder.comment("RivenLoot：未揭秘裂罅的战利品生成几率。");
        builder.push("riven_loot");

        RIVEN_LOOT_NETHER_CHANCE = builder
                .comment("下界要塞/堡垒遗迹中出现未揭秘裂罅的几率（默认: 0.05 = 5%）")
                .defineInRange("netherChance", 0.05D, 0.0D, 1.0D);

        RIVEN_LOOT_END_CHANCE = builder
                .comment("末地城战利品箱中出现未揭秘裂罅的几率（默认: 0.05 = 5%）")
                .defineInRange("endChance", 0.05D, 0.0D, 1.0D);

        RIVEN_LOOT_ANCIENT_CITY_CHANCE = builder
                .comment("远古城市战利品箱中出现未揭秘裂罅的几率（默认: 0.04 = 4%）")
                .defineInRange("ancientCityChance", 0.04D, 0.0D, 1.0D);

        RIVEN_LOOT_ANCIENT_CITY_IS_NETHER_RATIO = builder
                .comment("远古城市是否沿用下界倍率（默认: true）")
                .define("ancientCityIsNetherRatio", true);

        builder.pop();

        // ---------------------------------------------------------- riven_roll

        builder.comment("RivenRoll：裂罅词条掷点。");
        builder.push("riven_roll");

        RIVEN_ROLL_NEGATIVE_CHANCE = builder
                .comment("每条词条单独判定为负面的几率（默认: 0.30）；一条裂罅至多一条负面")
                .defineInRange("negativeChance", 0.30D, 0.0D, 1.0D);

        builder.pop();

        // ---------------------------------------------------------- riven_cost

        builder.comment("RivenCost：裂罅循环的费用曲线。");
        builder.push("riven_cost");

        RIVEN_COST_BASE = builder
                .comment("首次循环的赤毒价格（默认: 900）")
                .defineInRange("rivenCostBase", 900, 0, Integer.MAX_VALUE);

        RIVEN_COST_INCREMENT = builder
                .comment("每循环一次增加的价格（默认: 260）")
                .defineInRange("rivenCostIncrement", 260, 0, Integer.MAX_VALUE);

        RIVEN_COST_MAX_INCREMENTS = builder
                .comment("价格增量最多叠加的次数，达到后价格固定在上限（默认: 10）")
                .defineInRange("rivenCostMaxIncrements", 10, 0, 1000);

        RIVEN_COST_CAP = builder
                .comment("单次循环价格的上限，锁定翻倍发生在上限之后（默认: 3500）")
                .defineInRange("rivenCostCap", 3500, 1, Integer.MAX_VALUE);

        RIVEN_MAX_LOCKS = builder
                .comment("最多可同时锁定的词条数，读取时钳制到 1~3（默认: 3）")
                .defineInRange("rivenMaxLocks", 3, 1, 99);

        builder.pop();

        // ---------------------------------------------------------- teshin_shop

        builder.comment("TeshiShop 配置段已删除：货币与价格改由数据包 data/tcc/recipe/shop/*.json 决定。");

        // ---------------------------------------------------------- sacrifice_steel

        builder.comment("SacrificeSteel：牺牲斩铁的暴击几率加成（随融合等级缩放）。");
        builder.push("sacrifice_steel");

        SACRIFICE_STEEL_CRIT_CHANCE = builder
                .comment("暴击几率加成 (Rank 0: 0.2 = +20%)")
                .defineInRange("critChance", 0.2D, -1.0D, 100.0D);

        builder.pop();

        // ---------------------------------------------------------- gilded_steel_slash

        builder.comment("GildedSteelSlash：镀层斩铁的暴击几率 Buff（每级数值与持续时间走这里）。");
        builder.push("gilded_steel_slash");

        GILDED_STEEL_SLASH_DURATION = builder
                .comment("Buff持续时间(秒) (基础值: 20)")
                .defineInRange("duration", 20, 1, 300);

        GILDED_STEEL_SLASH_MAX_STACKS = builder
                .comment("最大buff等级 (基础值: 48)")
                .defineInRange("maxStacks", 48, 1, 200);

        builder.pop();

        // ---------------------------------------------------------- sacrifice_set

        builder.comment("SacrificeSet：牺牲套装（压迫点 + 斩铁）同时安装的加成倍率（各等级统一生效）。");
        builder.push("sacrifice_set");

        SACRIFICE_SET_BONUS = builder
                .comment("套装加成倍率 (默认: 1.25，所有融合等级统一生效；同时安装时提升 25% 套装内改装件的数值)")
                .defineInRange("setBonus", 1.25D, -1.0D, 100.0D);

        builder.pop();

        // ---------------------------------------------------------- fusion_vessel

        builder.comment("FusionVessel：融合容器（只存内融核心数值，不再参与物品交互）的容量上限。");
        builder.push("fusion_vessel");

        FUSION_VESSEL_CAPACITY = builder
                .comment("融合容器容量上限（默认: 655200 = 4 × EPIC 满级消耗）")
                .defineInRange("capacity", 655200, 1, Integer.MAX_VALUE);

        builder.pop();

        SPEC = builder.build();
    }

    private static BuffLevels defineBuffLevels(ModConfigSpec.Builder builder) {
        return new BuffLevels(
                builder.comment("卡牌 Rank 0 的 Buff 等级（1 对应 Buff I）。")
                        .defineInRange("buffBaseLevel", 1, 1, BuffLevels.MAX_LEVEL),
                builder.comment("卡牌每升 1 Rank 增加的 Buff 等级，0 表示不随卡牌升级变化。")
                        .defineInRange("buffLevelsPerRank", 1, 0, BuffLevels.MAX_LEVEL - 1));
    }

    /** 普通非叠层 Buff 的显示等级和 Minecraft 放大等级使用同一条曲线。 */
    public record BuffLevels(ModConfigSpec.IntValue baseLevel, ModConfigSpec.IntValue levelsPerRank) {
        // 1.20.1 的存档 amplifier 是有符号字节；两版使用共同的安全上限。
        private static final int MAX_LEVEL = 128;

        public int level(int rank) {
            return (int) Math.min(MAX_LEVEL, baseLevel.get() + (long) levelsPerRank.get() * Math.max(0, rank));
        }

        public int amplifier(int rank) {
            return level(rank) - 1;
        }
    }

    private TccConfig() {
    }

    /**
     * 注册 COMMON 配置。必须由主类在构造期调用（{@code ModConfig} 只允许在 mod 加载阶段登记）。
     */
    public static void register(ModContainer modContainer) {
        modContainer.registerConfig(ModConfig.Type.COMMON, SPEC);
    }
}
