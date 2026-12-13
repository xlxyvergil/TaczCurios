package com.xlxyvergil.tcc.blocks;

import com.xlxyvergil.tcc.registries.TccBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/**
 * 泰辛工作台的方块实体。
 *
 * <p>原本只给顶部自旋核心当渲染锚点；现在多存一样东西：玩家在「出售」页卖掉饰品换到的内融核心。
 * 池是<b>这个方块自己</b>的一份 long，不进 SavedData、不做全服共享——拆掉方块时由
 * {@code TeshinWorkbenchBlock#playerDestroy} 把池写进掉落的方块物品，重新放置后原样回来。</p>
 *
 * <p>不覆写 {@code getUpdateTag} / {@code getUpdatePacket}：池的变化量小、只在界面里看，
 * 走菜单的数据槽同步即可，没必要为它往区块包里塞 NBT。</p>
 */
public class WorkbenchCoreBlockEntity extends BlockEntity {

    /** 存档键。旧存档里这个键是 int tag，这里按 long 读，读不到就是 0（不写迁移代码）。 */
    public static final String POOL_TAG = "tcc_fusion_pool";

    /** 内部池：0..Long.MAX_VALUE；入池走 {@link #addPool}，出池只有 {@link #consumePool} 一条。 */
    private long pool;

    public WorkbenchCoreBlockEntity(BlockPos pos, BlockState state) {
        super(TccBlockEntities.TESHIN_WORKBENCH.get(), pos, state);
    }

    public long getPool() {
        return this.pool;
    }

    /**
     * 累加池，饱和到 {@link Long#MAX_VALUE}；返回实际接受的量。
     *
     * <p>返回「实际接受量」而不是「加完之后的池」，是为了让调用方（出售事务）能按真实入池量反馈，
     * 池顶到上限时不会告诉玩家多拿了其实没进池的核心。</p>
     */
    public long addPool(long amount) {
        if (amount <= 0) return 0;
        long room = Long.MAX_VALUE - this.pool;
        if (room <= 0) return 0;
        long accepted = Math.min(room, amount);
        this.pool += accepted;
        this.setChanged();
        return accepted;
    }

    /**
     * 扣池：不足返回 false 且<b>什么都不改</b>；成功时 {@code setChanged()} 并返回 true。
     *
     * <p>这条方法是池唯一的出口（强化页的「升级」走它）。刻意不把
     * {@link #addPool(long)} 改成「支持负数」：入池那条路径的饱和、返回值语义都是围绕「只进」写的，
     * 混进负数会让「池顶到上限时整单拒绝」这类判断失去意义。</p>
     *
     * <p>先校验、后扣减，中间没有可能失败的步骤，所以调用方拿到 true 之后就不用再担心
     * 「池扣了但物品没改」——顺序由调用方保证（{@code ShopUpgradeHandler}）。</p>
     */
    public boolean consumePool(long amount) {
        if (amount <= 0) return false;
        if (this.pool < amount) return false;
        this.pool -= amount;
        this.setChanged();
        return true;
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putLong(POOL_TAG, this.pool);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        // 旧存档的池是 int tag；这里只认 long，读不到就按 0（用户明确不要 IntTag 兼容分支）。
        this.pool = Math.max(0L, tag.getLong(POOL_TAG));
    }

    /** 核心略高于方块顶面，放宽包围盒避免部分视角被裁掉。 */
    @Override
    public AABB getRenderBoundingBox() {
        return new AABB(this.worldPosition).inflate(0.5D).expandTowards(0.0D, 1.7D, 0.0D);
    }

    // Photon 特效生命周期：方块拆除 / 区块卸载时清场，避免孤儿粒子。
    // client-only 类经 DistExecutor 间接引用，专用服务器不加载。

    @Override
    public void setRemoved() {
        super.setRemoved();
        stopClientFx();
    }

    @Override
    public void onChunkUnloaded() {
        super.onChunkUnloaded();
        stopClientFx();
    }

    private void stopClientFx() {
        if (this.level != null && this.level.isClientSide) {
            net.minecraftforge.fml.DistExecutor.unsafeRunWhenOn(net.minecraftforge.api.distmarker.Dist.CLIENT,
                    () -> () -> com.xlxyvergil.tcc.client.fx.TccFxTickers.stop(this.worldPosition));
        }
    }
}
