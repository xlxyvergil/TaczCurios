package com.xlxyvergil.tcc.jei;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.xlxyvergil.tcc.TaczCurios;
import com.xlxyvergil.tcc.evolution.AchievementDefinitions;
import com.xlxyvergil.tcc.registries.TccBlocks;
import com.xlxyvergil.tcc.registries.TccItems;
import com.xlxyvergil.tcc.registries.TccRecipeTypes;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.helpers.IJeiHelpers;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * TaczCurios 的 JEI 集成：展示饰品进化路径（由 A 到 B）与崩坏结晶合成（真我 / 黑渊白花）。
 * JEI 为可选依赖，未安装 JEI 时此插件不会被加载，模组照常运行。
 */
@JeiPlugin
public class TccJeiPlugin implements IModPlugin {
    private static final Logger LOGGER = LoggerFactory.getLogger(TaczCurios.MODID);

    /** 1.21.1 数据包使用 tags/item；同时兼容 1.20.1 的 tags/items。 */
    private static final String[] TRUE_SELF_MATERIAL_PATHS = {
            "data/tcc/tags/item/true_self_materials.json",
            "data/tcc/tags/items/true_self_materials.json"
    };
    private static final String[] HEIYUAN_MATERIAL_PATHS = {
            "data/tcc/tags/item/heiyuan_baihua_materials.json",
            "data/tcc/tags/items/heiyuan_baihua_materials.json"
    };

    @Override
    public ResourceLocation getPluginUid() {
        return ResourceLocation.fromNamespaceAndPath(TaczCurios.MODID, "jei");
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        IJeiHelpers jeiHelpers = registration.getJeiHelpers();
        registration.addRecipeCategories(
                new EvolutionRecipeCategory(jeiHelpers.getGuiHelper()),
                new CollapseCrystalRecipeCategory(jeiHelpers.getGuiHelper()),
                new KuvaConversionRecipeCategory(jeiHelpers.getGuiHelper())
        );
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        registration.addRecipes(EvolutionRecipeCategory.TYPE, getEvolutionRecipes());
        registration.addRecipes(CollapseCrystalRecipeCategory.TYPE, getCollapseRecipes());
        // 赤毒转换表本身已经是原版配方，客户端直接从同步下来的配方表读取。
        if (Minecraft.getInstance().level != null) {
            registration.addRecipes(KuvaConversionRecipeCategory.TYPE,
                    Minecraft.getInstance().level.getRecipeManager()
                            .getAllRecipesFor(TccRecipeTypes.KUVA_CONVERSION.get())
                            .stream()
                            .map(RecipeHolder::value)
                            .toList());
        }
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalyst(new ItemStack(TccItems.COLLAPSE_CRYSTAL), CollapseCrystalRecipeCategory.TYPE);
        // 进化在铁砧上完成，催化剂用铁砧本身
        registration.addRecipeCatalyst(new ItemStack(net.minecraft.world.item.Items.ANVIL), EvolutionRecipeCategory.TYPE);
        // 赤毒转换的催化剂就是裂罅工作台本身
        registration.addRecipeCatalyst(new ItemStack(TccBlocks.RIVEN_WORKBENCH_ITEM), KuvaConversionRecipeCategory.TYPE);
    }

    private List<EvolutionRecipe> getEvolutionRecipes() {
        List<EvolutionRecipe> recipes = new ArrayList<>();
        for (AchievementDefinitions.AchievementDef def : AchievementDefinitions.all()) {
            if (!def.isEnabled() || def.reward() == null || !def.reward().isEvolve()) {
                continue;
            }
            AchievementDefinitions.Reward reward = def.reward();
            addEvolutionIfValid(recipes, reward.item(), reward.to(), def.id());
            if (reward.linkedEvolves() != null) {
                for (AchievementDefinitions.LinkedEvolveRef ref : reward.linkedEvolves()) {
                    addEvolutionIfValid(recipes, ref.item(), ref.to(), def.id());
                }
            }
        }
        return recipes;
    }

    private void addEvolutionIfValid(List<EvolutionRecipe> recipes, String fromId, String toId, String achievementId) {
        if (fromId == null || toId == null) {
            return;
        }
        ResourceLocation fromLocation = ResourceLocation.tryParse(fromId);
        ResourceLocation toLocation = ResourceLocation.tryParse(toId);
        if (fromLocation == null || toLocation == null) {
            return;
        }
        Optional<Item> from = BuiltInRegistries.ITEM.getOptional(fromLocation);
        Optional<Item> to = BuiltInRegistries.ITEM.getOptional(toLocation);
        if (from.isPresent() && to.isPresent()) {
            recipes.add(new EvolutionRecipe(new ItemStack(from.get()), new ItemStack(to.get()), achievementId));
        }
    }

    private List<CollapseCrystalRecipe> getCollapseRecipes() {
        List<CollapseCrystalRecipe> recipes = new ArrayList<>();
        ItemStack crystal = new ItemStack(TccItems.COLLAPSE_CRYSTAL);
        recipes.add(new CollapseCrystalRecipe(crystal,
                readMaterials(TRUE_SELF_MATERIAL_PATHS),
                new ItemStack(TccItems.ZEN_WO)));
        recipes.add(new CollapseCrystalRecipe(crystal.copy(),
                readMaterials(HEIYUAN_MATERIAL_PATHS),
                new ItemStack(TccItems.HEIYUAN_BAIHUA)));
        return recipes;
    }

    /**
     * 直接读取模组自带的 tag JSON，按 id 解析物品。
     * 不走 Registry 的 tag 绑定，避免 JEI 注册配方时客户端 tag 尚未就绪导致列表为空。
     */
    private List<ItemStack> readMaterials(String... resourcePaths) {
        for (String path : resourcePaths) {
            InputStream stream = TccJeiPlugin.class.getResourceAsStream("/" + path);
            if (stream == null) {
                continue;
            }
            try (InputStream input = stream) {
                JsonElement root = JsonParser.parseReader(
                        new InputStreamReader(input, StandardCharsets.UTF_8));
                if (!root.isJsonObject()) {
                    LOGGER.debug("JEI material list {} is not a JSON object", path);
                    continue;
                }
                JsonElement values = root.getAsJsonObject().get("values");
                if (values == null || !values.isJsonArray()) {
                    LOGGER.debug("JEI material list {} has no values array", path);
                    continue;
                }
                List<ItemStack> items = new ArrayList<>();
                for (JsonElement value : values.getAsJsonArray()) {
                    String id = materialId(value);
                    if (id == null || id.startsWith("#")) {
                        LOGGER.debug("Skipping unsupported tag entry {} in {}", value, path);
                        continue;
                    }
                    ResourceLocation location = ResourceLocation.tryParse(id);
                    if (location == null) {
                        LOGGER.debug("Skipping invalid item id {} in {}", id, path);
                        continue;
                    }
                    Optional<Item> item = BuiltInRegistries.ITEM.getOptional(location);
                    if (item.isEmpty()) {
                        LOGGER.debug("Skipping unresolved item id {} in {}", id, path);
                        continue;
                    }
                    items.add(new ItemStack(item.get()));
                }
                if (!items.isEmpty()) {
                    return items;
                }
            } catch (Exception exception) {
                LOGGER.debug("Failed to read JEI material list {}", path, exception);
            }
        }
        return List.of();
    }

    @Nullable
    private static String materialId(JsonElement value) {
        if (value.isJsonPrimitive()) {
            return value.getAsString();
        }
        if (value.isJsonObject()) {
            JsonObject object = value.getAsJsonObject();
            JsonElement id = object.get("id");
            return id == null ? null : id.getAsString();
        }
        return null;
    }
}
