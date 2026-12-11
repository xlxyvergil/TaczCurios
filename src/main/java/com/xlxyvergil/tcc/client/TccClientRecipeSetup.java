package com.xlxyvergil.tcc.client;

import com.xlxyvergil.tcc.Tcc;
import com.xlxyvergil.tcc.datapack.KuvaConversionManager;
import com.xlxyvergil.tcc.datapack.ShopCatalogManager;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

/**
 * 把客户端配方表接到 {@link KuvaConversionManager} 上。
 *
 * <p>对应旧工程 {@code client.ClientEventHandler} 的静态块：
 * {@code KuvaConversionManager.registerClientSource(ClientRecipeSource::recipes)}。
 * 单独成一个类而不是塞进 {@code TccClientSetup}：那个入口由其它切片维护，本次只新增接线，
 * 不碰它已有的方法体。</p>
 *
 * <p>用 {@link FMLClientSetupEvent} 而不是静态块，是因为只有带 {@code @SubscribeEvent}
 * 的类才会被 Forge 保证加载并执行；本类带 {@code value = Dist.CLIENT}，专用服务器不会加载。</p>
 */
@EventBusSubscriber(modid = Tcc.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class TccClientRecipeSetup {

    private TccClientRecipeSetup() {
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        // 只是登记一个 Supplier，配方表在真正查询时才去取，此时尚未进入世界也没关系。
        event.enqueueWork(() -> {
            KuvaConversionManager.registerClientSource(ClientRecipeSource::recipes);
            // 商店商品表同样来自 RecipeManager，客户端自己读自己的那份（随原版配方同步）。
            ShopCatalogManager.registerClientSource(ClientRecipeSource::recipes);
        });
    }
}
