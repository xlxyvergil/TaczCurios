package com.xlxyvergil.tcc.recipe;

import com.xlxyvergil.tcc.registries.TccRecipeSerializers;
import com.xlxyvergil.tcc.registries.TccRecipeTypes;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

/**
 * 赤毒转换配方：材料每 {@code time} tick 被消耗 1 个，直接产出 {@code kuva} 点赤毒。
 *
 * <p>产物不是物品（赤毒是方块实体上的内部整数），所以 {@link #assemble} 与
 * {@link #getResultItem} 一律返回 {@link ItemStack#EMPTY}；工作台的计时与扣料逻辑自己读
 * {@link #kuva()} / {@link #time()}。
 *
 * <p>数据包位置 {@code data/tcc/recipes/kuva_conversion/*.json}，形如：
 * <pre>
 * {
 *   "type": "tcc:kuva_conversion",
 *   "ingredient": { "item": "tcc:rift_silver" },
 *   "kuva": 2,
 *   "time": 40
 * }
 * </pre>
 */
public class KuvaConversionRecipe implements Recipe<Container> {

    /** 工作台读取材料的槽位：输入格的第一个。 */
    public static final int INPUT_SLOT = 0;

    private final ResourceLocation id;
    private final Ingredient ingredient;
    private final int kuva;
    private final int time;

    public KuvaConversionRecipe(ResourceLocation id, Ingredient ingredient, int kuva, int time) {
        this.id = id;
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

    /** 单物品匹配：方块实体与菜单直接拿手上的物品来问，不必构造 {@link Container}。 */
    public boolean matches(ItemStack stack) {
        return !stack.isEmpty() && this.ingredient.test(stack);
    }

    @Override
    public boolean matches(Container container, Level level) {
        return this.matches(container.getItem(INPUT_SLOT));
    }

    /** 没有物品产出：赤毒由方块实体直接累加。 */
    @Override
    public ItemStack assemble(Container container, RegistryAccess registryAccess) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    @Override
    public ItemStack getResultItem(RegistryAccess registryAccess) {
        return ItemStack.EMPTY;
    }

    @Override
    public ResourceLocation getId() {
        return this.id;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return TccRecipeSerializers.KUVA_CONVERSION.get();
    }

    @Override
    public RecipeType<?> getType() {
        return TccRecipeTypes.KUVA_CONVERSION.get();
    }

    /** 不进配方书：转换台不走原版配方书合成。 */
    @Override
    public boolean isSpecial() {
        return true;
    }
}
