package com.xlxyvergil.tcc.registries;

import com.xlxyvergil.tcc.TaczCurios;
import com.xlxyvergil.tcc.blocks.KuvaSiphonBlockEntity;
import com.xlxyvergil.tcc.blocks.RivenWorkbenchBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

@EventBusSubscriber(modid = TaczCurios.MODID, bus = EventBusSubscriber.Bus.MOD)
public final class TccBlockEntities {

    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, TaczCurios.MODID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RivenWorkbenchBlockEntity>> RIVEN_WORKBENCH =
            BLOCK_ENTITIES.register("riven_workbench",
                    () -> BlockEntityType.Builder.of(RivenWorkbenchBlockEntity::new, TccBlocks.RIVEN_WORKBENCH).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<KuvaSiphonBlockEntity>> KUVA_SIPHON =
            BLOCK_ENTITIES.register("kuva_siphon",
                    () -> BlockEntityType.Builder.of(KuvaSiphonBlockEntity::new, TccBlocks.KUVA_SIPHON).build(null));

    private TccBlockEntities() {
    }

    public static void init(IEventBus bus) {
        BLOCK_ENTITIES.register(bus);
    }

    @SubscribeEvent
    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, RIVEN_WORKBENCH.get(),
                (blockEntity, side) -> blockEntity.inventory());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, KUVA_SIPHON.get(),
                (blockEntity, side) -> blockEntity.inventory());
    }
}
