package com.xlxyvergil.tcc.registries;

import com.xlxyvergil.tcc.recipe.FusionUpgradeRecipe;
import com.xlxyvergil.tcc.recipe.FusionUpgradeRecipeSerializer;
import com.xlxyvergil.tcc.recipe.FusionVesselCombineRecipe;
import com.xlxyvergil.tcc.recipe.FusionVesselCombineRecipeSerializer;
import com.xlxyvergil.tcc.recipe.KuvaConversionRecipe;
import com.xlxyvergil.tcc.recipe.KuvaConversionRecipeSerializer;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * 配方序列化器注册（D-11 切片）。
 *
 * <p>只迁原 tcc 的通用配方：{@code fusion_upgrade}、{@code fusion_vessel_combine}、{@code kuva_conversion}。
 * 旧工程的 {@code collapse_crystal_craft} 与 {@code jiu_chan_zhi_yuan_craft} 归 xlvb，不在此注册。</p>
 */
public final class TccRecipeSerializers {

    public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS =
            DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, com.xlxyvergil.tcc.Tcc.MODID);

    public static final RegistryObject<RecipeSerializer<FusionUpgradeRecipe>> FUSION_UPGRADE =
            register("fusion_upgrade", FusionUpgradeRecipeSerializer::new);

    public static final RegistryObject<RecipeSerializer<FusionVesselCombineRecipe>> FUSION_VESSEL_COMBINE =
            register("fusion_vessel_combine", FusionVesselCombineRecipeSerializer::new);

    public static final RegistryObject<RecipeSerializer<KuvaConversionRecipe>> KUVA_CONVERSION =
            register("kuva_conversion", KuvaConversionRecipeSerializer::new);

    private static <T extends Recipe<?>> RegistryObject<RecipeSerializer<T>> register(
            String id, java.util.function.Supplier<RecipeSerializer<T>> supplier) {
        return RECIPE_SERIALIZERS.register(id, supplier);
    }

    private TccRecipeSerializers() {
    }

    public static void register(IEventBus bus) {
        RECIPE_SERIALIZERS.register(bus);
    }
}
