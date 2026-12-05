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
 * 客户端接线：把 {@code tcclib:variant} 模型谓词注册到全部宿主物品（57 个饰品宿主 + 裂罅），并把裂罅工作台菜单绑到界面。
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
}
