package com.xlxyvergil.tcc.items.curios.tcc;

import com.xlxyvergil.tcc.items.variants.TccVariantCurioItem;
import net.minecraft.world.item.Item;

/**
 * 宿主物品 {@code tandem_magazine}：合并掉 2 个变体（tandem_magazine / tandem_magazine_prime）。
 *
 * <p>变体（id / 稀有度 / 枪型限制）：</p>
 * <ul>
 *   <li>{@code tandem_magazine} / minecraft:common / PISTOL</li>
 *   <li>{@code tandem_magazine_prime} / minecraft:epic / PISTOL</li>
 * </ul>
 *
 * <p>S0/S1 阶段只有注册骨架：行为、属性声明、tooltip 一律走父类
 * {@link TccVariantCurioItem} 的变体分派，本类不写任何逻辑。</p>
 */
public class TandemMagazine extends TccVariantCurioItem {

    public TandemMagazine(Item.Properties properties) {
        super(properties, "tandem_magazine", "tandem_magazine_prime");
    }
}
