package com.xlxyvergil.tcc.registries;

import com.xlxyvergil.tcc.TaczCurios;
import com.xlxyvergil.tcc.menu.KuvaSiphonMenu;
import com.xlxyvergil.tcc.menu.RivenWorkbenchMenu;
import com.xlxyvergil.tcc.shop.TccShopMenu;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.RegisterEvent;

/**
 * 菜单类型注册。菜单只承载泰辛商店的客户端界面，不含任何可交互槽位。
 */
public final class TccMenus {

    public static final MenuType<TccShopMenu> TESHIN_SHOP = IMenuTypeExtension.create(TccShopMenu::new);
    public static final MenuType<RivenWorkbenchMenu> RIVEN_WORKBENCH = IMenuTypeExtension.create(RivenWorkbenchMenu::new);
    public static final MenuType<KuvaSiphonMenu> KUVA_SIPHON = IMenuTypeExtension.create(KuvaSiphonMenu::new);

    private TccMenus() {
    }

    public static void init(RegisterEvent.RegisterHelper<MenuType<?>> helper) {
        helper.register(ResourceLocation.fromNamespaceAndPath(TaczCurios.MODID, "teshin_shop"), TESHIN_SHOP);
        helper.register(ResourceLocation.fromNamespaceAndPath(TaczCurios.MODID, "riven_workbench"), RIVEN_WORKBENCH);
        helper.register(ResourceLocation.fromNamespaceAndPath(TaczCurios.MODID, "kuva_siphon"), KUVA_SIPHON);
    }
}
