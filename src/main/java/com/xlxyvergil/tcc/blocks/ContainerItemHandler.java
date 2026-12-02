package com.xlxyvergil.tcc.blocks;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

import javax.annotation.Nonnull;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiPredicate;

/**
 * 轻量 IItemHandler：固定槽位、每槽容量、可配置插入/取出规则。
 */
public class ContainerItemHandler implements IItemHandler {

    private final List<ItemStack> stacks = new ArrayList<>();
    private final int[] limits;
    private final BiPredicate<Integer, ItemStack> insertTest;
    private final BiPredicate<Integer, ItemStack> extractTest;

    public ContainerItemHandler(int size, int limit, BiPredicate<Integer, ItemStack> insertTest,
                                BiPredicate<Integer, ItemStack> extractTest) {
        this.limits = new int[size];
        for (int i = 0; i < size; i++) {
            this.stacks.add(ItemStack.EMPTY);
            this.limits[i] = limit;
        }
        this.insertTest = insertTest;
        this.extractTest = extractTest;
    }

    public ContainerItemHandler(int size, int[] limits, BiPredicate<Integer, ItemStack> insertTest,
                                BiPredicate<Integer, ItemStack> extractTest) {
        this.limits = new int[size];
        for (int i = 0; i < size; i++) {
            this.stacks.add(ItemStack.EMPTY);
            this.limits[i] = limits[Math.min(i, limits.length - 1)];
        }
        this.insertTest = insertTest;
        this.extractTest = extractTest;
    }

    @Override
    public int getSlots() {
        return this.stacks.size();
    }

    @Override
    @Nonnull
    public ItemStack getStackInSlot(int slot) {
        return slot >= 0 && slot < this.stacks.size() ? this.stacks.get(slot) : ItemStack.EMPTY;
    }

    @Override
    public int getSlotLimit(int slot) {
        return this.limits[slot];
    }

    @Override
    public boolean isItemValid(int slot, @Nonnull ItemStack stack) {
        if (slot < 0 || slot >= this.stacks.size()) {
            return false;
        }
        if (!this.insertTest.test(slot, stack)) {
            return false;
        }
        ItemStack current = this.stacks.get(slot);
        return current.isEmpty() || ItemStack.isSameItemSameComponents(current, stack);
    }

    @Override
    @Nonnull
    public ItemStack insertItem(int slot, @Nonnull ItemStack stack, boolean simulate) {
        if (stack.isEmpty() || !isItemValid(slot, stack)) {
            return stack;
        }
        ItemStack current = this.stacks.get(slot);
        int accepted = Math.min(getSlotLimit(slot), current.getCount() + stack.getCount());
        int inserted = Math.max(0, accepted - current.getCount());
        if (inserted <= 0) {
            return stack;
        }
        if (!simulate) {
            if (current.isEmpty()) {
                ItemStack copy = stack.copy();
                copy.setCount(inserted);
                this.stacks.set(slot, copy);
            } else {
                current.grow(inserted);
            }
            onChange();
        }
        ItemStack remainder = stack.copy();
        remainder.shrink(inserted);
        return remainder;
    }

    @Override
    @Nonnull
    public ItemStack extractItem(int slot, int amount, boolean simulate) {
        if (slot < 0 || slot >= this.stacks.size() || amount <= 0) {
            return ItemStack.EMPTY;
        }
        ItemStack current = this.stacks.get(slot);
        if (current.isEmpty() || !this.extractTest.test(slot, current)) {
            return ItemStack.EMPTY;
        }
        int extracted = Math.min(amount, current.getCount());
        ItemStack result = current.copy();
        result.setCount(extracted);
        if (!simulate) {
            ItemStack left = current.copy();
            left.shrink(extracted);
            this.stacks.set(slot, left.isEmpty() ? ItemStack.EMPTY : left);
            onChange();
        }
        return result;
    }

    public void setStackInSlot(int slot, ItemStack stack) {
        this.stacks.set(slot, stack.isEmpty() ? ItemStack.EMPTY : stack.copy());
        onChange();
    }

    public int count() {
        int total = 0;
        for (ItemStack stack : this.stacks) {
            total += stack.getCount();
        }
        return total;
    }

    public int count(int fromSlot) {
        int total = 0;
        for (int i = Math.max(0, fromSlot); i < this.stacks.size(); i++) {
            total += this.stacks.get(i).getCount();
        }
        return total;
    }

    public boolean hasCount(int fromSlot, int amount) {
        return count(fromSlot) >= amount;
    }

    public int consume(int fromSlot, int amount) {
        int remaining = amount;
        for (int i = Math.max(0, fromSlot); i < this.stacks.size() && remaining > 0; i++) {
            ItemStack stack = this.stacks.get(i);
            if (stack.isEmpty()) {
                continue;
            }
            int taken = Math.min(remaining, stack.getCount());
            stack.shrink(taken);
            remaining -= taken;
            if (stack.isEmpty()) {
                this.stacks.set(i, ItemStack.EMPTY);
            }
        }
        if (remaining < amount) {
            onChange();
        }
        return amount - remaining;
    }

    public boolean supportsBlockInsertion() {
        return true;
    }

    protected void onChange() {
    }

    public CompoundTag save(net.minecraft.core.HolderLookup.Provider registries) {
        ListTag list = new ListTag();
        for (int i = 0; i < this.stacks.size(); i++) {
            ItemStack stack = this.stacks.get(i);
            if (!stack.isEmpty()) {
                net.minecraft.nbt.Tag saved = stack.save(registries);
                CompoundTag entry = saved instanceof CompoundTag compound ? compound : new CompoundTag();
                entry.putByte("Slot", (byte) i);
                list.add(entry);
            }
        }
        CompoundTag tag = new CompoundTag();
        tag.put("Items", list);
        return tag;
    }

    public void load(CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
        for (int i = 0; i < this.stacks.size(); i++) {
            this.stacks.set(i, ItemStack.EMPTY);
        }
        ListTag list = tag.getList("Items", 10);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag entry = list.getCompound(i);
            int slot = entry.getByte("Slot") & 255;
            if (slot >= 0 && slot < this.stacks.size()) {
                CompoundTag itemTag = entry.copy();
                itemTag.remove("Slot");
                this.stacks.set(slot, ItemStack.parseOptional(registries, itemTag));
            }
        }
    }

    public static ContainerItemHandler empty(int size, int limit) {
        return new ContainerItemHandler(size, limit, (slot, stack) -> true, (slot, stack) -> true);
    }

    public void dropAll(net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos) {
        for (ItemStack stack : this.stacks) {
            if (!stack.isEmpty()) {
                net.minecraft.world.Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), stack);
            }
        }
        for (int i = 0; i < this.stacks.size(); i++) {
            this.stacks.set(i, ItemStack.EMPTY);
        }
    }

    public static boolean stackFits(ItemStack slot, ItemStack stack, int limit) {
        return slot.isEmpty() || (ItemStack.isSameItemSameComponents(slot, stack) && slot.getCount() + stack.getCount() <= limit);
    }
}
