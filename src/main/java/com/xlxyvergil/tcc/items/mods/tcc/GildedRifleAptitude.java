package com.xlxyvergil.tcc.items.mods.tcc;

import com.xlxyvergil.tcc.config.TccConfig;
import com.xlxyvergil.tcc.items.mods.TccWeaponModItem;
import com.xlxyvergil.tcclib.weapon.api.WeaponModProfile;
import com.xlxyvergil.tcclib.fusion.FusionData;
import com.xlxyvergil.tcclib.weapon.api.OwnerHurtContext;
import com.xlxyvergil.tcclib.variant.plain.ItemVariantDefinition;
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
import com.xlxyvergil.tcclib.weapon.api.ModifierContext;
import com.xlxyvergil.tcclib.weapon.api.ModifierSink;

/**
 * 宿主物品 {@code gilded_rifle_aptitude}：合并掉 1 个旧 id（{@code gilded_rifle_aptitude}）。
 *
 * <p>变体（id / 稀有度 / 枪型限制 / 对应旧类）：</p>
 * <ul>
 *   <li>{@code gilded_rifle_aptitude} / minecraft:epic / FIVE（rifle/sniper/smg/mg/rpg） /
 *       {@code GildedRifleAptitude}</li>
 * </ul>
 *
 * <p><b>为什么是独立宿主而不是某个 base 的 gilded 变体</b>：旧工程只有
 * {@code GildedRifleAptitude.java}，没有 {@code RifleAptitude.java} 本体；
 * {@code MERGE-PLAN.md} §0.2 的 57 id 清单、§1.1 宿主总表、本工程
 * {@code WeaponModRestrictions} 与 {@code weapon_mods/gilded_rifle_aptitude.json} 也一致
 * 把它登记为单变体宿主（旧 id 数 = 1）。因此本类是宿主本体，不存在需要归并的 base 宿主。</p>
 *
 * <p><b>属性</b>：无安装常驻属性——伤害乘算发生在 {@code LivingHurtEvent} 里（目标每有一种
 * HARMFUL 效果就乘 {@code 1 + n * perHarmful}）。引擎以 LOW 优先级分派 {@link #onHurt}，
 * 本类在其中按融合等级换算 {@code perHarmful}、四舍五入到 4 位小数后乘算本次伤害。</p>
 *
 * <p><b>有意变更</b>：tooltip 保留旧的 {@code item.tcc.gilded_rifle_aptitude.effect} 键
 * （没有可命名的常驻属性），参数为 0 级融合后的 {@code perHarmful * 100}，配色沿用旧的 WHITE。</p>
 */
public class GildedRifleAptitude extends TccWeaponModItem {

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
                .getActualValue(TccConfig.GILDED_RIFLE_APTITUDE_PER_HARMFUL.get());
        float multiplier = (float) (Math.round((1.0D + harmfulCount * perHarmful) * 10000.0D) / 10000.0D);
        ctx.multiplyAmount(multiplier);
    }

    @Override
    protected void appendVariantTooltip(ItemStack stack, @Nullable Level level,
                                        List<Component> tooltip, TooltipFlag flag, ItemVariantDefinition definition) {
        double perHarmful = FusionData.from(stack).getActualValue(TccConfig.GILDED_RIFLE_APTITUDE_PER_HARMFUL.get()) * 100;

        tooltip.add(Component.literal(""));

        tooltip.add(Component.translatable("item.tcc.gilded_rifle_aptitude.effect",
                        String.format("%+.0f", perHarmful))
                .withStyle(ChatFormatting.WHITE));

        tooltip.add(Component.literal(""));
    }

}
