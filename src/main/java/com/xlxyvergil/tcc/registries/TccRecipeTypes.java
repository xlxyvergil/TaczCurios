package com.xlxyvergil.tcc.registries;

import com.xlxyvergil.tcc.recipe.KuvaConversionRecipe;
import com.xlxyvergil.tcc.recipe.ShopEntryRecipe;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * 配方类型注册（D-11 切片）。
 *
 * <p>{@code kuva_conversion} 是自定义 {@link RecipeType}，由 {@link KuvaConversionRecipe} 引用；
 * 全部配方数据由数据包 {@code data/tcc/recipes/kuva_conversion/*.json} 提供。</p>
 */
public final class TccRecipeTypes {

    public static final DeferredRegister<RecipeType<?>> RECIPE_TYPES =
            DeferredRegister.create(Registries.RECIPE_TYPE, com.xlxyvergil.tcc.Tcc.MODID);

    public static final DeferredHolder<RecipeType<?>, RecipeType<KuvaConversionRecipe>> KUVA_CONVERSION =
            RECIPE_TYPES.register("kuva_conversion", () -> new RecipeType<KuvaConversionRecipe>() {
                @Override
                public String toString() {
                    return "tcc:kuva_conversion";
                }
            });

    /** 泰辛商店「购买」页的商品条目：数据包 {@code data/tcc/recipe/shop/*.json}。 */
    public static final DeferredHolder<RecipeType<?>, RecipeType<ShopEntryRecipe>> SHOP_ENTRY =
            RECIPE_TYPES.register("shop_entry", () -> new RecipeType<ShopEntryRecipe>() {
                @Override
                public String toString() {
                    return "tcc:shop_entry";
                }
            });

    private TccRecipeTypes() {
    }

    public static void register(IEventBus bus) {
        RECIPE_TYPES.register(bus);
    }
}
