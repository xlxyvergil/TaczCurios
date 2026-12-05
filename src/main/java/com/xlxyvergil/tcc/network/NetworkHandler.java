package com.xlxyvergil.tcc.network;

import com.xlxyvergil.tcc.Tcc;
import com.xlxyvergil.tcc.shop.ShopCurrency;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

import java.util.List;

/**
 * 泰辛商店的网络载荷注册与发送入口。
 *
 * <p>1.21.1 的 NeoForge 没有 1.20.1 那种「单通道 + 编号注册」的网络模型：
 * 每个包自带 {@code CustomPacketPayload.Type} 与 {@code StreamCodec}，由
 * {@link RegisterPayloadHandlersEvent} 一次性注册；注册方法挂在 mod 总线上（由 {@code Tcc} 构造器接线）。</p>
 *
 * <p>协议版本：新增/改动包的字段后必须 +1。1 → 2：新增 {@link SyncShopCurrencyS2CPacket}。</p>
 */
public final class NetworkHandler {

    private static final String PROTOCOL_VERSION = "2";

    private NetworkHandler() {
    }

    /** 由 mod 总线在注册窗口调用一次。 */
    public static void register(final RegisterPayloadHandlersEvent event) {
        final PayloadRegistrar registrar = event.registrar(PROTOCOL_VERSION);

        registrar.playToServer(ShopBuyC2SPacket.TYPE, ShopBuyC2SPacket.STREAM_CODEC, ShopBuyC2SPacket::handle);
        registrar.playToClient(ShopResultS2CPacket.TYPE, ShopResultS2CPacket.STREAM_CODEC, ShopResultS2CPacket::handle);
        registrar.playToClient(SyncShopCurrencyS2CPacket.TYPE, SyncShopCurrencyS2CPacket.STREAM_CODEC,
                SyncShopCurrencyS2CPacket::handle);
    }

    /** 客户端下单：把购物车里的「目录下标 + 数量」发给服务端（只应在客户端调用）。 */
    public static void sendShopBuy(List<ShopBuyC2SPacket.Line> lines) {
        PacketDistributor.sendToServer(new ShopBuyC2SPacket(List.copyOf(lines)));
    }

    /** 服务端确认购买成功，令客户端清空购物车。 */
    public static void sendShopResult(ServerPlayer player) {
        PacketDistributor.sendToPlayer(player, new ShopResultS2CPacket(true));
    }

    /**
     * 服务端把当前生效的商店货币物品发给玩家（打开泰辛商店菜单时调用一次）。
     *
     * <p>取的是本端配置解析后的结果（{@link ShopCurrency#item()} 自带兜底，永远不会是 null）；
     * 若连注册名都取不到，就发 null，客户端据此清除覆盖、回落到自己的本地配置。</p>
     */
    public static void sendShopCurrency(ServerPlayer player) {
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(ShopCurrency.item());
        PacketDistributor.sendToPlayer(player, new SyncShopCurrencyS2CPacket(id));
    }
}