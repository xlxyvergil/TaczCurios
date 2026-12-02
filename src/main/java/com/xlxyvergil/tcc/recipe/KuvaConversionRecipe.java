package com.xlxyvergil.tcc.recipe;

import com.xlxyvergil.tcc.registries.TccRecipeSerializers;
import com.xlxyvergil.tcc.registries.TccRecipeTypes;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

/**
 * 赤毒转换配方：{@code data/tcc/recipe/kuva_conversion/*.json}。
 *
 * <pre>
 * {
 *   "type": "tcc:kuva_conversion",
 *   "ingredient": { "item": "tcc:rift_silver" },
 *   "kuva": 2,
 *   "time": 40
 * }
 * </pre>
 *
 * <p>每次完成一个周期只消耗 1 个材料；转换产物不是物品，而是直接累加到工作台方块实体上的赤毒整数，
 * 因此 {@link #assemble} / {@link #getResultItem} 返回 {@link ItemStack#EMPTY}。
 *
 * <p>1.21.1 的 {@link Recipe} 不含 id（id 由 {@code RecipeHolder} 承担），此类不保存 id。
 */
public class KuvaConversionRecipe implements Recipe<RecipeInput> {

    public static final int INPUT_SLOT = 0;

    private final Ingredient ingredient;
    private final int kuva;
    private final int time;

    public KuvaConversionRecipe(Ingredient ingredient, int kuva, int time) {
        this.ingredient = ingredient;
        this.kuva = kuva;
        this.time = time;
    }

    public Ingredient ingredient() {
        return this.ingredient;
    }

    public int kuva() {
        return this.kuva;
    }

    public int time() {
        return this.time;
    }

    /** 供工作台按单格物品查询使用。 */
    public boolean matches(ItemStack stack) {
        return !stack.isEmpty() && this.ingredient.test(stack);
    }

    @Override
    public boolean matches(RecipeInput input, Level level) {
        return input.size() > INPUT_SLOT && matches(input.getItem(INPUT_SLOT));
    }

    @Override
    public ItemStack assemble(RecipeInput input, HolderLookup.Provider registries) {
        // 转换产出的是赤毒数值而非物品。
        return ItemStack.EMPTY;
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider registries) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return TccRecipeSerializers.KUVA_CONVERSION.get();
    }

    @Override
    public RecipeType<?> getType() {
        return TccRecipeTypes.KUVA_CONVERSION.get();
    }

    /** 不进配方书。 */
    @Override
    public boolean isSpecial() {
        return true;
    }
}
