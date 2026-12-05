package com.xlxyvergil.tcc.shop;

import com.xlxyvergil.tcc.network.NetworkHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;

/**
 * 打开泰辛商店；方块坐标由调用方通过 {@code NetworkHooks.openScreen(player, provider, pos)}
 * 写进高级开界面包（1.20.1 的 MenuProvider 没有 writeClientSideData）。
 */
public record TccShopMenuProvider(BlockPos pos) implements MenuProvider {

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.tcc.teshin_workbench");
    }

    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        // 打开菜单时把服务端真正生效的货币物品同步给客户端：
        // teshin_shop.currencyItem 是 COMMON 配置，客户端本地值可能与服务端不同，
        // 不同步的话图标/名称/余额判断都会按各自配置走。背包界面本身随后才发，顺序有保证。
        if (player instanceof ServerPlayer serverPlayer) {
            NetworkHandler.sendShopCurrency(serverPlayer);
        }
        return new TccShopMenu(containerId, playerInventory, this.pos);
    }
}
