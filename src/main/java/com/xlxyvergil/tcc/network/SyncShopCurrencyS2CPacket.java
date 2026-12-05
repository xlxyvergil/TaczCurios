package com.xlxyvergil.tcc.network;

import com.xlxyvergil.tcc.Tcc;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.network.handling.IPayloadContext;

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
public record SyncShopCurrencyS2CPacket(ResourceLocation itemId) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<SyncShopCurrencyS2CPacket> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(Tcc.MODID, "sync_shop_currency"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SyncShopCurrencyS2CPacket> STREAM_CODEC =
            new StreamCodec<>() {
                @Override
                public SyncShopCurrencyS2CPacket decode(RegistryFriendlyByteBuf buf) {
                    return new SyncShopCurrencyS2CPacket(buf.readBoolean() ? buf.readResourceLocation() : null);
                }

                @Override
                public void encode(RegistryFriendlyByteBuf buf, SyncShopCurrencyS2CPacket packet) {
                    ResourceLocation itemId = packet.itemId();
                    buf.writeBoolean(itemId != null);
                    if (itemId != null) {
                        buf.writeResourceLocation(itemId);
                    }
                }
            };

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(SyncShopCurrencyS2CPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (FMLEnvironment.dist.isClient()) {
                ClientPacketHandler.handleShopCurrency(packet);
            }
        });
    }
}