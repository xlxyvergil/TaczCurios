package com.xlxyvergil.tcc.registries;

import com.xlxyvergil.tcc.TaczCurios;
import com.xlxyvergil.tcc.blocks.KuvaSiphonBlock;
import com.xlxyvergil.tcc.blocks.RivenWorkbenchBlock;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.registries.RegisterEvent;

public final class TccBlocks {

    public static final Block TESHIN_WORKBENCH = new TeshinWorkbenchBlock(
        BlockBehaviour.Properties.of().strength(3.0F, 6.0F).lightLevel(state -> 8).noOcclusion());
    public static final Item TESHIN_WORKBENCH_ITEM = new BlockItem(TESHIN_WORKBENCH, new Item.Properties());

    public static final Block RIVEN_WORKBENCH = new RivenWorkbenchBlock(
        BlockBehaviour.Properties.of().strength(3.0F, 6.0F).lightLevel(state -> 7).noOcclusion());
    public static final Item RIVEN_WORKBENCH_ITEM = new BlockItem(RIVEN_WORKBENCH, new Item.Properties());

    public static final Block KUVA_SIPHON = new KuvaSiphonBlock(
        BlockBehaviour.Properties.of().strength(3.0F, 6.0F).lightLevel(state -> 5).noOcclusion());
    public static final Item KUVA_SIPHON_ITEM = new BlockItem(KUVA_SIPHON, new Item.Properties());

    private TccBlocks() {
    }

    public static void init(RegisterEvent.RegisterHelper<Block> registry) {
        registry.register(id("teshin_workbench"), TESHIN_WORKBENCH);
        registry.register(id("riven_workbench"), RIVEN_WORKBENCH);
        registry.register(id("kuva_siphon"), KUVA_SIPHON);
    }

    public static void initItem(RegisterEvent.RegisterHelper<Item> registry) {
        registry.register(id("teshin_workbench"), TESHIN_WORKBENCH_ITEM);
        registry.register(id("riven_workbench"), RIVEN_WORKBENCH_ITEM);
        registry.register(id("kuva_siphon"), KUVA_SIPHON_ITEM);
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(TaczCurios.MODID, path);
    }
}
