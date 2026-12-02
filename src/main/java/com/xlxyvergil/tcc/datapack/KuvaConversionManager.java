package com.xlxyvergil.tcc.datapack;

import com.xlxyvergil.tcc.recipe.KuvaConversionRecipe;
import com.xlxyvergil.tcc.registries.TccRecipeTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/**
 * 赤毒转换表的只读视图：转换表本身已经是真正的 {@link KuvaConversionRecipe}，
 * 由原版 {@link RecipeManager} 从 {@code data/tcc/recipe/kuva_conversion/*.json} 加载，
 * 因此服务端和客户端都能读到同一份（同步/重载由原版配方系统负责）。
 *
 * <p>对外 API 保持不变：调用方仍然使用 {@link #find(ItemStack)} 与 {@link #all()}。
 * 每次完成一个周期只消耗 1 个材料；转换产物不是物品，而是直接累加到工作台方块实体上的赤毒整数。
 */
public final class KuvaConversionManager {

    private static final Comparator<RecipeHolder<KuvaConversionRecipe>> BY_ID =
            Comparator.comparing(holder -> holder.id());

    /**
     * 客户端配方表来源，由客户端入口注册（避免公共代码直接引用客户端类）。
     */
    private static volatile Supplier<RecipeManager> clientSource = () -> null;

    private KuvaConversionManager() {
    }

    /** 客户端入口在类加载时调用。 */
    public static void registerClientSource(Supplier<RecipeManager> source) {
        clientSource = source;
    }

    @Nullable
    public static Conversion find(ItemStack stack) {
        if (stack.isEmpty()) {
            return null;
        }
        RecipeManager manager = recipeManager();
        return manager == null ? null : find(manager, stack);
    }

    @Nullable
    public static Conversion find(RecipeManager manager, ItemStack stack) {
        if (stack.isEmpty() || manager == null) {
            return null;
        }
        for (RecipeHolder<KuvaConversionRecipe> holder : sorted(manager)) {
            KuvaConversionRecipe recipe = holder.value();
            if (recipe.matches(stack)) {
                return new Conversion(holder.id(), recipe.ingredient(), recipe.kuva(), recipe.time());
            }
        }
        return null;
    }

    public static Map<ResourceLocation, Conversion> all() {
        Map<ResourceLocation, Conversion> result = new LinkedHashMap<>();
        RecipeManager manager = recipeManager();
        if (manager == null) {
            return result;
        }
        for (RecipeHolder<KuvaConversionRecipe> holder : sorted(manager)) {
            KuvaConversionRecipe recipe = holder.value();
            result.put(holder.id(), new Conversion(holder.id(), recipe.ingredient(), recipe.kuva(), recipe.time()));
        }
        return result;
    }

    @Nullable
    private static RecipeManager recipeManager() {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server != null) {
            return server.getRecipeManager();
        }
        Supplier<RecipeManager> source = clientSource;
        return source == null ? null : source.get();
    }

    private static List<RecipeHolder<KuvaConversionRecipe>> sorted(RecipeManager manager) {
        List<RecipeHolder<KuvaConversionRecipe>> recipes =
                new ArrayList<>(manager.getAllRecipesFor(TccRecipeTypes.KUVA_CONVERSION.get()));
        recipes.sort(BY_ID);
        return recipes;
    }

    public record Conversion(ResourceLocation id, Ingredient ingredient, int kuva, int time) {

        public boolean matches(ItemStack stack) {
            return !stack.isEmpty() && this.ingredient.test(stack);
        }
    }
}
