package com.xlxyvergil.tcc.items.curios.tcc;

import com.xlxyvergil.tcc.items.variants.TccVariantCurioItem;
import net.minecraft.world.item.Item;

/**
 * 宿主物品 {@code oppression_point}：合并掉 2 个变体（oppression_point / oppression_point_prime）。
 *
 * <p>变体（id / 稀有度 / 枪型限制）：</p>
 * <ul>
 *   <li>{@code oppression_point} / minecraft:common / MELEE</li>
 *   <li>{@code oppression_point_prime} / minecraft:epic / MELEE</li>
 * </ul>
 *
 * <p>S0/S1 阶段只有注册骨架：行为、属性声明、tooltip 一律走父类
 * {@link TccVariantCurioItem} 的变体分派，本类不写任何逻辑。</p>
 */
public class OppressionPoint extends TccVariantCurioItem {

    public OppressionPoint(Item.Properties properties) {
        super(properties, "oppression_point", "oppression_point_prime");
    }
}
