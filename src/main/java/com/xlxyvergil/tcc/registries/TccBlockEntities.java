package com.xlxyvergil.tcc.registries;

import com.xlxyvergil.tcc.blocks.RivenWorkbenchBlockEntity;
import com.xlxyvergil.tcc.blocks.WorkbenchCoreBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 方块实体类型注册（D-11 切片）。
 *
 * <p>注意：两个方块实体都必须注册在 {@code tcc} 命名空间下，id 与方块同名，
 * 这样客户端才能按方块类型找到渲染器（{@code TccClientSetup} 里按此 id 注册核心旋转）。</p>
 *
 * <p>1.21.1 的能力（物品处理器等）不再由方块实体覆写 {@code getCapability} 提供，
 * 而是在 {@link RegisterCapabilitiesEvent} 里集中声明；事件挂在 mod 总线上。</p>
 */
public final class TccBlockEntities {

    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, com.xlxyvergil.tcc.Tcc.MODID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RivenWorkbenchBlockEntity>> RIVEN_WORKBENCH =
            BLOCK_ENTITIES.register("riven_workbench",
                    () -> BlockEntityType.Builder.of(RivenWorkbenchBlockEntity::new, TccBlocks.RIVEN_WORKBENCH.get())
                            .build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WorkbenchCoreBlockEntity>> TESHIN_WORKBENCH =
            BLOCK_ENTITIES.register("teshin_workbench",
                    () -> BlockEntityType.Builder.of(WorkbenchCoreBlockEntity::new, TccBlocks.TESHIN_WORKBENCH.get())
                            .build(null));

    private TccBlockEntities() {
    }

    public static void register(IEventBus bus) {
        BLOCK_ENTITIES.register(bus);
        bus.addListener(TccBlockEntities::registerCapabilities);
    }

    /**
     * 裂罅工作台对外的能力：只有物品处理器（自动化输入 9 格、零输出）。
     * 赤毒存储 {@code KuvaStorage} 是纯内部对象，不对外注册任何能力。
     */
    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, RIVEN_WORKBENCH.get(),
                (blockEntity, side) -> blockEntity.getItemHandler());
    }
}