package com.xlxyvergil.tcc.client;

import com.xlxyvergil.tcc.Tcc;
import com.xlxyvergil.tcc.registries.TccItems;
import com.xlxyvergil.tcclib.client.ItemVariantModelProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

/**
 * TCC 内容侧客户端接线：只给 TCC 自己的宿主物品注册 {@code tcc:weapon_mod_variant} 模型谓词。
 *
 * <p>通用卡槽面板模块、极性 tooltip 工厂、催化/极性网络与工作台界面全部由 TCCLib 自带客户端入口注册；
 * TCC 不再注册任何面板模块或工具提示组件。</p>
 */
@Mod.EventBusSubscriber(modid = Tcc.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class TccClientSetup {

    private TccClientSetup() {
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> ItemVariantModelProperties.registerAll(
                new ResourceLocation(Tcc.MODID, "weapon_mod_variant"), TccItems.allItems()));
    }
}
