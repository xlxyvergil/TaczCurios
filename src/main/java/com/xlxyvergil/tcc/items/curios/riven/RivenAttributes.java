package com.xlxyvergil.tcc.items.curios.riven;

import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

import javax.annotation.Nullable;

/**
 * 1.20.1 属性名解析：原样 → minecraft:generic. → minecraft:player. 三段式。
 */
public final class RivenAttributes {

    public static final RivenAttributeDef[] NONE = new RivenAttributeDef[0];

    private RivenAttributes() {
    }

    @Nullable
    public static Attribute resolve(String id) {
        if (id == null || id.isEmpty()) {
            return null;
        }
        String normalized = id.startsWith("neoforge:")
                ? "forge:" + id.substring("neoforge:".length())
                : id;
        Attribute direct = lookup(normalized);
        if (direct != null) {
            return direct;
        }
        if (normalized.startsWith("minecraft:")) {
            String path = normalized.substring("minecraft:".length());
            Attribute generic = lookup("minecraft:generic." + path);
            if (generic != null) {
                return generic;
            }
            return lookup("minecraft:player." + path);
        }
        return null;
    }

    @Nullable
    private static Attribute lookup(String id) {
        var location = net.minecraft.resources.ResourceLocation.tryParse(id);
        if (location == null) {
            return null;
        }
        return net.minecraftforge.registries.ForgeRegistries.ATTRIBUTES.getValue(location);
    }

    /** 占位类型，避免外部误用；实际属性统一走 {@link Attribute}。 */
    public record RivenAttributeDef(Attribute attribute, AttributeModifier.Operation operation) {
    }
}
