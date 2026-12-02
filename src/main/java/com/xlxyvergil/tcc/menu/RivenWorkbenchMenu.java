package com.xlxyvergil.tcc.menu;

import com.xlxyvergil.tcc.blocks.ContainerItemHandler;
import com.xlxyvergil.tcc.blocks.RivenWorkbenchBlockEntity;
import com.xlxyvergil.tcc.datapack.KuvaConversionManager;
import com.xlxyvergil.tcc.items.curios.riven.RivenCostUtil;
import com.xlxyvergil.tcc.items.curios.riven.RivenData;
import com.xlxyvergil.tcc.items.curios.riven.RivenGenerator;
import com.xlxyvergil.tcc.registries.TccBlocks;
import com.xlxyvergil.tcc.registries.TccItems;
import com.xlxyvergil.tcc.registries.TccMenus;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * 裂罅工作台界面。
 *
 * <p>槽位布局：
 * <ul>
 *     <li>0：裂罅输入（菜单本地 {@link SimpleContainer}，每人一份，互相不可见）；</li>
 *     <li>1..9：转换材料输入（共享，方块实体 inputs 索引 0..8）；</li>
 *     <li>10..36：玩家背包；37..45：快捷栏。</li>
 * </ul>
 *
 * <p>赤毒是方块实体上的一个整数（无上限、不可取出），费用从这里扣；
 * 客户端通过 {@link ContainerData}（长度 1 + 9 + 9）读取缓存值，不直接读方块实体。
 */
public class RivenWorkbenchMenu extends AbstractContainerMenu {

    /** 输入格：菜单本地容器，仅持有被操作的裂罅。 */
    public static final int INPUT_SLOT = 0;
    /** 转换材料输入格在菜单槽位里的起始索引（1..9）。 */
    public static final int CONVERSION_START = 1;
    /** 1 输入 + 9 转换格。 */
    public static final int CONTAINER_SLOTS = 10;
    public static final int PLAYER_START = CONTAINER_SLOTS;
    public static final int HOTBAR_START = PLAYER_START + 27;

    public static final int BUTTON_REVEAL = 0;
    public static final int BUTTON_REROLL = 1;
    public static final int BUTTON_LOCK_BASE = 2;

    /**
     * 同步数据：0 = 赤毒低 16 位，1..9 = 各格进度，10..18 = 各格总时长，19 = 赤毒高 16 位。
     *
     * <p>赤毒是 {@code long}，而数据槽（{@code ClientboundContainerSetDataPacket}）以 short 传输，
     * 单个通道最多 65535；这里拆成低/高两个 16 位通道，高位通道追加在末尾，已有通道下标一律不动。
     */
    private static final int DATA_KUVA_LOW = 0;
    private static final int DATA_PROGRESS = 1;
    private static final int DATA_TOTAL = DATA_PROGRESS + RivenWorkbenchBlockEntity.INPUT_COUNT;
    private static final int DATA_KUVA_HIGH = DATA_TOTAL + RivenWorkbenchBlockEntity.INPUT_COUNT;
    private static final int DATA_COUNT = DATA_KUVA_HIGH + 1;

    private final BlockPos pos;
    private final ContainerLevelAccess access;
    private final RivenWorkbenchBlockEntity blockEntity;
    private final SimpleContainer inputContainer = new SimpleContainer(1);
    private final boolean clientSide;

    /** 客户端缓存（ContainerData 只在服务端 get、两侧 set）。 */
    private final int[] clientData = new int[DATA_COUNT];

    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            if (RivenWorkbenchMenu.this.clientSide) {
                return index >= 0 && index < RivenWorkbenchMenu.this.clientData.length
                        ? RivenWorkbenchMenu.this.clientData[index]
                        : 0;
            }
            RivenWorkbenchBlockEntity workbench = RivenWorkbenchMenu.this.blockEntity;
            if (workbench == null) {
                return 0;
            }
            if (index == DATA_KUVA_LOW) {
                // 数据槽走 ClientboundContainerSetDataPacket，值以 short 传输；
                // 赤毒是 long，拆成低/高两个 16 位通道（见 DATA_KUVA_HIGH 的说明）。
                return (int) (workbench.kuvaLong() & 0xFFFFL);
            }
            if (index == DATA_KUVA_HIGH) {
                return (int) (workbench.kuvaLong() >>> 16 & 0xFFFFL);
            }
            if (index >= DATA_PROGRESS && index < DATA_PROGRESS + RivenWorkbenchBlockEntity.INPUT_COUNT) {
                return workbench.progress(index - DATA_PROGRESS);
            }
            if (index >= DATA_TOTAL && index < DATA_COUNT) {
                return workbench.total(index - DATA_TOTAL);
            }
            return 0;
        }

        @Override
        public void set(int index, int value) {
            if (index >= 0 && index < RivenWorkbenchMenu.this.clientData.length) {
                RivenWorkbenchMenu.this.clientData[index] = value;
            }
        }

        @Override
        public int getCount() {
            return DATA_COUNT;
        }
    };

    public RivenWorkbenchMenu(int id, Inventory inventory, FriendlyByteBuf buf) {
        this(id, inventory, buf.readBlockPos());
    }

    public RivenWorkbenchMenu(int id, Inventory inventory, BlockPos pos) {
        super(TccMenus.RIVEN_WORKBENCH, id);
        this.pos = pos;
        this.clientSide = inventory.player.level().isClientSide;
        this.access = ContainerLevelAccess.create(inventory.player.level(), pos);
        BlockEntity be = inventory.player.level().getBlockEntity(pos);
        this.blockEntity = be instanceof RivenWorkbenchBlockEntity workbench ? workbench : null;
        ContainerItemHandler inputs = this.blockEntity != null
                ? this.blockEntity.inventory()
                : new ContainerItemHandler(RivenWorkbenchBlockEntity.INPUT_COUNT,
                        new int[]{64}, (slot, stack) -> true, (slot, stack) -> true);

        // 槽 0：玩家本地容器，仅允许裂罅 / 未揭秘裂罅；与按钮（85..112）共同构成 63..112 的水平居中块。
        this.addSlot(new Slot(this.inputContainer, INPUT_SLOT, 64, 84) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.is(TccItems.RIVEN) || stack.is(TccItems.RIVEN_UNIDENTIFIED);
            }

            @Override
            public int getMaxStackSize(ItemStack stack) {
                return Math.min(64, stack.getMaxStackSize());
            }
        });
        // 槽 1..9：共享转换材料，x = 8 + i*18，y = 6（无标题带时的首行）。
        for (int i = 0; i < RivenWorkbenchBlockEntity.INPUT_COUNT; i++) {
            this.addSlot(new HandlerSlot(inputs, i, 8 + i * 18, 6) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    // 客户端没有配方数据包，交给服务端校验，避免客户端直接拒绝点击。
                    return RivenWorkbenchMenu.this.clientSide || KuvaConversionManager.find(stack) != null;
                }
            });
        }
        // 玩家背包 3×9（y = 113/131/149）与快捷栏（y = 167）。
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(inventory, 9 + row * 9 + col, 8 + col * 18, 113 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(inventory, col, 8 + col * 18, 167));
        }
        this.addDataSlots(this.data);
    }

    public RivenWorkbenchBlockEntity blockEntity() {
        return this.blockEntity;
    }

    public BlockPos pos() {
        return this.pos;
    }

    public RivenData rivenData() {
        return RivenData.from(this.inputContainer.getItem(INPUT_SLOT));
    }

    /** 赤毒（int 视图，GUI 用）；超过 {@link Integer#MAX_VALUE} 时钳到上限。 */
    public int kuvaCount() {
        return (int) Math.min(Integer.MAX_VALUE, kuvaLong());
    }

    /** 赤毒（long，完整精度）；客户端由 low/high 两个 16 位通道拼回。 */
    public long kuvaLong() {
        long low = this.data.get(DATA_KUVA_LOW) & 0xFFFFL;
        long high = this.data.get(DATA_KUVA_HIGH) & 0xFFFFL;
        return (high << 16) | low;
    }

    /** 第 {@code index} 格转换进度；客户端读同步缓存。 */
    public int progress(int index) {
        return this.data.get(DATA_PROGRESS + index);
    }

    /** 第 {@code index} 格转换总时长；客户端读同步缓存。 */
    public int total(int index) {
        return this.data.get(DATA_TOTAL + index);
    }

    /** 已循环次数（只读）；输入格没有已揭示裂罅时为 0。 */
    public int rolls() {
        RivenData data = rivenData();
        return data == null ? 0 : data.rolls();
    }

    /** 已锁定词条数（只读）；输入格没有已揭示裂罅时为 0。 */
    public int lockCount() {
        RivenData data = rivenData();
        return data == null ? 0 : data.lockCount();
    }

    /** 当前词条数（只读）；输入格没有已揭示裂罅时为 0。 */
    public int affixCount() {
        RivenData data = rivenData();
        return data == null ? 0 : data.affixes().size();
    }

    public int rerollCost() {
        RivenData data = rivenData();
        return data == null ? 0 : RivenCostUtil.cost(data.rolls(), data.lockCount());
    }

    /**
     * 揭示：扣 {@link RivenCostUtil#REVEAL_COST} 赤毒 → 生成裂罅 → 输入格减 1 → 产物进点击者背包。
     * 生成失败或背包放不下时回滚输入格与赤毒。
     */
    public boolean reveal(ServerPlayer player) {
        if (this.blockEntity == null) {
            return false;
        }
        ItemStack input = this.inputContainer.getItem(INPUT_SLOT);
        if (!input.is(TccItems.RIVEN_UNIDENTIFIED)) {
            return false;
        }
        if (!this.blockEntity.consumeKuva(RivenCostUtil.REVEAL_COST)) {
            return false;
        }
        ItemStack original = input.copy();
        ItemStack result = new ItemStack(TccItems.RIVEN);
        if (!RivenGenerator.generate(result, player.level().random)) {
            this.blockEntity.refundKuva(RivenCostUtil.REVEAL_COST);
            return false;
        }
        ItemStack remaining = input.copy();
        remaining.shrink(1);
        this.inputContainer.setItem(INPUT_SLOT, remaining);
        if (!player.getInventory().add(result)) {
            this.inputContainer.setItem(INPUT_SLOT, original);
            this.blockEntity.refundKuva(RivenCostUtil.REVEAL_COST);
            return false;
        }
        return true;
    }

    /**
     * 循环：读本地输入格，扣赤毒后由 {@link RivenGenerator#reroll} 原地写 NBT，
     * 再把栈重新 set 回去（SimpleContainer 不会自动感知 NBT 变化）。
     */
    public boolean reroll() {
        if (this.blockEntity == null || this.blockEntity.getLevel() == null) {
            return false;
        }
        ItemStack input = this.inputContainer.getItem(INPUT_SLOT);
        RivenData data = RivenData.from(input);
        if (data == null) {
            return false;
        }
        if (data.lockCount() > RivenCostUtil.maxLocks()) {
            // 锁定位数量超出配置上限：按无效按键处理，不扣费。
            return false;
        }
        int cost = RivenCostUtil.cost(data.rolls(), data.lockCount());
        if (!this.blockEntity.consumeKuva(cost)) {
            return false;
        }
        if (!RivenGenerator.reroll(input, this.blockEntity.getLevel().random)) {
            this.blockEntity.refundKuva(cost);
            return false;
        }
        this.inputContainer.setItem(INPUT_SLOT, input);
        return true;
    }

    /** 切换本地输入格裂罅的第 {@code index} 条词条锁定状态。 */
    public void toggleLock(int index) {
        ItemStack input = this.inputContainer.getItem(INPUT_SLOT);
        RivenData data = RivenData.from(input);
        if (data == null || index < 0 || index >= data.affixes().size()) {
            return;
        }
        int mask = data.lockMask();
        boolean locked = (mask & (1 << index)) != 0;
        if (!locked && data.lockCount() >= RivenCostUtil.maxLocks()) {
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
        this.inputContainer.setItem(INPUT_SLOT, input);
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return false;
        }
        if (id == BUTTON_REVEAL) {
            return this.reveal(serverPlayer);
        }
        if (id == BUTTON_REROLL) {
            return this.reroll();
        }
        if (id >= BUTTON_LOCK_BASE && id < BUTTON_LOCK_BASE + 4) {
            int index = id - BUTTON_LOCK_BASE;
            RivenData data = rivenData();
            if (data == null || index >= data.affixes().size()) {
                return false;
            }
            this.toggleLock(index);
            return true;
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
            // 容器（裂罅输入 + 9 格转换材料）-> 玩家背包（主背包 + 快捷栏）。
            if (!this.moveItemStackTo(stack, PLAYER_START, this.slots.size(), true)) {
                return ItemStack.EMPTY;
            }
        } else if (stack.is(TccItems.RIVEN) || stack.is(TccItems.RIVEN_UNIDENTIFIED)) {
            // 玩家背包里的裂罅 -> 本地输入格。
            if (!this.moveItemStackTo(stack, INPUT_SLOT, INPUT_SLOT + 1, false)) {
                return ItemStack.EMPTY;
            }
        } else if (this.clientSide || KuvaConversionManager.find(stack) != null) {
            // 有配方的材料 -> 共享转换格。
            if (!this.moveItemStackTo(stack, CONVERSION_START, CONTAINER_SLOTS, false)) {
                return ItemStack.EMPTY;
            }
        } else if (index < HOTBAR_START) {
            // 主背包 -> 快捷栏。
            if (!this.moveItemStackTo(stack, HOTBAR_START, this.slots.size(), true)) {
                return ItemStack.EMPTY;
            }
        } else {
            // 快捷栏 -> 主背包。
            if (!this.moveItemStackTo(stack, PLAYER_START, HOTBAR_START, true)) {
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

    /** 关闭界面：本地输入格里的物品归还给该玩家，背包满则丢在脚下。 */
    @Override
    public void removed(Player player) {
        super.removed(player);
        if (!player.level().isClientSide) {
            ItemStack stack = this.inputContainer.getItem(INPUT_SLOT);
            if (!stack.isEmpty()) {
                this.inputContainer.setItem(INPUT_SLOT, ItemStack.EMPTY);
                if (!player.getInventory().add(stack)) {
                    player.drop(stack, false);
                }
            }
        }
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(this.access, player, TccBlocks.RIVEN_WORKBENCH);
    }
}
