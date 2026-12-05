package com.xlxyvergil.tcc.client.jei;

import com.xlxyvergil.tcc.Tcc;
import com.xlxyvergil.tcc.recipe.FusionUpgradeRecipe;
import com.xlxyvergil.tcc.recipe.FusionVesselCombineRecipe;
import com.xlxyvergil.tcc.registries.TccBlocks;
import com.xlxyvergil.tcc.registries.TccItems;
import com.xlxyvergil.tcc.registries.TccRecipeTypes;
import com.xlxyvergil.tcclib.client.VariantSubtypeInterpreter;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.ISubtypeRegistration;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.ArrayList;
import java.util.List;

/**
 * tcc 自己的 JEI 插件。
 *
 * <p>只注册属于 tcc 的三类展示：赤毒转换、融合升级、融合容器合并。崩坏结晶合成与饰品进化路径
 * 归 xlvergilbaubles，本模组不再注册（旧工程里的那两个类别类留在旧工程）。</p>
 *
 * <p>融合升级与融合容器合并都是 {@link net.minecraft.world.item.crafting.CustomRecipe}：
 * 输入组合由物品 NBT 与槽位内容动态决定，数据包里只有一条「类型声明」配方，无法穷举成具体配方。
 * 因此这里把数据包加载出来的那一条真实配方实例交给 JEI，类别内部再用真实物品/NBT 摆出示例槽位。</p>
 */
@JeiPlugin
public final class TccJeiPlugin implements IModPlugin {

    /**
     * JEI 插件 UID，必须全局唯一。
     */
    @Override
    public ResourceLocation getPluginUid() {
        return ResourceLocation.fromNamespaceAndPath(Tcc.MODID, "jei");
    }

    /**
     * 给 58 个宿主物品挂上共用库的变体解释器。
     *
     * <p><b>为什么必须注册：</b>JEI 的物品列表按 uid 去重，而 uid 默认只由「物品 + 子类型」组成
     * （{@code StackHelper.getUidForStack}）；不注册解释器时子类型恒空，58 个宿主的 88 个变体栈
     * 会被折叠成 58 条，且同一变体换了附魔又会被当成另一条。共用库的
     * {@link VariantSubtypeInterpreter} 把子类型收敛成变体 id，无变体 NBT 的栈统一返回
     * {@code NONE}（与基础变体共条）。</p>
     *
     * <p>裂罅比较特殊：{@code tcc:riven} 没有同名基础变体，8 份定义全是类型变体，
     * 它的子类型键就是 {@code riven_pistol} 一类的变体 id，解释器照样适用。</p>
     */
    @Override
    public void registerItemSubtypes(ISubtypeRegistration registration) {
        for (DeferredHolder<Item, Item> host : TccItems.ordered()) {
            VariantSubtypeInterpreter.register(registration, host.get());
        }
    }

    /**
     * 注册三个类别；GUI 辅助器由 JEI 注入，类别的图标/箭头都从它创建。
     */
    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        IGuiHelper guiHelper = registration.getJeiHelpers().getGuiHelper();
        registration.addRecipeCategories(
                new KuvaConversionRecipeCategory(guiHelper),
                new FusionUpgradeRecipeCategory(guiHelper),
                new FusionVesselCombineRecipeCategory(guiHelper));
    }

    /**
     * 从服务端同步下来的配方管理器里取真实配方实例；世界尚未建立时直接跳过。
     */
    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        Level level = Minecraft.getInstance().level;
        if (level == null) {
            return;
        }
        RecipeManager recipeManager = level.getRecipeManager();

        // 赤毒转换：独立的 RecipeType，直接取全部。
        // 1.21.1 的 getAllRecipesFor 返回 RecipeHolder 列表，JEI 只接受配方实例本身。
        registration.addRecipes(KuvaConversionRecipeCategory.TYPE,
                recipeManager.getAllRecipesFor(TccRecipeTypes.KUVA_CONVERSION.get()).stream()
                        .map(net.minecraft.world.item.crafting.RecipeHolder::value)
                        .toList());

        // 融合升级 / 融合容器合并：CustomRecipe 走合成配方类型，需按实例类型过滤。
        registration.addRecipes(FusionUpgradeRecipeCategory.TYPE, fusionUpgrades(recipeManager));
        registration.addRecipes(FusionVesselCombineRecipeCategory.TYPE, vesselCombines(recipeManager));
    }

    /**
     * 催化剂：赤毒转换在工作台做，融合两类在工作台做。
     */
    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalyst(new ItemStack(TccBlocks.RIVEN_WORKBENCH_ITEM.get()),
                KuvaConversionRecipeCategory.TYPE);
        registration.addRecipeCatalyst(new ItemStack(Items.CRAFTING_TABLE),
                FusionUpgradeRecipeCategory.TYPE);
        registration.addRecipeCatalyst(new ItemStack(Items.CRAFTING_TABLE),
                FusionVesselCombineRecipeCategory.TYPE);
    }

    /**
     * 从合成配方里筛出融合升级实例（数据包 data/tcc/recipes/fusion_upgrade.json）。
     */
    private static List<FusionUpgradeRecipe> fusionUpgrades(RecipeManager recipeManager) {
        List<FusionUpgradeRecipe> recipes = new ArrayList<>();
        for (net.minecraft.world.item.crafting.RecipeHolder<CraftingRecipe> holder
                : recipeManager.getAllRecipesFor(RecipeType.CRAFTING)) {
            if (holder.value() instanceof FusionUpgradeRecipe upgrade) {
                recipes.add(upgrade);
            }
        }
        return recipes;
    }

    /**
     * 从合成配方里筛出融合容器合并实例（数据包 data/tcc/recipes/fusion_vessel_combine.json）。
     */
    private static List<FusionVesselCombineRecipe> vesselCombines(RecipeManager recipeManager) {
        List<FusionVesselCombineRecipe> recipes = new ArrayList<>();
        for (net.minecraft.world.item.crafting.RecipeHolder<CraftingRecipe> holder
                : recipeManager.getAllRecipesFor(RecipeType.CRAFTING)) {
            if (holder.value() instanceof FusionVesselCombineRecipe combine) {
                recipes.add(combine);
            }
        }
        return recipes;
    }
}
