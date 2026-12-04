package com.xlxyvergil.tcc.network;

import com.xlxyvergil.tcc.client.menu.TeshinShopScreen;
import net.minecraft.client.Minecraft;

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
}
