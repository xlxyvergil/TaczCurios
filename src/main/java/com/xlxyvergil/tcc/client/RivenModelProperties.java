package com.xlxyvergil.tcc.client;

import com.xlxyvergil.tcc.TaczCurios;
import com.xlxyvergil.tcc.items.curios.riven.RivenData;
import com.xlxyvergil.tcc.items.curios.riven.RivenType;
import com.xlxyvergil.tcc.registries.TccItems;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

/**
 * 裂罅的物品模型谓词：让同一个 {@code tcc:riven} 按 NBT 里的枪械类型换底图。
 * <p>谓词名 {@code tcc:riven_type}，取值 = {@link RivenType#ordinal()} + 1（0 表示没有类型数据，
 * 落到父模型里的通用款）。模型 {@code models/item/riven.json} 用同名的 {@code overrides} 挑选子模型。
 * <p>必须在模型烘焙之前注册。{@link FMLClientSetupEvent} 是 1.20.1 上最早可用的客户端生命周期入口，
 * TACZ 的 {@code AmmoBoxItem} 也用同一入口注册 {@code tacz:ammo_statue} 谓词。
 * <p>这里刻意只读 NBT、不依赖 {@link RivenData#from(ItemStack)}：后者要求词条列表非空，
 * 而裸的 {@code /give} 测试物品只有类型 NBT，也必须能正确选到子模型。
 */
@Mod.EventBusSubscriber(modid = TaczCurios.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class RivenModelProperties {

    public static final ResourceLocation RIVEN_TYPE = new ResourceLocation("tcc", "riven_type");

    private RivenModelProperties() {
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        // enqueueWork：与 TACZ ClientSetupEvent 的写法一致，在客户端 setup 的工作队列里注册。
        event.enqueueWork(RivenModelProperties::register);
    }

    private static void register() {
        ItemProperties.register(TccItems.RIVEN, RIVEN_TYPE,
                (stack, level, entity, seed) -> typeValue(stack));
    }

    private static float typeValue(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        if (tag == null) {
            return 0.0F;
        }
        RivenType type = RivenType.byId(tag.getString(RivenData.KEY_TYPE));
        return type == null ? 0.0F : type.ordinal() + 1;
    }
}
