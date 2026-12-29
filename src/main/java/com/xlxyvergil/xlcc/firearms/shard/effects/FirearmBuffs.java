package com.xlxyvergil.xlcc.firearms.shard.effects;

import com.xlxyvergil.xlcc.Xlcc;
import com.xlxyvergil.xlcc.effect.*;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * XLCC 枪械触发增益（隐藏状态效果，属性修饰符驱动）。
 * 由 {@link EffectsEntrypoint#register} 注册到 mod 总线（TAA 为 XLCC 硬依赖）。
 * 放大器按 (amplifier + 1) 放大模板数值：每级步长 = 0.1（后坐力/精准度），0.125（装填），0.025（移动），0.027（镀层）。
 */
public final class FirearmBuffs {

    public static final DeferredRegister<MobEffect> EFFECTS =
            DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, Xlcc.MODID);

    /** 装备时：后坐力 -10% × 层数，精准度 +10% × 层数（taa:inaccuracy 取反）。 */
    public static final RegistryObject<MobEffect> EQUIP =
            EFFECTS.register("firearm_equip_rush", () -> new MobEffect(MobEffectCategory.BENEFICIAL, 0x59C7E8) {});
    /** 击杀时：装填时间属性按 -12.5% × 层数缩短。 */
    public static final RegistryObject<MobEffect> RELOAD =
            EFFECTS.register("firearm_reload_rush", () -> new MobEffect(MobEffectCategory.BENEFICIAL, 0xE8C569) {});
    /** 爆头后：玩家移动速度 +2.5% × 层数。 */
    public static final RegistryObject<MobEffect> MOBILITY =
            EFFECTS.register("firearm_deft_tempo", () -> new MobEffect(MobEffectCategory.BENEFICIAL, 0x8EE8A1) {});
    /** 击杀时：投射物速度与有效射程 +2.7% × 层数，最多 2 层。 */
    public static final RegistryObject<MobEffect> EXPANSION =
            EFFECTS.register("firearm_galvanized_acceleration", () -> new MobEffect(MobEffectCategory.BENEFICIAL, 0xC6A8FF) {});

    // 从 xlvlib 迁入的枪械属性型状态效果（随 XLCC 效果统一注册）
    public static final RegistryObject<MobEffect> GILDED_SPLIT_CHAMBER =
            EFFECTS.register("gilded_split_chamber", GildedSplitChamberEffect::new);
    public static final RegistryObject<MobEffect> GILDED_INFERNAL_CHAMBER =
            EFFECTS.register("gilded_infernal_chamber", GildedInfernalChamberEffect::new);
    public static final RegistryObject<MobEffect> GILDED_BULLET_SPREAD =
            EFFECTS.register("gilded_bullet_spread", GildedBulletSpreadEffect::new);

    // 从 xlvlib 迁入的枪械暴击类状态效果（随 XLCC 效果统一注册）
    public static final RegistryObject<MobEffect> ARGON_SCOPE =
            EFFECTS.register("argon_scope", ArgonScopeEffect::new);
    public static final RegistryObject<MobEffect> FRAGMENT_SHOT =
            EFFECTS.register("fragment_shot", FragmentShotEffect::new);
    public static final RegistryObject<MobEffect> GILDED_ARGON_SCOPE =
            EFFECTS.register("gilded_argon_scope", GildedArgonScopeEffect::new);
    public static final RegistryObject<MobEffect> GILDED_ARGON_SCOPE_KILL =
            EFFECTS.register("gilded_argon_scope_kill", GildedArgonScopeKillEffect::new);
    public static final RegistryObject<MobEffect> SHARP_AMMO =
            EFFECTS.register("sharp_ammo", SharpAmmoEffect::new);
    public static final RegistryObject<MobEffect> SHARP_BULLET =
            EFFECTS.register("sharp_bullet", SharpBulletEffect::new);
    public static final RegistryObject<MobEffect> GILDED_HYDRAULIC_CROSSHAIR =
            EFFECTS.register("gilded_hydraulic_crosshair", GildedHydraulicCrosshairEffect::new);
    public static final RegistryObject<MobEffect> GILDED_HYDRAULIC_CROSSHAIR_KILL =
            EFFECTS.register("gilded_hydraulic_crosshair_kill", GildedHydraulicCrosshairKillEffect::new);
    public static final RegistryObject<MobEffect> HYDRAULIC_CROSSHAIR =
            EFFECTS.register("hydraulic_crosshair", HydraulicCrosshairEffect::new);
    public static final RegistryObject<MobEffect> LASER_SCOPE =
            EFFECTS.register("laser_scope", LaserScopeEffect::new);

    public static final int MAX_EQUIP_STEPS = 20;
    public static final int MAX_RELOAD_STEPS = 20;
    public static final int MAX_MOBILITY_STEPS = 20;
    public static final double EQUIP_PERCENT_PER_STEP = 0.10D;
    public static final double RELOAD_PERCENT_PER_STEP = 0.125D;
    public static final double MOBILITY_PERCENT_PER_STEP = 0.025D;
    public static final double EXPANSION_PERCENT_PER_STEP = 0.027D;

    private static final String UUID_EQUIP_RECOIL = "c2f08d4e-5b9f-4a8e-9d0a-2f1f8e4c0001";
    private static final String UUID_EQUIP_INACCURACY = "c2f08d4e-5b9f-4a8e-9d0a-2f1f8e4c0002";
    private static final String UUID_RELOAD = "c2f08d4e-5b9f-4a8e-9d0a-2f1f8e4c0003";
    private static final String UUID_MOBILITY = "c2f08d4e-5b9f-4a8e-9d0a-2f1f8e4c0004";
    private static final String UUID_EXPANSION_SPEED = "c2f08d4e-5b9f-4a8e-9d0a-2f1f8e4c0005";
    private static final String UUID_EXPANSION_RANGE = "c2f08d4e-5b9f-4a8e-9d0a-2f1f8e4c0006";

    private static boolean bound;

    private FirearmBuffs() {
    }

    private static Attribute attr(String path) {
        return ForgeRegistries.ATTRIBUTES.getValue(new net.minecraft.resources.ResourceLocation("taa", path));
    }

    private static Attribute critAttr(String path) {
        return ForgeRegistries.ATTRIBUTES.getValue(new net.minecraft.resources.ResourceLocation("fusedcritical", path));
    }

    /** 所有需要的 TAA 属性已就绪才绑定；否则下次触发再试。 */
    public static boolean bind() {
        if (bound) {
            return true;
        }
        Attribute recoil = attr("recoil");
        Attribute inaccuracy = attr("inaccuracy");
        Attribute reload = attr("reload_time");
        Attribute ammoSpeed = attr("ammo_speed");
        Attribute range = attr("effective_range");
        Attribute bulletCount = attr("bullet_count");
        Attribute critChance = critAttr("crit_chance");
        Attribute critDamage = critAttr("crit_damage");
        Attribute moveSpeed = net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED;
        if (recoil == null || inaccuracy == null || reload == null || ammoSpeed == null || range == null
                || bulletCount == null || critChance == null || critDamage == null || moveSpeed == null) {
            return false;
        }
        ARGON_SCOPE.get().addAttributeModifier(critChance, ArgonScopeEffect.MODIFIER_UUID,
                ArgonScopeEffect.DEFAULT_VALUE_PER_LEVEL, AttributeModifier.Operation.MULTIPLY_BASE);
        GILDED_ARGON_SCOPE.get().addAttributeModifier(critChance, GildedArgonScopeEffect.MODIFIER_UUID,
                GildedArgonScopeEffect.DEFAULT_VALUE_PER_LEVEL, AttributeModifier.Operation.MULTIPLY_BASE);
        GILDED_ARGON_SCOPE_KILL.get().addAttributeModifier(critChance, GildedArgonScopeKillEffect.MODIFIER_UUID,
                GildedArgonScopeKillEffect.DEFAULT_VALUE_PER_LEVEL, AttributeModifier.Operation.MULTIPLY_BASE);
        GILDED_HYDRAULIC_CROSSHAIR.get().addAttributeModifier(critChance, GildedHydraulicCrosshairEffect.MODIFIER_UUID,
                GildedHydraulicCrosshairEffect.DEFAULT_VALUE_PER_LEVEL, AttributeModifier.Operation.MULTIPLY_BASE);
        GILDED_HYDRAULIC_CROSSHAIR_KILL.get().addAttributeModifier(critChance, GildedHydraulicCrosshairKillEffect.MODIFIER_UUID,
                GildedHydraulicCrosshairKillEffect.DEFAULT_VALUE_PER_LEVEL, AttributeModifier.Operation.MULTIPLY_BASE);
        HYDRAULIC_CROSSHAIR.get().addAttributeModifier(critChance, HydraulicCrosshairEffect.MODIFIER_UUID,
                HydraulicCrosshairEffect.DEFAULT_VALUE_PER_LEVEL, AttributeModifier.Operation.MULTIPLY_BASE);
        LASER_SCOPE.get().addAttributeModifier(critChance, LaserScopeEffect.MODIFIER_UUID,
                LaserScopeEffect.DEFAULT_VALUE_PER_LEVEL, AttributeModifier.Operation.MULTIPLY_BASE);
        FRAGMENT_SHOT.get().addAttributeModifier(critDamage, FragmentShotEffect.MODIFIER_UUID,
                FragmentShotEffect.DEFAULT_VALUE_PER_LEVEL, AttributeModifier.Operation.MULTIPLY_BASE);
        SHARP_AMMO.get().addAttributeModifier(critDamage, SharpAmmoEffect.MODIFIER_UUID,
                SharpAmmoEffect.DEFAULT_VALUE_PER_LEVEL, AttributeModifier.Operation.MULTIPLY_BASE);
        SHARP_BULLET.get().addAttributeModifier(critDamage, SharpBulletEffect.MODIFIER_UUID,
                SharpBulletEffect.DEFAULT_VALUE_PER_LEVEL, AttributeModifier.Operation.MULTIPLY_BASE);
        GILDED_SPLIT_CHAMBER.get().addAttributeModifier(bulletCount, GildedSplitChamberEffect.MODIFIER_UUID,
                GildedSplitChamberEffect.DEFAULT_VALUE_PER_LEVEL, AttributeModifier.Operation.MULTIPLY_BASE);
        GILDED_INFERNAL_CHAMBER.get().addAttributeModifier(bulletCount, GildedInfernalChamberEffect.MODIFIER_UUID,
                GildedInfernalChamberEffect.DEFAULT_VALUE_PER_LEVEL, AttributeModifier.Operation.MULTIPLY_BASE);
        GILDED_BULLET_SPREAD.get().addAttributeModifier(bulletCount, GildedBulletSpreadEffect.MODIFIER_UUID,
                GildedBulletSpreadEffect.DEFAULT_VALUE_PER_LEVEL, AttributeModifier.Operation.MULTIPLY_BASE);
        EQUIP.get().addAttributeModifier(recoil, UUID_EQUIP_RECOIL, -EQUIP_PERCENT_PER_STEP, AttributeModifier.Operation.ADDITION);
        EQUIP.get().addAttributeModifier(inaccuracy, UUID_EQUIP_INACCURACY, -EQUIP_PERCENT_PER_STEP, AttributeModifier.Operation.ADDITION);
        RELOAD.get().addAttributeModifier(reload, UUID_RELOAD, -RELOAD_PERCENT_PER_STEP, AttributeModifier.Operation.ADDITION);
        MOBILITY.get().addAttributeModifier(moveSpeed, UUID_MOBILITY, MOBILITY_PERCENT_PER_STEP, AttributeModifier.Operation.MULTIPLY_BASE);
        EXPANSION.get().addAttributeModifier(ammoSpeed, UUID_EXPANSION_SPEED, EXPANSION_PERCENT_PER_STEP, AttributeModifier.Operation.MULTIPLY_BASE);
        EXPANSION.get().addAttributeModifier(range, UUID_EXPANSION_RANGE, EXPANSION_PERCENT_PER_STEP, AttributeModifier.Operation.MULTIPLY_BASE);
        bound = true;
        return true;
    }

    private static void put(Player player, RegistryObject<MobEffect> holder, int durationTicks, int amplifier) {
        MobEffect effect = holder.get();
        MobEffectInstance old = player.getEffect(effect);
        int duration = old == null ? durationTicks : Math.max(old.getDuration(), durationTicks);
        int amp = old == null ? amplifier : Math.max(old.getAmplifier(), amplifier);
        player.addEffect(new MobEffectInstance(effect, Math.max(1, duration), Math.max(0, amp), false, false, true));
    }

    /** 装备时：允许与身上已有装备增益叠加，每层 10%，上限 20 层；持续时间刷新为最长剩余。 */
    public static void equip(Player player, int durationTicks, int steps) {
        if (!bind()) {
            return;
        }
        MobEffect effect = EQUIP.get();
        MobEffectInstance old = player.getEffect(effect);
        int total = steps + (old == null ? 0 : old.getAmplifier() + 1);
        put(player, EQUIP, Math.max(1, durationTicks), Math.min(MAX_EQUIP_STEPS, total) - 1);
    }

    /** 击杀时：按最高层数刷新，不无限叠层。 */
    public static void reload(Player player, int durationTicks, int steps) {
        if (!bind()) {
            return;
        }
        put(player, RELOAD, durationTicks, Math.min(MAX_RELOAD_STEPS, steps) - 1);
    }

    /** 爆头后：移动速度增益。 */
    public static void mobility(Player player, int durationTicks, int steps) {
        if (!bind()) {
            return;
        }
        put(player, MOBILITY, durationTicks, Math.min(MAX_MOBILITY_STEPS, steps) - 1);
    }

    /** 镀层致死加速击杀层：units = (rank + 1) × 层数（1..22）。 */
    public static void expansion(Player player, int durationTicks, int units) {
        if (!bind()) {
            return;
        }
        put(player, EXPANSION, durationTicks, Math.max(1, units) - 1);
    }

    /** 读取当前增益层数（未生效返回 0）。 */
    public static int stacks(Player player, RegistryObject<MobEffect> holder) {
        MobEffectInstance old = player.getEffect(holder.get());
        return old == null ? 0 : old.getAmplifier() + 1;
    }
}
