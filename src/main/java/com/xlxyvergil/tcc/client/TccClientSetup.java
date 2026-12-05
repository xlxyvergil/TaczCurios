package com.xlxyvergil.tcc.client;

import com.xlxyvergil.tcclib.client.VariantModelProperties;
import com.xlxyvergil.tcc.Tcc;
import com.xlxyvergil.tcc.blocks.RivenWorkbenchBlockEntity;
import com.xlxyvergil.tcc.blocks.WorkbenchCoreBlockEntity;
import com.xlxyvergil.tcc.client.menu.RivenWorkbenchScreen;
import com.xlxyvergil.tcc.client.menu.TeshinShopScreen;
import com.xlxyvergil.tcc.client.renderer.SpinningCoreRenderer;
import com.xlxyvergil.tcc.registries.TccBlockEntities;
import com.xlxyvergil.tcc.registries.TccItems;
import com.xlxyvergil.tcc.registries.TccMenus;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

/**
 * 客户端接线：把 {@code tcclib:variant} 模型谓词注册到全部宿主物品（57 个饰品宿主 + 裂罅），并把裂罅工作台菜单绑到界面。
 *
 * <p>谓词值来自变体 JSON 的 {@code modelPredicateValue}（无效变体 = 0.0，真变体从 1.0 起），
 * 所以宿主模型默认的 {@code layer0} 指向不存在的 {@code tcc:item/invalid_variant}：
 * 无 NBT 的物品会渲染成「紫黑格」，肉眼即可识别为无效变体。</p>
 *
 * <p>注册必须发生在模型烘焙之前，因此放在 {@link FMLClientSetupEvent} 的 enqueueWork 里
 * （与 xlvergilbaubles 的写法一致）。</p>
 *
 * <p>界面绑定同样只能在客户端做：1.20.1 的 Forge 47.4.0 没有
 * {@code RegisterMenuScreensEvent}，只能调包私有的 {@code MenuScreens.register}；
 * 1.21.1 换回事件 {@link RegisterMenuScreensEvent#register}。</p>
 *
 * <p>本类带 {@code value = Dist.CLIENT}，专用服务器不会加载，Screen 类也不会被服务端引用。</p>
 */
@EventBusSubscriber(modid = Tcc.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class TccClientSetup {

    private TccClientSetup() {
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> VariantModelProperties.registerAll(TccItems.allItems()));
    }

    /**
     * 菜单界面绑定。
     *
     * <p>1.21.1 里 {@code MenuScreens.register} 是包私有方法，原版只允许通过
     * {@code RegisterMenuScreensEvent} 注册；这就是 1.20.1 用 {@code MenuScreens.register} 的替代品。</p>
     */
    @SubscribeEvent
    public static void onRegisterMenuScreens(RegisterMenuScreensEvent event) {
        // 裂罅工作台：菜单类型 → 界面（右键方块时由 serverPlayer.openMenu 打开）。
        event.register(TccMenus.RIVEN_WORKBENCH.get(), RivenWorkbenchScreen::new);
        // 泰辛商店：右键泰辛工作台时由 serverPlayer.openMenu 打开。
        event.register(TccMenus.TESHIN_SHOP.get(), TeshinShopScreen::new);
    }

    /**
     * 方块实体渲染器注册：两个工作台各自的核心自旋立方体。
     *
     * <p>与 {@link #onClientSetup(FMLClientSetupEvent)} 分开成独立方法，互不影响；
     * {@code EntityRenderersEvent.RegisterRenderers} 同样在 MOD 事件总线上，
     * 因此继续由本类的 {@code @EventBusSubscriber} 自动订阅。</p>
     *
     * <p>参数逐字照搬旧注册处 {@code TccClientRenderers.java:20-23}：
     * 裂罅台传 -1.0F（反向自转）、泰辛台传 1.0F（正向自转）。
     * 这两个值是 {@link SpinningCoreRenderer} 的自转方向，不是 y 轴偏移；
     * y 偏移固定为渲染器内部的 {@code CENTER_Y = 1.10F}（旧 SpinningCoreRenderer.java:31）。</p>
     *
     * @param event Forge 的方块实体渲染器注册事件
     */
    @SubscribeEvent
    public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(TccBlockEntities.RIVEN_WORKBENCH.get(),
                context -> new SpinningCoreRenderer<RivenWorkbenchBlockEntity>(
                        context, SpinningCoreRenderer.RIVEN_CORE, -1.0F));
        event.registerBlockEntityRenderer(TccBlockEntities.TESHIN_WORKBENCH.get(),
                context -> new SpinningCoreRenderer<WorkbenchCoreBlockEntity>(
                        context, SpinningCoreRenderer.TESHIN_CORE, 1.0F));
    }
}
