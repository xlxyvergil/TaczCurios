package com.xlxyvergil.tcc.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.BlockHitResult;
import javax.annotation.Nullable;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 泰辛工作台：只保留方块本体、粒子环与顶部自旋核心的渲染锚点。
 *
 * <p>旧实现的右键入口打开泰辛商店（{@code TccShopMenuProvider} + {@code teshin_shop} 菜单），
 * 商店系统（菜单、{@code TeshinShopScreen}、网络包）属于商店切片，D-12 切片不迁。</p>
 */
public class TeshinWorkbenchBlock extends Block implements EntityBlock {

    /** 深蓝粒子环：从方块中心向外扩散，颜色比核心更深。 */
    private static final DustParticleOptions RING = new DustParticleOptions(new org.joml.Vector3f(0.06F, 0.20F, 0.55F), 0.5F);

    public TeshinWorkbenchBlock(Properties properties) {
        super(properties);
    }


    /**
     * 右键入口 <b>故意留空</b>：旧版这里打开泰辛商店（{@code TccShopMenuProvider} → {@code teshin_shop}），
     * 商店的菜单、界面与网络包属于后续「商店切片」，本切片（D-12，只做两个工作台 GUI 的客户端部分）
     * 不迁它。返回 {@link InteractionResult#PASS} 与 {@code Block#use} 的默认实现完全一致：
     * 空手右键无反应、手持方块右键照常放置 —— 保持现状，不是漏写。
     *
     * <p>商店切片迁回时，把这里替换成 {@code NetworkHooks.openScreen(serverPlayer, provider, pos)}，
     * 实现可参考 {@code RivenWorkbenchBlock#use}。</p>
     */
    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        return InteractionResult.PASS;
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
