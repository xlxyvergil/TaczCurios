package com.xlxyvergil.tcc.client;

import com.xlxyvergil.tcc.TaczCurios;
import com.xlxyvergil.tcc.util.CurioSearchHelper;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.client.gui.GunRefitScreen;
import com.tacz.guns.resource.modifier.AttachmentPropertyManager;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import top.theillusivec4.curios.api.event.CurioEquipEvent;
import top.theillusivec4.curios.api.event.CurioUnequipEvent;

@Mod.EventBusSubscriber(value = Dist.CLIENT, modid = TaczCurios.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class ClientEventHandler {
    
    static {
        // 客户端也从原版配方表取赤毒转换数据（配方由服务端正常同步）。
        com.xlxyvergil.tcc.datapack.KuvaConversionManager.registerClientSource(ClientRecipeSource::recipes);
    }
    
    @SubscribeEvent
    public static void onCurioEquip(CurioEquipEvent event) {
        CurioSearchHelper.invalidate(event.getEntity());
        refreshHeldGunTooltip();
        refreshRefitScreen();
    }
    
    @SubscribeEvent
    public static void onCurioUnequip(CurioUnequipEvent event) {
        CurioSearchHelper.invalidate(event.getEntity());
        refreshHeldGunTooltip();
        refreshRefitScreen();
    }
    
    private static void refreshHeldGunTooltip() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null && mc.player != null) {
            Player player = mc.player;
            ItemStack mainHandItem = player.getMainHandItem();
            ItemStack offHandItem = player.getOffhandItem();
            
            // 如果主手是枪械，强制刷新其属性缓存
            if (mainHandItem.getItem() instanceof IGun) {
                mainHandItem.setPopTime(1);
                AttachmentPropertyManager.postChangeEvent(player, mainHandItem);
            }
            
            // 如果副手是枪械，强制刷新其属性缓存
            if (offHandItem.getItem() instanceof IGun) {
                offHandItem.setPopTime(1);
                AttachmentPropertyManager.postChangeEvent(player, offHandItem);
            }
        }
    }
    
    private static void refreshRefitScreen() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null && mc.player != null && mc.screen instanceof GunRefitScreen screen) {
            // 重新初始化界面以刷新属性图
            screen.init(mc, mc.getWindow().getGuiScaledWidth(), mc.getWindow().getGuiScaledHeight());
            AttachmentPropertyManager.postChangeEvent(mc.player, mc.player.getMainHandItem());
        }
    }
    
    @SubscribeEvent
    public static void onScreenOpen(ScreenEvent.Opening event) {
        // 如果打开的是改装界面，强制刷新手持枪械属性
        if (event.getNewScreen() instanceof GunRefitScreen) {
            refreshHeldGunTooltip();
        }
    }

    // 推进渡鸦神之键开镜蓄力进度条的客户端计时
    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            RavenKeyChargeHud.tick();
        }
    }
}