package com.xlxyvergil.xlcc.client;

import com.mojang.logging.LogUtils;
import com.xlxyvergil.xlcc.Xlcc;
import com.xlxyvergil.xlvlib.client.CreativeTabWeaponMods;
import com.xlxyvergil.xlvlib.registry.LibContent;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.RegisterEvent;
import org.slf4j.Logger;

/**
 * XLCC 创造模式物品栏：只列出定义命名空间为 {@code xlcc} 的普通改装件，
 * 宿主统一使用 XLVLib 的 {@code xlvlib:normal} / {@code xlvlib:special} 物品。
 * 核心材料、工作台、未揭示裂罅及裂罅展示样品位于 XLVLib 核心页。
 */
@EventBusSubscriber(modid = Xlcc.MODID, bus = EventBusSubscriber.Bus.MOD)
public final class XlccCreativeTab {

    private static final Logger LOGGER = LogUtils.getLogger();

    public static final int ENTRY_COUNT = 126;

    public static final ResourceLocation TAB_ID = ResourceLocation.fromNamespaceAndPath(Xlcc.MODID, "tacz_curio_tab");

    public static final ResourceKey<CreativeModeTab> TAB_KEY =
            ResourceKey.create(Registries.CREATIVE_MODE_TAB, TAB_ID);

    private XlccCreativeTab() {
    }

    private static ItemStack iconStack() {
        return new ItemStack(LibContent.RIFT_SILVER.get());
    }

    @SubscribeEvent
    public static void onRegister(RegisterEvent event) {
        if (!event.getRegistryKey().equals(Registries.CREATIVE_MODE_TAB)) {
            return;
        }
        event.register(Registries.CREATIVE_MODE_TAB, TAB_ID, XlccCreativeTab::create);
        LOGGER.info("创造模式物品栏已注册: {} ({} 个条目)", TAB_ID, ENTRY_COUNT);
    }

    private static CreativeModeTab create() {
        return CreativeModeTab.builder()
                .title(Component.translatable("itemGroup.xlcc.tacz_curio_tab"))
                .icon(XlccCreativeTab::iconStack)
                .withTabsBefore(CreativeModeTabs.COMBAT)
                .withTabsAfter(CreativeModeTabs.FOOD_AND_DRINKS)
                .displayItems((parameters, output) -> CreativeTabWeaponMods.addSorted(output, "xlcc/",
                        new Item[]{LibContent.NORMAL.get(), LibContent.SPECIAL.get()}))
                .build();
    }
}
