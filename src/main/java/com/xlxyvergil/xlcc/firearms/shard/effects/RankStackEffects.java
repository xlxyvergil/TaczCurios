package com.xlxyvergil.xlcc.firearms.shard.effects;

import com.xlxyvergil.xlcc.Xlcc;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 叠层卡牌的等级专用原生状态效果：每个卡牌等级注册一个独立效果，属性模板直接携带该等级的每层数值。
 * 同一份 {@link #RANKS} 同时驱动注册、属性模板绑定与 tooltip 数值查询，数值只在此处定义一次。
 */
public final class RankStackEffects {
    public static final List<String> FAMILIES = List.of("gilded_argon_scope_kill", "gilded_hydraulic_crosshair_kill",
            "gilded_split_chamber", "gilded_infernal_chamber", "gilded_bullet_spread");

    public static final int MAX_RANK = 10;

    private record Rank(String path, String attributePath, int color, double perLayer) {
    }

    private static final List<Rank> RANKS = buildRanks();
    private static final Map<String, Double> PER_LAYER = indexPerLayer();
    private static final Map<String, DeferredHolder<MobEffect, MobEffect>> REGISTERED = new LinkedHashMap<>();
    private static boolean bound;

    private RankStackEffects() {
    }

    private static List<Rank> buildRanks() {
        List<Rank> ranks = new ArrayList<>();
        for (String family : FAMILIES) {
            boolean crit = "gilded_argon_scope_kill".equals(family) || "gilded_hydraulic_crosshair_kill".equals(family);
            String attributePath = crit ? "crit_chance" : "bullet_count";
            double step = crit ? 0.033D : 0.025D;
            int color = crit ? ("gilded_argon_scope_kill".equals(family) ? 0xFFBB44 : 0xFFCC44) : 0x44AAFF;
            for (int rank = 0; rank <= MAX_RANK; rank++) {
                ranks.add(new Rank(family + "_r" + rank, attributePath, color, step * (rank + 1)));
            }
        }
        return List.copyOf(ranks);
    }

    private static Map<String, Double> indexPerLayer() {
        Map<String, Double> values = new LinkedHashMap<>();
        for (Rank rank : RANKS) {
            values.put(Xlcc.MODID + ":" + rank.path(), rank.perLayer());
        }
        return Map.copyOf(values);
    }

    /** Register effect paths <family>_r<rank> under this content mod's namespace. */
    public static void register(DeferredRegister<MobEffect> effects) {
        for (Rank rank : RANKS) {
            DeferredHolder<MobEffect, MobEffect> registered = effects.register(rank.path(),
                    () -> new MobEffect(MobEffectCategory.BENEFICIAL, rank.color()) {});
            REGISTERED.put(rank.path(), registered);
        }
    }

    /** Per-layer attribute amount of a registered rank effect ID, or null when unknown. */
    public static Double perLayerValue(String effectId) {
        return effectId == null ? null : PER_LAYER.get(effectId);
    }

    /** Bind each registered effect's native per-layer attribute template at common setup. */
    public static synchronized boolean bind() {
        if (bound) {
            return true;
        }
        Holder<Attribute> bulletCount = attr("taa", "bullet_count");
        Holder<Attribute> critChance = attr("fusedcritical", "crit_chance");
        if (bulletCount == null || critChance == null) {
            return false;
        }
        for (Rank rank : RANKS) {
            DeferredHolder<MobEffect, MobEffect> effect = REGISTERED.get(rank.path());
            if (effect == null) {
                return false;
            }
            Holder<Attribute> attribute = "bullet_count".equals(rank.attributePath()) ? bulletCount : critChance;
            effect.get().addAttributeModifier(attribute,
                    ResourceLocation.fromNamespaceAndPath(Xlcc.MODID, rank.path()), rank.perLayer(),
                    AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        }
        bound = true;
        return true;
    }

    private static Holder<Attribute> attr(String namespace, String path) {
        Attribute attribute = BuiltInRegistries.ATTRIBUTE.get(ResourceLocation.fromNamespaceAndPath(namespace, path));
        return attribute == null ? null : BuiltInRegistries.ATTRIBUTE.wrapAsHolder(attribute);
    }
}
