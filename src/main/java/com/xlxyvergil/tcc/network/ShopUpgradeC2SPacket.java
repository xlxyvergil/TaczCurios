package com.xlxyvergil.tcc.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * 客户端 → 服务端：强化页的两种事务（升到某一级 / 取出若干内融核心）。
 *
 * <p>只传「动作 + 期望数量」：价格与可取出量一律由服务端按 {@code FusionUpgradeUtil} 与池的当前值
 * 重新计算并夹紧，客户端改数字既换不到更多核心，也超不过池的存量。</p>
 *
 * <p>两种操作合成一个包，理由与 {@link ShopSellC2SPacket} 相同：它们属于同一张界面的同一段事务，
 * 拆开只会让协议版本号更频繁地跳。</p>
 */
public record ShopUpgradeC2SPacket(int action, int value) {

    /** 把升级栏位里的饰品升到 {@code value} 级。 */
    public static final int ACTION_UPGRADE = 0;
    /** 从池里取出 {@code value} 个内融核心灌进升级栏位里的内融容器。 */
    public static final int ACTION_EXTRACT = 1;

    public void encode(FriendlyByteBuf buf) {
        buf.writeVarInt(this.action);
        buf.writeVarInt(this.value);
    }

    public static ShopUpgradeC2SPacket decode(FriendlyByteBuf buf) {
        int action = buf.readVarInt();
        int value = buf.readVarInt();
        // 与其它包同一套结构校验：动作不在枚举内就直接拒包
        if (action < ACTION_UPGRADE || action > ACTION_EXTRACT) {
            throw new IllegalArgumentException("shop upgrade packet has unknown action " + action);
        }
        return new ShopUpgradeC2SPacket(action, value);
    }

    public void handle(Supplier<NetworkEvent.Context> ctx) {
        ShopUpgradeC2SPacket packet = this;
        ctx.get().enqueueWork(() -> {
            ServerPlayer player = ctx.get().getSender();
            if (player != null) {
                ShopUpgradeHandler.handle(player, packet.action(), packet.value());
            }
        });
        ctx.get().setPacketHandled(true);
    }
}
