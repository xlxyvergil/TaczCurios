package com.xlxyvergil.tcc.event;

import com.mojang.logging.LogUtils;
import com.xlxyvergil.tcc.items.curios.tcc.Chamber;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import org.slf4j.Logger;

/**
 * tcc 的全部游戏总线（{@code MinecraftForge.EVENT_BUS}）事件集中注册入口。
 *
 * <p>由 {@code Tcc} 主类构造器调一次（见 {@code Tcc.java} 的 {@code TccEvents.register(...)}）。
 * 处理器类本身<b>不加</b> {@code @Mod.EventBusSubscriber}，避免两条注册路径同时生效、
 * 同一事件被处理两遍。</p>
 */
public final class TccEvents {

    private static final Logger LOGGER = LogUtils.getLogger();

    private static boolean registered;

    private TccEvents() {
    }

    /**
     * 幂等注册：重复调用不会重复挂监听器。
     *
     * @param gameBus 游戏总线，传 {@code MinecraftForge.EVENT_BUS}
     */
    public static void register(IEventBus gameBus) {
        if (registered) {
            LOGGER.debug("tcc: events already registered, skipping");
            return;
        }
        registered = true;

        // 命中结算：开火记弹匣快照 / 命中时有条件改写本次伤害
        gameBus.register(TccGunEvents.class);

        // 一次性清理：chamber 上一版把加成声明成实体属性（applyIfChanged 走 addPermanentModifier，
        // 会写进玩家 NBT）。改成命中结算后不再有人摘它，登录时幂等摘一次，避免与新的命中加成双叠。
        gameBus.addListener((PlayerEvent.PlayerLoggedInEvent event) -> {
            if (event.getEntity() instanceof ServerPlayer player) {
                Chamber.purgeLegacyModifiers(player);
            }
        });

        LOGGER.debug("tcc: registered 1 event handler class + login cleanup on the game bus");
    }
}
