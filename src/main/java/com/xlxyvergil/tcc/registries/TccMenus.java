package com.xlxyvergil.tcc.registries;

import net.minecraft.core.registries.Registries;

import com.xlxyvergil.tcc.menu.RivenWorkbenchMenu;
import com.xlxyvergil.tcc.shop.TccShopMenu;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * 菜单类型注册。
 *
 * <p>{@code riven_workbench} 归裂罅工作台切片；{@code teshin_shop} 是泰辛工作台右键打开的商店
 * （列表/购物车全在客户端，服务端只挂一列画面外背包槽做同步），界面在
 * {@code client.TccClientSetup} 里绑定到 {@code TeshinShopScreen}。</p>
 */
public final class TccMenus {

    public static final DeferredRegister<MenuType<?>> MENU_TYPES =
            DeferredRegister.create(Registries.MENU, com.xlxyvergil.tcc.Tcc.MODID);

    public static final DeferredHolder<MenuType<?>, MenuType<RivenWorkbenchMenu>> RIVEN_WORKBENCH =
            MENU_TYPES.register("riven_workbench",
                    () -> IMenuTypeExtension.create((windowId, inv, data) ->
                            new RivenWorkbenchMenu(windowId, inv, data.readBlockPos())));

    /** 泰辛商店：方块坐标随开界面包下发，菜单里只用来做 {@code stillValid} 校验。 */
    public static final DeferredHolder<MenuType<?>, MenuType<TccShopMenu>> TESHIN_SHOP =
            MENU_TYPES.register("teshin_shop",
                    () -> IMenuTypeExtension.create((windowId, inv, data) ->
                            new TccShopMenu(windowId, inv, data.readBlockPos())));

    private TccMenus() {
    }

    public static void register(IEventBus bus) {
        MENU_TYPES.register(bus);
    }
}
