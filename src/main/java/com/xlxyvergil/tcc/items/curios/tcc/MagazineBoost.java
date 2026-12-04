package com.xlxyvergil.tcc.items.curios.tcc;

import com.xlxyvergil.tcc.items.variants.TccVariantCurioItem;
import net.minecraft.world.item.Item;

/**
 * 宿主物品 {@code magazine_boost}：合并掉 2 个变体（magazine_boost / magazine_boost_prime）。
 *
 * <p>变体（id / 稀有度 / 枪型限制）：</p>
 * <ul>
 *   <li>{@code magazine_boost} / minecraft:common / FIVE</li>
 *   <li>{@code magazine_boost_prime} / minecraft:epic / FIVE</li>
 * </ul>
 *
 * <p>S0/S1 阶段只有注册骨架：行为、属性声明、tooltip 一律走父类
 * {@link TccVariantCurioItem} 的变体分派，本类不写任何逻辑。</p>
 */
public class MagazineBoost extends TccVariantCurioItem {

    public MagazineBoost(Item.Properties properties) {
        super(properties, "magazine_boost", "magazine_boost_prime");
    }
}
