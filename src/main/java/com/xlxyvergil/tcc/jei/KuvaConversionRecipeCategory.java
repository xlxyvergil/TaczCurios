package com.xlxyvergil.tcc.jei;

import com.xlxyvergil.tcc.TaczCurios;
import com.xlxyvergil.tcc.recipe.KuvaConversionRecipe;
import com.xlxyvergil.tcc.registries.TccBlocks;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/**
 * 赤毒转换类别：一页展示一条转换 —— 左侧输入槽（一个材料）、中间箭头、
 * 右侧 {@code +<kuva>}（每次产出的赤毒数）与 {@code <time>t}（每周期 tick 数）。
 * 转换没有物品产出，因此不画输出槽。
 */
public class KuvaConversionRecipeCategory extends AbstractRecipeCategory<KuvaConversionRecipe> {

    public static final RecipeType<KuvaConversionRecipe> TYPE =
            RecipeType.create(TaczCurios.MODID, "kuva_conversion", KuvaConversionRecipe.class);

    public static final int WIDTH = 96;
    public static final int HEIGHT = 44;

    /** 输入槽位置（16x16）。 */
    private static final int INPUT_X = 8;
    private static final int INPUT_Y = 14;
    /** 箭头位置：紧贴输入槽右侧，垂直居中。 */
    private static final int ARROW_X = 30;
    private static final int ARROW_Y = 15;
    /** 文本列：箭头右侧，赤毒数在上、周期 tick 数在下。 */
    private static final int TEXT_X = 56;
    private static final int KUVA_TEXT_Y = 11;
    private static final int TIME_TEXT_Y = 27;

    public KuvaConversionRecipeCategory(IGuiHelper guiHelper) {
        super(TYPE,
                Component.translatable("jei.tcc.kuva_conversion"),
                guiHelper.createDrawableItemStack(new ItemStack(TccBlocks.RIVEN_WORKBENCH_ITEM)),
                WIDTH,
                HEIGHT);
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, KuvaConversionRecipe recipe, IFocusGroup focuses) {
        // 输入槽只放一个材料（标签 / 数组由 JEI 自动展开成可翻页的多个候选）。
        builder.addInputSlot(INPUT_X, INPUT_Y).addIngredients(recipe.ingredient());
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder builder, KuvaConversionRecipe recipe, IFocusGroup focuses) {
        builder.addRecipeArrow().setPosition(ARROW_X, ARROW_Y);
        // 数值文本：不走语言文件。
        builder.addText(Component.literal("+" + recipe.kuva()), TEXT_X, KUVA_TEXT_Y);
        builder.addText(Component.literal(recipe.time() + "t"), TEXT_X, TIME_TEXT_Y);
    }
}
