package com.xlxyvergil.tcc.jei;

import com.xlxyvergil.tcc.TaczCurios;
import com.xlxyvergil.tcc.evolution.AchievementDefinitions;
import com.xlxyvergil.tcc.registries.TccItems;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * 进化路径类别：左槽饰品、+ 位崩坏结晶、箭头指向进化产物，底部三行说明。
 * 第三行只显示成就名称（不判定是否达成）：浅灰文字、深灰 0x404040，和其他两行同色。
 * 宽度由当前语言下最长的一行文字决定（含最长的「成就：xxx」），超长成就名在类别宽度内截断补 …。
 */
public class EvolutionRecipeCategory implements IRecipeCategory<EvolutionRecipe> {
    public static final RecipeType<EvolutionRecipe> TYPE =
            RecipeType.create(TaczCurios.MODID, "evolution", EvolutionRecipe.class);

    private static final int SLOT_Y = 16;
    private static final int INPUT_X = 6;
    private static final int PLUS_X = 24;
    private static final int CRYSTAL_X = 40;
    private static final int ARROW_X = 62;
    private static final int OUTPUT_X = 88;

    private static final int TEXT_X = 6;
    private static final int TEXT_Y = 44;
    private static final int LINE_STEP = 11;
    private static final int MIN_WIDTH = 108;
    /** 类别宽度上限：超长成就名截断而不是让类别整体变宽。 */
    private static final int MAX_WIDTH = 240;
    private static final int HEIGHT = 80;

    private static final int COLOR_HINT = 0x404040;

    private static final String ELLIPSIS = "…";

    /** 宽度缓存：仅语言或成就定义数量变化时重算，避免渲染路径每帧遍历全部成就。 */
    private static int cachedWidth = -1;
    private static int cachedKey;

    private final IDrawable arrow;
    private final IDrawable icon;

    public EvolutionRecipeCategory(IGuiHelper guiHelper) {
        this.arrow = guiHelper.getRecipeArrow();
        this.icon = guiHelper.createDrawableItemStack(new ItemStack(net.minecraft.world.item.Items.ANVIL));
    }

    @Override
    public RecipeType<EvolutionRecipe> getRecipeType() {
        return TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("jei.tcc.category.evolution");
    }

    @Override
    public int getWidth() {
        return measureWidth();
    }

    @Override
    public int getHeight() {
        return HEIGHT;
    }

    @Override
    @Nullable
    public IDrawable getIcon() {
        return icon;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, EvolutionRecipe recipe, IFocusGroup focuses) {
        builder.addInputSlot(INPUT_X, SLOT_Y).addItemStack(recipe.from());
        builder.addInputSlot(CRYSTAL_X, SLOT_Y).addItemStack(new ItemStack(TccItems.COLLAPSE_CRYSTAL));
        builder.addOutputSlot(OUTPUT_X, SLOT_Y).addItemStack(recipe.to());
    }

    @Override
    public void draw(EvolutionRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics guiGraphics,
                     double mouseX, double mouseY) {
        this.arrow.draw(guiGraphics, ARROW_X, SLOT_Y);

        Font font = currentFont();
        if (font == null) {
            return;
        }

        guiGraphics.drawString(font, "+", PLUS_X, SLOT_Y + 4, COLOR_HINT, false);

        int y = TEXT_Y;
        guiGraphics.drawString(font, Component.translatable("jei.tcc.evolution.line1"),
                TEXT_X, y, COLOR_HINT, false);
        guiGraphics.drawString(font, Component.translatable("jei.tcc.evolution.line2"),
                TEXT_X, y + LINE_STEP, COLOR_HINT, false);

        String achievementId = recipe.achievementId();
        if (achievementId != null && !achievementId.isEmpty()) {
            String text = fitText(font, achievementLine(achievementId), MAX_WIDTH - TEXT_X * 2);
            guiGraphics.drawString(font, text, TEXT_X, y + LINE_STEP * 2, COLOR_HINT, false);
        }
    }

    /** 「成就：<advancement.title>」整行文本。 */
    private static String achievementLine(String achievementId) {
        return Component.translatable("jei.tcc.evolution.achievement")
                .append(Component.translatable(achievementKey(achievementId)))
                .getString();
    }

    private static String achievementKey(String achievementId) {
        return "advancement." + achievementId.replace(':', '.').replace('/', '.') + ".title";
    }

    /** 超出类别宽度的文本按字符截断并补 …，避免文字压到类别背景之外的深色空白上。 */
    private static String fitText(Font font, String text, int maxWidth) {
        if (font.width(text) <= maxWidth) {
            return text;
        }
        int budget = maxWidth - font.width(ELLIPSIS);
        if (budget <= 0) {
            return ELLIPSIS;
        }
        StringBuilder builder = new StringBuilder();
        int width = 0;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            int charWidth = font.width(String.valueOf(c));
            if (width + charWidth > budget) {
                break;
            }
            builder.append(c);
            width += charWidth;
        }
        return builder + ELLIPSIS;
    }

    private static int measureWidth() {
        Font font = currentFont();
        if (font == null) {
            return 220;
        }
        int key = System.identityHashCode(Language.getInstance()) * 31 + AchievementDefinitions.count();
        if (cachedWidth > 0 && key == cachedKey) {
            return cachedWidth;
        }
        int textWidth = Math.max(
                font.width(Component.translatable("jei.tcc.evolution.line1")),
                font.width(Component.translatable("jei.tcc.evolution.line2")));
        textWidth = Math.max(textWidth, widestAchievementLine(font));
        int width = Math.max(MIN_WIDTH, Math.min(MAX_WIDTH, TEXT_X + textWidth + TEXT_X));
        cachedWidth = width;
        cachedKey = key;
        return width;
    }

    /** 遍历所有进化类成就，取「成就：<名称>」里最宽的一行。 */
    private static int widestAchievementLine(Font font) {
        int widest = 0;
        for (AchievementDefinitions.AchievementDef def : AchievementDefinitions.all()) {
            if (!def.isEnabled() || def.reward() == null || !def.reward().isEvolve()) {
                continue;
            }
            widest = Math.max(widest, font.width(achievementLine(def.id())));
        }
        return widest;
    }

    @Nullable
    private static Font currentFont() {
        Minecraft minecraft = Minecraft.getInstance();
        return minecraft == null ? null : minecraft.font;
    }
}
