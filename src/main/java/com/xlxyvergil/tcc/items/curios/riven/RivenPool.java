package com.xlxyvergil.tcc.items.curios.riven;

import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * 一个数据包词条池（gun.json / general.json）。
 *
 * <p>池级只保留类型权重与词条列表；数值范围下放到每条词条的 {@code range}。
 */
public final class RivenPool {

    private final ResourceLocation id;
    private final Map<RivenType, Double> typeWeights;
    private final List<RivenAffixDef> affixes;

    public RivenPool(ResourceLocation id, Map<RivenType, Double> typeWeights, List<RivenAffixDef> affixes) {
        this.id = id;
        this.typeWeights = new EnumMap<>(RivenType.class);
        this.typeWeights.putAll(typeWeights);
        this.affixes = List.copyOf(affixes);
    }

    public ResourceLocation id() {
        return this.id;
    }

    public List<RivenAffixDef> affixes() {
        return this.affixes;
    }

    public double weightFor(RivenType type) {
        return this.typeWeights.getOrDefault(type, 0.0D);
    }

    public List<RivenType> supportedTypes() {
        List<RivenType> result = new ArrayList<>();
        for (Map.Entry<RivenType, Double> entry : this.typeWeights.entrySet()) {
            if (entry.getValue() > 0.0D) {
                result.add(entry.getKey());
            }
        }
        return result;
    }

    public List<RivenAffixDef> affixesFor(RivenType type) {
        List<RivenAffixDef> result = new ArrayList<>();
        for (RivenAffixDef def : this.affixes) {
            if (def.supports(type)) {
                result.add(def);
            }
        }
        return result;
    }

    public boolean supports(RivenType type) {
        return weightFor(type) > 0.0D && affixesFor(type).size() >= 3;
    }
}
