package com.xlxyvergil.tcc.registries;

import com.xlxyvergil.tcc.TaczCurios;
import com.xlxyvergil.tcc.blocks.RivenWorkbenchBlockEntity;
import com.xlxyvergil.tcc.blocks.WorkbenchCoreBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class TccBlockEntities {

    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, TaczCurios.MODID);

    public static final RegistryObject<BlockEntityType<RivenWorkbenchBlockEntity>> RIVEN_WORKBENCH =
            BLOCK_ENTITIES.register("riven_workbench",
                    () -> BlockEntityType.Builder.of(RivenWorkbenchBlockEntity::new, TccBlocks.RIVEN_WORKBENCH).build(null));

    public static final RegistryObject<BlockEntityType<WorkbenchCoreBlockEntity>> TESHIN_WORKBENCH =
            BLOCK_ENTITIES.register("teshin_workbench",
                    () -> BlockEntityType.Builder.of(WorkbenchCoreBlockEntity::new, TccBlocks.TESHIN_WORKBENCH).build(null));
    private TccBlockEntities() {
    }

    public static void init(IEventBus bus) {
        BLOCK_ENTITIES.register(bus);
    }
}
