package com.xlxyvergil.tcc.items.mods.tcc;

import com.xlxyvergil.tcc.config.TccConfig;
import com.xlxyvergil.tcc.items.mods.TccWeaponModItem;
import com.xlxyvergil.tcclib.weapon.api.OwnerHurtContext;
import com.xlxyvergil.tcclib.compat.maid.MaidCompat;
import com.xlxyvergil.tcclib.variant.plain.ItemVariantDefinition;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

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
 * <p><b>本宿主不声明任何常驻属性</b>，效果全部来自 {@link #onHurt} 钩子（引擎在
 * {@code LivingHurtEvent} 时对攻击者主手武器上安装的本改装件分派）：攻击者的这一击按「祭品最大生命 ×
 * {@code kikaku_ichijin.healthMultiplier}」倍乘，然后祭品死亡、受害者周围方块（按配置）被摧毁。
 * 攻击方解析（本体 / 弹射物主人 / 可拥有者主人）已由 {@code event.WeaponModEffectHandler} 统一完成，
 * 本类不再自行订阅事件、也不再搜索改装件槽位。</p>
 *
 * <p>祭品选取沿用旧规则：攻击者是女仆 → 最近的玩家（没有则自己）；攻击者是玩家 → 最近的女仆，
 * 没有女仆则最近的玩家，都没有则自己。女仆判定与显示名走 tcclib 的 {@link MaidCompat}
 * （女仆模组缺失时全部退化为「不认作女仆」）。</p>
 */
public class KikakuIchijin extends TccWeaponModItem {

    public KikakuIchijin(Item.Properties properties) {
        super(properties, "kikaku_ichijin");
    }

    @Override
    protected void appendVariantTooltip(ItemStack stack, @Nullable Level level,
                                        List<Component> tooltip, TooltipFlag flag, ItemVariantDefinition definition) {
        tooltip.add(Component.literal(""));

        tooltip.add(Component.translatable("item.tcc.kikaku_ichijin.effect")
                .withStyle(ChatFormatting.DARK_PURPLE));

        tooltip.add(Component.literal(""));
    }

    // ---------------------------------------------------------------- 命中结算

    /**
     * 命中时的「祭品献祭」：只在服务端算。引擎只对「攻击者主手武器安装了 {@code kikaku_ichijin}」
     * 的分派到此（任意攻击方式均可，不设枪型限制）；倍率直接读配置，不套融合等级缩放
     * （它是「祭品总血量的比例」，不是随等级线性增长的属性加成）。
     */
    @Override
    protected void onHurt(OwnerHurtContext ctx) {
        LivingEntity victim = ctx.victim();
        if (!(victim.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        LivingEntity attacker = ctx.attacker();
        if (attacker == null) {
            return;
        }

        LivingEntity sacrifice = findSacrifice(attacker, serverLevel);

        float healthMultiplier = TccConfig.KIKAKU_ICHIJIN_HEALTH_MULTIPLIER.get().floatValue();
        float damageMultiplier = sacrifice.getMaxHealth() * healthMultiplier;
        ctx.multiplyAmount(damageMultiplier);

        destroyBlocksAroundVictim(serverLevel, victim);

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
