package com.xlxyvergil.tcc.event;

import com.xlxyvergil.tcc.TaczCurios;
import com.xlxyvergil.tcc.config.TaczCuriosConfig;
import com.xlxyvergil.tcc.items.curios.bound.Kongmeng;
import com.xlxyvergil.tcc.items.curios.bound.LuejiZhiShou;
import com.xlxyvergil.tcc.items.curios.bound.PadoPhilipis;
import com.xlxyvergil.tcc.registries.TccSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.VanillaGameEvent;

/**
 * 帕朵菲利斯系列彩蛋：门 / 活板门 / 栅栏门开关时，附近 10 格内佩戴系列饰品的玩家有 10% 概率直接死亡并喊台词。
 * 入口是 VanillaGameEvent（BLOCK_OPEN / BLOCK_CLOSE），红石与玩家操作都会触发；活塞推门、/setblock 不走这里。
 */
@EventBusSubscriber(modid = TaczCurios.MODID)
public final class PadoDoorDeathHandler {

    private PadoDoorDeathHandler() {
    }

    @SubscribeEvent
    public static void onVanillaGameEvent(VanillaGameEvent event) {
        if (!TaczCuriosConfig.COMMON.padoDoorEasterEggEnabled.get()) {
            return;
        }

        // 1.21.1 的事件值是 Holder<GameEvent>，取 value() 后与 1.20.1 的裸引用比较口径一致
        GameEvent gameEvent = event.getVanillaEvent().value();
        if (gameEvent != GameEvent.BLOCK_OPEN.value() && gameEvent != GameEvent.BLOCK_CLOSE.value()) {
            return;
        }
        if (!(event.getLevel() instanceof ServerLevel serverLevel)) {
            return;
        }

        Vec3 eventPosition = event.getEventPosition();
        BlockState affectedState = event.getContext().affectedState();
        if (affectedState == null) {
            affectedState = serverLevel.getBlockState(BlockPos.containing(eventPosition));
        }
        if (!isDoorLike(affectedState)) {
            return;
        }

        double radius = TaczCuriosConfig.COMMON.padoDoorEasterEggRadius.get();
        double chance = TaczCuriosConfig.COMMON.padoDoorEasterEggChance.get();
        AABB area = new AABB(eventPosition, eventPosition).inflate(radius);

        for (ServerPlayer player : serverLevel.getEntitiesOfClass(ServerPlayer.class, area,
                PadoDoorDeathHandler::wearsPadoSeries)) {
            if (player.isSpectator()) {
                continue;
            }
            if (player.getRandom().nextDouble() >= chance) {
                continue;
            }
            scareToDeath(player);
        }
    }

    /** 用原版方块标签判定，兼容其他模组的同类方块。 */
    private static boolean isDoorLike(BlockState state) {
        return state.is(BlockTags.DOORS) || state.is(BlockTags.TRAPDOORS) || state.is(BlockTags.FENCE_GATES);
    }

    /** 与 FallDamageProtectionHandler / FishingSpeedHandler 的三件套口径一致。 */
    private static boolean wearsPadoSeries(ServerPlayer player) {
        return PadoPhilipis.isEquipped(player)
                || LuejiZhiShou.isEquipped(player)
                || Kongmeng.isEquipped(player);
    }

    /** 只调用 die()，绕开 hurt() 管线，不消耗图腾与免死饰品；语音只发给这名玩家的客户端。 */
    private static void scareToDeath(ServerPlayer player) {
        if (player.isDeadOrDying()) {
            return;
        }
        player.playNotifySound(TccSounds.PADO_DOOR_EASTER_EGG_CRY.get(), SoundSource.VOICE, 1.0F, 1.0F);
        player.server.getPlayerList().broadcastSystemMessage(
                Component.translatable("message.tcc.pado_door_easter_egg.cry", player.getName()), false);
        player.die(player.damageSources().genericKill());
    }
}
