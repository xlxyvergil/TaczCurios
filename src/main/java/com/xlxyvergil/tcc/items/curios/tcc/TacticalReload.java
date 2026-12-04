package com.xlxyvergil.tcc.items.curios.tcc;

import com.xlxyvergil.tcc.items.variants.TccVariantCurioItem;
import net.minecraft.world.item.Item;

/**
 * 宿主物品 {@code tactical_reload}：合并掉 2 个变体（tactical_reload / tactical_reload_prime）。
 *
 * <p>变体（id / 稀有度 / 枪型限制）：</p>
 * <ul>
 *   <li>{@code tactical_reload} / minecraft:uncommon / SHOTGUN</li>
 *   <li>{@code tactical_reload_prime} / minecraft:epic / SHOTGUN</li>
 * </ul>
 *
 * <p>S0/S1 阶段只有注册骨架：行为、属性声明、tooltip 一律走父类
 * {@link TccVariantCurioItem} 的变体分派，本类不写任何逻辑。</p>
 */
public class TacticalReload extends TccVariantCurioItem {

    public TacticalReload(Item.Properties properties) {
        super(properties, "tactical_reload", "tactical_reload_prime");
    }
}
