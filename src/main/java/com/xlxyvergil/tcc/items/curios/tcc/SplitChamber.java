package com.xlxyvergil.tcc.items.curios.tcc;

import com.xlxyvergil.tcc.items.variants.TccVariantCurioItem;
import net.minecraft.world.item.Item;

/**
 * 宿主物品 {@code split_chamber}：合并掉 2 个变体（split_chamber / gilded_split_chamber）。
 *
 * <p>变体（id / 稀有度 / 枪型限制）：</p>
 * <ul>
 *   <li>{@code split_chamber} / minecraft:rare / FIVE</li>
 *   <li>{@code gilded_split_chamber} / minecraft:epic / FIVE</li>
 * </ul>
 *
 * <p>S0/S1 阶段只有注册骨架：行为、属性声明、tooltip 一律走父类
 * {@link TccVariantCurioItem} 的变体分派，本类不写任何逻辑。</p>
 */
public class SplitChamber extends TccVariantCurioItem {

    public SplitChamber(Item.Properties properties) {
        super(properties, "split_chamber", "gilded_split_chamber");
    }
}
