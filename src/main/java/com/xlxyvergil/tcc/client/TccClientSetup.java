package com.xlxyvergil.tcc.client;

import com.xlxyvergil.tcclib.client.VariantModelProperties;
import com.xlxyvergil.tcc.Tcc;
import com.xlxyvergil.tcc.registries.TccItems;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

/**
 * 客户端接线：把 {@code tcclib:variant} 模型谓词注册到 57 个宿主物品上。
 *
 * <p>谓词值来自变体 JSON 的 {@code modelPredicateValue}（无效变体 = 0.0，真变体从 1.0 起），
 * 所以宿主模型默认的 {@code layer0} 指向不存在的 {@code tcc:item/invalid_variant}：
 * 无 NBT 的物品会渲染成「紫黑格」，肉眼即可识别为无效变体。</p>
 *
 * <p>注册必须发生在模型烘焙之前，因此放在 {@link FMLClientSetupEvent} 的 enqueueWork 里
 * （与 xlvergilbaubles 的写法一致）。</p>
 */
@Mod.EventBusSubscriber(modid = Tcc.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class TccClientSetup {

    private TccClientSetup() {
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> VariantModelProperties.registerAll(TccItems.allItems()));
    }
}
