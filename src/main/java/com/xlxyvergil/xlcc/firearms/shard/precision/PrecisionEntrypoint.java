package com.xlxyvergil.xlcc.firearms.shard.precision;

import com.tacz.guns.api.event.common.EntityHurtByGunEvent;
import com.tacz.guns.entity.EntityKineticBullet;
import com.xlxyvergil.fusedcritcore.event.CritParametersEvent;
import com.xlxyvergil.xlcc.firearms.PrecisionService;
import com.xlxyvergil.xlcc.firearms.shard.cards.CardsEntrypoint;
import com.xlxyvergil.xlvlib.weapon.api.GunHurtContext;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * precision 分片：敏锐系列的弱点伤害（静态 taa:headshot_multiplier）、
 * 仅爆头生效的暴击率加成（方案 C：当前暴击率 + 基础暴击率 × 敏锐加成）。
 * 多重射击锁定（taa:bullet_count 总乘算 -1 → ×0）由卡牌 JSON 的
 * {@code xlvlib_attribute_modifiers} 数据驱动，随卡牌安装由 XLVLib 挂到武器属性上，不在此处手写。
 */
public final class PrecisionEntrypoint implements PrecisionService {

    private static final Set<String> ACUITY = Set.of("primary_acuity", "pistol_acuity");
    /** 与静态 headshot_multiplier 同源的每级加成：0.318 × (rank + 1)。 */
    private static final double ACUITY_PER_RANK = 0.318D;

    private record PendingHeadshot(long gameTime, double bonus) {
    }

    private static final Map<LivingEntity, PendingHeadshot> PENDING =
            Collections.synchronizedMap(new WeakHashMap<>());

    private PrecisionEntrypoint() {
    }

    public static void register() {
        MinecraftForge.EVENT_BUS.register(PrecisionEntrypoint.class);
    }

    /** 每次枪械命中 Pre 开始时清掉上一发的爆头记录；lib 的 LOWEST 分派随后写回本次记录。 */
    @SubscribeEvent(priority = EventPriority.NORMAL)
    public static void onGunHurtPreStart(EntityHurtByGunEvent.Pre event) {
        if (event.getAttacker() instanceof Player player) {
            PENDING.remove(player);
        }
    }

    public static void onGunHurtPre(String id, GunHurtContext ctx) {
        Player player = ctx.attacker();
        if (!ACUITY.contains(id) || !ctx.headshot() || player == null || player.level().isClientSide) {
            return;
        }
        double bonus = CardsEntrypoint.dynamicValue(id, ctx.fusion(), "primary_crit_bonus", ACUITY_PER_RANK);
        PENDING.put(player, new PendingHeadshot(player.level().getGameTime(), bonus));
    }

    /** 暴击核心前置事件：仅在本次枪械伤害被判定为爆头时，直接往本次暴击率上追加敏锐加成（绝对暴击率，不乘基础值）。 */
    @SubscribeEvent
    public static void onCritParameters(CritParametersEvent event) {
        LivingEntity attacker = event.getAttacker();
        if (attacker == null || !(event.getSource().getDirectEntity() instanceof EntityKineticBullet)) {
            return;
        }
        PendingHeadshot pending = PENDING.get(attacker);
        if (pending == null) {
            return;
        }
        if (pending.gameTime() != attacker.level().getGameTime()) {
            PENDING.remove(attacker);
            return;
        }
        event.setCritChance(event.getCritChance() + pending.bonus());
    }
}
