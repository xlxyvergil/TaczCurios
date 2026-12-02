package com.xlxyvergil.tcc.menu;

import com.xlxyvergil.tcc.blocks.ContainerItemHandler;
import com.xlxyvergil.tcc.blocks.KuvaSiphonBlockEntity;
import com.xlxyvergil.tcc.registries.TccBlocks;
import com.xlxyvergil.tcc.registries.TccItems;
import com.xlxyvergil.tcc.registries.TccMenus;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * 赤毒汲取器界面：9 输入 + 54 赤毒输出。
 */
public class KuvaSiphonMenu extends AbstractContainerMenu {

    public static final int INPUT_COUNT = 9;
    public static final int KUVA_START = 9;
    public static final int CONTAINER_SLOTS = 63;
    public static final int PLAYER_START = CONTAINER_SLOTS;
    public static final int HOTBAR_START = PLAYER_START + 27;

    private final BlockPos pos;
    private final ContainerLevelAccess access;
    private final KuvaSiphonBlockEntity blockEntity;
    private final int[] clientData = new int[INPUT_COUNT * 2];
    private final boolean clientSide;

    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            // 客户端 BE 不会同步进度（getUpdateTag 只写 Inventory），必须读菜单缓存，
            // 否则 9 条进度条恒为 0。服务端直接读 BE 的真实值。
            if (KuvaSiphonMenu.this.clientSide || KuvaSiphonMenu.this.blockEntity == null) {
                return KuvaSiphonMenu.this.clientData[index];
            }
            if (index < INPUT_COUNT) {
                return KuvaSiphonMenu.this.blockEntity.progress(index);
            }
            return KuvaSiphonMenu.this.blockEntity.total(index - INPUT_COUNT);
        }

        @Override
        public void set(int index, int value) {
            if (index >= 0 && index < KuvaSiphonMenu.this.clientData.length) {
                KuvaSiphonMenu.this.clientData[index] = value;
            }
        }

        @Override
        public int getCount() {
            return INPUT_COUNT * 2;
        }
    };

    public KuvaSiphonMenu(int id, Inventory inventory, FriendlyByteBuf buf) {
        this(id, inventory, buf.readBlockPos());
    }

    public KuvaSiphonMenu(int id, Inventory inventory, BlockPos pos) {
        super(TccMenus.KUVA_SIPHON.get(), id);
        this.pos = pos;
        this.access = ContainerLevelAccess.create(inventory.player.level(), pos);
        BlockEntity be = inventory.player.level().getBlockEntity(pos);
        this.blockEntity = be instanceof KuvaSiphonBlockEntity siphon ? siphon : null;
        this.clientSide = inventory.player.level().isClientSide;
        ContainerItemHandler handler = this.blockEntity != null
                ? this.blockEntity.inventory()
                : new ContainerItemHandler(CONTAINER_SLOTS, new int[]{64},
                        (slot, stack) -> slot < INPUT_COUNT
                                ? com.xlxyvergil.tcc.datapack.KuvaConversionManager.find(stack) != null
                                : stack.is(TccItems.KUVA),
                        (slot, stack) -> true);

        for (int i = 0; i < INPUT_COUNT; i++) {
            this.addSlot(new HandlerSlot(handler, i, 8 + i * 18, 18) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    // 客户端没有数据包（KuvaConversionManager 只在服务端注册 reload 监听），
                    // find() 恒为 null。若客户端据此拒绝，单人游戏里物品将放不进输入格。
                    // 故客户端一律放行，权威校验由服务端菜单/容器负责。
                    if (clientSide) {
                        return true;
                    }
                    return com.xlxyvergil.tcc.datapack.KuvaConversionManager.find(stack) != null;
                }

                @Override
                public int getMaxStackSize(ItemStack stack) {
                    return Math.min(64, stack.getMaxStackSize());
                }
            });
        }
        for (int i = 0; i < 54; i++) {
            int x = 8 + (i % 9) * 18;
            int y = 46 + (i / 9) * 18;
            this.addSlot(new HandlerSlot(handler, KUVA_START + i, x, y) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    return stack.is(TccItems.KUVA);
                }
            });
        }
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(inventory, 9 + row * 9 + col, 8 + col * 18, 158 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(inventory, col, 8 + col * 18, 216));
        }
        this.addDataSlots(this.data);
    }

    public int progress(int slot) {
        return this.data.get(slot);
    }

    public int total(int slot) {
        return this.data.get(INPUT_COUNT + slot);
    }

    public BlockPos pos() {
        return this.pos;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = this.slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();
        if (index < CONTAINER_SLOTS) {
            if (!this.moveItemStackTo(stack, PLAYER_START, this.slots.size(), true)) {
                return ItemStack.EMPTY;
            }
        } else if (stack.is(TccItems.KUVA)) {
            if (!this.moveItemStackTo(stack, KUVA_START, CONTAINER_SLOTS, false)) {
                return ItemStack.EMPTY;
            }
        } else {
            if (!this.moveItemStackTo(stack, 0, INPUT_COUNT, false)) {
                return ItemStack.EMPTY;
            }
        }
        if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        return copy;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(this.access, player, TccBlocks.KUVA_SIPHON);
    }
}
