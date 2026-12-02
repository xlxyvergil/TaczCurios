package com.xlxyvergil.tcc.registries;

import com.xlxyvergil.tcc.TaczCurios;
import com.xlxyvergil.tcc.blocks.RivenWorkbenchBlock;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.IForgeRegistry;

public final class TccBlocks {

    public static final Block TESHIN_WORKBENCH = new TeshinWorkbenchBlock(
        BlockBehaviour.Properties.of().strength(3.0F, 6.0F).lightLevel(state -> 8).noOcclusion());
    public static final Item TESHIN_WORKBENCH_ITEM = new BlockItem(TESHIN_WORKBENCH, new Item.Properties());

    public static final Block RIVEN_WORKBENCH = new RivenWorkbenchBlock(
        BlockBehaviour.Properties.of().strength(3.0F, 6.0F).requiresCorrectToolForDrops().lightLevel(state -> 7).noOcclusion());
    // 方块物品携带赤毒与 9 格输入（潜影盒式 NBT），不可堆叠。
    public static final Item RIVEN_WORKBENCH_ITEM =
        new BlockItem(RIVEN_WORKBENCH, new Item.Properties().stacksTo(1));

    private TccBlocks() {
    }

    public static void init(IForgeRegistry<Block> blockRegistry) {
        blockRegistry.register(id("teshin_workbench"), TESHIN_WORKBENCH);
        ForgeRegistries.ITEMS.register(id("teshin_workbench"), TESHIN_WORKBENCH_ITEM);
        blockRegistry.register(id("riven_workbench"), RIVEN_WORKBENCH);
        ForgeRegistries.ITEMS.register(id("riven_workbench"), RIVEN_WORKBENCH_ITEM);
    }

    private static ResourceLocation id(String path) {
        return new ResourceLocation(TaczCurios.MODID, path);
    }
}
