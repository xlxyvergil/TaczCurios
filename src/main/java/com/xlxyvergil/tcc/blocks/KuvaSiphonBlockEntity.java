package com.xlxyvergil.tcc.blocks;

import com.xlxyvergil.tcc.datapack.KuvaConversionManager;
import com.xlxyvergil.tcc.registries.TccBlockEntities;
import com.xlxyvergil.tcc.registries.TccItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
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
 * 赤毒汲取器：9 个输入格各自独立计时（相当于 9 台并行熔炉）。
 */
public class KuvaSiphonBlockEntity extends BlockEntity {

    public static final int INPUT_COUNT = 9;
    public static final int KUVA_START = 9;
    public static final int SLOT_COUNT = 63;
    public static final int KUVA_CAPACITY = 3456;

    private final ContainerItemHandler inventory = new ContainerItemHandler(
            SLOT_COUNT,
            new int[]{64, KUVA_CAPACITY},
            (slot, stack) -> slot < INPUT_COUNT || stack.is(TccItems.KUVA),
            (slot, stack) -> slot >= KUVA_START);

    private final int[] progress = new int[INPUT_COUNT];
    private final int[] totals = new int[INPUT_COUNT];

    private LazyOptional<IItemHandler> handler = LazyOptional.empty();

    public KuvaSiphonBlockEntity(BlockPos pos, BlockState state) {
        super(TccBlockEntities.KUVA_SIPHON.get(), pos, state);
    }

    public ContainerItemHandler inventory() {
        return this.inventory;
    }

    public int progress(int slot) {
        return this.progress[slot];
    }

    public int total(int slot) {
        return this.totals[slot];
    }

    public void tick() {
        if (this.level == null || this.level.isClientSide) {
            return;
        }
        boolean changed = false;
        for (int i = 0; i < INPUT_COUNT; i++) {
            ItemStack input = this.inventory.getStackInSlot(i);
            KuvaConversionManager.Conversion conversion = KuvaConversionManager.find(input);
            if (conversion == null || input.getCount() < conversion.count()) {
                if (this.progress[i] != 0 || this.totals[i] != 0) {
                    this.progress[i] = 0;
                    this.totals[i] = 0;
                    changed = true;
                }
                continue;
            }
            this.totals[i] = conversion.time();
            if (this.progress[i] < this.totals[i]) {
                this.progress[i]++;
                changed = true;
                continue;
            }
            if (!canAccept(conversion.result())) {
                continue;
            }
            ItemStack remaining = input.copy();
            remaining.shrink(conversion.count());
            this.inventory.setStackInSlot(i, remaining);
            addKuva(conversion.result());
            this.progress[i] = 0;
            this.totals[i] = 0;
            changed = true;
        }
        if (changed) {
            setChanged();
        }
    }

    private boolean canAccept(int amount) {
        int room = 0;
        for (int i = KUVA_START; i < SLOT_COUNT; i++) {
            ItemStack stack = this.inventory.getStackInSlot(i);
            if (stack.isEmpty()) {
                room += KUVA_CAPACITY;
            } else if (stack.is(TccItems.KUVA)) {
                room += KUVA_CAPACITY - stack.getCount();
            }
            if (room >= amount) {
                return true;
            }
        }
        return room >= amount;
    }

    private void addKuva(int amount) {
        int remaining = amount;
        for (int i = KUVA_START; i < SLOT_COUNT && remaining > 0; i++) {
            ItemStack stack = this.inventory.getStackInSlot(i);
            if (!stack.isEmpty() && stack.is(TccItems.KUVA)) {
                int add = Math.min(KUVA_CAPACITY - stack.getCount(), remaining);
                stack.grow(add);
                remaining -= add;
            }
        }
        for (int i = KUVA_START; i < SLOT_COUNT && remaining > 0; i++) {
            if (this.inventory.getStackInSlot(i).isEmpty()) {
                int add = Math.min(KUVA_CAPACITY, remaining);
                this.inventory.setStackInSlot(i, new ItemStack(TccItems.KUVA, add));
                remaining -= add;
            }
        }
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        this.inventory.load(tag.getCompound("Inventory"));
        CompoundTag progressTag = tag.getCompound("Progress");
        for (int i = 0; i < INPUT_COUNT; i++) {
            this.progress[i] = progressTag.getInt("p" + i);
            this.totals[i] = progressTag.getInt("t" + i);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("Inventory", this.inventory.save());
        CompoundTag progressTag = new CompoundTag();
        for (int i = 0; i < INPUT_COUNT; i++) {
            progressTag.putInt("p" + i, this.progress[i]);
            progressTag.putInt("t" + i, this.totals[i]);
        }
        tag.put("Progress", progressTag);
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
        return Component.translatable("container.tcc.kuva_siphon");
    }

    public void dropContents() {
        if (this.level != null) {
            this.inventory.dropAll(this.level, this.worldPosition);
        }
    }
}
