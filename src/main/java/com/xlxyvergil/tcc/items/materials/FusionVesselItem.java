package com.xlxyvergil.tcc.items.materials;

import com.xlxyvergil.tcclib.util.ItemNbtHelper;
import com.xlxyvergil.tcc.config.TccConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/**
 * 融合容器：纯粹的数值存储物品。
 *
 * <p>内融核心物品已经删除，容器也不再是可交互的钱包——没有右击存入 / 取出，
 * 没有自动吸收模式。它只保存一个数值（内融核心数量）：
 * 数值从泰辛工作台的「强化」页由工作台池灌入，在「出售」页卖掉容器时倒回池。</p>
 */
public class FusionVesselItem extends Item {
    private static final String TAG_COUNT = "tcc_fusion_count";

    public FusionVesselItem(Properties properties) {
        super(properties);
    }

    // 容量

    /**
     * 获取融合容器容量上限（从 Config 读取）。
     */
    public static int getCapacity() {
        return TccConfig.FUSION_VESSEL_CAPACITY.get();
    }

    // NBT 读写

    public static int getFusionCount(ItemStack stack) {
        CompoundTag tag = ItemNbtHelper.getTag(stack);
        if (tag == null || !tag.contains(TAG_COUNT)) {
            return 0;
        }
        return tag.getInt(TAG_COUNT);
    }

    public static void setFusionCount(ItemStack stack, int count) {
        ItemNbtHelper.updateTag(stack, tag -> tag.putInt(TAG_COUNT, Math.max(0, Math.min(count, getCapacity()))));
    }

    // 耐久条（= 存储进度条）

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return getFusionCount(stack) > 0;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        int count = getFusionCount(stack);
        int capacity = getCapacity();
        if (capacity <= 0) return 0;
        return Math.round(count * 13.0f / capacity);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        int capacity = getCapacity();
        float progress = capacity <= 0 ? 0.0f : (float) getFusionCount(stack) / capacity;
        // 从红(0%) → 黄(50%) → 绿(100%)
        int r = Math.min(255, Math.round(255 * (2 - progress * 2)));
        int g = Math.min(255, Math.round(255 * progress * 2));
        return (r << 16) | (g << 8) | 0x44;
    }

    // Tooltip

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        int count = getFusionCount(stack);
        int capacity = getCapacity();
        tooltip.add(Component.translatable("item.tcc.fusion_vessel.count", count, capacity));
        tooltip.add(Component.literal(""));
        // 容器不再接受物品：存取都在泰辛工作台的界面上完成
        tooltip.add(Component.translatable("item.tcc.fusion_vessel.deposit").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("item.tcc.fusion_vessel.deposit_hint").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("item.tcc.fusion_vessel.remove").withStyle(ChatFormatting.GRAY));
    }

}
