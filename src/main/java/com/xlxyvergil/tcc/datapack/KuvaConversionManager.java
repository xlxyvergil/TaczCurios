package com.xlxyvergil.tcc.datapack;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.registries.ForgeRegistries;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.annotation.Nullable;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 赤毒转换表数据包加载器：data/tcc/kuva_conversions/*.json。
 *
 * <pre>
 * {
 *   "ingredient": "tcc:rift_silver",
 *   "kuva": 2,
 *   "time": 40
 * }
 * </pre>
 *
 * <p>每次完成一个周期只消耗 1 个材料；转换产物不是物品，而是直接累加到工作台方块实体上的赤毒整数。
 */
public final class KuvaConversionManager extends SimpleJsonResourceReloadListener {

    private static final Logger LOGGER = LoggerFactory.getLogger("tcc-kuva-conversions");
    private static final Gson GSON = new Gson();

    public static final KuvaConversionManager INSTANCE = new KuvaConversionManager();

    private static volatile Map<ResourceLocation, Conversion> conversions = Map.of();

    private KuvaConversionManager() {
        super(GSON, "kuva_conversions");
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> objects, ResourceManager resourceManager,
                         ProfilerFiller profiler) {
        Map<ResourceLocation, Conversion> loaded = new LinkedHashMap<>();
        for (Map.Entry<ResourceLocation, JsonElement> entry : objects.entrySet()) {
            try {
                Conversion conversion = parse(entry.getKey(), entry.getValue().getAsJsonObject());
                if (conversion == null) {
                    continue;
                }
                for (Conversion existing : loaded.values()) {
                    if (existing.sameIngredient(conversion)) {
                        LOGGER.warn("Duplicate kuva conversion for {} in {}, keeping {}", entry.getKey(),
                                existing.id(), existing.id());
                        break;
                    }
                }
                loaded.put(entry.getKey(), conversion);
            } catch (Exception exception) {
                LOGGER.warn("Skipping invalid kuva conversion {}", entry.getKey(), exception);
            }
        }
        conversions = loaded;
    }

    @Nullable
    private static Conversion parse(ResourceLocation fileId, JsonObject json) {
        JsonElement ingredientElement = json.get("ingredient");
        if (ingredientElement == null || !ingredientElement.isJsonPrimitive()
                || !ingredientElement.getAsJsonPrimitive().isString()) {
            LOGGER.warn("Kuva conversion {} needs a plain item id as ingredient", fileId);
            return null;
        }
        ResourceLocation ingredientId = ResourceLocation.tryParse(ingredientElement.getAsString());
        if (ingredientId == null) {
            LOGGER.warn("Kuva conversion {} has an invalid ingredient id", fileId);
            return null;
        }
        Item item = ForgeRegistries.ITEMS.getValue(ingredientId);
        if (item == null || item == Items.AIR) {
            LOGGER.warn("Unknown item {} in kuva conversion {}", ingredientId, fileId);
            return null;
        }
        // 每次转换产出的赤毒数量，必须 > 0。
        int kuva = GsonHelper.getAsInt(json, "kuva", 0);
        if (kuva <= 0) {
            LOGGER.warn("Kuva conversion {} needs a positive kuva value, was {}", fileId, kuva);
            return null;
        }
        int time = Math.max(1, GsonHelper.getAsInt(json, "time", 40));
        return new Conversion(fileId, item, kuva, time);
    }

    @Nullable
    public static Conversion find(ItemStack stack) {
        if (stack.isEmpty()) {
            return null;
        }
        for (ResourceLocation key : conversions.keySet().stream().sorted().toList()) {
            Conversion conversion = conversions.get(key);
            if (conversion.matches(stack)) {
                return conversion;
            }
        }
        return null;
    }

    public static Map<ResourceLocation, Conversion> all() {
        return conversions;
    }

    public record Conversion(ResourceLocation id, Item item, int kuva, int time) {

        public boolean matches(ItemStack stack) {
            return stack.is(this.item);
        }

        public boolean sameIngredient(Conversion other) {
            return this.item == other.item;
        }
    }
}
