package com.xlxyvergil.tcc.client;

import com.xlxyvergil.tcclib.client.VariantModelProperties;
import com.xlxyvergil.tcc.Tcc;
import com.xlxyvergil.tcc.client.menu.RivenWorkbenchScreen;
import com.xlxyvergil.tcc.client.menu.TeshinShopScreen;
import com.xlxyvergil.tcc.registries.TccItems;
import com.xlxyvergil.tcc.registries.TccMenus;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

/**
 * 客户端接线：把 {@code tcclib:variant} 模型谓词注册到 57 个宿主物品上，并把裂罅工作台菜单绑到界面。
 *
 * <p>谓词值来自变体 JSON 的 {@code modelPredicateValue}（无效变体 = 0.0，真变体从 1.0 起），
 * 所以宿主模型默认的 {@code layer0} 指向不存在的 {@code tcc:item/invalid_variant}：
 * 无 NBT 的物品会渲染成「紫黑格」，肉眼即可识别为无效变体。</p>
 *
 * <p>注册必须发生在模型烘焙之前，因此放在 {@link FMLClientSetupEvent} 的 enqueueWork 里
 * （与 xlvergilbaubles 的写法一致）。</p>
 *
 * <p>界面绑定同样只能在客户端做：1.20.1 的 Forge 47.4.0 里没有
 * {@code RegisterMenuScreensEvent}（已核对 {@code forge-1.20.1-47.4.0_mapped_official} 的类表），
 * 所以 {@link MenuScreens#register} 仍放在 {@code FMLClientSetupEvent} 的 enqueueWork 里。</p>
 *
 * <p>本类带 {@code value = Dist.CLIENT}，专用服务器不会加载，Screen 类也不会被服务端引用。</p>
 */
@Mod.EventBusSubscriber(modid = Tcc.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class TccClientSetup {

    private TccClientSetup() {
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            VariantModelProperties.registerAll(TccItems.allItems());
            // 裂罅工作台：菜单类型 → 界面（右键方块时由 NetworkHooks.openScreen 打开）。
            MenuScreens.register(TccMenus.RIVEN_WORKBENCH.get(), RivenWorkbenchScreen::new);
            // 泰辛商店：右键泰辛工作台时由 NetworkHooks.openScreen 打开。
            MenuScreens.register(TccMenus.TESHIN_SHOP.get(), TeshinShopScreen::new);
        });
    }

    /**
     * 裂罅模型谓词：{@code tcc:riven_type}，让 {@code tcc:riven} 按 NBT 类型换底图。
     *
     * <p>独立成一个事件方法而不是塞进 {@link #onClientSetup}，避免与界面切片的改动相互覆盖；
     * 与 {@code ItemProperties.register} 同一约束——必须在模型烘焙之前入队。</p>
     */
    @SubscribeEvent
    public static void onClientSetupRivenModels(FMLClientSetupEvent event) {
        event.enqueueWork(RivenModelProperties::register);
    }
}
