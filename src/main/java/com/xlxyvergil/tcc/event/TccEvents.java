
package com.xlxyvergil.tcc.event;
import net.neoforged.fml.common.EventBusSubscriber;

import com.mojang.logging.LogUtils;
import com.xlxyvergil.tcc.items.curios.tcc.KikakuIchijin;
import net.neoforged.bus.api.IEventBus;
import org.slf4j.Logger;

/**
 * tcc 的全部游戏总线（{@code NeoForge.EVENT_BUS}）事件集中注册入口。
 *
 * <p>由 {@code Tcc} 主类构造器调一次（见 {@code Tcc.java} 的 {@code TccEvents.register(...)}）。
 * 处理器类本身<b>不加</b> {@code @EventBusSubscriber}，避免两条注册路径同时生效、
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
     * @param gameBus 游戏总线，传 {@code NeoForge.EVENT_BUS}
     */
    public static void register(IEventBus gameBus) {
        if (registered) {
            LOGGER.debug("tcc: events already registered, skipping");
            return;
        }
        registered = true;

        // 命中结算：开火记弹匣快照 / 命中时有条件改写本次伤害
        gameBus.register(TccGunEvents.class);

        // 掎角一阵的献祭结算（旧工程写在宿主类里的 @SubscribeEvent，这里显式注册，不加 @EventBusSubscriber）
        gameBus.register(KikakuIchijin.class);

        LOGGER.debug("tcc: registered 2 event handler classes on the game bus");
    }
}