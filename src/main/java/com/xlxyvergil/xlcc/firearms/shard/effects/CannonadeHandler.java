package com.xlxyvergil.xlcc.firearms.shard.effects;

import com.tacz.guns.api.event.common.EntityHurtByGunEvent;
import com.tacz.guns.api.event.common.GunFirePostEvent;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.api.item.gun.FireMode;
import com.xlxyvergil.xlcc.firearms.shard.cards.CardsEntrypoint;
import com.xlxyvergil.xlvlib.fusion.FusionData;
import com.xlxyvergil.xlvlib.variant.plain.ItemVariantDefinition;
import com.xlxyvergil.xlvlib.weapon.api.InstalledWeaponMod;
import com.xlxyvergil.xlvlib.weapon.api.InstalledWeaponMods;
import com.xlxyvergil.xlvlib.weapon.api.WeaponModItem;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * 半自动炮轰系列（Semi-Rifle / Semi-Pistol / Semi-Shotgun Cannonade）的事件式伤害增幅。
 *
 * <p>安装只要求枪械可用扳机集合含 SEMI；伤害不走属性修饰符：
 * 在 {@link GunFirePostEvent}（开火成功后）检查当前扳机是否为 SEMI、武器上是否装有炮轰卡，
 * 按该卡当前融合等级的数值（变体 JSON {@code xlvlib_dynamic_values.cannonade_damage}）记录本发倍率；
 * 该发子弹命中时在 {@link EntityHurtByGunEvent.Pre} 乘算基础伤害。非 SEMI 扳机开火不增幅；
 * 每次击发都会先清掉玩家上一次的待结算记录。</p>
 */
public final class CannonadeHandler {

    public static final String VALUE_KEY = "cannonade_damage";
    private static final Set<String> CARDS = Set.of(
            "semi_rifle_cannonade", "semi_pistol_cannonade", "semi_shotgun_cannonade");
    /** 一次击发的待结算记录最长有效期（tick）。 */
    private static final long MAX_FLIGHT_TICKS = 200L;

    private record PendingShot(ResourceLocation gunId, long gameTime, double multiplier) {
    }

    private static final Map<Player, PendingShot> LAST_SHOT = Collections.synchronizedMap(new WeakHashMap<>());

    private CannonadeHandler() {
    }

    public static void register() {
        MinecraftForge.EVENT_BUS.register(CannonadeHandler.class);
    }

    @SubscribeEvent
    public static void onGunFirePost(GunFirePostEvent event) {
        LivingEntity shooter = event.getShooter();
        if (!(shooter instanceof Player player) || player.level().isClientSide) {
            return;
        }
        // 无论本次是否增幅，都先作废玩家上一发的记录，以最新一发为准。
        LAST_SHOT.remove(player);
        ItemStack gun = event.getGunItemStack();
        IGun iGun = IGun.getIGunOrNull(gun);
        if (iGun == null || iGun.getFireMode(gun) != FireMode.SEMI) {
            return;
        }
        double boost = 0.0D;
        for (InstalledWeaponMod installed : InstalledWeaponMods.installedOn(gun)) {
            ItemStack modStack = installed.stack();
            ItemVariantDefinition definition = WeaponModItem.definitionOf(modStack);
            if (definition == null || !CARDS.contains(definition.id().getPath())) {
                continue;
            }
            double value = CardsEntrypoint.dynamicValue(definition.id().getPath(), FusionData.from(modStack),
                    VALUE_KEY, 0.0D);
            if (value > 0.0D) {
                boost += value;
            }
        }
        if (boost <= 0.0D) {
            return;
        }
        ResourceLocation gunId = iGun.getGunId(gun);
        if (gunId == null) {
            return;
        }
        LAST_SHOT.put(player, new PendingShot(gunId, player.level().getGameTime(), 1.0D + boost));
    }

    @SubscribeEvent
    public static void onGunHurtPre(EntityHurtByGunEvent.Pre event) {
        if (event.getLogicalSide().isClient()) {
            return;
        }
        if (!(event.getAttacker() instanceof Player player)) {
            return;
        }
        PendingShot shot = LAST_SHOT.get(player);
        if (shot == null) {
            return;
        }
        if (event.getGunId() == null || !event.getGunId().equals(shot.gunId())) {
            return;
        }
        if (player.level().getGameTime() - shot.gameTime() > MAX_FLIGHT_TICKS) {
            LAST_SHOT.remove(player);
            return;
        }
        event.setBaseAmount((float) (event.getBaseAmount() * shot.multiplier()));
    }
}
