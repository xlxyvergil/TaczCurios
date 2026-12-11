package com.xlxyvergil.tcc.recipe;

import com.xlxyvergil.tcclib.variant.VariantStacks;
import com.xlxyvergil.tcc.Tcc;
import com.xlxyvergil.tcc.registries.TccRecipeSerializers;
import com.xlxyvergil.tcc.registries.TccRecipeTypes;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;

/**
 * 泰辛商店「购买」页的一条商品：数据包 {@code data/tcc/recipes/shop/*.json}。
 *
 * <p>它复用原版 {@link RecipeManager}：配方会随原版配方同步下发到客户端，
 * 所以服务端结算与客户端界面读的是同一份数据，不存在「显示能买、点下去被拒」。
 * 商品与价格都不再硬编码在 Java 里，数据包作者可以自由增删。</p>
 *
 * <p>出货栈在 {@link #stack()} 里<b>现造</b>而不是加载时造好：变体定义（
 * {@code data/<ns>/curio_variants/*.json}）由 tcclib 的数据包重载器加载，
 * 与配方重载的先后顺序不保证；加载期提前造栈可能拿到空栈（紫黑格）。</p>
 */
public class ShopEntryRecipe implements Recipe<Container> {

    private final ResourceLocation id;
    private final Item item;
    @Nullable
    private final String variantId;
    private final Item currency;
    private final int price;
    private final int order;

    public ShopEntryRecipe(ResourceLocation id, Item item, @Nullable String variantId,
                           Item currency, int price, int order) {
        this.id = id;
        this.item = item;
        this.variantId = variantId;
        this.currency = currency;
        this.price = price;
        this.order = order;
    }

    public Item item() {
        return this.item;
    }

    @Nullable
    public String variantId() {
        return this.variantId;
    }

    public Item currency() {
        return this.currency;
    }

    public int price() {
        return this.price;
    }

    /** 排序用：数值小的排前面，同值按配方 id 字典序（见 {@code ShopCatalogManager}）。 */
    public int order() {
        return this.order;
    }

    /**
     * 出货栈（数量 1）。变体商品用 {@link VariantStacks#of} 带 NBT；变体定义缺失时退回宿主本体，
     * 保证界面与出货流程都不会拿到空气。
     */
    public ItemStack stack() {
        if (this.variantId == null) {
            return new ItemStack(this.item);
        }
        ItemStack stack = VariantStacks.of(this.item, new ResourceLocation(Tcc.MODID, this.variantId));
        return stack.isEmpty() ? new ItemStack(this.item) : stack;
    }

    /** 不参与合成：商品表只是借配方系统做数据包与同步。 */
    @Override
    public boolean matches(Container container, Level level) {
        return false;
    }

    @Override
    public ItemStack assemble(Container container, RegistryAccess registryAccess) {
        return this.stack();
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return false;
    }

    @Override
    public ItemStack getResultItem(RegistryAccess registryAccess) {
        return this.stack();
    }

    @Override
    public ResourceLocation getId() {
        return this.id;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return TccRecipeSerializers.SHOP_ENTRY.get();
    }

    @Override
    public RecipeType<?> getType() {
        return TccRecipeTypes.SHOP_ENTRY.get();
    }

    /** 不进配方书。 */
    @Override
    public boolean isSpecial() {
        return true;
    }
}
