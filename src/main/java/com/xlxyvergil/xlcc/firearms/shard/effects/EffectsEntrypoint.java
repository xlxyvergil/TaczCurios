package com.xlxyvergil.xlcc.firearms.shard.effects;

import com.tacz.guns.api.item.IGun;
import com.xlxyvergil.xlcc.firearms.EffectsService;
import com.xlxyvergil.xlcc.firearms.shard.cards.CardsEntrypoint;
import com.xlxyvergil.xlcc.firearms.shard.cards.FirearmCardItem;
import com.xlxyvergil.xlvlib.fusion.FusionData;
import com.xlxyvergil.xlvlib.weapon.api.GunFireContext;
import com.xlxyvergil.xlvlib.weapon.api.GunHeadshotContext;
import com.xlxyvergil.xlvlib.weapon.api.GunHurtContext;
import com.xlxyvergil.xlvlib.weapon.api.GunKillContext;
import com.xlxyvergil.xlvlib.weapon.api.InstalledWeaponMod;
import com.xlxyvergil.xlvlib.weapon.api.InstalledWeaponMods;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingEquipmentChangeEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * effects 分片：装备时、击杀时、爆头时、隐身增伤、元素师减益计数增伤、合成充能最后一发。
 * 药水效果由 {@link FirearmBuffs} 在 XLCC 内注册（TAA 为硬依赖），本类负责触发时机、层数/时长计算与施加。
 */
public final class EffectsEntrypoint implements EffectsService {

    private static final Set<String> EQUIP_CARDS = Set.of("twitch", "soft_hands", "reflex_draw");
    private static final Set<String> RELOAD_KILL_CARDS = Set.of("kill_switch", "emergent_aftermath", "secondary_wind");
    private static final Set<String> ELEMENTALIST_CARDS = Set.of("rifle_elementalist", "shotgun_elementalist", "pistol_elementalist");
    private static final double[] KILL_SWITCH_SECONDS = {0.75D, 2.0D, 2.0D, 3.0D};
    private static final double[] SECONDARY_WIND_SECONDS = {1.0D, 2.0D, 3.0D, 4.0D};
    private static final int GALVANIZED_TICKS = 200;
    private static final int GALVANIZED_MAX_STACKS = 2;
    private static final int LAST_BULLET_TTL_TICKS = 200;

    private record PendingLastBullet(long expiresAt, double bonus) {
    }

    private static final Map<Player, PendingLastBullet> LAST_BULLET =
            Collections.synchronizedMap(new WeakHashMap<>());

    private EffectsEntrypoint() {
    }

    /** 由 Xlcc 主类调用：注册 XLCC 枪械状态效果与装备变化监听。 */
    public static void register(IEventBus modBus) {
        FirearmBuffs.EFFECTS.register(modBus);
        MinecraftForge.EVENT_BUS.register(EffectsEntrypoint.class);
    }

    @SubscribeEvent
    public static void onEquipmentChange(LivingEquipmentChangeEvent event) {
        if (event.getSlot() != EquipmentSlot.MAINHAND) {
            return;
        }
        if (!(event.getEntity() instanceof Player player) || player.level().isClientSide) {
            return;
        }
        ItemStack gun = event.getTo();
        if (gun.isEmpty() || IGun.getIGunOrNull(gun) == null) {
            return;
        }
        for (InstalledWeaponMod inst : InstalledWeaponMods.installedOn(gun)) {
            ItemStack modStack = inst.stack();
            if (modStack.getItem() instanceof FirearmCardItem card && EQUIP_CARDS.contains(card.cardId())) {
                FusionData fusion = FusionData.from(modStack);
                double pct = CardsEntrypoint.dynamicValue(card.cardId(), fusion, "equip_percent", 0.10D);
                int durationTicks = Math.max(1, (int) Math.round(
                        CardsEntrypoint.dynamicValue(card.cardId(), fusion, "equip_duration_seconds", 8.0D) * 20.0D));
                int steps = Math.max(1, (int) Math.round(pct / FirearmBuffs.EQUIP_PERCENT_PER_STEP));
                FirearmBuffs.equip(player, durationTicks, steps);
            }
        }
    }

    public static void onGunFire(String id, GunFireContext ctx) {
        if (!"synth_charge".equals(id) || !(ctx.shooter() instanceof Player player) || player.level().isClientSide) {
            return;
        }
        ItemStack gunStack = ctx.gunStack();
        IGun gun = IGun.getIGunOrNull(gunStack);
        if (gun == null || gun.getCurrentAmmoCount(gunStack) != 1) {
            LAST_BULLET.remove(player);
            return;
        }
        int ttl = Math.max(1, (int) Math.round(
                CardsEntrypoint.dynamicValue(id, ctx.fusion(), "last_bullet_ttl_ticks", 200.0D)));
        double bonus = CardsEntrypoint.dynamicValue(id, ctx.fusion(), "last_bullet_bonus", 0.50D);
        LAST_BULLET.put(player, new PendingLastBullet(player.level().getGameTime() + ttl, bonus));
    }

    public static void onGunHeadshot(String id, GunHeadshotContext ctx) {
        Player player = ctx.attacker();
        if (!"deft_tempo".equals(id) || player == null || player.level().isClientSide) {
            return;
        }
        double speed = CardsEntrypoint.dynamicValue(id, ctx.fusion(), "tempo_speed", 0.025D);
        int durationTicks = Math.max(1, (int) Math.round(
                CardsEntrypoint.dynamicValue(id, ctx.fusion(), "tempo_duration_seconds", 1.0D) * 20.0D));
        int steps = Math.max(1, (int) Math.round(speed / FirearmBuffs.MOBILITY_PERCENT_PER_STEP));
        FirearmBuffs.mobility(player, durationTicks, steps);
    }

    public static void onGunKill(String id, GunKillContext ctx) {
        Player player = ctx.attacker();
        if (player == null || player.level().isClientSide) {
            return;
        }
        if (RELOAD_KILL_CARDS.contains(id)) {
            double bonus = CardsEntrypoint.dynamicValue(id, ctx.fusion(), "reload_bonus", 0.125D);
            int ticks = Math.max(1, (int) Math.round(
                    CardsEntrypoint.dynamicValue(id, ctx.fusion(), "reload_duration_seconds", 1.0D) * 20.0D));
            int steps = Math.max(1, (int) Math.round(bonus / FirearmBuffs.RELOAD_PERCENT_PER_STEP));
            FirearmBuffs.reload(player, ticks, steps);
        } else if ("galvanized_acceleration".equals(id)) {
            double bonus = CardsEntrypoint.dynamicValue(id, ctx.fusion(), "acceleration_bonus", 0.027D);
            int durationTicks = Math.max(1, (int) Math.round(
                    CardsEntrypoint.dynamicValue(id, ctx.fusion(), "acceleration_duration_seconds", 10.0D) * 20.0D));
            int maxStacks = Math.max(1, (int) Math.round(
                    CardsEntrypoint.dynamicValue(id, ctx.fusion(), "acceleration_max_stacks", 2.0D)));
            int perStack = Math.max(1, (int) Math.round(bonus / FirearmBuffs.EXPANSION_PERCENT_PER_STEP));
            int existingUnits = FirearmBuffs.stacks(player, FirearmBuffs.EXPANSION);
            int units = existingUnits <= 0 ? perStack : Math.min(perStack * maxStacks, existingUnits + perStack);
            FirearmBuffs.expansion(player, durationTicks, units);
        }
    }

    public static void onGunHurtPre(String id, GunHurtContext ctx) {
        Player player = ctx.attacker();
        if (player == null || ctx.victim() == null || player.level().isClientSide) {
            return;
        }
        if ("spectral_serration".equals(id)) {
            if (player.isInvisible() || player.hasEffect(MobEffects.INVISIBILITY)) {
                ctx.multiplyBaseAmount(1.0D + CardsEntrypoint.dynamicValue(id, ctx.fusion(), "spectral_bonus", 0.30D));
            }
        } else if (ELEMENTALIST_CARDS.contains(id)) {
            long harmful = ctx.victim().getActiveEffects().stream()
                    .filter(instance -> instance.getEffect().getCategory() == MobEffectCategory.HARMFUL)
                    .count();
            if (harmful > 0) {
                double bonus = CardsEntrypoint.dynamicValue(id, ctx.fusion(), "harmful_bonus", 0.15D);
                ctx.multiplyBaseAmount(1.0D + harmful * bonus);
            }
        } else if ("synth_charge".equals(id)) {
            PendingLastBullet pending = LAST_BULLET.get(player);
            if (pending != null && pending.expiresAt() >= player.level().getGameTime()) {
                ctx.multiplyBaseAmount(1.0D + pending.bonus());
                LAST_BULLET.remove(player);
            }
        }
    }
}
