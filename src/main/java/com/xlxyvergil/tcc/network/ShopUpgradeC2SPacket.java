package com.xlxyvergil.tcc.network;

import com.xlxyvergil.tcc.Tcc;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * 客户端 → 服务端：强化页的两种事务（升到某一级 / 取出若干内融核心）。
 *
 * <p>只传「动作 + 期望数量」：价格与可取出量一律由服务端按 {@code FusionUpgradeUtil} 与池的当前值
 * 重新计算并夹紧，客户端改数字既换不到更多核心，也超不过池的存量。</p>
 *
 * <p>两种操作合成一个载荷，理由与 {@link ShopSellC2SPacket} 相同：它们属于同一张界面的同一段事务，
 * 拆开只会让协议版本号更频繁地跳。</p>
 *
 * <p>1.21.1 的 NeoForge 没有 1.20.1 那种「单通道 + 编号注册」的网络模型：本载荷自带
 * {@link CustomPacketPayload.Type} 与 {@link StreamCodec}，由 {@code NetworkHandler#register}
 * 统一登记；与其它商店包共用同一个协议版本号。</p>
 */
public record ShopUpgradeC2SPacket(int action, int value) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<ShopUpgradeC2SPacket> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(Tcc.MODID, "shop_upgrade"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ShopUpgradeC2SPacket> STREAM_CODEC =
            new StreamCodec<>() {
                @Override
                public ShopUpgradeC2SPacket decode(RegistryFriendlyByteBuf buf) {
                    return ShopUpgradeC2SPacket.decode(buf);
                }

                @Override
                public void encode(RegistryFriendlyByteBuf buf, ShopUpgradeC2SPacket packet) {
                    packet.encode(buf);
                }
            };

    /** 把升级栏位里的饰品升到 {@code value} 级。 */
    public static final int ACTION_UPGRADE = 0;
    /** 从池里取出 {@code value} 个内融核心灌进升级栏位里的内融容器。 */
    public static final int ACTION_EXTRACT = 1;

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public void encode(RegistryFriendlyByteBuf buf) {
        buf.writeVarInt(this.action);
        buf.writeVarInt(this.value);
    }

    public static ShopUpgradeC2SPacket decode(RegistryFriendlyByteBuf buf) {
        int action = buf.readVarInt();
        int value = buf.readVarInt();
        // 与其它包同一套结构校验：动作不在枚举内就直接拒包
        if (action < ACTION_UPGRADE || action > ACTION_EXTRACT) {
            throw new IllegalArgumentException("shop upgrade packet has unknown action " + action);
        }
        return new ShopUpgradeC2SPacket(action, value);
    }

    /**
     * 1.21.1 的载荷处理器签名是 {@code handle(T, IPayloadContext)}；
     * 默认在 {@code HandlerThread.MAIN} 上执行，等价于旧版 {@code enqueueWork} 之后的状态。
     */
    public static void handle(ShopUpgradeC2SPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {
                ShopUpgradeHandler.handle(player, packet.action(), packet.value());
            }
        });
    }
}
