package com.xlxyvergil.tcc.items.curios.riven;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

/**
 * 已揭示并固化到物品 NBT 的单条裂罅词条。
 *
 * <p>{@code value} 是带方向的最终数值（{@code sign} 已经折算进去），{@code beneficial}
 * 是这条词条在本次掷点里被抽成绿条还是红条。两者没有推导关系，
 * 必须一起存进 NBT：绿条数值也可能是负的（{@code negative} 词条），
 * 红条也可能是正的（{@code positive} 词条）。
 */
public record RivenAffix(String id, String attr, double value, boolean beneficial, String compute) {

    public RivenAffix {
        compute = RivenAffixDef.normalizeCompute(compute);
    }

    /** 属性操作由 compute 推导，不再单独存 NBT。 */
    public AttributeModifier.Operation operation() {
        return RivenAffixDef.operationFor(this.compute);
    }

    public String nameKey() {
        return "riven.affix." + this.id;
    }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putString("id", this.id);
        tag.putString("attr", this.attr);
        tag.putDouble("value", this.value);
        tag.putBoolean("ben", this.beneficial);
        tag.putString("compute_mode", this.compute);
        return tag;
    }

    public static RivenAffix load(CompoundTag tag) {
        String compute = tag.contains("compute_mode")
                ? tag.getString("compute_mode")
                : RivenAffixDef.DEFAULT_COMPUTE;
        return new RivenAffix(tag.getString("id"), tag.getString("attr"),
                tag.getDouble("value"), tag.getBoolean("ben"), compute);
    }

}
