package com.xlxyvergil.tcc.items.curios.tcc;

import com.xlxyvergil.tcc.items.variants.TccVariantCurioItem;
import net.minecraft.world.item.Item;

/**
 * 宿主物品 {@code argon_scope}：合并掉 2 个变体（argon_scope / gilded_argon_scope）。
 *
 * <p>变体（id / 稀有度 / 枪型限制）：</p>
 * <ul>
 *   <li>{@code argon_scope} / minecraft:rare / FIVE</li>
 *   <li>{@code gilded_argon_scope} / minecraft:epic / FIVE</li>
 * </ul>
 *
 * <p>S0/S1 阶段只有注册骨架：行为、属性声明、tooltip 一律走父类
 * {@link TccVariantCurioItem} 的变体分派，本类不写任何逻辑。</p>
 */
public class ArgonScope extends TccVariantCurioItem {

    public ArgonScope(Item.Properties properties) {
        super(properties, "argon_scope", "gilded_argon_scope");
    }
}
