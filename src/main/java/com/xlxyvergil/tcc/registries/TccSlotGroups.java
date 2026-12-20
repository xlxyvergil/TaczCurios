package com.xlxyvergil.tcc.registries;

import com.xlxyvergil.tcc.Tcc;
import com.xlxyvergil.tcclib.weapon.WeaponModSlotGroup;
import com.xlxyvergil.tcclib.weapon.WeaponModSlots;
import net.minecraft.resources.ResourceLocation;

/**
 * TCC 自己的改装槽组：特殊槽 {@code tcc:special}（1 格，紫色，普通网格右侧下方）与
 * 赋能槽 {@code tcc:arcane}（1 格，蓝色，普通网格右侧上方）。核心库不认识这两个槽组，
 * 它们完全通过 {@link WeaponModSlots#register(WeaponModSlotGroup)} 公共 API 注册。
 *
 * <p>全局顺序：tcclib:normal（order 0）→ tcc:special（order 20）→ tcc:arcane（order 30），
 * 因此全局序号为 0..7 普通、8 特殊、9 赋能。</p>
 */
public final class TccSlotGroups {

    public static final ResourceLocation SPECIAL_ID = ResourceLocation.fromNamespaceAndPath(Tcc.MODID, "special");
    public static final ResourceLocation ARCANE_ID = ResourceLocation.fromNamespaceAndPath(Tcc.MODID, "arcane");

    private TccSlotGroups() {
    }

    /** 幂等注册 TCC 的两个槽组（必须在任何读写改装位之前调用，Tcc 构造器入口调用）。 */
    public static void register() {
        WeaponModSlots.register(WeaponModSlotGroup.builder(SPECIAL_ID, 1)
                .columns(1)
                .offset(88, 22)
                .order(20)
                .tooltip("tcc.shop.mod.slot.special", "tcc.shop.mod.slot.special.desc")
                .colors(0xFF7B5EA7, 0xFFF1ECF8, 0xFF7B5EA7, 0xFFEAE0C4)
                .build());
        WeaponModSlots.register(WeaponModSlotGroup.builder(ARCANE_ID, 1)
                .columns(1)
                .offset(88, 0)
                .order(30)
                .tooltip("tcc.shop.mod.slot.arcane", "tcc.shop.mod.slot.arcane.desc")
                .colors(0xFF1F7A9C, 0xFFE8F4F8, 0xFF1F7A9C, 0xFFEAE0C4)
                .build());
    }
}
