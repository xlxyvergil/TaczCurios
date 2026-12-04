package com.xlxyvergil.tcc.items.curios.tcc;

import com.xlxyvergil.tcc.items.variants.TccVariantCurioItem;
import net.minecraft.world.item.Item;

/**
 * 宿主物品 {@code sword_wind}：合并掉 2 个变体（sword_wind / sword_wind_prime）。
 *
 * <p>变体（id / 稀有度 / 枪型限制）：</p>
 * <ul>
 *   <li>{@code sword_wind} / minecraft:common / MELEE</li>
 *   <li>{@code sword_wind_prime} / minecraft:epic / MELEE</li>
 * </ul>
 *
 * <p>S0/S1 阶段只有注册骨架：行为、属性声明、tooltip 一律走父类
 * {@link TccVariantCurioItem} 的变体分派，本类不写任何逻辑。</p>
 */
public class SwordWind extends TccVariantCurioItem {

    public SwordWind(Item.Properties properties) {
        super(properties, "sword_wind", "sword_wind_prime");
    }
}
