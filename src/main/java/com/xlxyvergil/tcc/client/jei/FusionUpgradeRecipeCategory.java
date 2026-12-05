package com.xlxyvergil.tcc.client.jei;

import com.xlxyvergil.tcc.Tcc;
import com.xlxyvergil.tcc.items.materials.FusionVesselItem;
import com.xlxyvergil.tcc.items.variants.TccVariantCurioItem;
import com.xlxyvergil.tcc.recipe.FusionUpgradeRecipe;
import com.xlxyvergil.tcc.registries.TccItems;
import com.xlxyvergil.tcc.util.FusionData;
import com.xlxyvergil.tcc.util.FusionUpgradeUtil;
import com.xlxyvergil.tcclib.variant.VariantStacks;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

import javax.annotation.Nullable;

/**
 * 融合升级类别：饰品 + 融合容器 → 升级后的饰品。
 *
 * <p>升级是 {@link FusionUpgradeRecipe}（CustomRecipe）：能不能升、升几级，全看饰品当前等级/稀有度
 * 与容器 NBT 里的内融核心数量，数据包里只有一条类型声明配方。因此类别拿真实配方实例，槽位用
 * 「tcc_slot 标签里第一个可升级饰品 + 带示例核心数的容器」摆出来，并在底部写明消耗公式。</p>
 *
 * <p>布局：饰品槽 (8,8)、容器槽 (34,8)、箭头 (58,8)、产物槽 (84,8)，底部两行说明从 y=34 开始。</p>
 */
public class FusionUpgradeRecipeCategory implements IRecipeCategory<FusionUpgradeRecipe> {

    /** JEI 配方类型 id：{@code tcc:fusion_upgrade}。 */
    public static final RecipeType<FusionUpgradeRecipe> TYPE =
            RecipeType.create(Tcc.MODID, "fusion_upgrade", FusionUpgradeRecipe.class);

    /** 饰品/容器的公共槽位纵坐标。 */
    private static final int SLOT_Y = 8;
    private static final int CURIO_X = 8;
    private static final int VESSEL_X = 34;
    private static final int ARROW_X = 58;
    private static final int ARROW_Y = 9;
    private static final int OUTPUT_X = 84;

    /** 说明文字：两行，宽度按当前语言实测，避免英文溢出背景。 */
    private static final int TEXT_X = 8;
    private static final int TEXT_Y = 34;
    private static final int LINE_STEP = 11;
    private static final int MIN_WIDTH = 176;
    private static final int HEIGHT = 54;
    private static final int COLOR_HINT = 0x404040;

    private static final String KEY_LINE1 = "jei.tcc.fusion_upgrade.line1";
    private static final String KEY_LINE2 = "jei.tcc.fusion_upgrade.line2";

    /** 示例容器里放的内融核心数（仅用于展示，远小于默认容量 655200）。 */
    private static final int DEMO_VESSEL_CORES = 64;

    /** 可参与融合升级的饰品牌签（与配方匹配逻辑同一个 tag）。 */
    private static final TagKey<Item> TCC_SLOT = TagKey.create(Registries.ITEM,
            ResourceLocation.fromNamespaceAndPath("curios", "tcc_slot"));

    private final IDrawable arrow;
    private final IDrawable icon;

    public FusionUpgradeRecipeCategory(IGuiHelper guiHelper) {
        this.arrow = guiHelper.getRecipeArrow();
        this.icon = guiHelper.createDrawableItemStack(new ItemStack(TccItems.CORE_FUSION.get()));
    }

    @Override
    public RecipeType<FusionUpgradeRecipe> getRecipeType() {
        return TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("jei.tcc.fusion_upgrade");
    }

    @Override
    public int getWidth() {
        return Math.max(MIN_WIDTH, TEXT_X * 2 + widestLine());
    }

    @Override
    public int getHeight() {
        return HEIGHT;
    }

    @Override
    @Nullable
    public IDrawable getIcon() {
        return this.icon;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, FusionUpgradeRecipe recipe, IFocusGroup focuses) {
        ItemStack curio = displayCurio();
        if (!curio.isEmpty()) {
            builder.addInputSlot(CURIO_X, SLOT_Y).addItemStack(curio);
        }
        builder.addInputSlot(VESSEL_X, SLOT_Y).addItemStack(demoVessel());
        ItemStack upgraded = displayUpgraded(curio);
        if (!upgraded.isEmpty()) {
            builder.addOutputSlot(OUTPUT_X, SLOT_Y).addItemStack(upgraded);
        }
    }

    @Override
    public void draw(FusionUpgradeRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics guiGraphics,
                     double mouseX, double mouseY) {
        this.arrow.draw(guiGraphics, ARROW_X, ARROW_Y);
        guiGraphics.drawString(Minecraft.getInstance().font,
                Component.translatable(KEY_LINE1), TEXT_X, TEXT_Y, COLOR_HINT, false);
        guiGraphics.drawString(Minecraft.getInstance().font,
                Component.translatable(KEY_LINE2), TEXT_X, TEXT_Y + LINE_STEP, COLOR_HINT, false);
    }

    /**
     * 取 tcc_slot 标签里第一个「确实可升级」的饰品作为示例；标签未绑定或全不可升级时返回空栈。
     *
     * <p>标签取出来的是<b>裸物品栈</b>（没有变体 NBT），直接摆进槽位会命中
     * {@code tcc:item/invalid_variant} 显示成紫红斜纹，所以这里先补成该宿主的真实变体栈。</p>
     */
    private static ItemStack displayCurio() {
        for (ItemStack candidate : Ingredient.of(TCC_SLOT).getItems()) {
            ItemStack curio = withVariant(candidate);
            if (!curio.isEmpty() && FusionData.from(curio).isUpgradeable()) {
                return curio;
            }
        }
        return ItemStack.EMPTY;
    }

    /**
     * 给标签里的裸物品栈补上变体 NBT：优先用与物品 id 同名的基础变体（{@code tcc:chamber} → {@code chamber}），
     * 没有基础变体时用该宿主的第一个变体。非变体物品原样返回。
     */
    private static ItemStack withVariant(ItemStack candidate) {
        if (!(candidate.getItem() instanceof TccVariantCurioItem item)) {
            return candidate;
        }
        String basePath = BuiltInRegistries.ITEM.getKey(item).getPath();
        ItemStack stack = item.variantIds().contains(basePath)
                ? VariantStacks.of(item, basePath)
                : ItemStack.EMPTY;
        if (!stack.isEmpty()) {
            return stack;
        }
        for (String variantId : item.variantIds()) {
            stack = VariantStacks.of(item, variantId);
            if (!stack.isEmpty()) {
                return stack;
            }
        }
        return ItemStack.EMPTY;
    }

    /**
     * 示例容器：真实融合容器物品 + 写入示例核心数（走真实 NBT 写入，JEI 才会显示耐久条）。
     */
    private static ItemStack demoVessel() {
        ItemStack vessel = new ItemStack(TccItems.FUSION_VESSEL.get());
        FusionVesselItem.setFusionCount(vessel, DEMO_VESSEL_CORES);
        return vessel;
    }

    /**
     * 示例产物：把示例饰品按真实 NBT 写入升 1 级后的等级（不超过该稀有度封顶）。
     */
    private static ItemStack displayUpgraded(ItemStack curio) {
        if (curio.isEmpty()) {
            return ItemStack.EMPTY;
        }
        int maxLevel = FusionData.from(curio).maxLevel();
        if (maxLevel <= 0) {
            return ItemStack.EMPTY;
        }
        ItemStack upgraded = curio.copy();
        upgraded.setCount(1);
        FusionUpgradeUtil.setLevel(upgraded, Math.min(1, maxLevel));
        return upgraded;
    }

    /**
     * 当前语言下两行说明里较宽的一行的像素宽度。
     */
    private static int widestLine() {
        var font = Minecraft.getInstance().font;
        return Math.max(font.width(Component.translatable(KEY_LINE1)),
                font.width(Component.translatable(KEY_LINE2)));
    }
}
