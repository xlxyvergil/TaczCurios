package com.xlxyvergil.tcc.client;

import com.xlxyvergil.tcclib.client.ItemVariantModelProperties;
import com.xlxyvergil.tcc.Tcc;
import com.xlxyvergil.tcc.client.modding.ClientPolarityTooltipComponent;
import com.xlxyvergil.tcc.client.modding.PolarityTooltipComponent;
import com.xlxyvergil.tcc.client.modding.TccModdingPanelModule;
import com.xlxyvergil.tcc.registries.TccItems;
import com.xlxyvergil.tcclib.weapon.api.WeaponModPanelModules;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RegisterClientTooltipComponentFactoriesEvent;

/**
 * TCC 内容侧客户端接线：
 * <ul>
 *   <li>只给 TCC 自己的宿主物品注册 {@code tcc:weapon_mod_variant} 模型谓词；</li>
 *   <li>向 TCCLib 槽位面板模块注册表登记 TCC 自己的 10 槽模块 {@link TccModdingPanelModule}
 *       （只认领 {@code tcclib:normal}/{@code tcc:special}/{@code tcc:arcane}，全权负责这 10 槽的位置、
 *       槽框、极性格、容量 HUD、Catalyst 按钮、角标、tooltip 与弹层输入）；</li>
 *   <li>注册 {@link PolarityTooltipComponent} 的客户端渲染工厂。</li>
 * </ul>
 * 工作台方块/物品模型、菜单界面、方块实体渲染器、JEI 全部由 TCCLib 自带客户端入口注册。
 *
 * <p>1.21.1：1.21.1 的 NeoForge 用 {@code net.neoforged.fml.common.EventBusSubscriber}；
 * 谓词与面板模块注册仍放在 {@link FMLClientSetupEvent} 的 enqueueWork 里（模型烘焙 / 打开商店界面之前）；
 * tooltip 组件工厂挂在 MOD 总线的 {@link RegisterClientTooltipComponentFactoriesEvent}。本类只在物理客户端加载，
 * 专用服务端不会触碰任何客户端类。</p>
 */
@EventBusSubscriber(modid = Tcc.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class TccClientSetup {

    private TccClientSetup() {
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            ItemVariantModelProperties.registerAll(
                    ResourceLocation.fromNamespaceAndPath(Tcc.MODID, "weapon_mod_variant"), TccItems.allItems());
            // TCC 自己的改装槽位面板模块（客户端单例；库只认识中性的模块契约，不认识任何 TCC 业务类型）
            WeaponModPanelModules.register(TccModdingPanelModule.INSTANCE);
        });
    }

    /** 注册极性 tooltip 数据组件的客户端渲染工厂（MOD 总线事件）。 */
    @SubscribeEvent
    public static void onRegisterTooltipFactories(RegisterClientTooltipComponentFactoriesEvent event) {
        event.register(PolarityTooltipComponent.class, ClientPolarityTooltipComponent::new);
    }
}
