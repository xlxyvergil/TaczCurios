package com.xlxyvergil.tcc.registries;

import com.xlxyvergil.tcc.TaczCurios;
import com.xlxyvergil.tcc.recipe.KuvaConversionRecipe;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

/**
 * 本模组的配方类型注册表。
 *
 * <p>配方类型不再是 SERVER 端私有数据：注册成真正的 {@link RecipeType} 之后，配方随原版
 * {@code RecipeManager} 一起同步到客户端，{@code /reload} 后自动重建，JEI 也能正常枚举。
 */
public class TccRecipeTypes {

    public static final DeferredRegister<RecipeType<?>> RECIPE_TYPES =
            DeferredRegister.create(Registries.RECIPE_TYPE, TaczCurios.MODID);

    /** 赤毒转换：{@code data/tcc/recipes/kuva_conversion/*.json}。 */
    public static final RegistryObject<RecipeType<KuvaConversionRecipe>> KUVA_CONVERSION =
            RECIPE_TYPES.register("kuva_conversion", () -> new RecipeType<KuvaConversionRecipe>() {
                @Override
                public String toString() {
                    return TaczCurios.MODID + ":kuva_conversion";
                }
            });
}
