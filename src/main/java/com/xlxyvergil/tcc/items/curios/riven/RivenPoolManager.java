package com.xlxyvergil.tcc.items.curios.riven;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.xlxyvergil.tcc.TaczCurios;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.RandomSource;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 词条池数据包加载器：data/tcc/riven_pools/*.json。
 */
public final class RivenPoolManager extends SimpleJsonResourceReloadListener {

    private static final Logger LOGGER = LoggerFactory.getLogger("tcc-riven-pools");
    private static final Gson GSON = new Gson();
    private static final String DIRECTORY = "riven_pools";

    public static final RivenPoolManager INSTANCE = new RivenPoolManager();

    private static volatile Map<ResourceLocation, RivenPool> pools = Map.of();

    private RivenPoolManager() {
        super(GSON, DIRECTORY);
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> objects, ResourceManager resourceManager,
                         ProfilerFiller profiler) {
        Map<ResourceLocation, RivenPool> loaded = new LinkedHashMap<>();
        for (Map.Entry<ResourceLocation, JsonElement> entry : objects.entrySet()) {
            try {
                RivenPool pool = parse(entry.getKey(), entry.getValue().getAsJsonObject());
                loaded.put(entry.getKey(), pool);
            } catch (Exception exception) {
                LOGGER.warn("Skipping invalid riven pool {}", entry.getKey(), exception);
            }
        }
        pools = loaded;
    }

    private static RivenPool parse(ResourceLocation fileId, JsonObject json) {
        String poolName = GsonHelper.getAsString(json, "pool", fileId.getPath());
        ResourceLocation id = fileId;

        double rangeMin = -10.0D;
        double rangeMax = 10.0D;
        if (json.has("value_range")) {
            var range = GsonHelper.getAsJsonArray(json, "value_range");
            if (range.size() >= 2) {
                rangeMin = range.get(0).getAsDouble();
                rangeMax = range.get(1).getAsDouble();
            }
        }
        double valueScale = GsonHelper.getAsDouble(json, "value_scale", 1.0D);

        Map<RivenType, Double> weights = new EnumMap<>(RivenType.class);
        if (json.has("type_weights")) {
            for (Map.Entry<String, JsonElement> entry : json.getAsJsonObject("type_weights").entrySet()) {
                RivenType type = RivenType.byId(entry.getKey());
                if (type == null) {
                    LOGGER.warn("Unknown riven type '{}' in pool {}", entry.getKey(), id);
                    continue;
                }
                weights.put(type, entry.getValue().getAsDouble());
            }
        }
        if (weights.isEmpty()) {
            throw new IllegalArgumentException("pool " + id + " has no type_weights");
        }

        List<RivenAffixDef> affixes = new ArrayList<>();
        for (JsonElement element : GsonHelper.getAsJsonArray(json, "affixes")) {
            JsonObject affix = element.getAsJsonObject();
            String affixId = GsonHelper.getAsString(affix, "id");
            String attr = affix.has("attr") ? GsonHelper.getAsString(affix, "attr") : null;
            Map<RivenType, String> attrByType = new EnumMap<>(RivenType.class);
            if (affix.has("attr_by_type")) {
                for (Map.Entry<String, JsonElement> entry : affix.getAsJsonObject("attr_by_type").entrySet()) {
                    RivenType type = RivenType.byId(entry.getKey());
                    if (type != null) {
                        attrByType.put(type, entry.getValue().getAsString());
                    }
                }
            }
            String opName = GsonHelper.getAsString(affix, "op", "addition");
            AttributeModifier.Operation operation = switch (opName) {
                case "multiply_base" -> AttributeModifier.Operation.ADD_MULTIPLIED_BASE;
                case "multiply_total" -> AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL;
                default -> AttributeModifier.Operation.ADD_VALUE;
            };
            double cap = GsonHelper.getAsDouble(affix, "cap", -1.0D);
            double weight = GsonHelper.getAsDouble(affix, "weight", 1.0D);
            boolean lowerBetter = GsonHelper.getAsBoolean(affix, "lower_better", false);
            double anchor = affix.has("anchor") ? affix.get("anchor").getAsDouble() : Double.NaN;
            affixes.add(new RivenAffixDef(affixId, attr, attrByType, operation, cap, weight, lowerBetter, anchor));
        }
        if (affixes.isEmpty()) {
            throw new IllegalArgumentException("pool " + id + " has no affixes");
        }
        return new RivenPool(ResourceLocation.fromNamespaceAndPath(id.getNamespace(), poolName), rangeMin, rangeMax,
                valueScale, weights, affixes);
    }

    @Nullable
    public static RivenPool poolFor(RivenType type) {
        for (RivenPool pool : pools.values()) {
            if (pool.supports(type)) {
                return pool;
            }
        }
        return null;
    }

    public static List<RivenPool> all() {
        return new ArrayList<>(pools.values());
    }

    @Nullable
    public static RivenPool byId(ResourceLocation id) {
        return pools.get(id);
    }

    /** 按各池 type_weights 抽取一个类型。 */
    @Nullable
    public static RivenType rollType(RandomSource random) {
        List<RivenType> types = new ArrayList<>();
        List<Double> weights = new ArrayList<>();
        double total = 0.0D;
        for (RivenType type : RivenType.values()) {
            RivenPool pool = poolFor(type);
            if (pool == null) {
                continue;
            }
            double weight = pool.weightFor(type);
            if (weight <= 0.0D) {
                continue;
            }
            types.add(type);
            weights.add(weight);
            total += weight;
        }
        if (types.isEmpty()) {
            return null;
        }
        double roll = random.nextDouble() * total;
        for (int i = 0; i < types.size(); i++) {
            roll -= weights.get(i);
            if (roll <= 0.0D) {
                return types.get(i);
            }
        }
        return types.get(types.size() - 1);
    }

    /** 仅供数据包/测试注入。 */
    public static void setPools(Map<ResourceLocation, RivenPool> newPools) {
        pools = Map.copyOf(newPools);
    }
}
