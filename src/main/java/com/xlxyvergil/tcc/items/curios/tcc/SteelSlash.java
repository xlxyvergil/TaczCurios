package com.xlxyvergil.tcc.items.curios.tcc;

import com.xlxyvergil.tcc.items.variants.TccVariantCurioItem;
import net.minecraft.world.item.Item;

/**
 * 宿主物品 {@code steel_slash}：合并掉 3 个变体（steel_slash / sacrifice_steel / gilded_steel_slash）。
 *
 * <p>变体（id / 稀有度 / 枪型限制）：</p>
 * <ul>
 *   <li>{@code steel_slash} / minecraft:common / MELEE</li>
 *   <li>{@code sacrifice_steel} / minecraft:epic / MELEE</li>
 *   <li>{@code gilded_steel_slash} / minecraft:epic / MELEE</li>
 * </ul>
 *
 * <p>S0/S1 阶段只有注册骨架：行为、属性声明、tooltip 一律走父类
 * {@link TccVariantCurioItem} 的变体分派，本类不写任何逻辑。</p>
 */
public class SteelSlash extends TccVariantCurioItem {

    public SteelSlash(Item.Properties properties) {
        super(properties, "steel_slash", "sacrifice_steel", "gilded_steel_slash");
    }
}
