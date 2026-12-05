package com.xlxyvergil.tcc.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import javax.annotation.Nullable;
import java.util.function.Supplier;

/**
 * 服务端 → 客户端：同步商店货币物品。
 *
 * <p>{@code teshin_shop.currencyItem} 是 COMMON 配置项，客户端读到的是自己的本地值，
 * 在「服务端改过配置」的服务器上与真正的扣费物品可能不一致（图标/名称显示错，余额判断也跟着错）。
 * 玩家打开泰辛商店时由服务端发一次本包，客户端覆盖本地值后再画界面。</p>
 *
 * <p>{@code itemId} 允许为 {@code null}：客户端收到 null 就清掉覆盖、回落本地配置
 * （服务端解析不出注册名时走这条路，避免发一个必然崩包的 id）。</p>
 */
public record SyncShopCurrencyS2CPacket(@Nullable ResourceLocation itemId) {

    public void encode(FriendlyByteBuf buf) {
        buf.writeBoolean(this.itemId != null);
        if (this.itemId != null) {
            buf.writeResourceLocation(this.itemId);
        }
    }

    public static SyncShopCurrencyS2CPacket decode(FriendlyByteBuf buf) {
        return new SyncShopCurrencyS2CPacket(buf.readBoolean() ? buf.readResourceLocation() : null);
    }

    public void handle(Supplier<NetworkEvent.Context> ctx) {
        SyncShopCurrencyS2CPacket packet = this;
        ctx.get().enqueueWork(() ->
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientPacketHandler.handleShopCurrency(packet))
        );
        ctx.get().setPacketHandled(true);
    }
}
