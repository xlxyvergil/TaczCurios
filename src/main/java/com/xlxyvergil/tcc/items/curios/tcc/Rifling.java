package com.xlxyvergil.tcc.items.curios.tcc;

import com.xlxyvergil.tcc.items.variants.TccVariantCurioItem;
import net.minecraft.world.item.Item;

/**
 * 宿主物品 {@code rifling}：合并掉 2 个变体（rifling / merged_rifling）。
 *
 * <p>变体（id / 稀有度 / 枪型限制）：</p>
 * <ul>
 *   <li>{@code rifling} / minecraft:uncommon / FIVE</li>
 *   <li>{@code merged_rifling} / minecraft:epic / FIVE</li>
 * </ul>
 *
 * <p>S0/S1 阶段只有注册骨架：行为、属性声明、tooltip 一律走父类
 * {@link TccVariantCurioItem} 的变体分派，本类不写任何逻辑。</p>
 */
public class Rifling extends TccVariantCurioItem {

    public Rifling(Item.Properties properties) {
        super(properties, "rifling", "merged_rifling");
    }
}
