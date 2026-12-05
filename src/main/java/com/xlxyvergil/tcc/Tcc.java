package com.xlxyvergil.tcc;

import com.mojang.logging.LogUtils;
import com.xlxyvergil.tcc.config.TccConfig;
import com.xlxyvergil.tcc.event.TccEvents;
import com.xlxyvergil.tcc.items.curios.riven.RivenPoolManager;
import com.xlxyvergil.tcc.loot.LootTableEventHandler;
import com.xlxyvergil.tcc.network.NetworkHandler;
import com.xlxyvergil.tcc.registries.TccBlockEntities;
import com.xlxyvergil.tcc.registries.TccBlocks;
import com.xlxyvergil.tcc.registries.TccCurioSlots;
import com.xlxyvergil.tcc.registries.TccItems;
import com.xlxyvergil.tcc.registries.TccMenus;
import com.xlxyvergil.tcc.registries.TccRecipeSerializers;
import com.xlxyvergil.tcc.registries.TccRecipeTypes;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import org.slf4j.Logger;

/**
 * tcc（TaczCurios）1.21.1 NeoForge 主类。
 *
 * <p>1.21.1 的三处结构性差异（相对 1.20.1 蓝本）：
 * <ul>
 *   <li>构造器可注入 {@link ModContainer}：配置注册从
 *       {@code ModLoadingContext#registerConfig} 改为 {@code ModContainer#registerConfig}
 *       （NeoForge 把 {@code ModLoadingContext} 收缩成只剩容器查询）。</li>
 *   <li>游戏总线常量由 {@code NeoForge.EVENT_BUS} 改名为 {@link NeoForge#EVENT_BUS}。</li>
 *   <li>网络不再有单例通道，{@code NetworkHandler} 是一个
 *       {@code RegisterPayloadHandlersEvent} 的监听方法，挂在 mod 总线上。</li>
 * </ul>
 */
@Mod(Tcc.MODID)
public class Tcc {
    public static final String MODID = "tcc";
    /** 其它类（含客户端 setup）需要打日志时统一取这里，避免各自建 Logger。 */
    private static final Logger LOGGER = LogUtils.getLogger();

    public Tcc(IEventBus modEventBus, ModContainer modContainer) {
        // 构造器注入要求 NeoForge 21.x：1.21.1 的 FMLModContainer 会按参数类型挑选构造器，
        // 直接声明 IEventBus 与 ModContainer 两个参数即可，不再需要 1.20.1 的 mod 加载上下文。

        // COMMON 配置（tcc-common.toml）
        TccConfig.register(modContainer);

        registerRegistries(modEventBus);
        registerDatapackListeners();
        registerGameEvents();

        LOGGER.info("{} 初始化完成（NeoForge 1.21.1）", MODID);
    }

    private static void registerRegistries(IEventBus modEventBus) {
        // 战利品注入：tcc:set_fusion_count 函数类型由 DeferredRegister 在注册表解冻窗口里注册；
        // 事件订阅由 LootTableEventHandler 上的 @EventBusSubscriber(Bus.GAME) 自动完成。
        LootTableEventHandler.LOOT_FUNCTIONS.register(modEventBus);

        // 57 个合并后的宿主物品 + 材料 / 裂罅 / 两个工作台方块物品
        TccItems.ITEMS.register(modEventBus);

        // 方块、方块实体、菜单、配方类型与配方序列化器
        TccBlocks.register(modEventBus);
        TccBlockEntities.register(modEventBus);
        TccMenus.register(modEventBus);
        TccRecipeTypes.register(modEventBus);
        TccRecipeSerializers.register(modEventBus);

        // Curios 槽位：只注册 tcc_slot（神之键 / 天火 / 空白之键三个槽归 xlvergilbaubles）
        TccCurioSlots.register(modEventBus);

        // 网络：1.21.1 用「载荷 + 注册事件」，注册监听必须挂在 mod 总线。
        // 1.20.1 蓝本这里调 NetworkHandler.init() 建连接通道，1.21.1 没有这个概念。
        modEventBus.addListener(NetworkHandler::register);
    }

    private static void registerDatapackListeners() {
        // 变体定义来自数据包 data/<ns>/curio_variants/*.json。
        // 注意：VariantDatapackSource 的 AddReloadListenerEvent 注册由 tcclib 主类负责
        // （Tcclib 构造器里已经 addListener，监听的是同一个 INSTANCE）。tcc 以前在这里又注册了一次，
        // 导致同一实例被 apply 两次、日志「变体定义已装载」双打，这里不再重复注册。
        // 客户端侧同样由 tcclib 统一挂 RegisterClientReloadListenersEvent 读 jar，tcc 不需要经手。

        // 裂罅词条池来自数据包 data/<ns>/riven_pools/*.json
        NeoForge.EVENT_BUS.addListener(
                (AddReloadListenerEvent event) -> event.addListener(RivenPoolManager.INSTANCE));
    }

    private static void registerGameEvents() {
        // 命中结算（Chamber 的狙击伤害加成走这里，不再走实体属性）
        TccEvents.register(NeoForge.EVENT_BUS);
    }

    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {
        LOGGER.info("{} server starting", MODID);
    }
}
