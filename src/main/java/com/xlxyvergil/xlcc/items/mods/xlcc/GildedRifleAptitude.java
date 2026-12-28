package com.xlxyvergil.xlcc.items.mods.xlcc;

import com.xlxyvergil.xlcc.config.XlccConfig;
import com.xlxyvergil.xlvlib.compat.tacz.TaczWeaponModItem;
import com.xlxyvergil.xlvlib.weapon.api.WeaponModProfile;
import com.xlxyvergil.xlvlib.fusion.FusionData;
import com.xlxyvergil.xlvlib.weapon.api.OwnerHurtContext;
import com.xlxyvergil.xlvlib.variant.plain.ItemVariantDefinition;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;
import com.xlxyvergil.xlvlib.weapon.api.ModifierContext;
import com.xlxyvergil.xlvlib.weapon.api.ModifierSink;

/**
 * 宿主物品 {@code gilded_rifle_aptitude}。
 *
 * <p>变体（id / 稀有度 / 枪型限制）：</p>
 * <ul>
 *   <li>{@code gilded_rifle_aptitude} / minecraft:epic / FIVE（rifle/sniper/smg/mg/rpg）</li>
 * </ul>
 *
 * <p><b>独立宿主</b>：本改装件没有 base 本体，只有 gilded 一个变体；
 * {@code WeaponModRestrictions} 与 {@code weapon_mods/gilded_rifle_aptitude.json} 都把它登记为单变体宿主。</p>
 *
 * <p><b>属性</b>：无安装常驻属性——伤害乘算发生在 {@code LivingHurtEvent} 里（目标每有一种
 * HARMFUL 效果就乘 {@code 1 + n * perHarmful}）。引擎以 LOW 优先级分派 {@link #onHurt}，
 * 本类在其中按融合等级换算 {@code perHarmful}、四舍五入到 4 位小数后乘算本次伤害。</p>
 *
 * <p><b>tooltip</b>：使用 {@code item.xlcc.gilded_rifle_aptitude.effect} 键（没有可命名的常驻属性），
 * 参数为 0 级融合后的 {@code perHarmful * 100}，配色 WHITE。</p>
 */
public class GildedRifleAptitude extends TaczWeaponModItem {

    public GildedRifleAptitude(Item.Properties properties) {
        super(properties, "gilded_rifle_aptitude");
    }

    /**
     * 持有者为玩家且目标身上有负面效果：{@code multiplier = round4(1 + n * perHarmful)}，乘到本次伤害上。
     */
    @Override
    protected void onHurt(OwnerHurtContext ctx) {
        if (!(ctx.attacker() instanceof Player)) {
            return;
        }
        LivingEntity victim = ctx.victim();
        long harmfulCount = victim.getActiveEffects().stream()
                .filter(instance -> instance.getEffect().value().getCategory() == MobEffectCategory.HARMFUL)
                .count();
        if (harmfulCount == 0) {
            return;
        }
        double perHarmful = FusionData.from(ctx.modStack())
                .getActualValue(XlccConfig.GILDED_RIFLE_APTITUDE_PER_HARMFUL.get());
        float multiplier = (float) (Math.round((1.0D + harmfulCount * perHarmful) * 10000.0D) / 10000.0D);
        ctx.multiplyAmount(multiplier);
    }

    @Override
    protected void appendVariantTooltip(ItemStack stack, @Nullable Level level,
                                        List<Component> tooltip, TooltipFlag flag, ItemVariantDefinition definition) {
        double perHarmful = FusionData.from(stack).getActualValue(XlccConfig.GILDED_RIFLE_APTITUDE_PER_HARMFUL.get()) * 100;

        tooltip.add(Component.literal(""));

        tooltip.add(Component.translatable("item.xlcc.gilded_rifle_aptitude.effect",
                        String.format("%+.0f", perHarmful))
                .withStyle(ChatFormatting.WHITE));

        tooltip.add(Component.literal(""));
    }

}
