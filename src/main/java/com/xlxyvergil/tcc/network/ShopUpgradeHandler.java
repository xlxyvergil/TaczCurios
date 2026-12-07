package com.xlxyvergil.tcc.network;

import com.xlxyvergil.tcc.blocks.WorkbenchCoreBlockEntity;
import com.xlxyvergil.tcc.items.materials.FusionVesselItem;
import com.xlxyvergil.tcc.registries.TccItems;
import com.xlxyvergil.tcc.shop.TccShopMenu;
import com.xlxyvergil.tcc.util.FusionData;
import com.xlxyvergil.tcc.util.FusionUpgradeUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

/**
 * 服务端强化事务：饰品升级 / 从池里取出内融核心。
 *
 * <p>三条不变量：</p>
 * <ol>
 *   <li>物品只在「玩家背包」或「菜单升级栏位」之一——栏位是真实容器槽，关界面由
 *       {@code TccShopMenu#removed} 归还，所以这里不需要任何「新建物品」的分支。</li>
 *   <li>价格 / 数量一律在这里按 {@link FusionUpgradeUtil} 与池的<b>当前值</b>重算并夹紧，
 *       客户端传来的 {@code value} 只是个期望值，越界就静默忽略。</li>
 *   <li>先校验后扣减：{@link WorkbenchCoreBlockEntity#consumePool} 扣成功之后才写物品 NBT，
 *       中间没有可能失败的步骤，不会出现「池扣了但东西没变」。</li>
 * </ol>
 */
public final class ShopUpgradeHandler {

    private ShopUpgradeHandler() {
    }

    public static void handle(ServerPlayer player, int action, int value) {
        if (!(player.containerMenu instanceof TccShopMenu menu) || !menu.stillValid(player)) {
            return;
        }
        // 池只在服务端的那份方块实体上；拿不到就放弃这次事务
        WorkbenchCoreBlockEntity core = menu.blockEntity();
        if (core == null) {
            return;
        }
        ItemStack stack = menu.upgradeContainer().getItem(0);
        if (stack.isEmpty()) {
            return;
        }
        switch (action) {
            case ShopUpgradeC2SPacket.ACTION_UPGRADE -> upgrade(player, menu, core, stack, value);
            case ShopUpgradeC2SPacket.ACTION_EXTRACT -> extract(player, menu, core, stack, value);
            default -> {
                // decode 已经挡过未知动作，这里只是兜底
            }
        }
    }

    /**
     * 饰品升级：{@code value} 是目标等级，夹到 {@code [当前等级, 上限]} 之后才计算差价。
     *
     * <p>消耗取「升到目标等级的总价 − 已经付过的总价」：公式在
     * {@link FusionUpgradeUtil#getUpgradeCost(int, net.minecraft.world.item.Rarity)} 里只有一份，
     * 客户端显示的是同一个差值，所以两边不会对不上。</p>
     */
    private static void upgrade(ServerPlayer player, TccShopMenu menu, WorkbenchCoreBlockEntity core,
                                ItemStack stack, int value) {
        if (!FusionUpgradeUtil.isDecomposable(stack)) {
            return;
        }
        FusionData data = FusionData.from(stack);
        int current = data.level();
        int max = data.maxLevel();
        // 已满级 / 不可升级：客户端按钮本来就是灰的，改包过来也什么都不做
        if (max <= current) {
            return;
        }
        int target = Mth.clamp(value, current, max);
        if (target <= current) {
            return;
        }
        int cost = FusionUpgradeUtil.getUpgradeCost(target, data.rarity())
                - FusionUpgradeUtil.getUpgradeCost(current, data.rarity());
        if (cost <= 0) {
            return;
        }
        if (core.getPool() < cost) {
            player.displayClientMessage(Component.translatable("tcc.shop.upgrade.no_pool"), true);
            return;
        }
        // 先扣池（不足会返回 false 且什么都不改），成功了才写等级
        if (!core.consumePool(cost)) {
            return;
        }
        FusionUpgradeUtil.setLevel(stack, target);
        // 升完就归位：玩家点完按钮通常就完事了，东西留在栏位里还得再手动拿一次
        returnToInventory(player, menu);
        menu.broadcastChanges();
        player.getInventory().setChanged();
        player.displayClientMessage(
                Component.translatable("tcc.shop.upgrade.done", target, cost), true);
    }

    /**
     * 取出内融核心：{@code value} 是期望数量，实际取 {@code min(期望, 池, 容器剩余容量)}。
     *
     * <p>{@link FusionVesselItem#setFusionCount} 自己会再夹一次容量，这里提前夹是为了让
     * 「扣池」和「写容器」两个数严格相等——否则池扣了 100、容器只收下 40，差额就凭空消失。</p>
     */
    private static void extract(ServerPlayer player, TccShopMenu menu, WorkbenchCoreBlockEntity core,
                                ItemStack stack, int value) {
        if (stack.getItem() != TccItems.FUSION_VESSEL.get()) {
            return;
        }
        int count = FusionVesselItem.getFusionCount(stack);
        int free = FusionVesselItem.getCapacity() - count;
        int pool = core.getPool();
        int amount = Math.min(value, Math.min(pool, free));
        if (amount <= 0) {
            // 池空、容器满、或客户端传了个非正数：都只是「取不出来」，不扣任何东西
            player.displayClientMessage(Component.translatable("tcc.shop.upgrade.no_pool"), true);
            return;
        }
        if (!core.consumePool(amount)) {
            return;
        }
        FusionVesselItem.setFusionCount(stack, count + amount);
        // 取完就归位，理由同升级：栏位腾空，下一次操作不用先清空
        returnToInventory(player, menu);
        menu.broadcastChanges();
        player.getInventory().setChanged();
        player.displayClientMessage(
                Component.translatable("tcc.shop.upgrade.extracted", amount), true);
    }

    /**
     * 事务成功后把栏位里的东西还回玩家背包（放不下就掉在脚下，绝不静默销毁）。
     *
     * <p>「升级 / 取出」点完就结束，物品留在栏位反而要多一步手动取回；
     * 直接归位还能把栏位腾空，下次放东西不用先清。</p>
     */
    private static void returnToInventory(ServerPlayer player, TccShopMenu menu) {
        ItemStack stack = menu.upgradeContainer().getItem(0);
        if (stack.isEmpty()) {
            return;
        }
        menu.upgradeContainer().setItem(0, ItemStack.EMPTY);
        if (!player.getInventory().add(stack)) {
            player.drop(stack, false);
        }
    }
}
