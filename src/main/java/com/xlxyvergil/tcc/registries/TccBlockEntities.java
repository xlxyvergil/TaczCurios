package com.xlxyvergil.tcc.registries;

import com.xlxyvergil.tcc.TaczCurios;
import com.xlxyvergil.tcc.blocks.RivenWorkbenchBlockEntity;
import com.xlxyvergil.tcc.blocks.WorkbenchCoreBlockEntity;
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

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WorkbenchCoreBlockEntity>> TESHIN_WORKBENCH =
            BLOCK_ENTITIES.register("teshin_workbench",
                    () -> BlockEntityType.Builder.of(WorkbenchCoreBlockEntity::new, TccBlocks.TESHIN_WORKBENCH).build(null));
    private TccBlockEntities() {
    }

    public static void init(IEventBus bus) {
        BLOCK_ENTITIES.register(bus);
    }

    @SubscribeEvent
    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        // 9 格转换材料只在 GUI 内写入：对外只暴露插入（受配方与 64 上限约束），抽取一律禁止。
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, RIVEN_WORKBENCH.get(),
                (blockEntity, side) -> blockEntity.inventory());
    }
}
