package com.xlxyvergil.tcc.shop;

import com.xlxyvergil.tcc.blocks.WorkbenchCoreBlockEntity;
import com.xlxyvergil.tcc.registries.TccBlocks;
import com.xlxyvergil.tcc.registries.TccItems;
import com.xlxyvergil.tcc.registries.TccMenus;
import com.xlxyvergil.tcc.util.FusionUpgradeUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * 泰辛商店菜单。
 *
 * <p>购买页是纯客户端的列表/购物车界面，服务端不保存任何库存状态；
 * 玩家背包槽位只是挂在这里，让 {@link net.minecraft.server.level.ServerPlayer#tick()} 的
 * {@code broadcastChanges()} 能把购买后的背包变化同步给客户端（界面里要显示「持有 N」）。</p>
 *
 * <p>「出售」页不同：出售区的物品<b>真的离开玩家背包</b>，进到本菜单服务端持有的
 * {@link #saleList}（每人一份，随菜单销毁）。这样关界面、被别的模组搬动、中途死亡都不会
 * 产生幽灵条目或复制；界面关闭时由 {@link #removed(Player)} 归还。</p>
 *
 * <p>出售区故意<b>不</b>做成定长容器：定长容器必然有格数，那就是玩家感知到的容量上限。
 * 这里用动态列表 + 自定义 S2C 包（{@code ShopSaleListS2CPacket}）整份同步，
 * 客户端只持有只读副本用于渲染。</p>
 *
 * <p>「强化」页多一个真实容器槽（菜单第 {@link #UPGRADE_SLOT} 号）：一件可升级饰品或一个内融容器
 * 临时放在那里，服务端事务（{@code ShopUpgradeHandler}）读它、改它的 NBT，关界面时与出售区一起归还。
 * 它和出售区相反——是普通槽位，玩家可以用原版左键自由拾取 / 放下。</p>
 *
 * <p>换到的内融核心不进背包，而是累加进工作台方块实体自己的池里。
 * 池的读取走一个数据槽（{@link #poolCount()}），客户端只认同步缓存、不碰方块实体。</p>
 */
public class TccShopMenu extends AbstractContainerMenu {

    /** tab 下标：0 购买页，1 出售页，2 强化页。界面与布局共用这套常量。 */
    public static final int TAB_BUY = 0;
    public static final int TAB_SELL = 1;
    public static final int TAB_UPGRADE = 2;

    /**
     * 玩家背包 41 格（主背包 0..35 + 快捷栏 36..40）现在是菜单的第 0..40 号槽。
     *
     * <p>出售区不再占用菜单槽位：它是 {@link #saleList} 这个动态列表，没有格数就没有上限。</p>
     */
    public static final int PLAYER_START = 0;
    public static final int PLAYER_SLOTS = 41;
    public static final int PLAYER_END = PLAYER_START + PLAYER_SLOTS;

    /**
     * 升级栏位（强化页唯一的真实槽）的菜单下标：紧接玩家背包 41 格之后。
     *
     * <p>它是普通容器槽而不是「选中」语义：物品真的被暂存在这里，关界面时由
     * {@link #removed(Player)} 归还。客户端重排槽位时必须把这个下标写回去（见
     * {@link #applyTabLayout}），否则点击包会按新列表位置去找槽、指到别的格子。</p>
     */
    public static final int UPGRADE_SLOT = PLAYER_END;

    /** stillValid 的距离平方：4 格的平方。 */
    private static final double MAX_DISTANCE_SQR = 16.0D;

    /** 数据槽 0：工作台方块内部的内融核心池。 */
    private static final int DATA_POOL = 0;
    private static final int DATA_COUNT = 1;

    /**
     * 数据槽按 short 传输（见 {@code RivenWorkbenchMenu} 里分高低位的写法），
     * 客户端最多收到 65535。池本身是 int，同步时夹到 16 位无符号上限：
     * 超过上限只会「停在 65535」，而不是在 65536 处回绕、或在 32767 之后变成负数。
     */
    private static final int POOL_SYNC_MAX = 0xFFFF;

    private final BlockPos pos;

    /** 玩家背包引用：重排槽位时要用它重建 {@link Slot}（见 {@link #applyTabLayout}）。 */
    private final Inventory playerInventory;

    /** 服务端写池用；客户端只读同步缓存，不读它。 */
    private final WorkbenchCoreBlockEntity blockEntity;
    private final boolean clientSide;

    /**
     * 出售区：服务端持有的动态列表，无容量上限。
     *
     * <p>物品从玩家背包移入这里后就离开了背包，界面关闭时由 {@link #removed(Player)} 归还。
     * 放这里而不是方块实体，是因为出售区是「这个玩家正在操作的东西」，
     * 不该被同一个方块的第二个玩家看见；而且菜单销毁时归还物品的责任也落在这份列表上。</p>
     */
    private final List<ItemStack> saleList = new ArrayList<>();

    /**
     * 强化页的升级栏位容器（1 格）。
     *
     * <p>与出售区相反，这里<b>是</b>一个真实容器槽：物品从玩家背包搬进这一格之后仍然「存在」，
     * 由原版槽位同步负责显示，服务端事务（{@code ShopUpgradeHandler}）只读这一格。
     * 用独立的 {@link SimpleContainer} 而不是塞进方块实体，是因为它是「这个玩家正在操作的东西」，
     * 关界面时必须跟着 {@link #removed(Player)} 归还给玩家。</p>
     */
    private final SimpleContainer upgradeContainer = new SimpleContainer(1);

    /** 客户端缓存（ContainerData 只在服务端 get、两侧 set）。 */
    private final int[] clientData = new int[DATA_COUNT];

    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            if (TccShopMenu.this.clientSide) {
                return index >= 0 && index < TccShopMenu.this.clientData.length
                        ? TccShopMenu.this.clientData[index]
                        : 0;
            }
            WorkbenchCoreBlockEntity core = TccShopMenu.this.blockEntity;
            if (core == null || index != DATA_POOL) {
                return 0;
            }
            return Math.min(POOL_SYNC_MAX, Math.max(0, core.getPool()));
        }

        @Override
        public void set(int index, int value) {
            if (index >= 0 && index < TccShopMenu.this.clientData.length) {
                TccShopMenu.this.clientData[index] = value;
            }
        }

        @Override
        public int getCount() {
            return DATA_COUNT;
        }
    };

    public TccShopMenu(int containerId, Inventory playerInventory, FriendlyByteBuf extraData) {
        this(containerId, playerInventory, extraData.readBlockPos());
    }

    public TccShopMenu(int containerId, Inventory playerInventory, BlockPos pos) {
        super(TccMenus.TESHIN_SHOP.get(), containerId);
        this.pos = pos;
        this.playerInventory = playerInventory;
        this.clientSide = playerInventory.player.level().isClientSide;
        // 方块实体在客户端也由 EntityBlock 创建，但那份的 pool 永远是本地 0，
        // 所以真正读池的地方一律先判断 clientSide，绝不直接信它。
        BlockEntity be = playerInventory.player.level().getBlockEntity(pos);
        this.blockEntity = be instanceof WorkbenchCoreBlockEntity core ? core : null;
        // 出售区没有 Slot：物品只能经服务端事务进出（见 ShopSellHandler），
        // 所以玩家背包占菜单槽 0..40（对应 Inventory 0..40），之后再挂第 41 号升级栏位。
        // 默认都放在屏外：购买页不需要它们可见，切到出售页 / 强化页时由 applyTabLayout 摆出来。
        for (int i = 0; i < playerInventory.getContainerSize(); i++) {
            this.addSlot(new Slot(playerInventory, i, -10000, -10000));
        }
        // 升级栏位：菜单第 41 号槽，默认也在屏外，切到强化页时由 applyTabLayout 摆出来。
        // mayPlace 只放「可升级饰品」或「内融容器」：前者是升级对象，后者是取出的目标容器；
        // 两者都不可堆叠（stackTo 1），所以这里不需要再额外限制堆叠数。
        this.addSlot(this.createUpgradeSlot(-10000, -10000));
        this.addDataSlots(this.data);
    }

    /**
     * 造一个升级栏位的 {@link Slot}。
     *
     * <p>1.21.1 的 {@code Slot.x}/{@code Slot.y} 与 1.20.1 一样仍是 final，重排只能重建对象，
     * 所以构造逻辑收在这里，构造器和 {@link #applyTabLayout} 共用一份，避免两处 mayPlace
     * 各写一遍后慢慢漂移。</p>
     */
    private Slot createUpgradeSlot(int x, int y) {
        Slot slot = new Slot(this.upgradeContainer, 0, x, y) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return FusionUpgradeUtil.isDecomposable(stack)
                        || stack.getItem() == TccItems.FUSION_VESSEL.get();
            }
        };
        slot.index = UPGRADE_SLOT;
        return slot;
    }

    public BlockPos getPos() {
        return this.pos;
    }

    /** 服务端持有工作台方块实体；没找到（或客户端）时为 null。 */
    public WorkbenchCoreBlockEntity blockEntity() {
        return this.blockEntity;
    }

    /** 出售区：仅供服务端事务读写；客户端不要调用（客户端持有的是同步副本）。 */
    public List<ItemStack> saleList() {
        return this.saleList;
    }

    /**
     * 升级栏位的容器（1 格）。
     *
     * <p>两侧都直接调：服务端事务从这里取物品，客户端读的是同名容器里被原版槽位同步更新过的那份，
     * 所以界面不需要再单独缓存「栏位里是什么」。</p>
     */
    public SimpleContainer upgradeContainer() {
        return this.upgradeContainer;
    }

    /** 升级栏位里的物品；没有就是空栈（越界不存在这种情况，槽位恒定在 {@link #UPGRADE_SLOT}）。 */
    public ItemStack upgradeStack() {
        return this.upgradeContainer.getItem(0);
    }

    /** 池内内融核心数量（客户端读同步缓存）。 */
    public int poolCount() {
        return this.data.get(DATA_POOL);
    }

    /**
     * 客户端坐标布局：tab 0 = 购买页（背包槽全部移出屏幕），tab 1 = 出售页、tab 2 = 强化页
     * （背包槽可见；强化页另外把升级栏位摆到 {@code upgradeX/upgradeY}）。
     *
     * <p>1.21.1 的 {@code Slot.x}/{@code Slot.y} 与 1.20.1 一样仍是 <b>final</b> 字段
     * （编译期赋值会报「无法为 final 变量 x 分配值」），所以「重排」的做法是按新坐标重建这批
     * 玩家背包槽并替换进 {@code slots} 列表：新槽指向同一个 {@code Inventory} 的同一格，
     * 服务端那份菜单完全不动（同步与点击都按槽位下标走），因此换掉客户端这几个 Slot 对象
     * 不会造成任何内容错位。</p>
     *
     * <p>升级栏位同样重建，<b>必须</b>把 {@code slot.index} 写回 {@link #UPGRADE_SLOT}：
     * {@code Slot} 构造函数不设 index，漏写的话它会停在 0，点击包会把一次放物品当成点背包第一格。</p>
     *
     * <p>只应在客户端调用：服务端持有同名槽位，坐标在那里没有意义。</p>
     */
    public void applyTabLayout(int tab, int playerGridX, int playerGridY, int hotbarX, int hotbarY,
                               int upgradeX, int upgradeY) {
        // 出售页与强化页都要看见背包；购买页把它们全部留在屏外
        boolean showInventory = tab == TAB_SELL || tab == TAB_UPGRADE;
        for (int inv = 0; inv < PLAYER_SLOTS; inv++) {
            int x = -10000;
            int y = -10000;
            if (showInventory) {
                if (inv >= 9 && inv < 36) {
                    // 主背包 3 行 × 9
                    int rel = inv - 9;
                    x = playerGridX + (rel % 9) * 18;
                    y = playerGridY + (rel / 9) * 18;
                } else if (inv < 9) {
                    // 快捷栏
                    x = hotbarX + inv * 18;
                    y = hotbarY;
                }
                // Inventory 36..40（护甲 / 副手）永远留在屏外：商店不卖也不收这些
            }
            int menuIndex = PLAYER_START + inv;
            Slot slot = new Slot(this.playerInventory, inv, x, y);
            slot.index = menuIndex;
            this.slots.set(menuIndex, slot);
        }

        // 升级栏位只在强化页摆出来，其它页照样在屏外（仍可同步，只是点不到）
        boolean showUpgrade = tab == TAB_UPGRADE;
        Slot upgrade = this.createUpgradeSlot(showUpgrade ? upgradeX : -10000,
                showUpgrade ? upgradeY : -10000);
        this.slots.set(UPGRADE_SLOT, upgrade);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        // 保持原实现：商店不做 shift 快捷转移（购买页与出售页都只靠鼠标点击）
        return ItemStack.EMPTY;
    }

    /**
     * 关闭界面：出售区列表里的物品已经离开玩家背包，这里必须逐件归还，
     * 否则走远 / 拆方块 / 死亡就等于吞物品。背包放不下就丢在脚下，绝不静默销毁。
     *
     * <p>升级栏位里的那一格同理：它也是「已经离开背包」的物品，与出售区放在同一处归还，
     * 由服务端判断（客户端那份容器只是同步副本，不能在这里再还一次）。</p>
     */
    @Override
    public void removed(Player player) {
        if (!player.level().isClientSide) {
            for (ItemStack stack : this.saleList) {
                if (stack.isEmpty()) {
                    continue;
                }
                if (!player.getInventory().add(stack)) {
                    player.drop(stack, false);
                }
            }
            this.saleList.clear();

            ItemStack upgrade = this.upgradeContainer.getItem(0);
            if (!upgrade.isEmpty()) {
                this.upgradeContainer.setItem(0, ItemStack.EMPTY);
                if (!player.getInventory().add(upgrade)) {
                    player.drop(upgrade, false);
                }
            }
        }
        super.removed(player);
    }

    @Override
    public boolean stillValid(Player player) {
        return player.distanceToSqr(Vec3.atCenterOf(this.pos)) <= MAX_DISTANCE_SQR
                && player.level().getBlockState(this.pos).is(TccBlocks.TESHIN_WORKBENCH.get());
    }
}
