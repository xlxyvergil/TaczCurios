package com.xlxyvergil.tcc;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(Tcc.MODID)
public class Tcc {
    public static final String MODID = "tcc";

    public Tcc() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        // TODO: DeferredRegister 注册（mod bus）+ 游戏事件监听（MinecraftForge.EVENT_BUS）。
    }
}
