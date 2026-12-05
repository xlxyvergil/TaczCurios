package com.xlxyvergil.tcc;

import com.xlxyvergil.tcc.config.TccConfig;
import com.xlxyvergil.tcc.event.TccEvents;
import com.xlxyvergil.tcc.items.curios.riven.RivenPoolManager;
import com.xlxyvergil.tcc.loot.LootTableEventHandler;
import com.xlxyvergil.tcc.registries.TccBlockEntities;
import com.xlxyvergil.tcc.registries.TccBlocks;
import com.xlxyvergil.tcc.registries.TccCurioSlots;
import com.xlxyvergil.tcc.registries.TccItems;
import com.xlxyvergil.tcc.registries.TccMenus;
import com.xlxyvergil.tcc.registries.TccRecipeSerializers;
import com.xlxyvergil.tcc.registries.TccRecipeTypes;
import com.xlxyvergil.tcclib.net.VariantSync;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.event.OnDatapackSyncEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(Tcc.MODID)
public class Tcc {
    public static final String MODID = "tcc";

    /**
     * 构造器注入（{@code FMLJavaModLoadingContext}）要求 Forge 47.4.0 及以上：
     * 47.3.0 的 {@code FMLModContainer.constructMod} 只找无参构造器，会抛
     * {@code NoSuchMethodException}。见 {@code gradle.properties} 的 {@code forge_version}。
     */
    public Tcc(FMLJavaModLoadingContext context) {
        IEventBus bus = context.getModEventBus();

        // COMMON 配置（tcc-common.toml）
        TccConfig.register(context);

        // 战利品注入：tcc:set_fusion_count 函数类型由 DeferredRegister 在 RegisterEvent
        // （注册表解冻窗口）里注册；事件订阅由 LootTableEventHandler 上的
        // @Mod.EventBusSubscriber(Bus.FORGE) 自动完成。此处只把注册器挂到 mod 事件总线。
        LootTableEventHandler.LOOT_FUNCTIONS.register(bus);

        // 57 个合并后的宿主物品 + 材料 / 裂罅 / 两个工作台方块物品
        TccItems.ITEMS.register(bus);

        // 方块、方块实体、菜单、配方类型与配方序列化器
        TccBlocks.register(bus);
        TccBlockEntities.register(bus);
        TccMenus.register(bus);
        TccRecipeTypes.register(bus);
        TccRecipeSerializers.register(bus);

        // Curios 槽位：只注册 tcc_slot（神之键 / 天火 / 空白之键三个槽归 xlvergilbaubles）
        TccCurioSlots.register(bus);

        // 变体定义来自数据包 data/<ns>/curio_variants/*.json。
        // 注意：VariantDatapackSource 的 AddReloadListenerEvent 注册由 tcclib 主类负责
        // （Tcclib 构造器里已经 addListener，监听的是同一个 INSTANCE）。tcc 以前在这里又注册了一次，
        // 导致同一实例被 apply 两次、日志「变体定义已装载」双打，这里不再重复注册。

        // 变体定义进服/重载时同步到客户端。tcclib 刻意不自带这个监听（库要能配任意命名空间），
        // 内容模组必须自己挂，否则客户端变体表永远为空 —— 创造页的 80 个变体栈就全是空栈。
        MinecraftForge.EVENT_BUS.addListener((OnDatapackSyncEvent event) -> VariantSync.onDatapackSync(event, Tcc.MODID));

        // 裂罅词条池来自数据包 data/<ns>/riven_pools/*.json
        MinecraftForge.EVENT_BUS.addListener((AddReloadListenerEvent event) -> event.addListener(RivenPoolManager.INSTANCE));

        // 命中结算（Chamber 的狙击伤害加成走这里，不再走实体属性）
        TccEvents.register(MinecraftForge.EVENT_BUS);
    }
}
