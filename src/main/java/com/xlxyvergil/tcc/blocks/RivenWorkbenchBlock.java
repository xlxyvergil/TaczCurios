package com.xlxyvergil.tcc.blocks;

import com.xlxyvergil.tcc.registries.TccBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

import javax.annotation.Nullable;
import java.util.List;

/**
 * 裂罅工作台方块：9 格共享转换材料 + 共享赤毒（整数），挖下来时方块物品携带全部内容。
 *
 * <p>掉落模型的分区规则：
 * <ul>
 *     <li><b>菜单本地槽</b>（玩家自己放进去的那一个裂罅）由 {@code Menu.removed} 归还，与方块内容无关；</li>
 *     <li><b>方块实体内容</b>（9 格转换输入 + 赤毒）只有 {@link #playerDestroy} 一个出口，
 *     装进带 {@code BlockEntityTag} 的方块物品后弹出；</li>
 *     <li>{@link #getDrops} 返回空列表，原版掉落链不再产出任何东西，避免与上面的掉落重复。</li>
 * </ul>
 */
public class RivenWorkbenchBlock extends Block implements EntityBlock {

    /** 正面朝向：供悬浮倒三角决定自转轴，模型本身是中心对称的，四个朝向共用一份模型。 */
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;

    /**
     * 是否正在转换（赤毒转换进行中）。
     *
     * <p>这个状态放在**方块状态**里而不是只放在方块实体里：方块状态由原版自动同步给客户端，
     * 渲染器、粒子、音效都能直接读到它，不必依赖方块实体数据包 —— 通用机械那类机器也是用
     * {@code active} 方块状态驱动模型与特效的。</p>
     */
    public static final BooleanProperty ACTIVE = BooleanProperty.create("active");

    /** 深红粒子环：沿基座螺旋上升收向核心，颜色比核心更深。 */
    private static final DustParticleOptions RING = new DustParticleOptions(new org.joml.Vector3f(0.62F, 0.10F, 0.16F), 0.5F);

    /** 转换进行中从基座涌向核心的红色水流粒子：偏亮、颗粒略大，才看得出「水滴」的体积。 */
    private static final DustParticleOptions EMBER = new DustParticleOptions(new org.joml.Vector3f(1.0F, 0.22F, 0.18F), 0.9F);

    /**
     * 核心自转中心的高度（相对方块底面）。
     *
     * <p>必须与 {@code client.renderer.SpinningCoreRenderer} 的 {@code CENTER_Y} 对齐，
     * 否则粒子流会在核心下方或上方断掉，看起来像喷了一半就灭了。</p>
     */
    private static final double CORE_CENTER_Y = 1.10D;

    /** 每 tick 沿立柱铺多少颗水流粒子；调高会更「满」，但客户端粒子预算也跟着涨。 */
    private static final int MOTES_PER_TICK = 8;

    public RivenWorkbenchBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(ACTIVE, Boolean.FALSE));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, ACTIVE);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState()
                .setValue(FACING, context.getHorizontalDirection().getOpposite())
                .setValue(ACTIVE, Boolean.FALSE);
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }



    /** 向外扩散的深红粒子环：每 2 秒一圈，半径从 0.15 格扩到 1 格；转换中转速翻倍并向核心涌红色水流。 */
    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        long time = level.getGameTime();
        boolean active = state.getValue(ACTIVE);
        double centerX = pos.getX() + 0.5D;
        double centerZ = pos.getZ() + 0.5D;

        // 转换中把环的刷新间隔减半，观感上「转得更急」。环做螺旋上升收向核心。
        if (time % (active ? 3L : 5L) == 0L) {
            double phase = (time % 48L) / 48.0D;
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

        if (!active) {
            return;
        }

        // 从基座涌向核心的红色水流：每 tick 铺一列粒子，越往上半径越收拢，
        // 于是看上去是「红色水滴从底下持续被吸进旋转体」，而不是飘在空中的火星。
        for (int i = 0; i < MOTES_PER_TICK; i++) {
            double t = random.nextDouble();
            double angle = random.nextDouble() * Math.PI * 2.0D;
            double y = pos.getY() + 0.28D + t * (CORE_CENTER_Y - 0.28D);
            // 底部散开（半径 0.56）→ 顶部收进核心（半径 0.10），形成漏斗状的收束。
            double radius = 0.46D * (1.0D - t) + 0.10D;
            double cos = Math.cos(angle);
            double sin = Math.sin(angle);
            // 越低越快，接近核心时减速，视觉上像被吸住而不是穿过去。
            double rise = 0.07D + (1.0D - t) * 0.07D;
            level.addParticle(EMBER,
                    centerX + cos * radius, y, centerZ + sin * radius,
                    -cos * 0.022D, rise, -sin * 0.022D);
        }

        // 低频嗡鸣：每 3 秒一次，音量压得很低，只在工作站附近听得到。
        if (time % 60L == 0L) {
            level.playLocalSound(centerX, pos.getY() + 0.9D, centerZ, SoundEvents.BEACON_AMBIENT,
                    SoundSource.BLOCKS, 0.45F, 1.35F, false);
        }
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
    protected ItemInteractionResult useItemOn(ItemStack heldStack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        if (player.isSecondaryUseActive()) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (level.isClientSide) {
            return ItemInteractionResult.SUCCESS;
        }
        if (player instanceof ServerPlayer serverPlayer
                && level.getBlockEntity(pos) instanceof RivenWorkbenchBlockEntity workbench) {
            net.minecraft.world.MenuProvider provider = new net.minecraft.world.SimpleMenuProvider(
                    (id, inventory, p) -> new com.xlxyvergil.tcc.menu.RivenWorkbenchMenu(id, inventory, pos),
                    workbench.getDisplayName());
            serverPlayer.openMenu(provider, pos);
            return ItemInteractionResult.CONSUME;
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    /**
     * 原版掉落链一律不给东西：方块内容由 {@link #playerDestroy} 装进方块物品弹出，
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
     */
    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moved) {
        super.onRemove(state, level, pos, newState, moved);
    }

    /** 玩家用正确工具挖掘时才掉方块物品；创造模式不产生掉落物。 */
    @Override
    public void playerDestroy(Level level, Player player, BlockPos pos, BlockState state,
                              @Nullable BlockEntity blockEntity, ItemStack tool) {
        super.playerDestroy(level, player, pos, state, blockEntity, tool);
        if (player.isCreative()) {
            return;
        }
        if (blockEntity instanceof RivenWorkbenchBlockEntity workbench) {
            ItemStack drop = new ItemStack(this.asItem());
            workbench.saveToItem(drop, level.registryAccess());
            popResource(level, pos, drop);
        }
    }

    /** 创造模式中键：同样带上赤毒与输入格。 */
    @Override
    public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state) {
        ItemStack stack = super.getCloneItemStack(level, pos, state);
        if (level.getBlockEntity(pos) instanceof RivenWorkbenchBlockEntity workbench) {
            workbench.saveToItem(stack, level.registryAccess());
        }
        return stack;
    }
}
