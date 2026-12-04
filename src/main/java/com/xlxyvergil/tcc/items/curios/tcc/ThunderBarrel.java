package com.xlxyvergil.tcc.items.curios.tcc;

import com.xlxyvergil.tcc.items.variants.TccVariantCurioItem;
import net.minecraft.world.item.Item;

/**
 * 宿主物品 {@code thunder_barrel}：合并掉 2 个变体（thunder_barrel / thunder_barrel_prime）。
 *
 * <p>变体（id / 稀有度 / 枪型限制）：</p>
 * <ul>
 *   <li>{@code thunder_barrel} / minecraft:common / SHOTGUN</li>
 *   <li>{@code thunder_barrel_prime} / minecraft:epic / SHOTGUN</li>
 * </ul>
 *
 * <p>S0/S1 阶段只有注册骨架：行为、属性声明、tooltip 一律走父类
 * {@link TccVariantCurioItem} 的变体分派，本类不写任何逻辑。</p>
 */
public class ThunderBarrel extends TccVariantCurioItem {

    public ThunderBarrel(Item.Properties properties) {
        super(properties, "thunder_barrel", "thunder_barrel_prime");
    }
}
