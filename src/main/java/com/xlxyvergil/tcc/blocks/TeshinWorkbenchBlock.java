package com.xlxyvergil.tcc.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import javax.annotation.Nullable;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 泰辛工作台：只保留方块本体、粒子环与顶部自旋核心的渲染锚点。
 *
 * <p>旧实现的右键入口打开泰辛商店（{@code TccShopMenuProvider}），商店系统不在本次迁移切片内，
 * 因此这里不再覆盖 {@code use}，右键行为退回原版默认（潜行可垫方块、空手无反应）。
 * 商店切片迁回时在此补回 {@code use} 与 {@code NetworkHooks.openScreen}。</p>
 */
public class TeshinWorkbenchBlock extends Block implements EntityBlock {

    /** 深蓝粒子环：从方块中心向外扩散，颜色比核心更深。 */
    private static final DustParticleOptions RING = new DustParticleOptions(new org.joml.Vector3f(0.06F, 0.20F, 0.55F), 0.5F);

    public TeshinWorkbenchBlock(Properties properties) {
        super(properties);
    }


    /** 向外扩散的深蓝粒子环：每 2 秒一圈，半径从 0.15 格扩到 1 格。 */
    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        long time = level.getGameTime();
        if (time % 6L != 0L) {
            return;
        }
        double phase = (time % 42L) / 42.0D;
        double radius = 0.95D - phase * 0.75D;
        double centerX = pos.getX() + 0.5D;
        double centerZ = pos.getZ() + 0.5D;
        double y = pos.getY() + 0.25D + phase * 0.85D;
        for (int i = 0; i < 44; i++) {
            double angle = Math.PI * 2.0D * i / 44.0D;
            double cos = Math.cos(angle);
            double sin = Math.sin(angle);
            level.addParticle(RING, centerX + cos * radius, y, centerZ + sin * radius,
                    -cos * 0.010D, 0.0D, -sin * 0.010D);
        }
    }

    /** 只用于给顶部自旋核心提供渲染锚点。 */
    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new WorkbenchCoreBlockEntity(pos, state);
    }
}
