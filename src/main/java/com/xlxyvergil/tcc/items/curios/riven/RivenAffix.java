package com.xlxyvergil.tcc.items.curios.riven;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

/**
 * 已揭示并固化到物品 NBT 的单条裂隙词条。
 */
public record RivenAffix(String id, String attr, AttributeModifier.Operation operation,
                         double value, boolean negative) {

    public String nameKey() {
        return "riven.affix." + this.id;
    }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putString("id", this.id);
        tag.putString("attr", this.attr);
        tag.putString("op", RivenAffix.opId(this.operation));
        tag.putDouble("value", this.value);
        tag.putBoolean("neg", this.negative);
        return tag;
    }

    public static RivenAffix load(CompoundTag tag) {
        String op = tag.getString("op");
        AttributeModifier.Operation operation = switch (op) {
            case "multiply_base" -> AttributeModifier.Operation.ADD_MULTIPLIED_BASE;
            case "multiply_total" -> AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL;
            default -> AttributeModifier.Operation.ADD_VALUE;
        };
        return new RivenAffix(tag.getString("id"), tag.getString("attr"), operation,
                tag.getDouble("value"), tag.getBoolean("neg"));
    }

    public static String opId(AttributeModifier.Operation operation) {
        return switch (operation) {
            case ADD_MULTIPLIED_BASE -> "multiply_base";
            case ADD_MULTIPLIED_TOTAL -> "multiply_total";
            default -> "addition";
        };
    }
}
