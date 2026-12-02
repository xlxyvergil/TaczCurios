package com.xlxyvergil.tcc.blocks;

import com.xlxyvergil.tcc.registries.TccBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 没有任何逻辑的方块实体，只用来给泰辛工作台顶部的自旋核心提供渲染锚点。
 */
public class WorkbenchCoreBlockEntity extends BlockEntity {

    public WorkbenchCoreBlockEntity(BlockPos pos, BlockState state) {
        super(TccBlockEntities.TESHIN_WORKBENCH.get(), pos, state);
    }
}
