package com.xlxyvergil.tcc.client;

import com.xlxyvergil.tcc.TaczCurios;
import com.xlxyvergil.tcc.client.renderer.SpinningCoreRenderer;
import com.xlxyvergil.tcc.registries.TccBlockEntities;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** 客户端方块实体渲染器注册。 */
@Mod.EventBusSubscriber(modid = TaczCurios.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class TccClientRenderers {

    private TccClientRenderers() {
    }

    @SubscribeEvent
    public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(TccBlockEntities.RIVEN_WORKBENCH.get(),
                context -> new SpinningCoreRenderer<com.xlxyvergil.tcc.blocks.RivenWorkbenchBlockEntity>(context, SpinningCoreRenderer.RIVEN_CORE, -1.0F));
        event.registerBlockEntityRenderer(TccBlockEntities.TESHIN_WORKBENCH.get(),
                context -> new SpinningCoreRenderer<com.xlxyvergil.tcc.blocks.WorkbenchCoreBlockEntity>(context, SpinningCoreRenderer.TESHIN_CORE, 1.0F));
    }
}
