package com.xlxyvergil.tcc.registries;

import com.xlxyvergil.tcc.blocks.RivenWorkbenchBlockEntity;
import com.xlxyvergil.tcc.blocks.WorkbenchCoreBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * 方块实体类型注册（D-11 切片）。
 *
 * <p>注意：两个方块实体都必须注册在 {@code tcc} 命名空间下，id 与方块同名，
 * 这样客户端才能按方块类型找到渲染器（{@code TccClientSetup} 里按此 id 注册核心旋转）。</p>
 */
public final class TccBlockEntities {

    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, com.xlxyvergil.tcc.Tcc.MODID);

    public static final RegistryObject<BlockEntityType<RivenWorkbenchBlockEntity>> RIVEN_WORKBENCH =
            BLOCK_ENTITIES.register("riven_workbench",
                    () -> BlockEntityType.Builder.of(RivenWorkbenchBlockEntity::new, TccBlocks.RIVEN_WORKBENCH.get())
                            .build(null));

    public static final RegistryObject<BlockEntityType<WorkbenchCoreBlockEntity>> TESHIN_WORKBENCH =
            BLOCK_ENTITIES.register("teshin_workbench",
                    () -> BlockEntityType.Builder.of(WorkbenchCoreBlockEntity::new, TccBlocks.TESHIN_WORKBENCH.get())
                            .build(null));

    private TccBlockEntities() {
    }

    public static void register(IEventBus bus) {
        BLOCK_ENTITIES.register(bus);
    }
}
