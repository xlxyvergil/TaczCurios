package com.xlxyvergil.tcc.items.curios.riven;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.RandomSource;
import net.minecraft.util.profiling.ProfilerFiller;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * 词条池数据包加载器：data/tcc/riven_pools/*.json。
 *
 * <p>词条只描述两段「幅度区间」（{@code buff} / {@code debuff}）与一个方向 {@code sign}，
 * 数值的方向在这里不参与计算，交给 {@link RivenGenerator} 按 {@code sign} 折算。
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
        ResourceLocation id = fileId;
        // 文件名就是类型：rifle.json 管步枪，general.json 管通用。
        RivenType fileType = typeFromFileName(fileId.getPath());
        if (fileType == null) {
            throw new IllegalArgumentException("pool " + fileId + " file name does not match any riven type");
        }
        // 各类型之间按这个数字比份量，越大越常见。
        Map<RivenType, Double> weights = new EnumMap<>(RivenType.class);
        weights.put(fileType, GsonHelper.getAsDouble(json, "type_weights", 1.0D));
        List<RivenAffixDef> affixes = new ArrayList<>();
        for (JsonElement element : GsonHelper.getAsJsonArray(json, "affixes")) {
            JsonObject affix = element.getAsJsonObject();
            String affixId = GsonHelper.getAsString(affix, "id");
            String attr = affix.has("attr") ? GsonHelper.getAsString(affix, "attr") : null;
            String compute = GsonHelper.getAsString(affix, "compute", RivenAffixDef.DEFAULT_COMPUTE);
            if (!RivenAffixDef.isValidCompute(compute)) {
                LOGGER.warn("Unknown compute '{}' for affix '{}' in pool {}, falling back to multiply_base",
                        compute, affixId, id);
            }
            compute = RivenAffixDef.normalizeCompute(compute);
            // sign 只描述数值方向：positive 输出 +幅度、negative 输出 -幅度；缺省 positive。
            String sign = GsonHelper.getAsString(affix, "sign", RivenAffixDef.DEFAULT_SIGN);
            if (!RivenAffixDef.isValidSign(sign)) {
                LOGGER.warn("Unknown sign '{}' for affix '{}' in pool {}, falling back to positive",
                        sign, affixId, id);
            }
            sign = RivenAffixDef.normalizeSign(sign);
            // buff 必填：有益段的幅度区间 [弱端, 强端]，非负递增。
            double[] buff = readBand(affix, "buff");
            if (buff == null) {
                LOGGER.warn("Affix '{}' in pool {} has no valid buff band, skipping", affixId, id);
                continue;
            }
            if (!RivenAffixDef.isValidBand(buff[0], buff[1])) {
                LOGGER.warn("Affix '{}' in pool {} has a zero, negative or descending buff band, skipping",
                        affixId, id);
                continue;
            }
            // debuff 必填：直接写成 buff 的负值（有害段的幅度区间）。
            // 符号和书写顺序都不作要求，读取时统一取绝对值再升序还原成 [轻端, 重端]。
            // 缺失即视这条词条无效，整条跳过。
            double[] debuff = readBand(affix, "debuff");
            if (debuff != null) {
                double debuffMin = Math.min(Math.abs(debuff[0]), Math.abs(debuff[1]));
                double debuffMax = Math.max(Math.abs(debuff[0]), Math.abs(debuff[1]));
                debuff = new double[]{debuffMin, debuffMax};
            }
            if (debuff == null || !RivenAffixDef.isValidBand(debuff[0], debuff[1])) {
                LOGGER.warn("Affix '{}' in pool {} has a missing or invalid debuff band, skipping", affixId, id);
                continue;
            }
            // chance 缺省 0.4，<= 0 视为禁用（保留定义，供旧裂罅反算质量）。
            double chance = GsonHelper.getAsDouble(affix, "chance", RivenAffixDef.DEFAULT_CHANCE);
            RivenAffixDef def = new RivenAffixDef(affixId, attr,
                    buff[0], buff[1], debuff[0], debuff[1], chance, compute, sign);
            affixes.add(def);
        }
        if (affixes.isEmpty()) {
            throw new IllegalArgumentException("pool " + id + " has no affixes");
        }
        return new RivenPool(fileId, weights, affixes);
    }

    /**
     * 读一个两元素数字数组（{@code [min, max]}）；缺失、不是数组、元素不足或不是数字时返回 {@code null}。
     */
    @Nullable
    private static double[] readBand(JsonObject json, String key) {
        if (!json.has(key)) {
            return null;
        }
        JsonElement element = json.get(key);
        if (!element.isJsonArray()) {
            return null;
        }
        JsonArray array = element.getAsJsonArray();
        if (array.size() < 2) {
            return null;
        }
        try {
            double min = array.get(0).getAsDouble();
            double max = array.get(1).getAsDouble();
            if (!Double.isFinite(min) || !Double.isFinite(max)) {
                return null;
            }
            return new double[]{min, max};
        } catch (RuntimeException exception) {
            return null;
        }
    }

    /** 文件名 -> 裂罅类型：rifle.json 得 rifle，general.json 得 general。 */
    @Nullable
    private static RivenType typeFromFileName(String fileName) {
        return RivenType.byId(fileName.toLowerCase(Locale.ROOT));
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

    /** 按各池声明的类型抽取一个类型。 */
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
