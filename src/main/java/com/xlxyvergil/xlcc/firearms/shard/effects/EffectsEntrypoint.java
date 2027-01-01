package com.xlxyvergil.xlcc.firearms.shard.effects;

import com.tacz.guns.api.item.IGun;
import com.xlxyvergil.xlcc.firearms.EffectsService;
import com.xlxyvergil.xlcc.firearms.shard.cards.CardsEntrypoint;
import com.xlxyvergil.xlvlib.weapon.api.GunHurtContext;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;

import java.util.Set;

/**
 * effects 分片：只保留无法由固定时长触发 Buff 表达的非药水状态——合成充能最后一发、
 * 隐身/负面效果增伤。药水增益由 {@link FirearmBuffs} 注册，其触发类型、等级与时长全部来自
 * 卡牌 JSON 的 {@code xlvlib_triggered_effects}，由 XLVLib 的 {@code TriggeredEffects} 统一施加
 * （通用主手装备触发 {@code on_equip} 由 XLVLib 分发，枪械爆头/击杀为库内置触发）。
 */
public final class EffectsEntrypoint implements EffectsService {

    private static final Set<String> ELEMENTALIST_CARDS = Set.of("rifle_elementalist", "shotgun_elementalist", "pistol_elementalist");

    private EffectsEntrypoint() {
    }

    /** 由 Xlcc 主类调用：注册 XLCC 枪械状态效果，并在通用设置阶段绑定其属性修饰符模板。 */
    public static void register(IEventBus modBus) {
        FirearmBuffs.EFFECTS.register(modBus);
        modBus.addListener((FMLCommonSetupEvent event) -> event.enqueueWork(FirearmBuffs::bind));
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
            // 弹匣余弹 (0, 2) 即 1 发时生效。
            ItemStack gun = player.getMainHandItem();
            IGun iGun = IGun.getIGunOrNull(gun);
            if (iGun == null) {
                return;
            }
            ResourceLocation gunId = iGun.getGunId(gun);
            if (gunId == null || !gunId.equals(ctx.gunId())) {
                return;
            }
            int ammo = iGun.getCurrentAmmoCount(gun);
            if (ammo <= 0 || ammo >= 2) {
                return;
            }
            double bonus = CardsEntrypoint.dynamicValue(id, ctx.fusion(), "last_bullet_bonus", 0.50D);
            if (bonus > 0.0D) {
                ctx.multiplyBaseAmount(1.0D + bonus);
            }
        }
    }
}
