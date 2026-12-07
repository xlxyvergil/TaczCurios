package com.xlxyvergil.tcc.network;

import com.xlxyvergil.tcc.client.menu.TeshinShopScreen;
import com.xlxyvergil.tcc.shop.ShopCurrency;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/**
 * 客户端收包处理。只能被 {@code DistExecutor} 在物理客户端上调用，
 * 服务端不会加载本类（它引用了 Screen）。
 */
public final class ClientPacketHandler {

    private ClientPacketHandler() {
    }

    public static void handleShopResult(ShopResultS2CPacket packet) {
        if (!packet.success()) {
            return;
        }
        if (Minecraft.getInstance().screen instanceof TeshinShopScreen screen) {
            screen.onPurchaseSuccess();
        }
    }

    /**
     * 服务端下发的整份出售区列表：转给当前界面替换本地副本。
     *
     * <p>界面已经关掉（或换成了别的界面）时直接丢弃：列表随菜单销毁，物品已在
     * {@code TccShopMenu#removed} 里归还，没有必要也没有地方缓存它。</p>
     */
    public static void onSaleList(List<ItemStack> items) {
        if (Minecraft.getInstance().screen instanceof TeshinShopScreen screen) {
            screen.onSaleList(items);
        }
    }

    /**
     * 服务端下发的商店货币：覆盖本地配置。货币物品在界面每帧都会重新取，
     * 所以不需要主动刷新已打开的界面；{@code itemId} 为 null 或客户端不认识该物品时清除覆盖、
     * 回落到本地配置（保证界面不会因为物品缺失而崩）。
     */
    public static void handleShopCurrency(SyncShopCurrencyS2CPacket packet) {
        ShopCurrency.applySynced(packet.itemId());
    }
}
