package com.xlxyvergil.tcc.items.curios.riven;

import net.minecraft.core.Holder;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

import javax.annotation.Nullable;

/** 属性名解析：原名、generic、player 三段回退。 */
public final class RivenAttributes {

    public static final RivenAttributeDef[] NONE = new RivenAttributeDef[0];

    private RivenAttributes() {
    }

    /**
     * 按属性 id 解析属性。
     *
     * <p>1.21.1 的属性以 {@link Holder} 传递（{@code AttributeInstance} 只接受 Holder），
     * 因此这里直接返回 {@code Holder<Attribute>}，调用方无需再 {@code .value()} 转换。</p>
     */
    @Nullable
    public static Holder<Attribute> resolve(String id) {
        if (id == null || id.isEmpty()) {
            return null;
        }
        String normalized = legacyAlias(id);
        Holder<Attribute> direct = lookup(normalized);
        if (direct != null) {
            return direct;
        }
        if (normalized.startsWith("minecraft:")) {
            String path = normalized.substring("minecraft:".length());
            Holder<Attribute> generic = lookup("minecraft:generic." + path);
            if (generic != null) {
                return generic;
            }
            return lookup("minecraft:player." + path);
        }
        return null;
    }

    /**
     * 旧数据包里的属性 id 别名。
     *
     * <p>1.20.1 时代的数据包写的是 {@code forge:swim_speed} / {@code forge:block_reach} /
     * {@code forge:entity_reach} / {@code forge:step_height_addition}。1.21.1 里其中三个已经是
     * 原版属性（{@code minecraft:player.block_interaction_range}、{@code ...entity_interaction_range}、
     * {@code minecraft:generic.step_height}），只有游泳速度还留在 NeoForge
     * （{@code neoforge:swim_speed}，定义在 {@code NeoForgeMod.SWIM_SPEED}）。全部映射到真实 id，
     * 作者不改数据包也能生效。</p>
     *
     * <p><b>不要再做 {@code neoforge:} → {@code forge:} 的反向改写</b>：1.21.1 没有 {@code forge:}
     * 命名空间的属性，那样只会把正确的 {@code neoforge:swim_speed} 改坏。</p>
     */
    private static String legacyAlias(String id) {
        return switch (id) {
            case "forge:swim_speed" -> "neoforge:swim_speed";
            case "forge:block_reach" -> "minecraft:player.block_interaction_range";
            case "forge:entity_reach" -> "minecraft:player.entity_interaction_range";
            case "forge:step_height_addition" -> "minecraft:generic.step_height";
            default -> id;
        };
    }

    @Nullable
    private static Holder<Attribute> lookup(String id) {
        var location = net.minecraft.resources.ResourceLocation.tryParse(id);
        if (location == null) {
            return null;
        }
        return net.minecraft.core.registries.BuiltInRegistries.ATTRIBUTE.getHolder(location).orElse(null);
    }

    /** 裂罅词条的属性定义；1.21.1 的属性以 Holder 形式传递。 */
    public record RivenAttributeDef(Holder<Attribute> attribute, AttributeModifier.Operation operation) {
    }
}