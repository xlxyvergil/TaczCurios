package com.xlxyvergil.tcc.datapack;

import com.xlxyvergil.tcc.recipe.ShopEntryRecipe;
import com.xlxyvergil.tcc.registries.TccRecipeTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Supplier;

/**
 * 泰辛商店「购买」页的只读商品表。
 *
 * <p>条目本身就是 {@link ShopEntryRecipe}，由原版 {@link RecipeManager} 从
 * {@code data/tcc/recipe/shop/*.json} 读取，并随原版配方同步到客户端，
 * 所以界面、服务端结算、JEI 三处读的是同一份数据。</p>
 *
 * <p>排序：{@code order} 升序，同号按配方 id 字典序。两端都按同一规则排，
 * 客户端列表下标与服务端查表保持一致；购买包本身仍按 <b>商品 id</b> 发送，
 * 不依赖下标，即使将来某个数据包只改了排序也不会买错货。</p>
 */
public final class ShopCatalogManager {

    private static final Comparator<RecipeHolder<ShopEntryRecipe>> ORDER =
            Comparator.<RecipeHolder<ShopEntryRecipe>>comparingInt(holder -> holder.value().order())
                    .thenComparing(RecipeHolder::id);

    /** 客户端配方表来源；服务端永远是 {@code null}。 */
    private static volatile Supplier<RecipeManager> clientSource = () -> null;

    private ShopCatalogManager() {
    }

    /** 客户端专用：注册本端配方表来源，由客户端事件入口在类加载时调用。 */
    public static void registerClientSource(Supplier<RecipeManager> source) {
        clientSource = source;
    }

    /** 全部商品，已按 {@link #ORDER} 排序；还没进世界 / 数据未加载时返回空表。 */
    public static List<Entry> entries() {
        RecipeManager manager = recipeManager();
        if (manager == null) {
            return List.of();
        }
        List<Entry> entries = new ArrayList<>();
        for (RecipeHolder<ShopEntryRecipe> holder : sorted(manager)) {
            entries.add(toEntry(holder));
        }
        return List.copyOf(entries);
    }

    /** 按配方 id 查一条商品；查不到返回 {@code null}。 */
    @Nullable
    public static Entry byId(ResourceLocation id) {
        if (id == null) {
            return null;
        }
        RecipeManager manager = recipeManager();
        if (manager == null) {
            return null;
        }
        for (RecipeHolder<ShopEntryRecipe> holder : sorted(manager)) {
            if (holder.id().equals(id)) {
                return toEntry(holder);
            }
        }
        return null;
    }

    private static Entry toEntry(RecipeHolder<ShopEntryRecipe> holder) {
        ShopEntryRecipe recipe = holder.value();
        return new Entry(holder.id(), recipe.stack(), recipe.currency(), recipe.price(), recipe.order());
    }

    @Nullable
    private static RecipeManager recipeManager() {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server != null) {
            return server.getRecipeManager();
        }
        return clientSource.get();
    }

    private static List<RecipeHolder<ShopEntryRecipe>> sorted(RecipeManager manager) {
        List<RecipeHolder<ShopEntryRecipe>> recipes =
                new ArrayList<>(manager.getAllRecipesFor(TccRecipeTypes.SHOP_ENTRY.get()));
        recipes.sort(ORDER);
        return recipes;
    }

    /**
     * 一条商品的只读视图：配方 id、出货栈、货币物品、单价与排序号。
     * 调用方（购买页、JEI、服务端结算）只依赖这几个值。
     */
    public record Entry(ResourceLocation id, ItemStack stack, Item currency, int price, int order) {
    }
}
