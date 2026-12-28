package com.xlxyvergil.xlcc.client;

import com.xlxyvergil.xlcc.Xlcc;
import com.xlxyvergil.xlcc.registries.XlccItems;
import com.xlxyvergil.xlvlib.client.ItemVariantModelProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

/**
 * XLCC 内容侧客户端接线：只给 XLCC 自己的宿主物品注册 {@code xlcc:weapon_mod_variant} 模型谓词。
 *
 * <p>通用卡槽面板模块、极性 tooltip 工厂、催化/极性网络与工作台界面全部由 XLVLib 自带客户端入口注册；
 * XLCC 不再注册任何面板模块或工具提示组件。</p>
 */
@Mod.EventBusSubscriber(modid = Xlcc.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class XlccClientSetup {

    private XlccClientSetup() {
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> ItemVariantModelProperties.registerAll(
                new ResourceLocation(Xlcc.MODID, "weapon_mod_variant"), XlccItems.allItems()));
    }
}
