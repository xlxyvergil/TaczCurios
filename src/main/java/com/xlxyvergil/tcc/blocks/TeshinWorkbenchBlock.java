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

    /** 青蓝粒子环：沿基座螺旋上升收向核心，颜色与核心能量一致。 */
    private static final DustParticleOptions RING = new DustParticleOptions(new org.joml.Vector3f(0.30F, 0.62F, 0.95F), 0.5F);
    /** 偶发的金色火花：点缀奥罗金质感，比环更亮、更小。 */
    private static final DustParticleOptions SPARK = new DustParticleOptions(new org.joml.Vector3f(0.95F, 0.78F, 0.36F), 0.35F);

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

    /** 上升螺旋粒子环：每 2 秒一圈，从基座外缘螺旋收拢到核心；偶发金色火花。 */
    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        long time = level.getGameTime();
        double centerX = pos.getX() + 0.5D;
        double centerZ = pos.getZ() + 0.5D;
        if (time % 4L == 0L) {
            double phase = (time % 48L) / 48.0D;
            // 半径从外缘收向核心，高度同步爬升，整圈带一个随相位推进的螺旋偏角
            double radius = 0.92D - phase * 0.74D;
            double y = pos.getY() + 0.22D + phase * 0.92D;
            double twist = phase * Math.PI * 1.5D;
            for (int i = 0; i < 36; i++) {
                double angle = Math.PI * 2.0D * i / 36.0D + twist;
                double cos = Math.cos(angle);
                double sin = Math.sin(angle);
                level.addParticle(RING, centerX + cos * radius, y, centerZ + sin * radius,
                        -cos * 0.008D, 0.012D, -sin * 0.008D);
            }
        }
        // 金色火花：低频随机点缀，从核心附近向外上方飘散
        if (random.nextInt(5) == 0) {
            double angle = random.nextDouble() * Math.PI * 2.0D;
            double radius = 0.18D + random.nextDouble() * 0.2D;
            level.addParticle(SPARK,
                    centerX + Math.cos(angle) * radius, pos.getY() + 1.05D + random.nextDouble() * 0.2D,
                    centerZ + Math.sin(angle) * radius,
                    Math.cos(angle) * 0.01D, 0.02D, Math.sin(angle) * 0.01D);
        }
    }

    /** 只用于给顶部自旋核心提供渲染锚点。 */
    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new WorkbenchCoreBlockEntity(pos, state);
    }
}
