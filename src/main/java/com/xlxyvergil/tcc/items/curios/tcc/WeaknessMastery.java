package com.xlxyvergil.tcc.items.curios.tcc;

import com.xlxyvergil.tcc.items.variants.TccVariantCurioItem;
import net.minecraft.world.item.Item;

/**
 * 宿主物品 {@code weakness_mastery}：合并掉 2 个变体（weakness_mastery / weakness_mastery_prime）。
 *
 * <p>变体（id / 稀有度 / 枪型限制）：</p>
 * <ul>
 *   <li>{@code weakness_mastery} / minecraft:uncommon / PISTOL</li>
 *   <li>{@code weakness_mastery_prime} / minecraft:epic / PISTOL</li>
 * </ul>
 *
 * <p>S0/S1 阶段只有注册骨架：行为、属性声明、tooltip 一律走父类
 * {@link TccVariantCurioItem} 的变体分派，本类不写任何逻辑。</p>
 */
public class WeaknessMastery extends TccVariantCurioItem {

    public WeaknessMastery(Item.Properties properties) {
        super(properties, "weakness_mastery", "weakness_mastery_prime");
    }
}
