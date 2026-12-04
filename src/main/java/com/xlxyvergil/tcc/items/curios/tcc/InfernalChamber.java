package com.xlxyvergil.tcc.items.curios.tcc;

import com.xlxyvergil.tcc.items.variants.TccVariantCurioItem;
import net.minecraft.world.item.Item;

/**
 * 宿主物品 {@code infernal_chamber}：合并掉 2 个变体（infernal_chamber / gilded_infernal_chamber）。
 *
 * <p>变体（id / 稀有度 / 枪型限制）：</p>
 * <ul>
 *   <li>{@code infernal_chamber} / minecraft:rare / SHOTGUN</li>
 *   <li>{@code gilded_infernal_chamber} / minecraft:epic / SHOTGUN</li>
 * </ul>
 *
 * <p>S0/S1 阶段只有注册骨架：行为、属性声明、tooltip 一律走父类
 * {@link TccVariantCurioItem} 的变体分派，本类不写任何逻辑。</p>
 */
public class InfernalChamber extends TccVariantCurioItem {

    public InfernalChamber(Item.Properties properties) {
        super(properties, "infernal_chamber", "gilded_infernal_chamber");
    }
}
