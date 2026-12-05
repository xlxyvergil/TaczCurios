package com.xlxyvergil.tcc.network;

import com.xlxyvergil.tcc.Tcc;
import com.xlxyvergil.tcc.shop.TccShopCatalog;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.ArrayList;
import java.util.List;

/**
 * 客户端 → 服务端：购买购物车里的商品。
 *
 * <p>只传「目录下标 + 数量」，价格与物品一律由服务端按 {@link TccShopCatalog} 重新查表，
 * 客户端改数字也买不到便宜货。</p>
 */
public record ShopBuyC2SPacket(List<Line> lines) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<ShopBuyC2SPacket> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(Tcc.MODID, "shop_buy"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ShopBuyC2SPacket> STREAM_CODEC =
            new StreamCodec<>() {
                @Override
                public ShopBuyC2SPacket decode(RegistryFriendlyByteBuf buf) {
                    return ShopBuyC2SPacket.decode(buf);
                }

                @Override
                public void encode(RegistryFriendlyByteBuf buf, ShopBuyC2SPacket packet) {
                    packet.encode(buf);
                }
            };

    /**
     * 单行数量上限：纯粹是玩法层面的夹紧（正常交易到不了这个数），
     * 和包体积无关 —— 每行只有 index + count 两个 varint，37 行一共一百多字节。
     */
    public static final int MAX_COUNT_PER_LINE = 9999;

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public record Line(int index, int count) {

        public void encode(RegistryFriendlyByteBuf buf) {
            buf.writeVarInt(index);
            buf.writeVarInt(count);
        }

        public static Line decode(RegistryFriendlyByteBuf buf) {
            return new Line(buf.readVarInt(), buf.readVarInt());
        }
    }

    public void encode(RegistryFriendlyByteBuf buf) {
        buf.writeVarInt(this.lines.size());
        for (Line line : this.lines) {
            line.encode(buf);
        }
    }

    public static ShopBuyC2SPacket decode(RegistryFriendlyByteBuf buf) {
        int size = buf.readVarInt();
        // 目录里一共只有 size() 件商品，行数不可能更多：按目录长度做结构校验，不设人为上限
        if (size < 0 || size > TccShopCatalog.size()) {
            throw new IllegalArgumentException(
                    "shop buy packet has " + size + " lines, catalog has " + TccShopCatalog.size());
        }
        List<Line> decoded = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            decoded.add(Line.decode(buf));
        }
        return new ShopBuyC2SPacket(List.copyOf(decoded));
    }

    /**
     * 1.21.1 的载荷处理器签名是 {@code handle(T, IPayloadContext)}；
     * 默认在 {@code HandlerThread.MAIN} 上执行，等价于旧版 {@code enqueueWork} 之后的状态。
     */
    public static void handle(ShopBuyC2SPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {
                ShopPurchaseHandler.buy(player, packet.lines());
            }
        });
    }
}