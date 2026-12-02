package com.xlxyvergil.tcc.blocks;

import com.xlxyvergil.tcc.menu.RivenWorkbenchMenu;
import com.xlxyvergil.tcc.registries.TccBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.network.NetworkHooks;

import javax.annotation.Nullable;
import java.util.List;

/**
 * 裂罅工作台方块：9 格共享转换材料 + 共享赤毒（整数），挖下来时方块物品携带全部内容。
 *
 * <p>掉落模型的分区规则：
 * <ul>
 *     <li><b>菜单本地槽</b>（玩家自己放进去的那一个裂罅）由 {@code Menu.removed} 归还，与方块内容无关；</li>
 *     <li><b>方块实体内容</b>（9 格转换输入 + 赤毒）只有 {@link #onRemove} 一个出口，
 *     装进带 {@code BlockEntityTag} 的方块物品后弹出；</li>
 *     <li>{@link #getDrops} 返回空列表，原版掉落链不再产出任何东西，避免与上面的掉落重复。</li>
 * </ul>
 */
public class RivenWorkbenchBlock extends Block implements EntityBlock {

    public RivenWorkbenchBlock(Properties properties) {
        super(properties);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new RivenWorkbenchBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
                                                                 BlockEntityType<T> type) {
        if (level.isClientSide || type != TccBlockEntities.RIVEN_WORKBENCH.get()) {
            return null;
        }
        return (tickLevel, pos, tickState, blockEntity) -> {
            if (blockEntity instanceof RivenWorkbenchBlockEntity workbench) {
                RivenWorkbenchBlockEntity.serverTick(tickLevel, pos, tickState, workbench);
            }
        };
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        if (player.isSecondaryUseActive()) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        if (player instanceof ServerPlayer serverPlayer
                && level.getBlockEntity(pos) instanceof RivenWorkbenchBlockEntity workbench) {
            MenuProvider provider = new SimpleMenuProvider(
                    (id, inventory, p) -> new RivenWorkbenchMenu(id, inventory, pos),
                    workbench.getDisplayName());
            NetworkHooks.openScreen(serverPlayer, provider, pos);
            return InteractionResult.CONSUME;
        }
        return InteractionResult.PASS;
    }

    /**
     * 原版掉落链一律不给东西：方块内容由 {@link #onRemove} 装进方块物品弹出，
     * 两边都掉就会复制。{@code BlockBehaviour.BlockStateBase#getDrops} 会转发到这里。
     */
    @Override
    public List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        return List.of();
    }

    /**
     * 方块内容的唯一权威出口 —— 分区原则：
     * <ul>
     *     <li>菜单本地槽（玩家放进去的裂罅）由 {@code Menu.removed} 回收，这里不碰；</li>
     *     <li>方块实体的 9 格输入 + 赤毒只在这里一次性交给方块物品，其它破坏路径（玩家正常挖掘、
     *     爆炸、创造模式、{@code /setblock}、结构方块）都不再单独掉落；</li>
     *     <li>因此不存在「两边都碰同一份数据」的复制窗口。</li>
     * </ul>
     *
     * <p>{@code moved} 为真表示方块被活塞式移动（{@code flags & 64}），此时内容跟着方块走、不弹出。
     */
    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moved) {
        if (!moved && !state.is(newState.getBlock())
                && level instanceof ServerLevel
                && level.getBlockEntity(pos) instanceof RivenWorkbenchBlockEntity workbench) {
            ItemStack drop = new ItemStack(this.asItem());
            workbench.saveToItem(drop);
            popResource(level, pos, drop);
        }
        super.onRemove(state, level, pos, newState, moved);
    }

    /** 创造模式中键：同样带上赤毒与输入格。 */
    @Override
    public ItemStack getCloneItemStack(BlockState state, HitResult target, BlockGetter level, BlockPos pos,
                                       Player player) {
        ItemStack stack = super.getCloneItemStack(state, target, level, pos, player);
        if (level.getBlockEntity(pos) instanceof RivenWorkbenchBlockEntity workbench) {
            workbench.saveToItem(stack);
        }
        return stack;
    }
}
