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
 * 赤毒转换配方：材料每 {@code time} tick 被消耗 1 个，直接产出 {@code kuva} 点赤毒。
 * 产物不是物品（赤毒是方块实体上的内部整数），{@link #assemble} 与 {@link #getResultItem} 一律返回
 * {@link ItemStack#EMPTY}，计时与扣料由工作台读 {@link #kuva()} / {@link #time()} 自行处理。
 * 数据包位置 data/tcc/recipe/kuva_conversion/*.json，字段为 ingredient、kuva、time。
 * 1.21.1 的 {@link Recipe} 不含 id（id 由 {@code RecipeHolder} 承担），此类不保存 id。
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
