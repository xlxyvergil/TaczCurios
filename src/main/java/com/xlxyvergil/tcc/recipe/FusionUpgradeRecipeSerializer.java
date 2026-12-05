package com.xlxyvergil.tcc.recipe;

import com.mojang.serialization.MapCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.RecipeSerializer;

/**
 * 饰品升级配方的序列化器；配方无固定参数，逻辑由配方类动态判断。
 *
 * <p>1.21.1：序列化器只剩 {@code codec()} 与 {@code streamCodec()}；无参数的配方用
 * {@code MapCodec.unit} / {@code StreamCodec.unit} 即可，配方实例在构造时按 {@code MISC} 分类创建。</p>
 */
public class FusionUpgradeRecipeSerializer implements RecipeSerializer<FusionUpgradeRecipe> {

    private static final FusionUpgradeRecipe INSTANCE = new FusionUpgradeRecipe(CraftingBookCategory.MISC);

    public static final MapCodec<FusionUpgradeRecipe> CODEC = MapCodec.unit(() -> INSTANCE);

    public static final StreamCodec<RegistryFriendlyByteBuf, FusionUpgradeRecipe> STREAM_CODEC =
            StreamCodec.unit(INSTANCE);

    @Override
    public MapCodec<FusionUpgradeRecipe> codec() {
        return CODEC;
    }

    @Override
    public StreamCodec<RegistryFriendlyByteBuf, FusionUpgradeRecipe> streamCodec() {
        return STREAM_CODEC;
    }
}