package com.xlxyvergil.tcc.network;

import com.xlxyvergil.tcc.Tcc;
import com.xlxyvergil.tcc.shop.ShopCurrency;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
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
 * <p>协议版本：新增/改动包的字段后必须 +1。
 * 1 → 2：新增 {@link SyncShopCurrencyS2CPacket}。
 * 2 → 3：新增 {@link ShopSellC2SPacket}。
 * 3 → 4：新增 {@link ShopSaleListS2CPacket}，出售区改为动态列表（不再有定长容器与「已满」）。
 * 4 → 5：新增 {@link ShopUpgradeC2SPacket}（强化页的升级 / 取出）。</p>
 */
public final class NetworkHandler {

    private static final String PROTOCOL_VERSION = "5";

    private NetworkHandler() {
    }

    /** 由 mod 总线在注册窗口调用一次。 */
    public static void register(final RegisterPayloadHandlersEvent event) {
        final PayloadRegistrar registrar = event.registrar(PROTOCOL_VERSION);

        registrar.playToServer(ShopBuyC2SPacket.TYPE, ShopBuyC2SPacket.STREAM_CODEC, ShopBuyC2SPacket::handle);
        registrar.playToClient(ShopResultS2CPacket.TYPE, ShopResultS2CPacket.STREAM_CODEC, ShopResultS2CPacket::handle);
        registrar.playToClient(SyncShopCurrencyS2CPacket.TYPE, SyncShopCurrencyS2CPacket.STREAM_CODEC,
                SyncShopCurrencyS2CPacket::handle);
        registrar.playToServer(ShopSellC2SPacket.TYPE, ShopSellC2SPacket.STREAM_CODEC, ShopSellC2SPacket::handle);
        registrar.playToClient(ShopSaleListS2CPacket.TYPE, ShopSaleListS2CPacket.STREAM_CODEC,
                ShopSaleListS2CPacket::handle);
        // 追加在最后：注册顺序即载荷表的顺序，插入会让旧客户端按错表解包
        registrar.playToServer(ShopUpgradeC2SPacket.TYPE, ShopUpgradeC2SPacket.STREAM_CODEC,
                ShopUpgradeC2SPacket::handle);
    }

    /** 客户端下单：把购物车里的「目录下标 + 数量」发给服务端（只应在客户端调用）。 */
    public static void sendShopBuy(List<ShopBuyC2SPacket.Line> lines) {
        PacketDistributor.sendToServer(new ShopBuyC2SPacket(List.copyOf(lines)));
    }

    /** 服务端确认购买成功，令客户端清空购物车。 */
    public static void sendShopResult(ServerPlayer player) {
        PacketDistributor.sendToPlayer(player, new ShopResultS2CPacket(true));
    }

    /** 客户端在出售页的操作（只应在客户端调用）：action 见 {@link ShopSellC2SPacket}。 */
    public static void sendShopSell(int action, int index) {
        PacketDistributor.sendToServer(new ShopSellC2SPacket(action, index));
    }

    /** 客户端在强化页的操作（只应在客户端调用）：action 见 {@link ShopUpgradeC2SPacket}。 */
    public static void sendShopUpgrade(int action, int value) {
        PacketDistributor.sendToServer(new ShopUpgradeC2SPacket(action, value));
    }

    /**
     * 服务端把当前出售区列表整份发给玩家（放入 / 退回 / 出售 / 客户端请求时各发一次）。
     *
     * <p>发送前 {@link List#copyOf}：避免网络线程在真正写出之前读到一份正在被事务改动的列表。</p>
     */
    public static void sendSaleList(ServerPlayer player, List<ItemStack> items) {
        PacketDistributor.sendToPlayer(player, new ShopSaleListS2CPacket(List.copyOf(items)));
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