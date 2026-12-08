package com.xlxyvergil.tcc.shop;

import com.xlxyvergil.tcc.Tcc;
import com.xlxyvergil.tcclib.variant.VariantStacks;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;

/**
 * 泰辛商店的一条商品。
 *
 * <p>合并后的 tcc 里一个物品是「57 个宿主 + NBT {@code tcc_variant}」的形式，
 * 所以商品不再只记 {@link Item}：饰品必须同时记住宿主与变体 id，
 * 出货时用 {@link VariantStacks#of(Item, String)} 造带变体的栈，
 * 绝不能 {@code new ItemStack(host)} —— 那样出来的是无变体的空壳（紫黑格）。</p>
 *
 * <p>材料类商品（内融核心、裂罅碎银）没有变体，{@link #variantId()} 为 {@code null}，
 * 直接按普通物品出栈。</p>
 *
 * @param host      宿主物品
 * @param variantId 变体 id（对应 {@code data/tcc/curio_variants/<id>.json}），材料为 null
 * @param cost      单价，单位是「多少个货币物品」
 */
public record TccShopEntry(Item host, @Nullable String variantId, int cost) {

    public TccShopEntry {
        if (cost <= 0) {
            throw new IllegalArgumentException("shop entry cost must be positive: " + cost);
        }
    }

    /** 饰品商品：宿主 + 变体 id。 */
    public static TccShopEntry curio(Item host, String variantId, int cost) {
        if (variantId == null || variantId.isBlank()) {
            throw new IllegalArgumentException("curio shop entry needs a variant id");
        }
        return new TccShopEntry(host, variantId, cost);
    }

    /** 材料商品：没有变体，出普通物品栈。 */
    public static TccShopEntry material(Item item, int cost) {
        return new TccShopEntry(item, null, cost);
    }

    /** 是否为带变体的饰品商品。 */
    public boolean isCurio() {
        return this.variantId != null;
    }

    /**
     * 出货用的物品栈（数量 1）。
     *
     * <p>变体定义由客户端自己读 jar 里的 {@code data/<ns>/curio_variants}，正常情况下两端一致；
     * 若某个包缺了定义（或被数据包删掉），{@link VariantStacks#of(Item, ResourceLocation)} 会返回空栈。
     * 这里退回宿主本体而不是空栈，保证界面与购买流程都不会拿到空气
     * （视觉上是「未就绪的变体」，不会静默发空货）。</p>
     */
    public ItemStack stack() {
        if (this.variantId == null) {
            return new ItemStack(this.host);
        }
        ItemStack stack = VariantStacks.of(this.host,
                ResourceLocation.fromNamespaceAndPath(Tcc.MODID, this.variantId));
        return stack.isEmpty() ? new ItemStack(this.host) : stack;
    }

    /** 出货用的物品栈，指定数量。 */
    public ItemStack stack(int count) {
        return this.stack().copyWithCount(count);
    }
}
