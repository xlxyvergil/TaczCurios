package com.xlxyvergil.xlcc.firearms.shard.cards;

import com.xlxyvergil.xlcc.card.XlccStaticModifiers;
import com.xlxyvergil.xlcc.firearms.shard.effects.EffectsEntrypoint;
import com.xlxyvergil.xlcc.firearms.shard.precision.PrecisionEntrypoint;
import com.xlxyvergil.xlvlib.compat.tacz.TaczWeaponModItem;
import com.xlxyvergil.xlvlib.fusion.FusionData;
import com.xlxyvergil.xlvlib.variant.plain.ItemVariantDefinition;
import com.xlxyvergil.xlvlib.weapon.api.GunFireContext;
import com.xlxyvergil.xlvlib.weapon.api.GunHurtContext;
import com.xlxyvergil.xlvlib.weapon.api.ModifierContext;
import com.xlxyvergil.xlvlib.weapon.api.ModifierSink;
import com.xlxyvergil.xlvlib.weapon.api.WeaponModProfile;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

/**
 * 带动态/条件机制的枪械数据卡宿主（可承载多个变体），沿用 SplitChamber / ArgonScope 的实现方式：
 * 静态部分由 {@code xlvlib_attribute_modifiers} 数据驱动（collectModifiers → XlccStaticModifiers.emit，
 * tooltip → appendStaticLines），动态部分在事件钩子与自定义 translatable 行中实现。
 * 枪型与扳机准入由卡牌 JSON 的 {@code xlcc_weapon_types} 与 WeaponModRules 限制表声明；
 * 动态效果一律按变体 id 分派，不按物品 id。
 */
public final class FirearmCardItem extends TaczWeaponModItem {

    /** 宿主可承载多个变体（同一 Warframe 冲突组共用一个物品 id）。 */
    public FirearmCardItem(Item.Properties properties, String... variantIds) {
        super(properties, variantIds);
    }

    @Override
    protected void collectModifiers(ItemStack stack, ItemVariantDefinition definition, WeaponModProfile profile,
                                    ModifierContext ctx, ModifierSink sink) {
        XlccStaticModifiers.emit(definition.id(), FusionData.from(stack), sink);
    }

    @Override
    protected void appendVariantTooltip(ItemStack stack, @Nullable Level level, List<Component> tooltip,
                                        TooltipFlag flag, ItemVariantDefinition definition) {
        FusionData data = FusionData.from(stack);
        tooltip.add(Component.literal(""));
        XlccStaticModifiers.appendStaticLines(definition.id(), data, tooltip);
        CardsEntrypoint.appendEffectTooltip(definition.id().getPath(), data, tooltip);
        tooltip.add(Component.literal(""));
    }

    @Override
    public boolean canBeInstalledOn(ItemStack self, ItemStack weapon) {
        return JsonWeaponRestrictions.acceptsTrigger(self, weapon);
    }

    @Override
    protected void onGunFire(GunFireContext ctx) {
        EffectsEntrypoint.onGunFire(ctx.profile().variantId(), ctx);
    }

    // 药水类触发（on_headshot / on_gun_kill 等）由 XLVLib 的 TaczWeaponModItem 桥直接按卡牌 JSON 施加。

    @Override
    protected void onGunHurtPre(GunHurtContext ctx) {
        String variantId = ctx.profile().variantId();
        EffectsEntrypoint.onGunHurtPre(variantId, ctx);
        PrecisionEntrypoint.onGunHurtPre(variantId, ctx);
    }
}
