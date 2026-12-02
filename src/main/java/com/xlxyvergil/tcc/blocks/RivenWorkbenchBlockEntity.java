package com.xlxyvergil.tcc.blocks;

import com.xlxyvergil.tcc.items.curios.riven.RivenCostUtil;
import com.xlxyvergil.tcc.items.curios.riven.RivenData;
import com.xlxyvergil.tcc.items.curios.riven.RivenGenerator;
import com.xlxyvergil.tcc.registries.TccBlockEntities;
import com.xlxyvergil.tcc.registries.TccItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * 裂隙工作台：55 格赤毒容器 + 解密/刷新逻辑。
 */
public class RivenWorkbenchBlockEntity extends BlockEntity {

    public static final int SLOT_INPUT = 0;
    public static final int KUVA_START = 1;
    public static final int SLOT_COUNT = 55;
    public static final int KUVA_CAPACITY = RivenCostUtil.KUVA_CAPACITY;
    public static final int MAX_LOCKS = 3;

    private final ContainerItemHandler inventory = new ContainerItemHandler(
            SLOT_COUNT,
            new int[]{64, KUVA_CAPACITY},
            (slot, stack) -> true,
            (slot, stack) -> true);

    private LazyOptional<IItemHandler> handler = LazyOptional.empty();

    public RivenWorkbenchBlockEntity(BlockPos pos, BlockState state) {
        super(TccBlockEntities.RIVEN_WORKBENCH.get(), pos, state);
    }

    public ContainerItemHandler inventory() {
        return this.inventory;
    }

    public boolean isInput(ItemStack stack) {
        return stack.is(TccItems.RIVEN) || stack.is(TccItems.RIVEN_UNIDENTIFIED);
    }

    public int kuvaCount() {
        return this.inventory.count(KUVA_START);
    }

    public boolean hasKuva(int amount) {
        return this.kuvaCount() >= amount;
    }

    public boolean consumeKuva(int amount) {
        if (!hasKuva(amount)) {
            return false;
        }
        this.inventory.consume(KUVA_START, amount);
        setChanged();
        return true;
    }

    public void toggleLock(int index) {
        ItemStack input = this.inventory.getStackInSlot(SLOT_INPUT);
        RivenData data = RivenData.from(input);
        if (data == null || index < 0 || index >= data.affixes().size()) {
            return;
        }
        int mask = data.lockMask();
        boolean locked = (mask & (1 << index)) != 0;
        if (!locked && data.lockCount() >= MAX_LOCKS) {
            return;
        }
        if (locked) {
            mask &= ~(1 << index);
        } else {
            mask |= (1 << index);
        }
        if (Integer.bitCount(mask) > data.affixes().size() - 1) {
            return;
        }
        new RivenData(data.type(), data.poolId(), data.layout(), data.affixes(), data.rolls(), mask).write(input);
        setChanged();
    }

    public boolean reveal(ServerPlayer player) {
        ItemStack input = this.inventory.getStackInSlot(SLOT_INPUT);
        if (!input.is(TccItems.RIVEN_UNIDENTIFIED) || this.level == null) {
            return false;
        }
        if (!consumeKuva(RivenCostUtil.REVEAL_COST)) {
            return false;
        }
        ItemStack original = input.copy();
        ItemStack result = new ItemStack(TccItems.RIVEN);
        if (!RivenGenerator.generate(result, this.level.random)) {
            this.inventory.insertItem(KUVA_START, new ItemStack(TccItems.KUVA, RivenCostUtil.REVEAL_COST), false);
            return false;
        }
        ItemStack remaining = input.copy();
        remaining.shrink(1);
        this.inventory.setStackInSlot(SLOT_INPUT, remaining);
        if (!player.getInventory().add(result)) {
            this.inventory.setStackInSlot(SLOT_INPUT, original);
            this.inventory.insertItem(KUVA_START, new ItemStack(TccItems.KUVA, RivenCostUtil.REVEAL_COST), false);
            return false;
        }
        setChanged();
        return true;
    }

    public int rerollCost() {
        RivenData data = RivenData.from(this.inventory.getStackInSlot(SLOT_INPUT));
        return data == null ? 0 : RivenCostUtil.cost(data.rolls(), data.lockCount());
    }

    public boolean reroll() {
        ItemStack input = this.inventory.getStackInSlot(SLOT_INPUT);
        RivenData data = RivenData.from(input);
        if (data == null || this.level == null) {
            return false;
        }
        int cost = RivenCostUtil.cost(data.rolls(), data.lockCount());
        if (!consumeKuva(cost)) {
            return false;
        }
        if (!RivenGenerator.reroll(input, this.level.random)) {
            this.inventory.insertItem(KUVA_START, new ItemStack(TccItems.KUVA, cost), false);
            return false;
        }
        setChanged();
        return true;
    }

    public boolean shiftRevealAll(ServerPlayer player) {
        int guard = 0;
        boolean any = false;
        while (guard++ < 64) {
            ItemStack input = this.inventory.getStackInSlot(SLOT_INPUT);
            if (!input.is(TccItems.RIVEN_UNIDENTIFIED) || !hasKuva(RivenCostUtil.REVEAL_COST)) {
                break;
            }
            if (!reveal(player)) {
                break;
            }
            any = true;
        }
        return any;
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        this.inventory.load(tag.getCompound("Inventory"));
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("Inventory", this.inventory.save());
    }

    @Override
    public CompoundTag getUpdateTag() {
        CompoundTag tag = super.getUpdateTag();
        tag.put("Inventory", this.inventory.save());
        return tag;
    }

    @Override
    public void onLoad() {
        super.onLoad();
        this.handler = LazyOptional.of(() -> this.inventory);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        this.handler.invalidate();
    }

    @NotNull
    @Override
    public <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
        if (cap == ForgeCapabilities.ITEM_HANDLER) {
            return this.handler.cast();
        }
        return super.getCapability(cap, side);
    }

    public Component getDisplayName() {
        return Component.translatable("container.tcc.riven_workbench");
    }

    public void dropContents() {
        if (this.level != null) {
            this.inventory.dropAll(this.level, this.worldPosition);
        }
    }
}
