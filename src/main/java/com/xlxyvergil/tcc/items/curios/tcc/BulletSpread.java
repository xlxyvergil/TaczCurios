package com.xlxyvergil.tcc.items.curios.tcc;

import com.xlxyvergil.tcc.items.variants.TccVariantCurioItem;
import net.minecraft.world.item.Item;

/**
 * 宿主物品 {@code bullet_spread}：合并掉 2 个变体（bullet_spread / gilded_bullet_spread）。
 *
 * <p>变体（id / 稀有度 / 枪型限制）：</p>
 * <ul>
 *   <li>{@code bullet_spread} / minecraft:rare / PISTOL</li>
 *   <li>{@code gilded_bullet_spread} / minecraft:epic / PISTOL</li>
 * </ul>
 *
 * <p>S0/S1 阶段只有注册骨架：行为、属性声明、tooltip 一律走父类
 * {@link TccVariantCurioItem} 的变体分派，本类不写任何逻辑。</p>
 */
public class BulletSpread extends TccVariantCurioItem {

    public BulletSpread(Item.Properties properties) {
        super(properties, "bullet_spread", "gilded_bullet_spread");
    }
}
