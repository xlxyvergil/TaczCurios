package com.xlxyvergil.tcc.items.curios.riven;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

/**
 * 已揭示并固化到物品 NBT 的单条裂罅词条。
 *
 * <p>{@code sign} 随词条一起存进 NBT：显示排序要在客户端把负向词条排到最后，
 * 而客户端不持有词条池定义。{@code negative} 是这次实际掷出的值是否为负，
 * 与 {@code sign} 不是同一件事（负向槽里的 positive 词条也会掷出负值）。
 */
public record RivenAffix(String id, String attr, double value, boolean negative, String compute, String sign) {

    public RivenAffix {
        compute = RivenAffixDef.normalizeCompute(compute);
        sign = RivenAffixDef.normalizeSign(sign);
    }

    /** 属性操作由 compute 推导，不再单独存 NBT。 */
    public AttributeModifier.Operation operation() {
        return RivenAffixDef.operationFor(this.compute);
    }

    /** 是否取 {@code range} 的负半边。只用于显示排序，不表示有害。 */
    public boolean isNegativeSign() {
        return RivenAffixDef.SIGN_NEGATIVE.equals(this.sign);
    }

    public String nameKey() {
        return "riven.affix." + this.id;
    }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putString("id", this.id);
        tag.putString("attr", this.attr);
        tag.putString("op", RivenAffix.opId(this.operation()));
        tag.putDouble("value", this.value);
        tag.putBoolean("neg", this.negative);
        tag.putString("compute_mode", this.compute);
        tag.putString("sign", this.sign);
        return tag;
    }

    public static RivenAffix load(CompoundTag tag) {
        String compute = tag.contains("compute_mode")
                ? tag.getString("compute_mode")
                : RivenAffixDef.DEFAULT_COMPUTE;
        String sign = tag.contains("sign")
                ? tag.getString("sign")
                : RivenAffixDef.DEFAULT_SIGN;
        return new RivenAffix(tag.getString("id"), tag.getString("attr"),
                tag.getDouble("value"), tag.getBoolean("neg"), compute, sign);
    }

    public static String opId(AttributeModifier.Operation operation) {
        return switch (operation) {
            case ADD_MULTIPLIED_BASE -> "multiply_base";
            case ADD_MULTIPLIED_TOTAL -> "multiply_total";
            default -> "addition";
        };
    }
}
