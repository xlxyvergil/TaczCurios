package com.xlxyvergil.xlcc.firearms.shard.precision;

import com.tacz.guns.api.event.common.EntityHurtByGunEvent;
import com.tacz.guns.entity.EntityKineticBullet;
import com.xlxyvergil.fusedcritcore.event.CritParametersEvent;
import com.xlxyvergil.xlcc.firearms.PrecisionService;
import com.xlxyvergil.xlcc.firearms.shard.cards.CardsEntrypoint;
import com.xlxyvergil.xlvlib.weapon.api.GunHurtContext;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;

/**
 * precision 分片：敏锐系列的弱点伤害（静态 taa:headshot_multiplier）、
 * 仅爆头生效的暴击率加成（方案 C：当前暴击率 + 基础暴击率 × 敏锐加成），
 * 以及安装敏锐时把 taa:bullet_count 属性倍率强制归 1 的外部乘法修饰符。
 */
public final class PrecisionEntrypoint implements PrecisionService {

    private static final Set<String> ACUITY = Set.of("primary_acuity", "pistol_acuity");
    /** 与静态 headshot_multiplier 同源的每级加成：0.318 × (rank + 1)。 */
    private static final double ACUITY_PER_RANK = 0.318D;
    private static final UUID NORMALIZE_UUID = UUID.fromString("c2f08d4e-5b9f-4a8e-9d0a-2f1f8e4c0007");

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
        int rank = Math.max(0, ctx.fusion().level());
        PENDING.put(player, new PendingHeadshot(player.level().getGameTime(), ACUITY_PER_RANK * (rank + 1)));
    }

    /** 暴击核心前置事件：仅在本次枪械伤害被判定为爆头时，往本次暴击率上追加基础值×敏锐加成。 */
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
        event.setCritChance(event.getCritChance() + event.getBaseCritChance() * pending.bonus());
    }

    /** 每 tick 末按当前 taa:bullet_count 实际值重算归 1 所需的 MULTIPLY_TOTAL 修饰符。 */
    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.level().isClientSide) {
            return;
        }
        Player player = event.player;
        Attribute attribute = ForgeRegistries.ATTRIBUTES.getValue(new ResourceLocation("taa", "bullet_count"));
        if (attribute == null) {
            return;
        }
        AttributeInstance instance = player.getAttribute(attribute);
        if (instance == null) {
            return;
        }
        ItemStack gun = player.getMainHandItem();
        boolean active = CardsEntrypoint.installedLevel(gun, "primary_acuity") >= 0
                || CardsEntrypoint.installedLevel(gun, "pistol_acuity") >= 0;
        AttributeModifier ours = instance.getModifier(NORMALIZE_UUID);
        if (!active) {
            if (ours != null) {
                instance.removeModifier(NORMALIZE_UUID);
            }
            return;
        }
        double full = instance.getValue();
        double partial = ours == null ? full : full / (1.0D + ours.getAmount());
        if (!Double.isFinite(partial) || partial <= 1.0E-6D) {
            if (ours != null) {
                instance.removeModifier(NORMALIZE_UUID);
            }
            return;
        }
        double desired = 1.0D / partial - 1.0D;
        if (ours == null || Math.abs(ours.getAmount() - desired) > 1.0E-9D) {
            if (ours != null) {
                instance.removeModifier(NORMALIZE_UUID);
            }
            instance.addTransientModifier(new AttributeModifier(NORMALIZE_UUID,
                    "xlcc.firearms.acuity_normalize", desired, AttributeModifier.Operation.MULTIPLY_TOTAL));
        }
    }
}
