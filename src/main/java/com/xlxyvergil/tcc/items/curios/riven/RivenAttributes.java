package com.xlxyvergil.tcc.items.curios.riven;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attribute;

import javax.annotation.Nullable;

/**
 * 1.21.1 属性名解析：原样 → minecraft:generic. → minecraft:player. 三段式。
 */
public final class RivenAttributes {

    private RivenAttributes() {
    }

    @Nullable
    public static Holder<Attribute> resolve(String id) {
        if (id == null || id.isEmpty()) {
            return null;
        }
        Holder<Attribute> direct = lookup(id);
        if (direct != null) {
            return direct;
        }
        if (id.startsWith("minecraft:")) {
            String path = id.substring("minecraft:".length());
            Holder<Attribute> generic = lookup("minecraft:generic." + path);
            if (generic != null) {
                return generic;
            }
            return lookup("minecraft:player." + path);
        }
        return null;
    }

    @Nullable
    private static Holder<Attribute> lookup(String id) {
        ResourceLocation location = ResourceLocation.tryParse(id);
        if (location == null) {
            return null;
        }
        return BuiltInRegistries.ATTRIBUTE.getHolder(location).orElse(null);
    }
}
