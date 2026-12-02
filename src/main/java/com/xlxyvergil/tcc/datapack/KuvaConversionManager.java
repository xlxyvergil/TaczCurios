package com.xlxyvergil.tcc.datapack;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.xlxyvergil.tcc.TaczCurios;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.tags.TagKey;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.annotation.Nullable;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 赤毒转换表数据包加载器：data/tcc/kuva_conversions/*.json。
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
        JsonObject ingredient = GsonHelper.getAsJsonObject(json, "ingredient");
        Item item = null;
        TagKey<Item> tag = null;
        if (ingredient.has("item")) {
            ResourceLocation id = ResourceLocation.tryParse(GsonHelper.getAsString(ingredient, "item"));
            item = id == null ? null : ForgeRegistries.ITEMS.getValue(id);
            if (item == null) {
                LOGGER.warn("Unknown item in kuva conversion {}", fileId);
                return null;
            }
        } else if (ingredient.has("tag")) {
            ResourceLocation id = ResourceLocation.tryParse(GsonHelper.getAsString(ingredient, "tag"));
            if (id == null) {
                return null;
            }
            tag = TagKey.create(Registries.ITEM, id);
        } else {
            LOGGER.warn("Kuva conversion {} needs ingredient.item or ingredient.tag", fileId);
            return null;
        }
        int count = Math.max(1, GsonHelper.getAsInt(ingredient, "count", 1));
        int result = Math.max(1, GsonHelper.getAsInt(json, "result", 1));
        int time = Math.max(1, GsonHelper.getAsInt(json, "time", 40));
        return new Conversion(fileId, item, tag, count, result, time);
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

    public record Conversion(ResourceLocation id, @Nullable Item item, @Nullable TagKey<Item> tag,
                             int count, int result, int time) {

        public boolean matches(ItemStack stack) {
            if (this.item != null) {
                return stack.is(this.item);
            }
            return this.tag != null && stack.is(this.tag);
        }

        public boolean sameIngredient(Conversion other) {
            if (this.item != null) {
                return this.item == other.item;
            }
            return this.tag != null && this.tag.equals(other.tag);
        }
    }
}
