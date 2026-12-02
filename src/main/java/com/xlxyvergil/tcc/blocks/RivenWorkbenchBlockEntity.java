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
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 裂隙工作台：55 格赤毒容器 + 解密/刷新逻辑。
 */
public class RivenWorkbenchBlockEntity extends BlockEntity {

    public static final int SLOT_INPUT = 0;
    public static final int KUVA_START = 1;
    public static final int SLOT_COUNT = 55;
    public static final int KUVA_CAPACITY = RivenCostUtil.KUVA_CAPACITY;
    public static final int MAX_LOCKS = 3;

    private static final Logger LOGGER = LoggerFactory.getLogger("tcc-riven-workbench");

    // 自动化输入：槽 0 禁止，赤毒格仅收 tcc:kuva。
    // 自动化抽取：一律禁止（工作台对外零输出，防止赤毒被漏斗抽出）。
    // GUI 手动放入：槽 0 只允许裂罅/未揭秘裂罅，赤毒格只允许赤毒。
    // 单槽上限 64（ItemStack 的 Count 是 byte，3456 会溢出截断导致物品消失）。
    private final ContainerItemHandler inventory = new ContainerItemHandler(
            SLOT_COUNT,
            new int[]{64},
            (slot, stack) -> slot >= KUVA_START && stack.is(TccItems.KUVA),
            (slot, stack) -> false,
            this::setChanged);

    private LazyOptional<IItemHandler> handler = LazyOptional.of(() -> this.inventory);

    public RivenWorkbenchBlockEntity(BlockPos pos, BlockState state) {
        super(TccBlockEntities.RIVEN_WORKBENCH.get(), pos, state);
        this.inventory.setContentTest((slot, stack) -> slot == SLOT_INPUT
                ? isInput(stack)
                : slot >= KUVA_START && stack.is(TccItems.KUVA));
    }

    public ContainerItemHandler inventory() {
        return this.inventory;
    }

    public boolean isInput(ItemStack stack) {
        return stack.is(TccItems.RIVEN) || stack.is(TccItems.RIVEN_UNIDENTIFIED);
    }

    public int kuvaCount() {
        return this.inventory.count(KUVA_START, stack -> stack.is(TccItems.KUVA));
    }

    public boolean hasKuva(int amount) {
        return this.kuvaCount() >= amount;
    }

    public boolean consumeKuva(int amount) {
        if (!hasKuva(amount)) {
            return false;
        }
        this.inventory.consume(KUVA_START, amount, stack -> stack.is(TccItems.KUVA));
        setChanged();
        return true;
    }

    // 回滚赤毒时遍历所有赤毒格尽量退还，实在放不下才丢弃并记录日志。
    private void refundKuva(int amount) {
        ItemStack remaining = new ItemStack(TccItems.KUVA, amount);
        for (int i = KUVA_START; i < SLOT_COUNT && !remaining.isEmpty(); i++) {
            remaining = this.inventory.insertItem(i, remaining, false);
        }
        if (!remaining.isEmpty()) {
            LOGGER.warn("Failed to refund {} kuva, dropping remainder", remaining.getCount());
            if (this.level != null && !this.level.isClientSide) {
                Containers.dropItemStack(this.level, this.worldPosition.getX(), this.worldPosition.getY(),
                        this.worldPosition.getZ(), remaining);
            }
        }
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
            refundKuva(RivenCostUtil.REVEAL_COST);
            return false;
        }
        ItemStack remaining = input.copy();
        remaining.shrink(1);
        this.inventory.setStackInSlot(SLOT_INPUT, remaining);
        if (!player.getInventory().add(result)) {
            this.inventory.setStackInSlot(SLOT_INPUT, original);
            refundKuva(RivenCostUtil.REVEAL_COST);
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
            refundKuva(cost);
            return false;
        }
        setChanged();
        return true;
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
        return Component.translatable("container.tcc.riven_workbench");
    }

    public void dropContents() {
        if (this.level != null) {
            this.inventory.dropAll(this.level, this.worldPosition);
        }
    }
}
