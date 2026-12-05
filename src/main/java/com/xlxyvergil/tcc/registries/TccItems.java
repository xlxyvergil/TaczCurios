package com.xlxyvergil.tcc.registries;

import net.minecraft.core.registries.Registries;

import com.xlxyvergil.tcclib.registry.LibRarities;
import com.xlxyvergil.tcc.Tcc;
import com.xlxyvergil.tcc.items.curios.riven.RivenItem;
import com.xlxyvergil.tcc.items.curios.tcc.*;
import com.xlxyvergil.tcc.items.materials.CoreFusion;
import com.xlxyvergil.tcc.items.materials.FusionVesselItem;
import com.xlxyvergil.tcc.items.materials.RiftSilver;
import com.xlxyvergil.tcc.items.materials.UnidentifiedRivenItem;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * 57 个宿主物品的注册表（合并前 85 个注册项 → 合并后 62 个）。
 *
 * <p>物品 id 一律复用「基础变体」的旧 id，所以 lang 键与贴图零改名。
 * 每个宿主只保留一个注册项，组内其它变体靠 NBT {@code tcc_variant} 区分。</p>
 */
public final class TccItems {

    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, Tcc.MODID);

    /** 注册顺序（创造页/客户端谓词注册用），元素与下面的字段一一对应。 */
    private static final List<DeferredHolder<Item, Item>> ORDERED = new ArrayList<>();

    private TccItems() {
    }

    /** 合并后的统一属性：不可堆叠。 */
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
     * 不能拿到创造页与 {@code tcclib:variant} 模型谓词上（它们没有 {@code tcc_variant}）。
     */
    private static DeferredHolder<Item, Item> registerRaw(String id, Supplier<Item> supplier) {
        return ITEMS.register(id, supplier);
    }

    public static final DeferredHolder<Item, Item> ALLOY_DRILL = register("alloy_drill", () -> new AlloyDrill(props()));
    public static final DeferredHolder<Item, Item> ARGON_SCOPE = register("argon_scope", () -> new ArgonScope(props()));
    public static final DeferredHolder<Item, Item> BLAZE_STORM = register("blaze_storm", () -> new BlazeStorm(props()));
    public static final DeferredHolder<Item, Item> BULLET_SPREAD = register("bullet_spread", () -> new BulletSpread(props()));
    public static final DeferredHolder<Item, Item> BURST_RELOAD = register("burst_reload", () -> new BurstReload(props()));
    public static final DeferredHolder<Item, Item> CAREFUL_HEART = register("careful_heart", () -> new CarefulHeart(props()));
    public static final DeferredHolder<Item, Item> CHAMBER = register("chamber", () -> new Chamber(props()));
    public static final DeferredHolder<Item, Item> CLOSE_RANGE_SHOT = register("close_range_shot", () -> new CloseRangeShot(props()));
    public static final DeferredHolder<Item, Item> CONDITION_OVERLOAD = register("condition_overload", () -> new ConditionOverload(props()));
    public static final DeferredHolder<Item, Item> CORRUPT_MAGAZINE = register("corrupt_magazine", () -> new CorruptMagazine(props()));
    public static final DeferredHolder<Item, Item> CRITICAL_DELAY = register("critical_delay", () -> new CriticalDelay(props()));
    public static final DeferredHolder<Item, Item> DEADLY_SURGE = register("deadly_surge", () -> new DeadlySurge(props()));
    public static final DeferredHolder<Item, Item> DEPLETED_RELOAD = register("depleted_reload", () -> new DepletedReload(props()));
    public static final DeferredHolder<Item, Item> DESPICABLE_ACCELERATION = register("despicable_acceleration", () -> new DespicableAcceleration(props()));
    public static final DeferredHolder<Item, Item> DESTRUCTION = register("destruction", () -> new Destruction(props()));
    public static final DeferredHolder<Item, Item> DISMEMBERMENT = register("dismemberment", () -> new Dismemberment(props()));
    public static final DeferredHolder<Item, Item> EVIL_ACCURACY = register("evil_accuracy", () -> new EvilAccuracy(props()));
    public static final DeferredHolder<Item, Item> FEROCIOUS_EXTENSION = register("ferocious_extension", () -> new FerociousExtension(props()));
    public static final DeferredHolder<Item, Item> FRAGMENT_SHOT = register("fragment_shot", () -> new FragmentShot(props()));
    public static final DeferredHolder<Item, Item> GILDED_MARKSMAN = register("gilded_marksman", () -> new GildedMarksman(props()));
    public static final DeferredHolder<Item, Item> GILDED_RIFLE_APTITUDE = register("gilded_rifle_aptitude", () -> new GildedRifleAptitude(props()));
    public static final DeferredHolder<Item, Item> GILDED_SHOTGUN_SAVVY = register("gilded_shotgun_savvy", () -> new GildedShotgunSavvy(props()));
    public static final DeferredHolder<Item, Item> HEAVY_CALIBER_TAG = register("heavy_caliber_tag", () -> new HeavyCaliberTag(props()));
    public static final DeferredHolder<Item, Item> HEAVY_FIREPOWER = register("heavy_firepower", () -> new HeavyFirepower(props()));
    public static final DeferredHolder<Item, Item> HOLLOW_POINT = register("hollow_point", () -> new HollowPoint(props()));
    public static final DeferredHolder<Item, Item> HYDRAULIC_CROSSHAIR = register("hydraulic_crosshair", () -> new HydraulicCrosshair(props()));
    public static final DeferredHolder<Item, Item> INFECTED_MAGAZINE = register("infected_magazine", () -> new InfectedMagazine(props()));
    public static final DeferredHolder<Item, Item> INFERNAL_CHAMBER = register("infernal_chamber", () -> new InfernalChamber(props()));
    public static final DeferredHolder<Item, Item> KIKAKU_ICHIJIN = register("kikaku_ichijin", () -> new KikakuIchijin(props()));
    public static final DeferredHolder<Item, Item> LASER_SCOPE = register("laser_scope", () -> new LaserScope(props()));
    public static final DeferredHolder<Item, Item> LETHAL_CRIT = register("lethal_crit", () -> new LethalCrit(props()));
    public static final DeferredHolder<Item, Item> LIMIT_SPEED = register("limit_speed", () -> new LimitSpeed(props()));
    public static final DeferredHolder<Item, Item> MAGAZINE_BOOST = register("magazine_boost", () -> new MagazineBoost(props()));
    public static final DeferredHolder<Item, Item> MALIGNANT_SPREAD = register("malignant_spread", () -> new MalignantSpread(props()));
    public static final DeferredHolder<Item, Item> OPPRESSION_POINT = register("oppression_point", () -> new OppressionPoint(props()));
    public static final DeferredHolder<Item, Item> OVERLOADED_MAGAZINE = register("overloaded_magazine", () -> new OverloadedMagazine(props()));
    public static final DeferredHolder<Item, Item> PISTOL_MASTERY = register("pistol_mastery", () -> new PistolMastery(props()));
    public static final DeferredHolder<Item, Item> PROPHECY_PACT = register("prophecy_pact", () -> new ProphecyPact(props()));
    public static final DeferredHolder<Item, Item> RED_MOVEMENT_TAG = register("red_movement_tag", () -> new RedMovementTag(props()));
    public static final DeferredHolder<Item, Item> RIFLING = register("rifling", () -> new Rifling(props()));
    public static final DeferredHolder<Item, Item> RIPPING_PRIME = register("ripping_prime", () -> new RippingPrime(props()));
    public static final DeferredHolder<Item, Item> SACRIFICE_OPPRESSION = register("sacrifice_oppression", () -> new SacrificeOppression(props()));
    public static final DeferredHolder<Item, Item> SHARP_AMMO = register("sharp_ammo", () -> new SharpAmmo(props()));
    public static final DeferredHolder<Item, Item> SHARP_BULLET = register("sharp_bullet", () -> new SharpBullet(props()));
    public static final DeferredHolder<Item, Item> SHOTGUN_EXPANSION = register("shotgun_expansion", () -> new ShotgunExpansion(props()));
    public static final DeferredHolder<Item, Item> SOLDIER_BASIC_TAG = register("soldier_basic_tag", () -> new SoldierBasicTag(props()));
    public static final DeferredHolder<Item, Item> SPLIT_CHAMBER = register("split_chamber", () -> new SplitChamber(props()));
    public static final DeferredHolder<Item, Item> STEEL_SLASH = register("steel_slash", () -> new SteelSlash(props()));
    public static final DeferredHolder<Item, Item> SUSTAINED_FIRE = register("sustained_fire", () -> new SustainedFire(props()));
    public static final DeferredHolder<Item, Item> SWORD_WIND = register("sword_wind", () -> new SwordWind(props()));
    public static final DeferredHolder<Item, Item> TACTICAL_RELOAD = register("tactical_reload", () -> new TacticalReload(props()));
    public static final DeferredHolder<Item, Item> TANDEM_MAGAZINE = register("tandem_magazine", () -> new TandemMagazine(props()));
    public static final DeferredHolder<Item, Item> THUNDER_BARREL = register("thunder_barrel", () -> new ThunderBarrel(props()));
    public static final DeferredHolder<Item, Item> URAL_WOLF_TAG = register("ural_wolf_tag", () -> new UralWolfTag(props()));
    public static final DeferredHolder<Item, Item> WASP_STINGER = register("wasp_stinger", () -> new WaspStinger(props()));
    public static final DeferredHolder<Item, Item> WEAKNESS_MASTERY = register("weakness_mastery", () -> new WeaknessMastery(props()));
    public static final DeferredHolder<Item, Item> WEAKNESS_SENSE = register("weakness_sense", () -> new WeaknessSense(props()));

    // ---------------------------------------------------------- D-11：材料 / 裂罅（不进 ORDERED）

    /** 内融核心（融合容器的燃料）。 */
    public static final DeferredHolder<Item, Item> CORE_FUSION = registerRaw("core_fusion", () -> new CoreFusion(new Item.Properties()));
    /** 融合容器。 */
    public static final DeferredHolder<Item, Item> FUSION_VESSEL = registerRaw("fusion_vessel",
            () -> new FusionVesselItem(new Item.Properties().stacksTo(64)));
    /** 裂罅碎银（右键从战利品表里抽一件饰品）。 */
    public static final DeferredHolder<Item, Item> RIFT_SILVER = registerRaw("rift_silver", () -> new RiftSilver(new Item.Properties()));
    /** 已揭示的裂罅（变体宿主：8 个变体 riven_pistol…riven_general，词条存在 NBT 里）。 */
    public static final DeferredHolder<Item, Item> RIVEN = register("riven",
            () -> new RivenItem(new Item.Properties().stacksTo(1).rarity(LibRarities.RIFT)));
    /** 未识别的裂罅（工作台揭示用）。 */
    public static final DeferredHolder<Item, Item> RIVEN_UNIDENTIFIED = registerRaw("riven_unidentified",
            () -> new UnidentifiedRivenItem(new Item.Properties().stacksTo(64)));


    /** 全部宿主物品，按注册顺序。 */
    public static List<DeferredHolder<Item, Item>> ordered() {
        return List.copyOf(ORDERED);
    }

    /** 全部宿主物品实例（客户端谓词注册用）。 */
    public static Item[] allItems() {
        return ORDERED.stream().map(DeferredHolder::get).toArray(Item[]::new);
    }
}
