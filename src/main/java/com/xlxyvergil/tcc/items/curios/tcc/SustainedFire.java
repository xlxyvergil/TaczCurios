package com.xlxyvergil.tcc.items.curios.tcc;

import com.xlxyvergil.tcc.items.variants.TccVariantCurioItem;
import net.minecraft.world.item.Item;

/**
 * 宿主物品 {@code sustained_fire}：合并掉 1 个变体。
 *
 * <p>变体（id / 稀有度 / 枪型限制）：</p>
 * <ul>
 *   <li>{@code sustained_fire} / minecraft:common / PISTOL</li>
 * </ul>
 *
 * <p>S0/S1 阶段只有注册骨架：行为、属性声明、tooltip 一律走父类
 * {@link TccVariantCurioItem} 的变体分派，本类不写任何逻辑。</p>
 */
public class SustainedFire extends TccVariantCurioItem {

    public SustainedFire(Item.Properties properties) {
        super(properties, "sustained_fire");
    }
}
