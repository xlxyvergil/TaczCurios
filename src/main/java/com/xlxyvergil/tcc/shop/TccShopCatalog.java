package com.xlxyvergil.tcc.shop;

import com.xlxyvergil.tcc.registries.TccItems;
import net.minecraft.world.item.Item;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * 泰辛商店的商品总表：37 条，价格与条目顺序完全照旧工程 {@code TccShopCatalog}
 * （原村民交易表 2 / 6 / 12 / 24 / 48 / 64），不允许改价。
 *
 * <p>与旧工程的唯一差别在「物品怎么表示」：旧工程每件商品是一个独立的 {@link Item}，
 * 合并成 57 宿主后改成「宿主 + 变体 id」—— 变体 id 就是旧物品 id 的小写形式，
 * 对应 {@code data/tcc/curio_variants/<变体 id>.json}（该 json 的 {@code series} 即宿主 id）。
 * 内融核心与裂罅碎银是材料，没有变体，用 {@link TccShopEntry#material}。</p>
 */
public final class TccShopCatalog {

    private static final List<TccShopEntry> ENTRIES = buildEntries();

    private TccShopCatalog() {
    }

    private static List<TccShopEntry> buildEntries() {
        List<TccShopEntry> entries = new ArrayList<>(37);
        // 与原交易表 tier1 完全同序
        entries.add(TccShopEntry.material(TccItems.CORE_FUSION.get(), 2));
        entries.add(TccShopEntry.curio(TccItems.PROPHECY_PACT.get(), "prophecy_pact", 2));
        entries.add(TccShopEntry.curio(TccItems.BURST_RELOAD.get(), "burst_reload", 2));
        entries.add(TccShopEntry.curio(TccItems.SUSTAINED_FIRE.get(), "sustained_fire", 2));
        entries.add(TccShopEntry.curio(TccItems.OPPRESSION_POINT.get(), "oppression_point", 2));
        entries.add(TccShopEntry.curio(TccItems.SWORD_WIND.get(), "sword_wind", 2));
        entries.add(TccShopEntry.curio(TccItems.SHOTGUN_EXPANSION.get(), "shotgun_expansion", 2));
        entries.add(TccShopEntry.curio(TccItems.MAGAZINE_BOOST.get(), "magazine_boost", 2));
        entries.add(TccShopEntry.curio(TccItems.TANDEM_MAGAZINE.get(), "tandem_magazine", 2));

        entries.add(TccShopEntry.curio(TccItems.LETHAL_CRIT.get(), "lethal_crit", 6));
        entries.add(TccShopEntry.curio(TccItems.THUNDER_BARREL.get(), "thunder_barrel", 6));
        entries.add(TccShopEntry.curio(TccItems.PISTOL_MASTERY.get(), "pistol_mastery", 6));
        entries.add(TccShopEntry.curio(TccItems.STEEL_SLASH.get(), "steel_slash", 6));
        entries.add(TccShopEntry.curio(TccItems.DISMEMBERMENT.get(), "dismemberment", 6));
        entries.add(TccShopEntry.curio(TccItems.FRAGMENT_SHOT.get(), "fragment_shot", 6));
        entries.add(TccShopEntry.curio(TccItems.HYDRAULIC_CROSSHAIR.get(), "hydraulic_crosshair", 6));

        entries.add(TccShopEntry.curio(TccItems.RIFLING.get(), "rifling", 12));
        entries.add(TccShopEntry.curio(TccItems.CLOSE_RANGE_SHOT.get(), "close_range_shot", 12));
        entries.add(TccShopEntry.curio(TccItems.WASP_STINGER.get(), "wasp_stinger", 12));
        entries.add(TccShopEntry.curio(TccItems.URAL_WOLF_TAG.get(), "ural_wolf_tag", 12));
        entries.add(TccShopEntry.curio(TccItems.SOLDIER_BASIC_TAG.get(), "soldier_basic_tag", 12));
        entries.add(TccShopEntry.curio(TccItems.RED_MOVEMENT_TAG.get(), "red_movement_tag", 12));
        entries.add(TccShopEntry.curio(TccItems.LIMIT_SPEED.get(), "limit_speed", 12));
        entries.add(TccShopEntry.curio(TccItems.FEROCIOUS_EXTENSION.get(), "ferocious_extension", 12));
        entries.add(TccShopEntry.curio(TccItems.TACTICAL_RELOAD.get(), "tactical_reload", 12));

        entries.add(TccShopEntry.curio(TccItems.WEAKNESS_MASTERY.get(), "weakness_mastery", 24));
        entries.add(TccShopEntry.curio(TccItems.SHARP_BULLET.get(), "sharp_bullet", 24));
        entries.add(TccShopEntry.curio(TccItems.LASER_SCOPE.get(), "laser_scope", 24));
        entries.add(TccShopEntry.curio(TccItems.SHARP_AMMO.get(), "sharp_ammo", 24));

        entries.add(TccShopEntry.curio(TccItems.ALLOY_DRILL.get(), "alloy_drill", 48));
        entries.add(TccShopEntry.curio(TccItems.EVIL_ACCURACY.get(), "evil_accuracy", 48));
        entries.add(TccShopEntry.curio(TccItems.CHAMBER.get(), "chamber", 48));
        entries.add(TccShopEntry.curio(TccItems.SPLIT_CHAMBER.get(), "split_chamber", 48));
        entries.add(TccShopEntry.curio(TccItems.BULLET_SPREAD.get(), "bullet_spread", 48));
        entries.add(TccShopEntry.curio(TccItems.WEAKNESS_SENSE.get(), "weakness_sense", 48));
        entries.add(TccShopEntry.curio(TccItems.DESTRUCTION.get(), "destruction", 48));

        entries.add(TccShopEntry.material(TccItems.RIFT_SILVER.get(), 64));

        // 稳定排序：同价保持上面的原始顺序（与旧工程一致，保证目录下标不变）
        entries.sort(Comparator.comparingInt(TccShopEntry::cost));
        return List.copyOf(entries);
    }

    public static List<TccShopEntry> entries() {
        return ENTRIES;
    }

    public static int size() {
        return ENTRIES.size();
    }

    public static Optional<TccShopEntry> get(int index) {
        return index >= 0 && index < ENTRIES.size() ? Optional.of(ENTRIES.get(index)) : Optional.empty();
    }
}
