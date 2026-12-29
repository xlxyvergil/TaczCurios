package com.xlxyvergil.xlcc.items.mods.xlcc;

import com.xlxyvergil.xlcc.effect.SharpAmmoEffect;
import com.xlxyvergil.xlcc.firearms.shard.effects.FirearmBuffs;
import com.xlxyvergil.xlvlib.compat.tacz.TaczWeaponModItem;
import com.xlxyvergil.xlvlib.fusion.FusionData;
import com.xlxyvergil.xlvlib.variant.plain.ItemVariantDefinition;
import com.xlxyvergil.xlvlib.weapon.api.GunKillContext;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

/** 尖锐子弹：枪械击杀后获得暴击伤害提升（XLCC 自有状态效果 {@code xlcc:sharp_ammo}）。 */
public class SharpAmmo extends TaczWeaponModItem {

    private static final int DURATION_SECONDS = 9;

    public SharpAmmo(Item.Properties properties) {
        super(properties, "sharp_ammo");
    }

    @Override
    protected void onGunKill(GunKillContext ctx) {
        Player player = ctx.attacker();
        if (player == null || player.level().isClientSide || !FirearmBuffs.bind()) {
            return;
        }
        int level = Math.max(0, ctx.fusion().level());
        player.addEffect(new MobEffectInstance(FirearmBuffs.SHARP_AMMO.get(),
                DURATION_SECONDS * 20, level, false, false, true));
    }

    @Override
    protected void appendVariantTooltip(ItemStack stack, @Nullable Level level,
                                        List<Component> tooltip, TooltipFlag flag, ItemVariantDefinition definition) {
        int rank = Math.max(0, FusionData.from(stack).level());
        double value = SharpAmmoEffect.DEFAULT_VALUE_PER_LEVEL * (rank + 1) * 100;
        tooltip.add(Component.translatable("item.xlcc.sharp_ammo.effect",
                String.format("%.1f", value), DURATION_SECONDS).withStyle(ChatFormatting.AQUA));
    }
}
