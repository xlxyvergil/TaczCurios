package com.xlxyvergil.tcc.client;

import com.xlxyvergil.tcclib.client.ItemVariantModelProperties;
import com.xlxyvergil.tcc.Tcc;
import com.xlxyvergil.tcc.registries.TccItems;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

/**
 * TCC 内容侧客户端接线：只给 TCC 自己的宿主物品注册 {@code tcc:weapon_mod_variant} 模型谓词。
 * 工作台方块/物品模型、菜单界面、方块实体渲染器、JEI 全部由 TCCLib 自带客户端入口注册。
 *
 * <p>1.21.1：1.21.1 的 NeoForge 用 {@code net.neoforged.fml.common.EventBusSubscriber}；
 * 谓词注册仍放在 {@link FMLClientSetupEvent} 的 enqueueWork 里（模型烘焙之前）。</p>
 */
@EventBusSubscriber(modid = Tcc.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class TccClientSetup {

    private TccClientSetup() {
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> ItemVariantModelProperties.registerAll(
                ResourceLocation.fromNamespaceAndPath(Tcc.MODID, "weapon_mod_variant"), TccItems.allItems()));
    }
}
