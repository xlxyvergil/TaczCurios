package com.xlxyvergil.xlcc.modding;

import com.xlxyvergil.xlvlib.modding.ModdingPolarity;
import com.xlxyvergil.xlvlib.util.ItemNbtHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;

/**
 * XLCC 裂罅卡牌的实例极性覆盖（独立于武器槽位状态与 XLVLib 通用词条数据）。
 *
 * <p>未循环过的裂罅没有本字段，继续使用变体 JSON 的默认 Madurai；每次成功循环都会从
 * 其余常规极性（Madurai/Vazarin/Naramon/Zenurik/Unairu，永不含 Umbra）中等概率选一个写入本卡根标签 {@value #TAG_KEY}。只读/写入这一个键，
 * 不触碰词条、循环次数、锁定掩码、融合等级或其它模组的根标签。</p>
 */
public final class RivenPolarityNbt {

    /** 裂罅卡根标签中的极性字符串键。 */
    public static final String TAG_KEY = "xlcc_riven_polarity";

    private RivenPolarityNbt() {
    }

    /** 读取卡牌实例极性覆盖；不存在、类型错误或不是六种有效极性之一时返回 null（调用方回退静态默认）。 */
    @Nullable
    public static ModdingPolarity read(@Nullable ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return null;
        }
        CompoundTag root = ItemNbtHelper.getTag(stack);
        if (!root.contains(TAG_KEY, Tag.TAG_STRING)) {
            return null;
        }
        ModdingPolarity polarity = ModdingPolarity.byId(root.getString(TAG_KEY));
        return polarity != null && polarity.isSelectable() ? polarity : null;
    }

    /** 写入一个有效极性；只接受六种可设置极性，绝不写入 none。 */
    public static void write(ItemStack stack, ModdingPolarity polarity) {
        if (stack == null || stack.isEmpty()) {
            throw new IllegalArgumentException("cannot write Riven polarity to empty stack");
        }
        if (polarity == null || !polarity.isSelectable()) {
            throw new IllegalArgumentException("Riven polarity must be one of the six selectable polarities");
        }
        ItemNbtHelper.updateTag(stack, root -> root.putString(TAG_KEY, polarity.id()));
    }

    /**
     * 每次成功循环必定换极性：只从五种常规极性中排除 {@code current} 后等概率抽取，永不含 Umbra。
     * {@code current} 为空/none 时按默认 Madurai 处理，仍保证结果不同于默认。
     */
    public static ModdingPolarity rollDifferent(@Nullable ModdingPolarity current, RandomSource random) {
        ModdingPolarity base = current != null && current.isSelectable() ? current : ModdingPolarity.MADURAI;
        ModdingPolarity[] choices = new ModdingPolarity[5];
        int count = 0;
        for (ModdingPolarity value : ModdingPolarity.values()) {
            if (value.isSelectable() && value != ModdingPolarity.UMBRA && value != base) {
                choices[count++] = value;
            }
        }
        if (count < 4) {
            throw new IllegalStateException("expected at least four alternative Riven polarities, got " + count);
        }
        return choices[random.nextInt(count)];
    }
}
