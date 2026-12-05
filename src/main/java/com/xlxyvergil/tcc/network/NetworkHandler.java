package com.xlxyvergil.tcc.network;

import com.xlxyvergil.tcc.Tcc;
import com.xlxyvergil.tcc.shop.ShopCurrency;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.List;
import java.util.Optional;

/**
 * 泰辛商店的网络通道（本工程新建，不新开第二个 channel：全部包都在这条 {@code tcc:main} 上）。
 *
 * <p>{@code Tcc.java} 是别的切片在维护的入口文件，这里不改它：通道由 {@link NetworkSetup}
 * 在 {@link net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent} 里初始化（两侧都会触发），
 * 既保证在任何玩家连入之前完成注册，又不需要动 mod 构造器。</p>
 *
 * <p>包 id 从 0 起按注册顺序分配，与其它 mod 无关（simple channel 按 channel 隔离）；
 * 以后加包一律往后追加，不要插入。</p>
 */
public final class NetworkHandler {

    /**
     * 协议版本：新增/改动包的字段后必须 +1（与 xlvergilbaubles 的 {@code XlvbNet.PROTOCOL} 同一套写法）。
     * 1 → 2：新增 {@link SyncShopCurrencyS2CPacket}。
     */
    private static final String PROTOCOL_VERSION = "2";

    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(Tcc.MODID, "main"),
            () -> PROTOCOL_VERSION,
            PROTOCOL_VERSION::equals,
            PROTOCOL_VERSION::equals);

    private static int packetId;
    private static boolean initialized;

    private NetworkHandler() {
    }

    /** 幂等：重复调用只注册一次（FMLCommonSetupEvent 在两侧各触发一次）。 */
    public static void init() {
        if (initialized) {
            return;
        }
        initialized = true;

        CHANNEL.registerMessage(packetId++, ShopBuyC2SPacket.class,
                ShopBuyC2SPacket::encode,
                ShopBuyC2SPacket::decode,
                ShopBuyC2SPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(packetId++, ShopResultS2CPacket.class,
                ShopResultS2CPacket::encode,
                ShopResultS2CPacket::decode,
                ShopResultS2CPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(packetId++, SyncShopCurrencyS2CPacket.class,
                SyncShopCurrencyS2CPacket::encode,
                SyncShopCurrencyS2CPacket::decode,
                SyncShopCurrencyS2CPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_CLIENT));
    }

    /** 客户端下单：把购物车里的「目录下标 + 数量」发给服务端（只应在客户端调用）。 */
    public static void sendShopBuy(List<ShopBuyC2SPacket.Line> lines) {
        CHANNEL.sendToServer(new ShopBuyC2SPacket(List.copyOf(lines)));
    }

    /** 服务端确认购买成功，令客户端清空购物车。 */
    public static void sendShopResult(ServerPlayer player) {
        CHANNEL.sendTo(new ShopResultS2CPacket(true), player.connection.connection,
                NetworkDirection.PLAY_TO_CLIENT);
    }

    /**
     * 服务端把当前生效的商店货币物品发给玩家（打开泰辛商店菜单时调用一次）。
     *
     * <p>取的是本端配置解析后的结果（{@link ShopCurrency#item()} 自带兜底，永远不会是 null）；
     * 若连注册名都取不到，就发 null，客户端据此清除覆盖、回落到自己的本地配置。</p>
     */
    public static void sendShopCurrency(ServerPlayer player) {
        ResourceLocation id = ForgeRegistries.ITEMS.getKey(ShopCurrency.item());
        CHANNEL.sendTo(new SyncShopCurrencyS2CPacket(id), player.connection.connection,
                NetworkDirection.PLAY_TO_CLIENT);
    }
}
