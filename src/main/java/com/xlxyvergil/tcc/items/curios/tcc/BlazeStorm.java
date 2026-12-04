package com.xlxyvergil.tcc.items.curios.tcc;

import com.xlxyvergil.tcc.items.variants.TccVariantCurioItem;
import net.minecraft.world.item.Item;

/**
 * 宿主物品 {@code blaze_storm}：合并掉 2 个变体（blaze_storm / blaze_storm_prime）。
 *
 * <p>变体（id / 稀有度 / 枪型限制）：</p>
 * <ul>
 *   <li>{@code blaze_storm} / minecraft:rare / ALL7</li>
 *   <li>{@code blaze_storm_prime} / minecraft:epic / ALL7</li>
 * </ul>
 *
 * <p>S0/S1 阶段只有注册骨架：行为、属性声明、tooltip 一律走父类
 * {@link TccVariantCurioItem} 的变体分派，本类不写任何逻辑。</p>
 */
public class BlazeStorm extends TccVariantCurioItem {

    public BlazeStorm(Item.Properties properties) {
        super(properties, "blaze_storm", "blaze_storm_prime");
    }
}
