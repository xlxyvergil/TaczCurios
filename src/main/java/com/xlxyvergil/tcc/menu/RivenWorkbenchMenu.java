package com.xlxyvergil.tcc.menu;

import com.xlxyvergil.tcc.blocks.RivenWorkbenchBlockEntity;
import com.xlxyvergil.tcc.blocks.ContainerItemHandler;
import com.xlxyvergil.tcc.items.curios.riven.RivenCostUtil;
import com.xlxyvergil.tcc.items.curios.riven.RivenData;
import com.xlxyvergil.tcc.registries.TccBlocks;
import com.xlxyvergil.tcc.registries.TccItems;
import com.xlxyvergil.tcc.registries.TccMenus;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * 裂隙工作台 55 格容器界面。
 */
public class RivenWorkbenchMenu extends AbstractContainerMenu {

    public static final int INPUT_SLOT = 0;
    public static final int KUVA_START = 1;
    public static final int CONTAINER_SLOTS = 55;
    public static final int PLAYER_START = CONTAINER_SLOTS;
    public static final int HOTBAR_START = PLAYER_START + 27;

    public static final int BUTTON_REVEAL = 0;
    public static final int BUTTON_REROLL = 1;
    public static final int BUTTON_LOCK_BASE = 2;
    public static final int BUTTON_SHIFT_REVEAL = 10;

    private final BlockPos pos;
    private final ContainerLevelAccess access;
    private final RivenWorkbenchBlockEntity blockEntity;

    public RivenWorkbenchMenu(int id, Inventory inventory, FriendlyByteBuf buf) {
        this(id, inventory, buf.readBlockPos());
    }

    public RivenWorkbenchMenu(int id, Inventory inventory, BlockPos pos) {
        super(TccMenus.RIVEN_WORKBENCH.get(), id);
        this.pos = pos;
        this.access = ContainerLevelAccess.create(inventory.player.level(), pos);
        BlockEntity be = inventory.player.level().getBlockEntity(pos);
        this.blockEntity = be instanceof RivenWorkbenchBlockEntity workbench ? workbench : null;
        ContainerItemHandler slots = this.blockEntity != null
                ? this.blockEntity.inventory()
                : new ContainerItemHandler(CONTAINER_SLOTS,
                        new int[]{64, RivenCostUtil.KUVA_CAPACITY}, (slot, stack) -> true, (slot, stack) -> true);

        this.addSlot(new HandlerSlot(slots, INPUT_SLOT, 8, 18) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.is(TccItems.RIVEN) || stack.is(TccItems.RIVEN_UNIDENTIFIED);
            }

            @Override
            public int getMaxStackSize() {
                return 64;
            }
        });
        for (int i = 1; i < CONTAINER_SLOTS; i++) {
            int x = 8 + ((i - 1) % 9) * 18;
            int y = 126 + ((i - 1) / 9) * 18;
            this.addSlot(new HandlerSlot(slots, i, x, y) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    return stack.is(TccItems.KUVA);
                }
            });
        }
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(inventory, 9 + row * 9 + col, 8 + col * 18, 238 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(inventory, col, 8 + col * 18, 296));
        }
    }

    public RivenWorkbenchBlockEntity blockEntity() {
        return this.blockEntity;
    }

    public BlockPos pos() {
        return this.pos;
    }

    public RivenData rivenData() {
        if (this.blockEntity == null) {
            return null;
        }
        return RivenData.from(this.blockEntity.inventory().getStackInSlot(INPUT_SLOT));
    }

    public int kuvaCount() {
        return this.blockEntity == null ? 0 : this.blockEntity.kuvaCount();
    }

    public int rerollCost() {
        RivenData data = rivenData();
        return data == null ? 0 : RivenCostUtil.cost(data.rolls(), data.lockCount());
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (!(player instanceof ServerPlayer serverPlayer) || this.blockEntity == null) {
            return false;
        }
        if (id == BUTTON_REVEAL) {
            return this.blockEntity.reveal(serverPlayer);
        }
        if (id == BUTTON_REROLL) {
            return this.blockEntity.reroll();
        }
        if (id >= BUTTON_LOCK_BASE && id < BUTTON_LOCK_BASE + 4) {
            int index = id - BUTTON_LOCK_BASE;
            RivenData data = rivenData();
            if (data == null || index >= data.affixes().size()) {
                return false;
            }
            this.blockEntity.toggleLock(index);
            return true;
        }
        if (id == BUTTON_SHIFT_REVEAL) {
            return this.blockEntity.shiftRevealAll(serverPlayer);
        }
        return false;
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
        } else if (stack.is(TccItems.RIVEN) || stack.is(TccItems.RIVEN_UNIDENTIFIED)) {
            if (!this.moveItemStackTo(stack, INPUT_SLOT, INPUT_SLOT + 1, false)) {
                return ItemStack.EMPTY;
            }
        } else if (stack.is(TccItems.KUVA)) {
            if (!this.moveItemStackTo(stack, KUVA_START, CONTAINER_SLOTS, false)) {
                return ItemStack.EMPTY;
            }
        } else {
            return ItemStack.EMPTY;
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
        return stillValid(this.access, player, TccBlocks.RIVEN_WORKBENCH);
    }
}
