package com.xlxyvergil.tcc.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.util.RandomSource;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.BlockHitResult;
import javax.annotation.Nullable;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 泰辛工作台：方块本体、粒子环、顶部自旋核心的渲染锚点，右键打开泰辛商店。
 *
 * <p>商店链路：{@code TeshinWorkbenchBlock#use} → {@code TccShopMenuProvider} →
 * {@code teshin_shop} 菜单（{@code TccMenus.TESHIN_SHOP}）→ 客户端 {@code TeshinShopScreen}；
 * 下单走 {@code network.ShopBuyC2SPacket}，服务端在 {@code ShopPurchaseHandler} 里扣货币发饰品。</p>
 */
public class TeshinWorkbenchBlock extends Block implements EntityBlock {

    /** 深蓝粒子环：从方块中心向外扩散，颜色比核心更深。 */
    private static final DustParticleOptions RING = new DustParticleOptions(new org.joml.Vector3f(0.06F, 0.20F, 0.55F), 0.5F);

    public TeshinWorkbenchBlock(Properties properties) {
        super(properties);
    }


    /**
     * 右键入口：打开泰辛商店。
     *
     * <p>方块坐标随开界面包一起下发（{@code NetworkHooks.openScreen(player, provider, pos)} 的
     * 第三参），菜单里只用它做 {@code stillValid} 校验；服务端不保存任何商店状态。
     * 潜行右键保持 PASS，方便叠方块。</p>
     */
    @Override
    protected ItemInteractionResult useItemOn(ItemStack heldStack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        if (player.isSecondaryUseActive()) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (level.isClientSide) {
            return ItemInteractionResult.SUCCESS;
        }
        if (player instanceof ServerPlayer serverPlayer) {
            serverPlayer.openMenu(new com.xlxyvergil.tcc.shop.TccShopMenuProvider(pos), pos);
            return ItemInteractionResult.CONSUME;
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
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
