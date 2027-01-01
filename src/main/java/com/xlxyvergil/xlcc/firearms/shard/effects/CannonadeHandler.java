package com.xlxyvergil.xlcc.firearms.shard.effects;

import com.tacz.guns.api.event.common.EntityHurtByGunEvent;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.api.item.gun.FireMode;
import com.xlxyvergil.xlcc.Xlcc;
import com.xlxyvergil.xlcc.firearms.shard.cards.CardsEntrypoint;
import com.xlxyvergil.xlvlib.fusion.FusionData;
import com.xlxyvergil.xlvlib.variant.plain.ItemVariantDefinition;
import com.xlxyvergil.xlvlib.weapon.api.InstalledWeaponMod;
import com.xlxyvergil.xlvlib.weapon.api.InstalledWeaponMods;
import com.xlxyvergil.xlvlib.weapon.api.WeaponModItem;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.Set;

/**
 * 半自动炮轰系列（Semi-Rifle / Semi-Pistol / Semi-Shotgun Cannonade）的事件式伤害增幅。
 *
 * <p>安装只要求枪械可用扳机集合含 SEMI；伤害不走属性修饰符。命中结算前
 * （{@link EntityHurtByGunEvent.Pre}，此时尚未对实体造成伤害，可直接改 baseAmount）
 * 当场检查：攻击者主手是本次命中的枪、当前扳机为 SEMI、枪上装有炮轰卡，
 * 再按该卡当前融合等级的数值（变体 JSON {@code xlvlib_dynamic_values.cannonade_damage}）
 * 直接乘算基础伤害。非 SEMI 扳机不增幅；不需要记录/回溯开火状态。</p>
 */
public final class CannonadeHandler {

    public static final String VALUE_KEY = "cannonade_damage";
    private static final Set<String> CARDS = Set.of(
            "semi_rifle_cannonade", "semi_pistol_cannonade", "semi_shotgun_cannonade");

    private CannonadeHandler() {
    }

    public static void register() {
        MinecraftForge.EVENT_BUS.register(CannonadeHandler.class);
    }

    @SubscribeEvent
    public static void onGunHurtPre(EntityHurtByGunEvent.Pre event) {
        if (event.getLogicalSide().isClient()) {
            return;
        }
        if (!(event.getAttacker() instanceof Player player)) {
            return;
        }
        ItemStack gun = player.getMainHandItem();
        IGun iGun = IGun.getIGunOrNull(gun);
        if (iGun == null) {
            return;
        }
        ResourceLocation gunId = iGun.getGunId(gun);
        if (gunId == null || !gunId.equals(event.getGunId())) {
            return;
        }
        if (iGun.getFireMode(gun) != FireMode.SEMI) {
            return;
        }
        double boost = 0.0D;
        for (InstalledWeaponMod installed : InstalledWeaponMods.installedOn(gun)) {
            ItemStack modStack = installed.stack();
            ItemVariantDefinition definition = WeaponModItem.definitionOf(modStack);
            if (definition == null) {
                continue;
            }
            String cardId = Xlcc.barePath(definition.id());
            if (!CARDS.contains(cardId)) {
                continue;
            }
            double value = CardsEntrypoint.dynamicValue(cardId, FusionData.from(modStack),
                    VALUE_KEY, 0.0D);
            if (value > 0.0D) {
                boost += value;
            }
        }
        if (boost <= 0.0D) {
            return;
        }
        event.setBaseAmount((float) (event.getBaseAmount() * (1.0D + boost)));
    }
}
