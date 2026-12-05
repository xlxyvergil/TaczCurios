package com.xlxyvergil.tcc.shop;

import com.xlxyvergil.tcc.config.TccConfig;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.registries.ForgeRegistries;

import javax.annotation.Nullable;

/**
 * 商店货币。
 *
 * <p>货币物品由配置项 {@code teshin_shop.currencyItem} 决定（见 {@link TccConfig#TESHI_SHOP_CURRENCY_ITEM}），
 * 默认下界合金碎片（{@code minecraft:netherite_scrap}）；价格数字始终是「多少个货币物品」，换货币不改价。</p>
 *
 * <p>名称一律取物品自身的语言键，不写死译文 —— 各版本/各物品的译名不同，硬编码会与物品栏对不上。</p>
 */
public final class ShopCurrency {

    /** 配置值解析失败时的兜底物品。 */
    private static final Item FALLBACK = Items.NETHERITE_SCRAP;

    /** 上次解析的配置字符串与结果，避免每帧重复解析 ResourceLocation。 */
    private static String cachedId;
    private static Item cachedItem = FALLBACK;

    /**
     * 服务端同步下来的货币物品（只会在客户端被赋值）。
     *
     * <p>{@code null} = 还没有收到同步包（或同步包里没有可用 id），此时一律按本地配置解析；
     * 专用服务器上永远是 {@code null}。volatile 是因为收包在 Netty 线程里执行。</p>
     */
    @Nullable
    private static volatile Item syncedItem;

    private ShopCurrency() {
    }

    /** 当前货币物品。服务端同步值优先；没有同步值时退回本地配置。 */
    public static Item item() {
        Item synced = syncedItem;
        if (synced != null) {
            return synced;
        }
        String id = TccConfig.TESHI_SHOP_CURRENCY_ITEM.get();
        if (id != null && id.equals(cachedId)) {
            return cachedItem;
        }
        cachedId = id;
        cachedItem = resolve(id);
        return cachedItem;
    }

    /**
     * 客户端专用：收下服务端同步的货币物品。
     *
     * @param id 服务端下发的物品注册名；{@code null} 或客户端没有注册该物品时清除覆盖，
     *           回落到本地配置（不允许因为物品缺失而出现 null 物品 / NPE）
     */
    public static void applySynced(@Nullable ResourceLocation id) {
        syncedItem = id == null ? null : ForgeRegistries.ITEMS.getValue(id);
    }

    /** 清除服务端覆盖，回到本地配置。 */
    public static void clearSynced() {
        syncedItem = null;
    }

    @Nullable
    private static Item resolve(@Nullable String id) {
        if (id == null || id.isBlank()) {
            return FALLBACK;
        }
        ResourceLocation key;
        try {
            key = new ResourceLocation(id.trim());
        } catch (RuntimeException e) {
            return FALLBACK;
        }
        Item item = ForgeRegistries.ITEMS.getValue(key);
        return item == null ? FALLBACK : item;
    }

    /** 该物品堆是否为本次交易的货币。 */
    public static boolean isCurrency(@Nullable ItemStack stack) {
        return stack != null && !stack.isEmpty() && stack.is(item());
    }

    /** 货币显示名，例如「下界合金碎片」。 */
    public static Component name() {
        return new ItemStack(item()).getHoverName();
    }
}
