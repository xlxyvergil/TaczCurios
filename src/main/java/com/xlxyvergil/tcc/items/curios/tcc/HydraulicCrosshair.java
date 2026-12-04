package com.xlxyvergil.tcc.items.curios.tcc;

import com.xlxyvergil.tcc.items.variants.TccVariantCurioItem;
import net.minecraft.world.item.Item;

/**
 * 宿主物品 {@code hydraulic_crosshair}：合并掉 2 个变体（hydraulic_crosshair / gilded_hydraulic_crosshair）。
 *
 * <p>变体（id / 稀有度 / 枪型限制）：</p>
 * <ul>
 *   <li>{@code hydraulic_crosshair} / minecraft:common / PISTOL</li>
 *   <li>{@code gilded_hydraulic_crosshair} / minecraft:epic / PISTOL</li>
 * </ul>
 *
 * <p>S0/S1 阶段只有注册骨架：行为、属性声明、tooltip 一律走父类
 * {@link TccVariantCurioItem} 的变体分派，本类不写任何逻辑。</p>
 */
public class HydraulicCrosshair extends TccVariantCurioItem {

    public HydraulicCrosshair(Item.Properties properties) {
        super(properties, "hydraulic_crosshair", "gilded_hydraulic_crosshair");
    }
}
