
package com.xlxyvergil.tcc.items.curios.tcc;
import net.neoforged.fml.common.EventBusSubscriber;

import com.xlxyvergil.tcc.config.TccConfig;
import com.xlxyvergil.tcc.items.variants.TccVariantCurioItem;
import com.xlxyvergil.tcclib.compat.maid.MaidCompat;
import com.xlxyvergil.tcclib.util.CurioSearchHelper;
import com.xlxyvergil.tcclib.variant.VariantDefinition;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.bus.api.SubscribeEvent;

import javax.annotation.Nullable;
import java.util.Comparator;
import java.util.List;

/**
 * 宿主物品 {@code kikaku_ichijin}：合并掉 1 个变体。
 *
 * <p>变体（id / 稀有度 / 枪型限制）：</p>
 * <ul>
 *   <li>{@code kikaku_ichijin} / tcclib:rift_legacy / NONE（不设枪型限制，由基类返回 null）</li>
 * </ul>
 *
 * <p><b>本宿主不声明任何实体属性</b>（旧实现的 {@code declareModifiers} / {@code removeModifiers}
 * 都是空方法），效果全部来自<b>命中事件</b>：攻击者的这一击按「祭品最大生命 ×
 * {@code kikaku_ichijin.healthMultiplier}」倍乘，然后祭品死亡、受害者周围方块（按配置）被摧毁。
 * 事件处理器随之搬到这里，沿用旧实现的结构，只把 {@code @EventBusSubscriber} 换成在
 * {@code TccEvents} 里显式注册（新工程禁止双注册路径，见 {@code event/TccEvents} 的类注释）。</p>
 *
 * <p>祭品选取沿用旧规则：攻击者是女仆 → 最近的玩家（没有则自己）；攻击者是玩家 → 最近的女仆，
 * 没有女仆则最近的玩家，都没有则自己。女仆判定与显示名走 tcclib 的 {@link MaidCompat}
 * （女仆模组缺失时全部退化为「不认作女仆」）。</p>
 */
public class KikakuIchijin extends TccVariantCurioItem {

    public KikakuIchijin(Item.Properties properties) {
        super(properties, "kikaku_ichijin");
    }

    @Override
    protected void appendVariantTooltip(ItemStack stack, @Nullable Level level,
                                        List<Component> tooltip, TooltipFlag flag, VariantDefinition definition) {
        tooltip.add(Component.literal(""));

        tooltip.add(Component.translatable("item.tcc.kikaku_ichijin.effect")
                .withStyle(ChatFormatting.DARK_PURPLE));

        tooltip.add(Component.literal(""));
    }

    // ---------------------------------------------------------------- 命中结算

    /**
     * 命中时的「祭品献祭」：只在服务端算，且攻击者身上必须佩戴本物品。
     *
     * <p>倍率直接读配置（旧实现同样不套 {@code FusionData} 的等级缩放：这个数值是「祭品总血量的
     * 比例」，不是一个随等级线性增长的属性加成）。</p>
     */
    @SubscribeEvent
    public static void onLivingHurt(LivingIncomingDamageEvent event) {
        if (!(event.getEntity().level() instanceof ServerLevel serverLevel)) {
            return;
        }

        LivingEntity attacker = resolveAttacker(event);
        if (attacker == null) {
            return;
        }

        boolean hasKikaku = !CurioSearchHelper.findFirstEquippedStack(attacker,
                stack -> stack.getItem() instanceof KikakuIchijin).isEmpty();
        if (!hasKikaku) {
            return;
        }

        LivingEntity sacrifice = findSacrifice(attacker, serverLevel);

        float healthMultiplier = TccConfig.KIKAKU_ICHIJIN_HEALTH_MULTIPLIER.get().floatValue();
        float damageMultiplier = sacrifice.getMaxHealth() * healthMultiplier;
        event.setAmount(event.getAmount() * damageMultiplier);

        destroyBlocksAroundVictim(serverLevel, event.getEntity());

        sacrifice.die(sacrifice.damageSources().genericKill());
        sacrifice.kill();

        boolean isSelfSacrifice = (sacrifice == attacker);
        if (isSelfSacrifice) {
            serverLevel.getServer().getPlayerList().broadcastSystemMessage(
                    Component.translatable("message.tcc.kikaku_ichijin.self_sacrifice", attacker.getName()), false);
        } else {
            Component sacrificeName = MaidCompat.getDisplayName(sacrifice);
            serverLevel.getServer().getPlayerList().broadcastSystemMessage(
                    Component.translatable("message.tcc.kikaku_ichijin.sacrifice",
                            attacker.getName(), sacrificeName), false);
        }
    }

    /** 攻击者解析：先看 {@code getEntity()}，再回落到 {@code getDirectEntity()}（弹射物取发射者）。 */
    @Nullable
    private static LivingEntity resolveAttacker(LivingIncomingDamageEvent event) {
        DamageSource source = event.getSource();
        LivingEntity attacker = resolveFromEntity(source.getEntity());
        if (attacker != null) {
            return attacker;
        }
        return resolveFromEntity(source.getDirectEntity());
    }

    @Nullable
    private static LivingEntity resolveFromEntity(@Nullable Entity entity) {
        if (entity == null) {
            return null;
        }
        if (entity instanceof LivingEntity living) {
            return living;
        }
        if (entity instanceof Projectile proj) {
            if (proj.getOwner() instanceof LivingEntity owner) {
                return owner;
            }
            return null;
        }
        if (entity instanceof OwnableEntity ownable) {
            Entity owner = ownable.getOwner();
            if (owner instanceof LivingEntity living) {
                return living;
            }
        }
        return null;
    }

    /** 祭品选取：女仆 ↔ 玩家互选，选不到就献祭自己（与旧实现完全一致）。 */
    private static LivingEntity findSacrifice(LivingEntity attacker, ServerLevel level) {
        AABB searchBox = attacker.getBoundingBox().inflate(64.0);

        if (MaidCompat.isMaid(attacker)) {
            List<Player> nearbyPlayers = level.getEntitiesOfClass(
                    Player.class, searchBox,
                    player -> player != attacker && player.isAlive());
            if (!nearbyPlayers.isEmpty()) {
                return nearbyPlayers.stream()
                        .min(Comparator.comparingDouble(p -> p.distanceToSqr(attacker)))
                        .get();
            }
            return attacker;
        }

        if (attacker instanceof Player) {
            List<LivingEntity> nearbyMaids = MaidCompat.getMaidsNear(level, searchBox,
                    maid -> maid != attacker && maid.isAlive());
            if (!nearbyMaids.isEmpty()) {
                return nearbyMaids.stream()
                        .min(Comparator.comparingDouble(m -> m.distanceToSqr(attacker)))
                        .get();
            }
            List<Player> nearbyPlayers = level.getEntitiesOfClass(
                    Player.class, searchBox,
                    player -> player != attacker && player.isAlive());
            if (!nearbyPlayers.isEmpty()) {
                return nearbyPlayers.stream()
                        .min(Comparator.comparingDouble(p -> p.distanceToSqr(attacker)))
                        .get();
            }
            return attacker;
        }

        return attacker;
    }

    /** 受害者周围半径 6 的球形区域：按配置分别决定是否摧毁普通方块 / 不可破坏方块。 */
    private static void destroyBlocksAroundVictim(ServerLevel level, LivingEntity victim) {
        BlockPos center = victim.blockPosition();
        int radius = 6;
        double radiusSq = radius * radius;
        boolean destroyUnbreakable = TccConfig.KIKAKU_ICHIJIN_DESTROY_UNBREAKABLE_BLOCKS.get();
        boolean destroyNormal = TccConfig.KIKAKU_ICHIJIN_DESTROY_NORMAL_BLOCKS.get();

        if (!destroyUnbreakable && !destroyNormal) {
            return;
        }

        for (int x = -radius; x <= radius; x++) {
            for (int y = -radius; y <= radius; y++) {
                for (int z = -radius; z <= radius; z++) {
                    if (x * x + y * y + z * z > radiusSq) {
                        continue;
                    }

                    BlockPos pos = center.offset(x, y, z);
                    BlockState blockState = level.getBlockState(pos);

                    if (blockState.isAir()) {
                        continue;
                    }

                    float destroySpeed = blockState.getDestroySpeed(level, pos);

                    boolean isUnbreakable = destroySpeed < 0;

                    if (isUnbreakable && !destroyUnbreakable) {
                        continue;
                    }
                    if (!isUnbreakable && !destroyNormal) {
                        continue;
                    }

                    Block.dropResources(blockState, level, pos, level.getBlockEntity(pos), victim, ItemStack.EMPTY);
                    level.removeBlock(pos, false);
                }
            }
        }
    }

}