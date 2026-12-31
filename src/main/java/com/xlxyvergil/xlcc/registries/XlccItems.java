package com.xlxyvergil.xlcc.registries;

import com.xlxyvergil.xlvlib.registry.LibRarities;
import com.xlxyvergil.xlcc.Xlcc;
import com.xlxyvergil.xlcc.card.XlccDataCardItem;
import com.xlxyvergil.xlcc.firearms.shard.cards.FirearmCardItem;
import com.xlxyvergil.xlcc.items.mods.riven.XlccRivenItem;
import com.xlxyvergil.xlcc.items.mods.xlcc.*;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * XLCC 物品注册表：47 个现有宿主物品 + 裂罅宿主 {@code xlcc:riven}（共 48 项，进入 {@link #ORDERED}）；
 * 枪械数据卡宿主由 {@code CardsEntrypoint} 通过 {@link #registerFirearmCard} 在本类静态初始化之后追加注册。
 *
 * <p>物品 id 使用「基础变体」的 id，lang 键与贴图保持同名。
 * 每个宿主只保留一个注册项，组内其它变体靠 NBT {@code xlcc_variant} 区分；同一 Warframe 冲突组的变体
 * 共用一个物品 id，同本体互斥按物品身份阻断组内同时安装。
 * 纯静态宿主使用通用 {@link XlccDataCardItem}，每个宿主仍保留各自独立的
 * 注册 id 与独立 Item 实例（同物品判重依赖 Item 身份），变体白名单与变体定义一一对应。</p>
 */
public final class XlccItems {

    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, Xlcc.MODID);

    /** 注册顺序（创造页/客户端谓词注册用），元素与下面的字段一一对应。 */
    private static final List<RegistryObject<Item>> ORDERED = new ArrayList<>();

    private XlccItems() {
    }

    /** 宿主物品的统一属性：不可堆叠。 */
    private static Item.Properties props() {
        return new Item.Properties().stacksTo(1);
    }

    private static RegistryObject<Item> register(String id, Supplier<Item> supplier) {
        RegistryObject<Item> object = ITEMS.register(id, supplier);
        ORDERED.add(object);
        return object;
    }

    /** Register a shard card before the item registry event; includes creative and model ordering. */
    public static void registerFirearmCard(String id, Supplier<Item> supplier) {
        register(id, supplier);
    }

    /**
     * 注册但不进入 {@link #ORDERED}：材料 / 方块物品不是「变体宿主」，
     * 不能拿到创造页与 {@code xlcc:weapon_mod_variant} 模型谓词上（它们没有 {@code xlcc_variant}）。
     */
    private static RegistryObject<Item> registerRaw(String id, Supplier<Item> supplier) {
        return ITEMS.register(id, supplier);
    }

    public static final RegistryObject<Item> ALLOY_DRILL = register("alloy_drill", () -> new XlccDataCardItem(props(), "alloy_drill"));
    public static final RegistryObject<Item> ARGON_SCOPE = register("argon_scope", () -> new ArgonScope(props()));
    public static final RegistryObject<Item> BLAZE_STORM = register("blaze_storm", () -> new XlccDataCardItem(props(), "blaze_storm", "blaze_storm_prime"));
    public static final RegistryObject<Item> BULLET_SPREAD = register("bullet_spread", () -> new BulletSpread(props()));
    public static final RegistryObject<Item> BURST_RELOAD = register("burst_reload", () -> new XlccDataCardItem(props(), "burst_reload", "burst_reload_prime"));
    public static final RegistryObject<Item> CAREFUL_HEART = register("careful_heart", () -> new XlccDataCardItem(props(), "careful_heart"));
    public static final RegistryObject<Item> CHAMBER = register("chamber", () -> new Chamber(props()));
    public static final RegistryObject<Item> CLOSE_RANGE_SHOT = register("close_range_shot", () -> new XlccDataCardItem(props(), "close_range_shot", "close_combat_prime"));
    public static final RegistryObject<Item> CORRUPT_MAGAZINE = register("corrupt_magazine", () -> new XlccDataCardItem(props(), "corrupt_magazine"));
    public static final RegistryObject<Item> DEADLY_SURGE = register("deadly_surge", () -> new XlccDataCardItem(props(), "deadly_surge"));
    public static final RegistryObject<Item> DEPLETED_RELOAD = register("depleted_reload", () -> new XlccDataCardItem(props(), "depleted_reload"));
    public static final RegistryObject<Item> DESPICABLE_ACCELERATION = register("despicable_acceleration", () -> new XlccDataCardItem(props(), "despicable_acceleration"));
    public static final RegistryObject<Item> DESTRUCTION = register("destruction", () -> new XlccDataCardItem(props(), "destruction", "destruction_prime"));
    public static final RegistryObject<Item> EVIL_ACCURACY = register("evil_accuracy", () -> new XlccDataCardItem(props(), "evil_accuracy"));
    public static final RegistryObject<Item> FEROCIOUS_EXTENSION = register("ferocious_extension", () -> new XlccDataCardItem(props(), "ferocious_extension"));
    public static final RegistryObject<Item> FRAGMENT_SHOT = register("fragment_shot", () -> new FragmentShot(props()));
    public static final RegistryObject<Item> GILDED_MARKSMAN = register("gilded_marksman", () -> new GildedMarksman(props()));
    public static final RegistryObject<Item> GILDED_RIFLE_APTITUDE = register("gilded_rifle_aptitude", () -> new GildedRifleAptitude(props()));
    public static final RegistryObject<Item> GILDED_SHOTGUN_SAVVY = register("gilded_shotgun_savvy", () -> new GildedShotgunSavvy(props()));
    public static final RegistryObject<Item> HEAVY_CALIBER_TAG = register("heavy_caliber_tag", () -> new XlccDataCardItem(props(), "heavy_caliber_tag"));
    public static final RegistryObject<Item> HEAVY_FIREPOWER = register("heavy_firepower", () -> new XlccDataCardItem(props(), "heavy_firepower"));
    public static final RegistryObject<Item> HOLLOW_POINT = register("hollow_point", () -> new XlccDataCardItem(props(), "hollow_point"));
    public static final RegistryObject<Item> HYDRAULIC_CROSSHAIR = register("hydraulic_crosshair", () -> new HydraulicCrosshair(props()));
    public static final RegistryObject<Item> INFECTED_MAGAZINE = register("infected_magazine", () -> new XlccDataCardItem(props(), "infected_magazine"));
    public static final RegistryObject<Item> INFERNAL_CHAMBER = register("infernal_chamber", () -> new InfernalChamber(props()));
    public static final RegistryObject<Item> LASER_SCOPE = register("laser_scope", () -> new LaserScope(props()));
    public static final RegistryObject<Item> LETHAL_CRIT = register("lethal_crit", () -> new XlccDataCardItem(props(), "lethal_crit", "critical_delay"));
    public static final RegistryObject<Item> LIMIT_SPEED = register("limit_speed", () -> new XlccDataCardItem(props(), "limit_speed"));
    public static final RegistryObject<Item> MAGAZINE_BOOST = register("magazine_boost", () -> new XlccDataCardItem(props(), "magazine_boost", "magazine_boost_prime"));
    public static final RegistryObject<Item> MALIGNANT_SPREAD = register("malignant_spread", () -> new XlccDataCardItem(props(), "malignant_spread"));
    public static final RegistryObject<Item> OVERLOADED_MAGAZINE = register("overloaded_magazine", () -> new XlccDataCardItem(props(), "overloaded_magazine"));
    public static final RegistryObject<Item> PISTOL_MASTERY = register("pistol_mastery", () -> new XlccDataCardItem(props(), "pistol_mastery", "pistol_mastery_prime"));
    public static final RegistryObject<Item> PROPHECY_PACT = register("prophecy_pact", () -> new XlccDataCardItem(props(), "prophecy_pact"));
    public static final RegistryObject<Item> RIFLING = register("rifling", () -> new FirearmCardItem(props(), "rifling", "merged_rifling", "spectral_serration"));
    public static final RegistryObject<Item> SHARP_AMMO = register("sharp_ammo", () -> new SharpAmmo(props()));
    public static final RegistryObject<Item> SHARP_BULLET = register("sharp_bullet", () -> new SharpBullet(props()));
    public static final RegistryObject<Item> SHOTGUN_EXPANSION = register("shotgun_expansion", () -> new XlccDataCardItem(props(), "shotgun_expansion", "shotgun_expansion_prime"));
    public static final RegistryObject<Item> SHRED = register("shred", () -> new XlccDataCardItem(props(), "shred", "ripping_prime"));
    public static final RegistryObject<Item> SPLIT_CHAMBER = register("split_chamber", () -> new SplitChamber(props()));
    public static final RegistryObject<Item> SUSTAINED_FIRE = register("sustained_fire", () -> new XlccDataCardItem(props(), "sustained_fire", "primed_quickdraw"));
    public static final RegistryObject<Item> TACTICAL_RELOAD = register("tactical_reload", () -> new XlccDataCardItem(props(), "tactical_reload", "tactical_reload_prime"));
    public static final RegistryObject<Item> TANDEM_MAGAZINE = register("tandem_magazine", () -> new XlccDataCardItem(props(), "tandem_magazine", "tandem_magazine_prime"));
    public static final RegistryObject<Item> THUNDER_BARREL = register("thunder_barrel", () -> new XlccDataCardItem(props(), "thunder_barrel", "thunder_barrel_prime"));
    public static final RegistryObject<Item> URAL_WOLF_TAG = register("ural_wolf_tag", () -> new XlccDataCardItem(props(), "ural_wolf_tag"));
    public static final RegistryObject<Item> WASP_STINGER = register("wasp_stinger", () -> new XlccDataCardItem(props(), "wasp_stinger"));
    public static final RegistryObject<Item> WEAKNESS_MASTERY = register("weakness_mastery", () -> new XlccDataCardItem(props(), "weakness_mastery", "weakness_mastery_prime"));
    public static final RegistryObject<Item> WEAKNESS_SENSE = register("weakness_sense", () -> new XlccDataCardItem(props(), "weakness_sense"));

    // ---------------------------------------------------------- D-11：材料 / 裂罅（不进 ORDERED）

    /** 裂罅碎银（右键从战利品表里抽一件改装件）。融合容器/基础父卡/未揭秘裂罅归 XLVLib；XLCC 只注册自己的 8 类型定制裂罅卡宿主。 */
    /** 已揭示的裂罅宿主（xlcc:riven，继承 XLVLib 通用 RivenItem；8 个变体 riven_pistol…riven_general）。 */
    public static final RegistryObject<Item> RIVEN = register("riven",
            () -> new XlccRivenItem(new Item.Properties().stacksTo(1).rarity(LibRarities.RIFT)));


    /** 全部宿主物品，按注册顺序。 */
    public static List<RegistryObject<Item>> ordered() {
        return List.copyOf(ORDERED);
    }

    /** 全部宿主物品实例（客户端谓词注册用）。 */
    public static Item[] allItems() {
        return ORDERED.stream().map(RegistryObject::get).toArray(Item[]::new);
    }
}
