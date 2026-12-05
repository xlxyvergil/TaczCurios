package com.xlxyvergil.tcc.registries;

import net.minecraft.core.registries.Registries;

import com.xlxyvergil.tcc.blocks.RivenWorkbenchBlock;
import com.xlxyvergil.tcc.blocks.TeshinWorkbenchBlock;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * 方块与方块物品注册（D-11 切片）。
 *
 * <p>方块物品走独立的 {@link #BLOCKS#ITEMS} DeferredRegister，不进入
 * {@link TccItems#ordered()}，因此不会出现在 tcc 创造页的物品序列里；方块物品由方块本身的
 * 创造页归属（与原版一致：方块物品在建筑方块页，或按 {@link TccCreativeTab} 的规则进入 tcc 页）。</p>
 */
public final class TccBlocks {

    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(Registries.BLOCK, com.xlxyvergil.tcc.Tcc.MODID);

    public static final DeferredRegister<Item> BLOCK_ITEMS =
            DeferredRegister.create(Registries.ITEM, com.xlxyvergil.tcc.Tcc.MODID);

    /** 泰辛工作台：旧工程 `BlockBehaviour.Properties.of().strength(3.0F, 6.0F).lightLevel(8).noOcclusion()`。 */
    public static final DeferredHolder<Block, Block> TESHIN_WORKBENCH = BLOCKS.register("teshin_workbench",
            () -> new TeshinWorkbenchBlock(BlockBehaviour.Properties.of()
                    .strength(3.0F, 6.0F)
                    .lightLevel(state -> 8)
                    .noOcclusion()));

    public static final DeferredHolder<Item, Item> TESHIN_WORKBENCH_ITEM = BLOCK_ITEMS.register("teshin_workbench",
            () -> new BlockItem(TESHIN_WORKBENCH.get(), new Item.Properties()));

    /** 裂罅工作台：旧工程 `BlockBehaviour.Properties.of().strength(3.0F, 6.0F).requiresCorrectToolForDrops().lightLevel(7).noOcclusion()`。 */
    public static final DeferredHolder<Block, Block> RIVEN_WORKBENCH = BLOCKS.register("riven_workbench",
            () -> new RivenWorkbenchBlock(BlockBehaviour.Properties.of()
                    .strength(3.0F, 6.0F)
                    .requiresCorrectToolForDrops()
                    .lightLevel(state -> 7)
                    .noOcclusion()));

    public static final DeferredHolder<Item, Item> RIVEN_WORKBENCH_ITEM = BLOCK_ITEMS.register("riven_workbench",
            () -> new BlockItem(RIVEN_WORKBENCH.get(), new Item.Properties().stacksTo(1)));

    private TccBlocks() {
    }

    public static void register(IEventBus bus) {
        BLOCKS.register(bus);
        BLOCK_ITEMS.register(bus);
    }
}
