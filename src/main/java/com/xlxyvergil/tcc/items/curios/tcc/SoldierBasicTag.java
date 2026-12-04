package com.xlxyvergil.tcc.items.curios.tcc;

import com.xlxyvergil.tcc.items.variants.TccVariantCurioItem;
import net.minecraft.world.item.Item;

/**
 * 宿主物品 {@code soldier_basic_tag}：合并掉 2 个变体（soldier_basic_tag / soldier_specific_tag）。
 *
 * <p>变体（id / 稀有度 / 枪型限制）：</p>
 * <ul>
 *   <li>{@code soldier_basic_tag} / minecraft:uncommon / ALL7</li>
 *   <li>{@code soldier_specific_tag} / minecraft:epic / ALL7</li>
 * </ul>
 *
 * <p>S0/S1 阶段只有注册骨架：行为、属性声明、tooltip 一律走父类
 * {@link TccVariantCurioItem} 的变体分派，本类不写任何逻辑。</p>
 */
public class SoldierBasicTag extends TccVariantCurioItem {

    public SoldierBasicTag(Item.Properties properties) {
        super(properties, "soldier_basic_tag", "soldier_specific_tag");
    }
}
