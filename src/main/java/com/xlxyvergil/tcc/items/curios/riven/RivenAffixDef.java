package com.xlxyvergil.tcc.items.curios.riven;

import net.minecraft.world.entity.ai.attributes.AttributeModifier;

import javax.annotation.Nullable;
import java.util.Map;

/**
 * 数据包中的词条定义（可能按武器类型区分属性名）。
 */
public final class RivenAffixDef {

    private final String id;
    private final String attr;
    private final Map<RivenType, String> attrByType;
    private final AttributeModifier.Operation operation;
    private final double cap;
    private final double weight;
    private final boolean lowerBetter;
    private final double anchor;

    public RivenAffixDef(String id, String attr, Map<RivenType, String> attrByType,
                         AttributeModifier.Operation operation, double cap, double weight,
                         boolean lowerBetter, double anchor) {
        this.id = id;
        this.attr = attr;
        this.attrByType = attrByType;
        this.operation = operation;
        this.cap = cap;
        this.weight = weight;
        this.lowerBetter = lowerBetter;
        this.anchor = anchor;
    }

    public String id() {
        return this.id;
    }

    @Nullable
    public String attr() {
        return this.attr;
    }

    public AttributeModifier.Operation operation() {
        return this.operation;
    }

    public double cap() {
        return this.cap;
    }

    public double weight() {
        return this.weight;
    }

    public boolean lowerBetter() {
        return this.lowerBetter;
    }

    public boolean hasAnchor() {
        return !Double.isNaN(this.anchor);
    }

    public double anchor() {
        return this.anchor;
    }

    public boolean supports(RivenType type) {
        if (!this.attrByType.isEmpty()) {
            return this.attrByType.containsKey(type);
        }
        return this.attr != null && !this.attr.isEmpty();
    }

    @Nullable
    public String attrFor(RivenType type) {
        if (!this.attrByType.isEmpty()) {
            String specific = this.attrByType.get(type);
            if (specific != null) {
                return specific;
            }
        }
        return this.attr;
    }
}
