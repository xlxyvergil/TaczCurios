package com.xlxyvergil.tcc.registries;

import com.xlxyvergil.tcc.menu.RivenWorkbenchMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * 菜单类型注册（D-11 切片）。
 *
 * <p>只注册裂罅工作台；旧工程的泰辛商店菜单（{@code teshin_shop}）属于商店切片，不在此注册。</p>
 */
public final class TccMenus {

    public static final DeferredRegister<MenuType<?>> MENU_TYPES =
            DeferredRegister.create(ForgeRegistries.MENU_TYPES, com.xlxyvergil.tcc.Tcc.MODID);

    public static final RegistryObject<MenuType<RivenWorkbenchMenu>> RIVEN_WORKBENCH =
            MENU_TYPES.register("riven_workbench",
                    () -> IForgeMenuType.create((windowId, inv, data) ->
                            new RivenWorkbenchMenu(windowId, inv, data.readBlockPos())));

    private TccMenus() {
    }

    public static void register(IEventBus bus) {
        MENU_TYPES.register(bus);
    }
}
