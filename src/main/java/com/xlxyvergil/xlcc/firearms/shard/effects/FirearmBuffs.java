package com.xlxyvergil.xlcc.firearms.shard.effects;

import com.xlxyvergil.xlcc.Xlcc;
import com.xlxyvergil.xlcc.effect.*;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * XLCC 枪械触发增益（隐藏状态效果，属性修饰符驱动）。
 * 由 {@link EffectsEntrypoint#register} 注册到 mod 总线（TAA 为 XLCC 硬依赖）。
 * 放大器按 (amplifier + 1) 放大模板数值：每级步长 = 0.1（后坐力/精准度），0.125（装填），0.025（移动），0.027（镀层）。
 * 触发时机、等级与时长全部由卡牌 JSON 的 {@code xlvlib_triggered_effects} 定义，经 XLVLib 的
 * {@code TriggeredEffects.apply} 直接施加；本类只保留状态效果注册与属性修饰符模板绑定。
 */
public final class FirearmBuffs {

    public static final DeferredRegister<MobEffect> EFFECTS =
            DeferredRegister.create(Registries.MOB_EFFECT, Xlcc.MODID);

    static {
        RankStackEffects.register(EFFECTS);
    }

    /** 装备时（反射拔枪）：后坐力 -10% × 层数，精准度 +10% × 层数（taa:inaccuracy 取反）。 */
    public static final DeferredHolder<MobEffect, MobEffect> EQUIP_REFLEX_DRAW =
            EFFECTS.register("firearm_equip_rush_reflex_draw", () -> new MobEffect(MobEffectCategory.BENEFICIAL, 0x59C7E8) {});
    /** 装备时（柔和手法）：后坐力 -10% × 层数，精准度 +10% × 层数。 */
    public static final DeferredHolder<MobEffect, MobEffect> EQUIP_SOFT_HANDS =
            EFFECTS.register("firearm_equip_rush_soft_hands", () -> new MobEffect(MobEffectCategory.BENEFICIAL, 0x59C7E8) {});
    /** 装备时（抽搐）：后坐力 -10% × 层数，精准度 +10% × 层数。 */
    public static final DeferredHolder<MobEffect, MobEffect> EQUIP_TWITCH =
            EFFECTS.register("firearm_equip_rush_twitch", () -> new MobEffect(MobEffectCategory.BENEFICIAL, 0x59C7E8) {});
    /** 击杀时（紧急后果）：装填时间属性按 -12.5% × 层数缩短。 */
    public static final DeferredHolder<MobEffect, MobEffect> RELOAD_EMERGENT_AFTERMATH =
            EFFECTS.register("firearm_reload_rush_emergent_aftermath", () -> new MobEffect(MobEffectCategory.BENEFICIAL, 0xE8C569) {});
    /** 击杀时（击杀开关）：装填时间属性按 -12.5% × 层数缩短。 */
    public static final DeferredHolder<MobEffect, MobEffect> RELOAD_KILL_SWITCH =
            EFFECTS.register("firearm_reload_rush_kill_switch", () -> new MobEffect(MobEffectCategory.BENEFICIAL, 0xE8C569) {});
    /** 击杀时（次级风）：装填时间属性按 -12.5% × 层数缩短。 */
    public static final DeferredHolder<MobEffect, MobEffect> RELOAD_SECONDARY_WIND =
            EFFECTS.register("firearm_reload_rush_secondary_wind", () -> new MobEffect(MobEffectCategory.BENEFICIAL, 0xE8C569) {});
    /** 爆头后：玩家移动速度 +2.5% × 层数。 */
    public static final DeferredHolder<MobEffect, MobEffect> MOBILITY =
            EFFECTS.register("firearm_deft_tempo", () -> new MobEffect(MobEffectCategory.BENEFICIAL, 0x8EE8A1) {});
    /** 击杀时：投射物速度与有效射程 +2.7% × 层数。 */
    public static final DeferredHolder<MobEffect, MobEffect> EXPANSION =
            EFFECTS.register("firearm_galvanized_acceleration", () -> new MobEffect(MobEffectCategory.BENEFICIAL, 0xC6A8FF) {});

    // 从 xlvlib 迁入的枪械属性型状态效果（随 XLCC 效果统一注册）

    // 从 xlvlib 迁入的枪械暴击类状态效果（随 XLCC 效果统一注册）
    public static final DeferredHolder<MobEffect, MobEffect> ARGON_SCOPE =
            EFFECTS.register("argon_scope", ArgonScopeEffect::new);
    public static final DeferredHolder<MobEffect, MobEffect> FRAGMENT_SHOT =
            EFFECTS.register("fragment_shot", FragmentShotEffect::new);
    public static final DeferredHolder<MobEffect, MobEffect> GILDED_ARGON_SCOPE =
            EFFECTS.register("gilded_argon_scope", GildedArgonScopeEffect::new);
    public static final DeferredHolder<MobEffect, MobEffect> SHARP_AMMO =
            EFFECTS.register("sharp_ammo", SharpAmmoEffect::new);
    public static final DeferredHolder<MobEffect, MobEffect> SHARP_BULLET =
            EFFECTS.register("sharp_bullet", SharpBulletEffect::new);
    public static final DeferredHolder<MobEffect, MobEffect> GILDED_HYDRAULIC_CROSSHAIR =
            EFFECTS.register("gilded_hydraulic_crosshair", GildedHydraulicCrosshairEffect::new);
    public static final DeferredHolder<MobEffect, MobEffect> HYDRAULIC_CROSSHAIR =
            EFFECTS.register("hydraulic_crosshair", HydraulicCrosshairEffect::new);
    public static final DeferredHolder<MobEffect, MobEffect> LASER_SCOPE =
            EFFECTS.register("laser_scope", LaserScopeEffect::new);

    public static final double EQUIP_PERCENT_PER_STEP = 0.10D;
    public static final double RELOAD_PERCENT_PER_STEP = 0.125D;
    public static final double MOBILITY_PERCENT_PER_STEP = 0.025D;
    public static final double EXPANSION_PERCENT_PER_STEP = 0.027D;

    private static boolean bound;

    private FirearmBuffs() {
    }

    private static Holder<Attribute> attr(String path) {
        return attr("taa", path);
    }

    private static Holder<Attribute> attr(String namespace, String path) {
        Attribute attribute = BuiltInRegistries.ATTRIBUTE.get(ResourceLocation.fromNamespaceAndPath(namespace, path));
        return attribute == null ? null : BuiltInRegistries.ATTRIBUTE.wrapAsHolder(attribute);
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(Xlcc.MODID, path);
    }

    /** 所有需要的 TAA 属性已就绪才绑定；否则下次触发再试。 */
    public static synchronized boolean bind() {
        if (bound) {
            return true;
        }
        Holder<Attribute> recoil = attr("recoil");
        Holder<Attribute> inaccuracy = attr("inaccuracy");
        Holder<Attribute> reload = attr("reload_time");
        Holder<Attribute> ammoSpeed = attr("ammo_speed");
        Holder<Attribute> range = attr("effective_range");
        Holder<Attribute> bulletCount = attr("bullet_count");
        Holder<Attribute> critChance = attr("fusedcritical", "crit_chance");
        Holder<Attribute> critDamage = attr("fusedcritical", "crit_damage");
        Holder<Attribute> moveSpeed = Attributes.MOVEMENT_SPEED;
        if (recoil == null || inaccuracy == null || reload == null || ammoSpeed == null || range == null
                || bulletCount == null || critChance == null || critDamage == null) {
            return false;
        }
        ARGON_SCOPE.get().addAttributeModifier(critChance, id("argon_scope"),
                ArgonScopeEffect.DEFAULT_VALUE_PER_LEVEL, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        GILDED_ARGON_SCOPE.get().addAttributeModifier(critChance, id("gilded_argon_scope"),
                GildedArgonScopeEffect.DEFAULT_VALUE_PER_LEVEL, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        GILDED_HYDRAULIC_CROSSHAIR.get().addAttributeModifier(critChance, id("gilded_hydraulic_crosshair"),
                GildedHydraulicCrosshairEffect.DEFAULT_VALUE_PER_LEVEL, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        HYDRAULIC_CROSSHAIR.get().addAttributeModifier(critChance, id("hydraulic_crosshair"),
                HydraulicCrosshairEffect.DEFAULT_VALUE_PER_LEVEL, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        LASER_SCOPE.get().addAttributeModifier(critChance, id("laser_scope"),
                LaserScopeEffect.DEFAULT_VALUE_PER_LEVEL, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        FRAGMENT_SHOT.get().addAttributeModifier(critDamage, id("fragment_shot"),
                FragmentShotEffect.DEFAULT_VALUE_PER_LEVEL, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        SHARP_AMMO.get().addAttributeModifier(critDamage, id("sharp_ammo"),
                SharpAmmoEffect.DEFAULT_VALUE_PER_LEVEL, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        SHARP_BULLET.get().addAttributeModifier(critDamage, id("sharp_bullet"),
                SharpBulletEffect.DEFAULT_VALUE_PER_LEVEL, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        for (DeferredHolder<MobEffect, MobEffect> effect : java.util.List.of(EQUIP_REFLEX_DRAW, EQUIP_SOFT_HANDS, EQUIP_TWITCH)) {
            String path = effect.getId().getPath();
            effect.get().addAttributeModifier(recoil, id(path + "_recoil"),
                    -EQUIP_PERCENT_PER_STEP, AttributeModifier.Operation.ADD_VALUE);
            effect.get().addAttributeModifier(inaccuracy, id(path + "_inaccuracy"),
                    -EQUIP_PERCENT_PER_STEP, AttributeModifier.Operation.ADD_VALUE);
        }
        for (DeferredHolder<MobEffect, MobEffect> effect : java.util.List.of(RELOAD_EMERGENT_AFTERMATH, RELOAD_KILL_SWITCH, RELOAD_SECONDARY_WIND)) {
            effect.get().addAttributeModifier(reload, id(effect.getId().getPath() + "_reload"),
                    -RELOAD_PERCENT_PER_STEP, AttributeModifier.Operation.ADD_VALUE);
        }
        MOBILITY.get().addAttributeModifier(moveSpeed, id("firearm_deft_tempo"), 0.025D, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        EXPANSION.get().addAttributeModifier(ammoSpeed, id("firearm_galvanized_speed"), 0.027D, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        EXPANSION.get().addAttributeModifier(range, id("firearm_galvanized_range"), 0.027D, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        if (!RankStackEffects.bind()) {
            return false;
        }
        bound = true;
        return true;
    }
}
