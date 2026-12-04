package com.xlxyvergil.tcc.items.curios.tcc;

import com.xlxyvergil.tcc.items.variants.TccVariantCurioItem;
import net.minecraft.world.item.Item;

/**
 * 宿主物品 {@code close_range_shot}：合并掉 2 个变体（close_range_shot / close_combat_prime）。
 *
 * <p>变体（id / 稀有度 / 枪型限制）：</p>
 * <ul>
 *   <li>{@code close_range_shot} / minecraft:uncommon / SHOTGUN</li>
 *   <li>{@code close_combat_prime} / minecraft:epic / SHOTGUN</li>
 * </ul>
 *
 * <p>S0/S1 阶段只有注册骨架：行为、属性声明、tooltip 一律走父类
 * {@link TccVariantCurioItem} 的变体分派，本类不写任何逻辑。</p>
 */
public class CloseRangeShot extends TccVariantCurioItem {

    public CloseRangeShot(Item.Properties properties) {
        super(properties, "close_range_shot", "close_combat_prime");
    }
}
