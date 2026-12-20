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
 * 工作台方块/物品模型、菜单界面、方块实体渲染器、JEI 全部由 TCCLib 自带客户端入口注册。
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
