package com.xlxyvergil.tcc.registries;

import com.xlxyvergil.tcc.blocks.WorkbenchCoreBlockEntity;

import com.xlxyvergil.tcc.shop.TccShopMenuProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import javax.annotation.Nullable;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.network.NetworkHooks;

/**
 * 泰辛工作台：右键（空手，或手持没有方块交互行为的物品）打开泰辛商店。
 * 不再与村民职业 / POI 有任何关系。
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

    /**
     * 1.20.1 没有 useWithoutItem，这里用通用的 use 覆盖：
     * 潜行右键直接放行（保留往工作台上垫方块的行为），其余右键都开商店。
     */
    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos,
                                 Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (player.isSecondaryUseActive()) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        if (player instanceof ServerPlayer serverPlayer) {
            // 3 参重载会把 BlockPos 写进高级开界面包，客户端据此校验 stillValid
            NetworkHooks.openScreen(serverPlayer, new TccShopMenuProvider(pos), pos);
        }
        return InteractionResult.CONSUME;
    }
}
