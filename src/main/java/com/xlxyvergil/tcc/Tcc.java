package com.xlxyvergil.tcc;

import com.xlxyvergil.tcc.config.TccConfig;
import com.xlxyvergil.tcc.event.TccEvents;
import com.xlxyvergil.tcc.items.curios.riven.RivenPoolManager;
import com.xlxyvergil.tcc.registries.TccBlockEntities;
import com.xlxyvergil.tcc.registries.TccBlocks;
import com.xlxyvergil.tcc.registries.TccCurioSlots;
import com.xlxyvergil.tcc.registries.TccItems;
import com.xlxyvergil.tcc.registries.TccMenus;
import com.xlxyvergil.tcc.registries.TccRecipeSerializers;
import com.xlxyvergil.tcc.registries.TccRecipeTypes;
import com.xlxyvergil.tcclib.variant.VariantDatapackSource;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.AddReloadListenerEvent;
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
        // AddReloadListenerEvent 只走 MinecraftForge.EVENT_BUS，挂在 mod bus 上永远收不到。
        MinecraftForge.EVENT_BUS.addListener(VariantDatapackSource::onAddReloadListener);

        // 裂罅词条池来自数据包 data/<ns>/riven_pools/*.json
        MinecraftForge.EVENT_BUS.addListener((AddReloadListenerEvent event) -> event.addListener(RivenPoolManager.INSTANCE));

        // 命中结算（Chamber 的狙击伤害加成走这里，不再走实体属性）
        TccEvents.register(MinecraftForge.EVENT_BUS);
    }
}
