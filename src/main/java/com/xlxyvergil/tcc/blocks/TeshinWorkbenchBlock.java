package com.xlxyvergil.tcc.blocks;

import com.xlxyvergil.tcc.client.fx.TccFxTickers;
import com.xlxyvergil.tcc.registries.TccBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.phys.BlockHitResult;
import javax.annotation.Nullable;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 泰辛工作台：方块本体、顶部自旋核心的渲染锚点，右键打开泰辛商店。
 *
 * <p>视觉特效全部交给 Photon（{@code client.fx.WorkbenchPhotonEffects}）：
 * 旧的 RING/SPARK dust 粒子 animateTick 已删除，客户端 ticker 每 tick 驱动
 * 四柱能量流 / 光刃环 / 星火 / 卫星拖尾。</p>
 *
 * <p>商店链路：{@code TeshinWorkbenchBlock#use} → {@code TccShopMenuProvider} →
 * {@code teshin_shop} 菜单（{@code TccMenus.TESHIN_SHOP}）→ 客户端 {@code TeshinShopScreen}；
 * 下单走 {@code network.ShopBuyC2SPacket}，服务端在 {@code ShopPurchaseHandler} 里扣货币发饰品。</p>
 */
public class TeshinWorkbenchBlock extends Block implements EntityBlock {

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
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        if (player.isSecondaryUseActive()) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        if (player instanceof ServerPlayer serverPlayer) {
            net.minecraftforge.network.NetworkHooks.openScreen(serverPlayer,
                    new com.xlxyvergil.tcc.shop.TccShopMenuProvider(pos), pos);
            return InteractionResult.CONSUME;
        }
        return InteractionResult.PASS;
    }

    /**
     * 客户端 Photon ticker：常驻 ambient（四柱能量流/光刃环/星火/卫星拖尾）。
     * 服务端返回 null；client-only 类只在 isClientSide 分支触达，专用服务器不加载。
     */
    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
                                                                 BlockEntityType<T> type) {
        if (level.isClientSide && type == TccBlockEntities.TESHIN_WORKBENCH.get()) {
            // 仅客户端分支触达 client-only 类（JVM 惰性解析：服务端不执行此行即不加载）
            return TccFxTickers.teshin();
        }
        return null;
    }

    /** 只用于给顶部自旋核心提供渲染锚点。 */
    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new WorkbenchCoreBlockEntity(pos, state);
    }
}
