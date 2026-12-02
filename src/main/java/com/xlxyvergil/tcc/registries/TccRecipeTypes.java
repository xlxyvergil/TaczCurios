package com.xlxyvergil.tcc.registries;

import com.xlxyvergil.tcc.TaczCurios;
import com.xlxyvergil.tcc.recipe.KuvaConversionRecipe;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class TccRecipeTypes {

    public static final DeferredRegister<RecipeType<?>> RECIPE_TYPES =
            DeferredRegister.create(Registries.RECIPE_TYPE, TaczCurios.MODID);

    /** 赤毒转换配方类型：注册名 {@code tcc:kuva_conversion}。 */
    public static final DeferredHolder<RecipeType<?>, RecipeType<KuvaConversionRecipe>> KUVA_CONVERSION =
            RECIPE_TYPES.register("kuva_conversion", () -> new RecipeType<KuvaConversionRecipe>() {
                @Override
                public String toString() {
                    return TaczCurios.MODID + ":kuva_conversion";
                }
            });

    private TccRecipeTypes() {
    }

    public static void init() {
        // 仅用于触发类加载。
    }
}
