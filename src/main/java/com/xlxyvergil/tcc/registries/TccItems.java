package com.xlxyvergil.tcc.registries;

import net.minecraft.core.registries.Registries;

import com.xlxyvergil.tcclib.registry.LibRarities;
import com.xlxyvergil.tcc.Tcc;
import com.xlxyvergil.tcc.card.TccDataCardItem;
import com.xlxyvergil.tcc.items.mods.riven.TccRivenItem;
import com.xlxyvergil.tcc.items.mods.tcc.*;
import com.xlxyvergil.tcc.items.materials.RiftSilver;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * TCC 物品注册表：56 个宿主物品（55 个改装宿主 + 裂罅宿主 {@code tcc:riven}，进入 {@link #ORDERED}）
 * 与 3 个材料物品（裂罅碎银 / 奥罗金催化剂 / Forma，仅注册、不进 {@link #ORDERED}），共 59 个注册项。
 *
 * <p>物品 id 使用「基础变体」的 id，lang 键与贴图保持同名。
 * 每个宿主只保留一个注册项，组内其它变体靠 NBT {@code tcc_variant} 区分。
 * 38 个纯静态宿主已合并为通用 {@link TccDataCardItem}，但每个宿主仍保留各自独立的
 * 注册 id 与独立 Item 实例（同物品判重依赖 Item 身份），变体白名单与原宿主构造器一致。</p>
 */
public final class TccItems {

    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, Tcc.MODID);

    /** 注册顺序（创造页/客户端谓词注册用），元素与下面的字段一一对应。 */
    private static final List<DeferredHolder<Item, Item>> ORDERED = new ArrayList<>();

    private TccItems() {
    }

    /** 宿主物品的统一属性：不可堆叠。 */
    private static Item.Properties props() {
        return new Item.Properties().stacksTo(1);
    }

    private static DeferredHolder<Item, Item> register(String id, Supplier<Item> supplier) {
        DeferredHolder<Item, Item> object = ITEMS.register(id, supplier);
        ORDERED.add(object);
        return object;
    }

    /**
     * 注册但不进入 {@link #ORDERED}：材料 / 方块物品不是「变体宿主」，
     * 不能拿到创造页与 {@code tcc:weapon_mod_variant} 模型谓词上（它们没有 {@code tcc_variant}）。
     */
    private static DeferredHolder<Item, Item> registerRaw(String id, Supplier<Item> supplier) {
        return ITEMS.register(id, supplier);
    }

    public static final DeferredHolder<Item, Item> ALLOY_DRILL = register("alloy_drill", () -> new TccDataCardItem(props(), "alloy_drill"));
    public static final DeferredHolder<Item, Item> ARGON_SCOPE = register("argon_scope", () -> new ArgonScope(props()));
    public static final DeferredHolder<Item, Item> BLAZE_STORM = register("blaze_storm", () -> new TccDataCardItem(props(), "blaze_storm", "blaze_storm_prime"));
    public static final DeferredHolder<Item, Item> BULLET_SPREAD = register("bullet_spread", () -> new BulletSpread(props()));
    public static final DeferredHolder<Item, Item> BURST_RELOAD = register("burst_reload", () -> new TccDataCardItem(props(), "burst_reload", "burst_reload_prime"));
    public static final DeferredHolder<Item, Item> CAREFUL_HEART = register("careful_heart", () -> new TccDataCardItem(props(), "careful_heart"));
    public static final DeferredHolder<Item, Item> CHAMBER = register("chamber", () -> new Chamber(props()));
    public static final DeferredHolder<Item, Item> CLOSE_RANGE_SHOT = register("close_range_shot", () -> new TccDataCardItem(props(), "close_range_shot", "close_combat_prime"));
    public static final DeferredHolder<Item, Item> CONDITION_OVERLOAD = register("condition_overload", () -> new ConditionOverload(props()));
    public static final DeferredHolder<Item, Item> CORRUPT_MAGAZINE = register("corrupt_magazine", () -> new TccDataCardItem(props(), "corrupt_magazine"));
    public static final DeferredHolder<Item, Item> CRITICAL_DELAY = register("critical_delay", () -> new TccDataCardItem(props(), "critical_delay"));
    public static final DeferredHolder<Item, Item> DEADLY_SURGE = register("deadly_surge", () -> new TccDataCardItem(props(), "deadly_surge"));
    public static final DeferredHolder<Item, Item> DEPLETED_RELOAD = register("depleted_reload", () -> new TccDataCardItem(props(), "depleted_reload"));
    public static final DeferredHolder<Item, Item> DESPICABLE_ACCELERATION = register("despicable_acceleration", () -> new TccDataCardItem(props(), "despicable_acceleration"));
    public static final DeferredHolder<Item, Item> DESTRUCTION = register("destruction", () -> new TccDataCardItem(props(), "destruction", "destruction_prime"));
    public static final DeferredHolder<Item, Item> DISMEMBERMENT = register("dismemberment", () -> new TccDataCardItem(props(), "dismemberment"));
    public static final DeferredHolder<Item, Item> EVIL_ACCURACY = register("evil_accuracy", () -> new TccDataCardItem(props(), "evil_accuracy"));
    public static final DeferredHolder<Item, Item> FEROCIOUS_EXTENSION = register("ferocious_extension", () -> new TccDataCardItem(props(), "ferocious_extension"));
    public static final DeferredHolder<Item, Item> FRAGMENT_SHOT = register("fragment_shot", () -> new FragmentShot(props()));
    public static final DeferredHolder<Item, Item> GILDED_MARKSMAN = register("gilded_marksman", () -> new GildedMarksman(props()));
    public static final DeferredHolder<Item, Item> GILDED_RIFLE_APTITUDE = register("gilded_rifle_aptitude", () -> new GildedRifleAptitude(props()));
    public static final DeferredHolder<Item, Item> GILDED_SHOTGUN_SAVVY = register("gilded_shotgun_savvy", () -> new GildedShotgunSavvy(props()));
    public static final DeferredHolder<Item, Item> HEAVY_CALIBER_TAG = register("heavy_caliber_tag", () -> new TccDataCardItem(props(), "heavy_caliber_tag"));
    public static final DeferredHolder<Item, Item> HEAVY_FIREPOWER = register("heavy_firepower", () -> new TccDataCardItem(props(), "heavy_firepower"));
    public static final DeferredHolder<Item, Item> HOLLOW_POINT = register("hollow_point", () -> new TccDataCardItem(props(), "hollow_point"));
    public static final DeferredHolder<Item, Item> HYDRAULIC_CROSSHAIR = register("hydraulic_crosshair", () -> new HydraulicCrosshair(props()));
    public static final DeferredHolder<Item, Item> INFECTED_MAGAZINE = register("infected_magazine", () -> new TccDataCardItem(props(), "infected_magazine"));
    public static final DeferredHolder<Item, Item> INFERNAL_CHAMBER = register("infernal_chamber", () -> new InfernalChamber(props()));
    public static final DeferredHolder<Item, Item> KIKAKU_ICHIJIN = register("kikaku_ichijin", () -> new KikakuIchijin(props()));
    public static final DeferredHolder<Item, Item> LASER_SCOPE = register("laser_scope", () -> new LaserScope(props()));
    public static final DeferredHolder<Item, Item> LETHAL_CRIT = register("lethal_crit", () -> new TccDataCardItem(props(), "lethal_crit"));
    public static final DeferredHolder<Item, Item> LIMIT_SPEED = register("limit_speed", () -> new TccDataCardItem(props(), "limit_speed"));
    public static final DeferredHolder<Item, Item> MAGAZINE_BOOST = register("magazine_boost", () -> new TccDataCardItem(props(), "magazine_boost", "magazine_boost_prime"));
    public static final DeferredHolder<Item, Item> MALIGNANT_SPREAD = register("malignant_spread", () -> new TccDataCardItem(props(), "malignant_spread"));
    public static final DeferredHolder<Item, Item> OPPRESSION_POINT = register("oppression_point", () -> new TccDataCardItem(props(), "oppression_point", "oppression_point_prime"));
    public static final DeferredHolder<Item, Item> OVERLOADED_MAGAZINE = register("overloaded_magazine", () -> new TccDataCardItem(props(), "overloaded_magazine"));
    public static final DeferredHolder<Item, Item> PISTOL_MASTERY = register("pistol_mastery", () -> new TccDataCardItem(props(), "pistol_mastery", "pistol_mastery_prime"));
    public static final DeferredHolder<Item, Item> PROPHECY_PACT = register("prophecy_pact", () -> new TccDataCardItem(props(), "prophecy_pact"));
    public static final DeferredHolder<Item, Item> RIFLING = register("rifling", () -> new TccDataCardItem(props(), "rifling", "merged_rifling"));
    public static final DeferredHolder<Item, Item> RIPPING_PRIME = register("ripping_prime", () -> new TccDataCardItem(props(), "ripping_prime"));
    public static final DeferredHolder<Item, Item> SACRIFICE_OPPRESSION = register("sacrifice_oppression", () -> new SacrificeOppression(props()));
    public static final DeferredHolder<Item, Item> SHARP_AMMO = register("sharp_ammo", () -> new SharpAmmo(props()));
    public static final DeferredHolder<Item, Item> SHARP_BULLET = register("sharp_bullet", () -> new SharpBullet(props()));
    public static final DeferredHolder<Item, Item> SHOTGUN_EXPANSION = register("shotgun_expansion", () -> new TccDataCardItem(props(), "shotgun_expansion", "shotgun_expansion_prime"));
    public static final DeferredHolder<Item, Item> SPLIT_CHAMBER = register("split_chamber", () -> new SplitChamber(props()));
    public static final DeferredHolder<Item, Item> STEEL_SLASH = register("steel_slash", () -> new SteelSlash(props()));
    public static final DeferredHolder<Item, Item> SUSTAINED_FIRE = register("sustained_fire", () -> new TccDataCardItem(props(), "sustained_fire"));
    public static final DeferredHolder<Item, Item> SWORD_WIND = register("sword_wind", () -> new TccDataCardItem(props(), "sword_wind", "sword_wind_prime"));
    public static final DeferredHolder<Item, Item> TACTICAL_RELOAD = register("tactical_reload", () -> new TccDataCardItem(props(), "tactical_reload", "tactical_reload_prime"));
    public static final DeferredHolder<Item, Item> TANDEM_MAGAZINE = register("tandem_magazine", () -> new TccDataCardItem(props(), "tandem_magazine", "tandem_magazine_prime"));
    public static final DeferredHolder<Item, Item> THUNDER_BARREL = register("thunder_barrel", () -> new TccDataCardItem(props(), "thunder_barrel", "thunder_barrel_prime"));
    public static final DeferredHolder<Item, Item> URAL_WOLF_TAG = register("ural_wolf_tag", () -> new TccDataCardItem(props(), "ural_wolf_tag"));
    public static final DeferredHolder<Item, Item> WASP_STINGER = register("wasp_stinger", () -> new TccDataCardItem(props(), "wasp_stinger"));
    public static final DeferredHolder<Item, Item> WEAKNESS_MASTERY = register("weakness_mastery", () -> new TccDataCardItem(props(), "weakness_mastery", "weakness_mastery_prime"));
    public static final DeferredHolder<Item, Item> WEAKNESS_SENSE = register("weakness_sense", () -> new TccDataCardItem(props(), "weakness_sense"));

    // ---------------------------------------------------------- D-11：材料 / 裂罅（不进 ORDERED）

    /** 裂罅碎银（右键从战利品表里抽一件改装件）。融合容器/基础父卡/未揭秘裂罅归 TCCLib；TCC 只注册自己的 8 类型定制裂罅卡宿主。 */
    public static final DeferredHolder<Item, Item> RIFT_SILVER = registerRaw("rift_silver", () -> new RiftSilver(new Item.Properties()));
    /** 已揭示的裂罅宿主（tcc:riven，继承 TCCLib 通用 RivenItem；8 个变体 riven_pistol…riven_general）。 */
    public static final DeferredHolder<Item, Item> RIVEN = register("riven",
            () -> new TccRivenItem(new Item.Properties().stacksTo(1).rarity(LibRarities.RIFT)));


    /** 全部宿主物品，按注册顺序。 */
    public static List<DeferredHolder<Item, Item>> ordered() {
        return List.copyOf(ORDERED);
    }

    /** 全部宿主物品实例（客户端谓词注册用）。 */
    public static Item[] allItems() {
        return ORDERED.stream().map(DeferredHolder::get).toArray(Item[]::new);
    }
}
