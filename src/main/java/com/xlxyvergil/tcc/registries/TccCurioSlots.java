package com.xlxyvergil.tcc.registries;

import com.xlxyvergil.tcc.Tcc;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.InterModComms;
import net.minecraftforge.fml.event.lifecycle.InterModEnqueueEvent;
import top.theillusivec4.curios.api.SlotTypeMessage;

/**
 * tcc 自己的 Curios 槽位注册（只有 {@code tcc_slot} 一个）。
 *
 * <p><b>归属理由</b>：另外三个槽位（神之键槽、天火槽、空白之键槽）由 xlvergilbaubles 全权注册
 * （{@code Xlvergilbaubles.java:141-145}），槽位实体数据
 * （{@code data/xlvergilbaubles/curios/entities/*.json}）与占用物品也都在那边。
 * Curios 的 IMC 槽位注册表以 identifier 为键，同一个 id 被两个模组各注册一次会互相覆盖/冲突，
 * 所以 tcc 侧只注册自己独占的 {@code tcc_slot}，绝不重复注册另外三个。</p>
 *
 * <p>旧实现见 {@code OLD/src/main/java/com/xlxyvergil/tcc/TaczCurios.java:139-155}：
 * 8 格、不隐藏、图标 {@code tcc:slot/tcc_slot}。</p>
 */
public final class TccCurioSlots {

    /** 归属 tcc 的槽位 id（装备 57 个饰品用）。 */
    public static final String TCC_SLOT = "tcc_slot";

    /** tcc_slot 的格数，与旧实现一致。 */
    public static final int TCC_SLOT_SIZE = 8;

    private TccCurioSlots() {
    }

    /**
     * 挂到 mod 事件总线；由 {@link Tcc} 构造器调用一次。
     *
     * <p>IMC 必须在 {@link InterModEnqueueEvent} 里发：Forge 的
     * {@code InterModComms.sendTo} 是立即投递给目标模组的，目标模组（Curios）只有在所有模组
     * 构造完成后的 enqueue 阶段才挂好监听；在构造器里直接 send 会丢消息。</p>
     */
    public static void register(IEventBus modBus) {
        modBus.addListener(TccCurioSlots::enqueue);
    }

    private static void enqueue(InterModEnqueueEvent event) {
        registerCurioType(TCC_SLOT, TCC_SLOT_SIZE, false, new ResourceLocation(Tcc.MODID, "slot/" + TCC_SLOT));
    }

    /** 与旧工程 {@code TaczCurios#registerCurioType} 等价的最小封装（全工程唯一的槽位注册入口）。 */
    private static void registerCurioType(String identifier, int size, boolean hidden, ResourceLocation icon) {
        final SlotTypeMessage.Builder message = new SlotTypeMessage.Builder(identifier);
        message.size(size);
        if (hidden) {
            message.hide();
        }
        if (icon != null) {
            message.icon(icon);
        }
        InterModComms.sendTo("curios", SlotTypeMessage.REGISTER_TYPE, () -> message.build());
    }
}
