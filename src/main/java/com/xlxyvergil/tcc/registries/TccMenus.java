package com.xlxyvergil.tcc.registries;

import com.xlxyvergil.tcc.TaczCurios;
import com.xlxyvergil.tcc.menu.KuvaSiphonMenu;
import com.xlxyvergil.tcc.menu.RivenWorkbenchMenu;
import com.xlxyvergil.tcc.shop.TccShopMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * 菜单类型注册。
 */
public final class TccMenus {

    public static final DeferredRegister<MenuType<?>> MENU_TYPES =
            DeferredRegister.create(ForgeRegistries.MENU_TYPES, TaczCurios.MODID);

    public static final RegistryObject<MenuType<TccShopMenu>> TESHIN_SHOP =
            MENU_TYPES.register("teshin_shop", () -> IForgeMenuType.create(
                    (windowId, playerInventory, extraData) ->
                            new TccShopMenu(windowId, playerInventory, extraData.readBlockPos())));

    public static final RegistryObject<MenuType<RivenWorkbenchMenu>> RIVEN_WORKBENCH =
            MENU_TYPES.register("riven_workbench", () -> IForgeMenuType.create(
                    RivenWorkbenchMenu::new));

    public static final RegistryObject<MenuType<KuvaSiphonMenu>> KUVA_SIPHON =
            MENU_TYPES.register("kuva_siphon", () -> IForgeMenuType.create(
                    KuvaSiphonMenu::new));

    private TccMenus() {
    }
}
