package com.xlxyvergil.xlcc.firearms.shard.precision;

import com.tacz.guns.api.event.common.EntityHurtByGunEvent;
import com.tacz.guns.entity.EntityKineticBullet;
import com.xlxyvergil.fusedcritcore.event.CritParametersEvent;
import com.xlxyvergil.xlcc.Xlcc;
import com.xlxyvergil.xlcc.firearms.PrecisionService;
import com.xlxyvergil.xlcc.firearms.shard.cards.CardsEntrypoint;
import com.xlxyvergil.xlvlib.weapon.api.GunHurtContext;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * precision 分片：敏锐系列的弱点伤害（静态 taa:headshot_multiplier）、
 * 仅爆头生效的暴击率加成（方案 C：当前暴击率 + 基础暴击率 × 敏锐加成），
 * 以及安装敏锐时给 taa:bullet_count 挂上的 ADD_MULTIPLIED_TOTAL = -1（总倍率 ×0）修饰符：
 * 其余多重射击属性修饰符无论加多少，都会被这一步乘成 0 而失效。
 */
public final class PrecisionEntrypoint implements PrecisionService {

    private static final Set<String> ACUITY = Set.of("primary_acuity", "pistol_acuity");
    private static final double ACUITY_PER_RANK = 0.318D;
    /** ADD_MULTIPLIED_TOTAL 的乘数为 (1 + amount)：-1 即 ×0，把其余属性修饰符全部清零。 */
    private static final double ZERO_TOTAL_MULTIPLIER = -1.0D;
    private static final ResourceLocation ZERO_TOTAL_ID = ResourceLocation.fromNamespaceAndPath(Xlcc.MODID, "firearms/acuity_bullet_count_zero");

    private record PendingHeadshot(long gameTime, double bonus) {
    }

    private static final Map<LivingEntity, PendingHeadshot> PENDING =
            Collections.synchronizedMap(new WeakHashMap<>());

    private PrecisionEntrypoint() {
    }

    public static void register() {
        NeoForge.EVENT_BUS.register(PrecisionEntrypoint.class);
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

    private static AttributeInstance bulletCount(Player player) {
        Attribute attribute = BuiltInRegistries.ATTRIBUTE.get(ResourceLocation.fromNamespaceAndPath("taa", "bullet_count"));
        if (attribute == null) {
            return null;
        }
        Holder<Attribute> holder = BuiltInRegistries.ATTRIBUTE.wrapAsHolder(attribute);
        return player.getAttributes().hasAttribute(holder) ? player.getAttribute(holder) : null;
    }

    /** 每 tick 末按主手枪械是否安装敏锐，挂上/摘下 taa:bullet_count 的 ×0 总乘修饰符。 */
    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof Player player) || player.level().isClientSide) {
            return;
        }
        AttributeInstance instance = bulletCount(player);
        if (instance == null) {
            return;
        }
        ItemStack gun = player.getMainHandItem();
        boolean active = CardsEntrypoint.installedLevel(gun, "primary_acuity") >= 0
                || CardsEntrypoint.installedLevel(gun, "pistol_acuity") >= 0;
        AttributeModifier ours = instance.getModifier(ZERO_TOTAL_ID);
        if (!active) {
            if (ours != null) {
                instance.removeModifier(ZERO_TOTAL_ID);
            }
            return;
        }
        if (ours == null || ours.operation() != AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
                || ours.amount() != ZERO_TOTAL_MULTIPLIER) {
            if (ours != null) {
                instance.removeModifier(ZERO_TOTAL_ID);
            }
            instance.addTransientModifier(new AttributeModifier(ZERO_TOTAL_ID, ZERO_TOTAL_MULTIPLIER,
                    AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        }
    }
}
