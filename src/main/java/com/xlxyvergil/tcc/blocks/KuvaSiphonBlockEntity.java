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

    // 自动化输入：输入格仅收赤毒转换表内有配方的物品；赤毒格仅收 tcc:kuva。
    // 自动化抽取：输入格禁止，赤毒格允许。GUI 手动放入受菜单 mayPlace 同样规则约束。
    // 单槽上限 64（ItemStack 的 Count 是 byte，3456 会溢出截断导致物品消失）。
    private final ContainerItemHandler inventory = new ContainerItemHandler(
            SLOT_COUNT,
            new int[]{64},
            (slot, stack) -> slot < INPUT_COUNT
                    ? KuvaConversionManager.find(stack) != null
                    : stack.is(TccItems.KUVA),
            (slot, stack) -> slot >= KUVA_START,
            this::setChanged);

    private final int[] progress = new int[INPUT_COUNT];
    private final int[] totals = new int[INPUT_COUNT];

    private LazyOptional<IItemHandler> handler = LazyOptional.of(() -> this.inventory);

    public KuvaSiphonBlockEntity(BlockPos pos, BlockState state) {
        super(TccBlockEntities.KUVA_SIPHON.get(), pos, state);
        // GUI 手动放入：输入格只收赤毒转换表内有配方的物品，赤毒格只收赤毒（由菜单 mayPlace 拦截）。
        this.inventory.setContentTest((slot, stack) -> slot < INPUT_COUNT || stack.is(TccItems.KUVA));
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
            int limit = this.inventory.getSlotLimit(i);
            if (stack.isEmpty()) {
                room += limit;
            } else if (stack.is(TccItems.KUVA)) {
                room += limit - stack.getCount();
            }
            if (room >= amount) {
                return true;
            }
        }
        return room >= amount;
    }

    private void addKuva(int amount) {
        ItemStack remaining = new ItemStack(TccItems.KUVA, amount);
        for (int i = KUVA_START; i < SLOT_COUNT && !remaining.isEmpty(); i++) {
            remaining = this.inventory.insertItem(i, remaining, false);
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
    public void reviveCaps() {
        super.reviveCaps();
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
