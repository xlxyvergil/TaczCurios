package com.xlxyvergil.tcc.jei;

import com.xlxyvergil.tcc.TaczCurios;
import com.xlxyvergil.tcc.registries.TccItems;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.ClientAdvancements;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

/**
 * 进化路径类别：左槽饰品、+ 位崩坏结晶、箭头指向进化产物，底部三行说明。
 * 宽度由当前语言下最长的一行文字决定，避免中文/英文切换后溢出。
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
    private static final int HEIGHT = 80;

    private static final int COLOR_HINT = 0x404040;
    private static final int COLOR_DONE = 0x1B7A1B;
    private static final int COLOR_NOT_DONE = 0xB81C1C;

    private final IDrawable arrow;
    private final IDrawable icon;
    /** 成就完成状态缓存：仅在当前界面实例变化（即重新打开界面）时清空重算，渲染路径只读 map。 */
    private final Map<String, Boolean> doneCache = new HashMap<>();
    private int cachedScreenId;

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

        int statusY = y + LINE_STEP * 2;
        Component prefix = Component.translatable("jei.tcc.evolution.status");
        boolean done = isDone(recipe.achievementId());
        Component state = Component.translatable(done
                ? "jei.tcc.evolution.done"
                : "jei.tcc.evolution.undone");
        guiGraphics.drawString(font, prefix, TEXT_X, statusY, 0xFFFFFF, false);
        guiGraphics.drawString(font, state, TEXT_X + font.width(prefix), statusY,
                done ? COLOR_DONE : COLOR_NOT_DONE, false);
    }

    private static int measureWidth() {
        Font font = currentFont();
        if (font == null) {
            return 220;
        }
        int line1 = font.width(Component.translatable("jei.tcc.evolution.line1"));
        int line2 = font.width(Component.translatable("jei.tcc.evolution.line2"));
        int prefix = font.width(Component.translatable("jei.tcc.evolution.status"));
        int done = font.width(Component.translatable("jei.tcc.evolution.done"));
        int undone = font.width(Component.translatable("jei.tcc.evolution.undone"));
        int status = prefix + Math.max(done, undone);
        int textWidth = Math.max(line1, Math.max(line2, status));
        return Math.max(MIN_WIDTH, TEXT_X + textWidth + TEXT_X);
    }

    @Nullable
    private static Font currentFont() {
        Minecraft minecraft = Minecraft.getInstance();
        return minecraft == null ? null : minecraft.font;
    }

    /**
     * 渲染路径上的成就状态查询：界面实例未变化时只做一次 map 查找，
     * 重新打开 JEI（或换到另一个界面再回来）时整体重算一次。
     */
    private boolean isDone(String advancementId) {
        if (advancementId == null || advancementId.isEmpty()) {
            return false;
        }
        int screenId = currentScreenId();
        if (screenId != cachedScreenId) {
            cachedScreenId = screenId;
            doneCache.clear();
        }
        return doneCache.computeIfAbsent(advancementId, EvolutionRecipeCategory::isAdvancementDone);
    }

    private static int currentScreenId() {
        Minecraft minecraft = Minecraft.getInstance();
        return minecraft == null || minecraft.screen == null ? 0 : System.identityHashCode(minecraft.screen);
    }

    private static boolean isAdvancementDone(String advancementId) {
        if (advancementId == null || advancementId.isEmpty()) {
            return false;
        }
        try {
            Minecraft minecraft = Minecraft.getInstance();
            if (minecraft == null) {
                return false;
            }
            ClientPacketListener connection = minecraft.getConnection();
            if (connection == null) {
                return false;
            }
            ClientAdvancements advancements = connection.getAdvancements();
            if (advancements == null) {
                return false;
            }
            ResourceLocation id = ResourceLocation.tryParse(advancementId);
            if (id == null) {
                return false;
            }
            Advancement advancement = advancements.getAdvancements().get(id);
            if (advancement == null) {
                return false;
            }
            AdvancementProgress progress = advancements.progress.get(advancement);
            return progress != null && progress.isDone();
        } catch (RuntimeException exception) {
            return false;
        }
    }
}
