package com.xlxyvergil.tcc.blocks;

import com.xlxyvergil.tcc.registries.TccBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/**
 * 没有任何逻辑的方块实体，只用来给泰辛工作台顶部的自旋核心提供渲染锚点。
 */
public class WorkbenchCoreBlockEntity extends BlockEntity {

    public WorkbenchCoreBlockEntity(BlockPos pos, BlockState state) {
        super(TccBlockEntities.TESHIN_WORKBENCH.get(), pos, state);
    }

    /** 核心略高于方块顶面，放宽包围盒避免部分视角被裁掉。 */
    @Override
    public AABB getRenderBoundingBox() {
        return new AABB(this.worldPosition).inflate(0.5D).expandTowards(0.0D, 1.7D, 0.0D);
    }
}
