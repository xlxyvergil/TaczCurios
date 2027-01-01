package com.xlxyvergil.xlcc.card;

import com.xlxyvergil.xlcc.firearms.shard.cards.CardsEntrypoint;
import com.xlxyvergil.xlcc.firearms.shard.effects.EffectsEntrypoint;
import com.xlxyvergil.xlcc.firearms.shard.precision.PrecisionEntrypoint;
import com.xlxyvergil.xlcc.Xlcc;
import com.xlxyvergil.xlvlib.compat.tacz.TaczVariantBehavior;
import com.xlxyvergil.xlvlib.fusion.FusionData;
import com.xlxyvergil.xlvlib.variant.plain.ItemVariantDefinition;
import com.xlxyvergil.xlvlib.weapon.api.GunHurtContext;
import com.xlxyvergil.xlvlib.weapon.api.ModifierContext;
import com.xlxyvergil.xlvlib.weapon.api.ModifierSink;
import com.xlxyvergil.xlvlib.weapon.api.WeaponModProfile;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

/** XLCC 普通卡通用行为（按定义命名空间回退）；精确完整 ID 注册的行为优先。 */
public final class XlccCardBehavior implements TaczVariantBehavior {

    @Override
    public void collectModifiers(ItemStack stack, ItemVariantDefinition definition, WeaponModProfile profile,
                                 ModifierContext ctx, ModifierSink sink) {
        XlccStaticModifiers.emit(definition.id(), FusionData.from(stack), sink);
    }

    @Override
    public void appendTooltip(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag,
                              ItemVariantDefinition definition) {
        FusionData data = FusionData.from(stack);
        tooltip.add(Component.literal(""));
        XlccStaticModifiers.appendStaticLines(definition.id(), data, tooltip);
        CardsEntrypoint.appendEffectTooltip(Xlcc.barePath(definition.id()), data, tooltip);
        tooltip.add(Component.literal(""));
    }

    @Override
    public void onGunHurtPre(GunHurtContext ctx) {
        String variantId = Xlcc.barePath(ctx.profile().variantId());
        EffectsEntrypoint.onGunHurtPre(variantId, ctx);
        PrecisionEntrypoint.onGunHurtPre(variantId, ctx);
    }
}
