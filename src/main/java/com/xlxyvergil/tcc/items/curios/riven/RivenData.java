package com.xlxyvergil.tcc.items.curios.riven;

import com.xlxyvergil.tcc.util.GunTypeChecker;
import com.xlxyvergil.tcc.util.ItemNbtHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;

/**
 * 裂罅物品的 NBT 数据。
 */
public final class RivenData {

    public static final String KEY_TYPE = "tcc_riven_type";
    public static final String KEY_POOL = "tcc_riven_pool";
    public static final String KEY_LAYOUT = "tcc_riven_layout";
    /** 负面词条的存储下标；{@code -1} / 缺省表示没有负面。 */
    public static final String KEY_NEG = "tcc_riven_neg";
    public static final String KEY_AFFIXES = "tcc_riven_affixes";
    public static final String KEY_ROLLS = "tcc_riven_rolls";
    public static final String KEY_LOCK = "tcc_riven_lock";
    public static final String KEY_SEED = "tcc_riven_seed";

    private final RivenType type;
    private final ResourceLocation poolId;
    private final RivenLayout layout;
    private final List<RivenAffix> affixes;
    private final int rolls;
    private final int lockMask;

    public RivenData(RivenType type, ResourceLocation poolId, RivenLayout layout, List<RivenAffix> affixes,
                     int rolls, int lockMask) {
        this.type = type;
        this.poolId = poolId;
        this.layout = layout;
        this.affixes = List.copyOf(affixes);
        this.rolls = rolls;
        this.lockMask = lockMask;
    }

    @Nullable
    public static RivenData from(ItemStack stack) {
        CompoundTag tag = ItemNbtHelper.getTag(stack);
        if (!tag.contains(KEY_TYPE)) {
            return null;
        }
        RivenType type = RivenType.byId(tag.getString(KEY_TYPE));
        if (type == null) {
            return null;
        }
        ResourceLocation poolId = ResourceLocation.tryParse(tag.getString(KEY_POOL));
        if (poolId == null) {
            poolId = ResourceLocation.fromNamespaceAndPath("tcc", type == RivenType.GENERAL ? "general" : "gun_" + type.id());
        }
        RivenLayout layout = RivenLayout.byId(tag.getString(KEY_LAYOUT));
        if (layout == null) {
            layout = RivenLayout.C2N0;
        }
        if (layout.hasNegative()) {
            int negativeIndex = tag.getInt(KEY_NEG);
            layout = layout.withNegativeIndex(negativeIndex);
        }
        List<RivenAffix> affixes = new ArrayList<>();
        ListTag list = tag.getList(KEY_AFFIXES, 10);
        for (int i = 0; i < list.size(); i++) {
            affixes.add(RivenAffix.load(list.getCompound(i)));
        }
        if (affixes.isEmpty()) {
            return null;
        }
        return new RivenData(type, poolId, layout, affixes,
                tag.getInt(KEY_ROLLS), tag.getInt(KEY_LOCK));
    }

    public void write(ItemStack stack) {
        ItemNbtHelper.updateTag(stack, tag -> {
            tag.putString(KEY_TYPE, this.type.id());
            tag.putString(KEY_POOL, this.poolId.toString());
            tag.putString(KEY_LAYOUT, this.layout.id());
            tag.putInt(KEY_NEG, this.layout.negativeIndex());
            ListTag list = new ListTag();
            for (RivenAffix affix : this.affixes) {
                list.add(affix.save());
            }
            tag.put(KEY_AFFIXES, list);
            tag.putInt(KEY_ROLLS, this.rolls);
            tag.putInt(KEY_LOCK, this.lockMask);
        });
        stack.set(DataComponents.CUSTOM_NAME, this.displayName());
        stack.set(DataComponents.CUSTOM_MODEL_DATA,
                new net.minecraft.world.item.component.CustomModelData(this.type.ordinal() + 1));
    }

    public static void clear(ItemStack stack) {
        ItemNbtHelper.updateTag(stack, tag -> {
            tag.remove(KEY_TYPE);
            tag.remove(KEY_POOL);
            tag.remove(KEY_LAYOUT);
            tag.remove(KEY_NEG);
            tag.remove(KEY_AFFIXES);
            tag.remove(KEY_ROLLS);
            tag.remove(KEY_LOCK);
            tag.remove(KEY_SEED);
        });
        stack.remove(DataComponents.CUSTOM_NAME);
    }

    public RivenType type() {
        return this.type;
    }

    public ResourceLocation poolId() {
        return this.poolId;
    }

    public RivenLayout layout() {
        return this.layout;
    }

    public List<RivenAffix> affixes() {
        return this.affixes;
    }

    public RivenAffix affix(int index) {
        return this.affixes.get(index);
    }

    public int rolls() {
        return this.rolls;
    }

    public int lockMask() {
        return this.lockMask;
    }

    public boolean isLocked(int index) {
        return (this.lockMask & (1 << index)) != 0;
    }

    public int lockCount() {
        return Integer.bitCount(this.lockMask);
    }

    /**
     * 该存储下标的词条是否为 {@code sign: "negative"}（只取负半边）。
     *
     * <p>与「有害 / 有益」无关：后坐力降低是 {@code negative}，对玩家却是有益的。
     * 判断有益/有害请用 {@link #isBeneficial(int)}。
     */
    public boolean isNegativeSign(int index) {
        return this.affixes.get(index).isNegativeSign();
    }

    /**
     * 该存储下标的词条当前是否对玩家有益：值的方向与该词条声明的 {@code sign} 一致即有益。
     *
     * <p>{@code positive} 词条值 ≥ 0 有益；{@code negative} 词条（后坐力、装填、散布、开镜时间等）
     * 值 ≤ 0 有益 —— 玩家要的就是它们变小。tooltip 与工作台列表都走这里，不再各写一份判定。
     */
    public boolean isBeneficial(int index) {
        RivenAffix affix = this.affixes.get(index);
        return affix.isNegativeSign() ? affix.value() <= 0.0D : affix.value() >= 0.0D;
    }

    /**
     * 显示顺序：{@code displayOrder()[行] = 存储下标}。
     *
     * <p>有益词条在前、有害词条垫底，两组内部都按数值幅度（|value|）从大到小；
     * 排序键相同的按存储下标升序，因此数据不变时顺序稳定。
     * 只影响显示，不影响存储顺序与 {@code tcc_riven_lock} 的位意义（仍按存储下标）。
     */
    public int[] displayOrder() {
        int size = this.affixes.size();
        Integer[] order = new Integer[size];
        final boolean[] beneficial = new boolean[size];
        for (int i = 0; i < size; i++) {
            order[i] = i;
            beneficial[i] = isBeneficial(i);
        }
        Arrays.sort(order, (a, b) -> {
            if (beneficial[a] != beneficial[b]) {
                return beneficial[a] ? -1 : 1;
            }
            int byValue = Double.compare(Math.abs(this.affixes.get(b).value()),
                    Math.abs(this.affixes.get(a).value()));
            if (byValue != 0) {
                return byValue;
            }
            return Integer.compare(a, b);
        });
        int[] result = new int[size];
        for (int i = 0; i < size; i++) {
            result[i] = order[i];
        }
        return result;
    }

    public Component displayName() {
        return Component.translatable("item.tcc.riven.name",
                        Component.translatable("riven.type." + this.type.id()))
                .withStyle(ChatFormatting.LIGHT_PURPLE);
    }

    public boolean matches(LivingEntity entity) {
        return this.type == RivenType.GENERAL
                || GunTypeChecker.isHoldingValidGunType(entity, Set.of(this.type.id()));
    }

    public List<Component> tooltipLines(@org.jetbrains.annotations.Nullable com.xlxyvergil.tcc.util.FusionData fusion) {
        List<Component> lines = new ArrayList<>();
        // 有益在前、有害垫底，组内按幅度降序；显示顺序不改变存储顺序。
        for (int index : displayOrder()) {
            RivenAffix affix = this.affixes.get(index);
            double shown = RivenModifiers.actualValue(affix, fusion);
            // 颜色只看有益/有害，与数值正负无关（后坐力为负才是有益）。
            ChatFormatting color = isBeneficial(index) ? ChatFormatting.GREEN : ChatFormatting.RED;
            String amount = RivenModifiers.formatAmount(affix, shown);
            lines.add(Component.translatable("riven.affix." + affix.id()).withStyle(color)
                    .append(Component.literal(" " + amount).withStyle(color)));
        }
        // 通用裂罅没有枪械限制，也要显式写出“限定枪械：全部”，避免玩家以为是漏了显示。
        if (this.type == RivenType.GENERAL) {
            lines.add(Component.translatable("riven.locked_type_all").withStyle(ChatFormatting.DARK_GRAY));
        } else {
            lines.add(Component.translatable("riven.locked_type",
                    Component.translatable("riven.type." + this.type.id()))
                    .withStyle(ChatFormatting.DARK_GRAY));
        }
        return lines;
    }
}
