package com.xlxyvergil.tcc.client;

import com.xlxyvergil.tcc.items.curios.riven.RivenData;
import com.xlxyvergil.tcc.items.curios.riven.RivenType;
import com.xlxyvergil.tcc.registries.TccItems;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/**
 * 裂罅的物品模型谓词：让同一个 {@code tcc:riven} 按 NBT 里的枪械类型换底图。
 *
 * <p>谓词名 {@code tcc:riven_type}，取值 = {@link RivenType#ordinal()} + 1，0 表示没有类型数据、
 * 落到父模型的通用款；{@code models/item/riven.json} 用同名的 {@code overrides} 挑选子模型
 * （1 手枪 / 2 步枪 / 3 霰弹 / 4 狙击 / 5 冲锋 / 6 机枪 / 7 发射器 / 8 通用）。</p>
 *
 * <p>必须烘培模型之前注册，故由 {@link TccClientSetup#onClientSetupRivenModels} 在
 * {@code FMLClientSetupEvent} 的 enqueueWork 里调用 {@link #register()}。
 * 这里只读 NBT、不依赖 {@link RivenData#from(ItemStack)}：后者要求词条列表非空，
 * 而裸的 {@code /give} 测试物品只有类型 NBT，也必须能选到子模型。</p>
 */
public final class RivenModelProperties {

    /** 与 {@code models/item/riven.json} 的 overrides 键同名。 */
    public static final ResourceLocation RIVEN_TYPE = new ResourceLocation("tcc", "riven_type");

    private RivenModelProperties() {
    }

    /** 注册谓词，只允许在客户端 setup 工作队列里调用一次。 */
    public static void register() {
        ItemProperties.register(TccItems.RIVEN.get(), RIVEN_TYPE,
                (stack, level, entity, seed) -> typeValue(stack));
    }

    /** NBT 类型名 → 谓词值（ordinal + 1，缺省 0）。 */
    private static float typeValue(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        if (tag == null) {
            return 0.0F;
        }
        RivenType type = RivenType.byId(tag.getString(RivenData.KEY_TYPE));
        return type == null ? 0.0F : type.ordinal() + 1;
    }
}
