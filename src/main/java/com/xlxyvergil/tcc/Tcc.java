package com.xlxyvergil.tcc;

import com.xlxyvergil.tcc.registries.TccItems;
import com.xlxyvergil.tcclib.variant.VariantDatapackSource;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(Tcc.MODID)
public class Tcc {
    public static final String MODID = "tcc";

    public Tcc() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();

        // 57 个合并后的宿主物品
        TccItems.ITEMS.register(bus);

        // 变体定义来自数据包 data/<ns>/curio_variants/*.json。
        // AddReloadListenerEvent 只走 MinecraftForge.EVENT_BUS，挂在 mod bus 上永远收不到。
        MinecraftForge.EVENT_BUS.addListener(VariantDatapackSource::onAddReloadListener);
    }
}
