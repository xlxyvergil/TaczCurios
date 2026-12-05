package com.xlxyvergil.tcc.items.materials;

import net.minecraft.world.item.Item;

/**
 * 内融核心：融合容器唯一接受的“燃料”物品，本身没有额外行为。
 */
public class CoreFusion extends Item {

    public CoreFusion(Properties properties) {
        super(properties.stacksTo(64));
    }
}
