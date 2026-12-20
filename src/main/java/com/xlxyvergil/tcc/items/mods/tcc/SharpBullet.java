package com.xlxyvergil.tcc.items.mods.tcc;

import com.xlxyvergil.tcc.config.TccConfig;
import com.xlxyvergil.tcc.items.mods.TccWeaponModItem;
import com.xlxyvergil.tcclib.weapon.api.WeaponModProfile;
import com.xlxyvergil.tcclib.fusion.FusionData;
import com.xlxyvergil.tcclib.weapon.api.GunKillContext;
import com.xlxyvergil.tcclib.registry.LibMobEffects;
import com.xlxyvergil.tcclib.util.LibEffectValues;
import com.xlxyvergil.tcclib.variant.plain.ItemVariantDefinition;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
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
 * 宿主物品 {@code sharp_bullet}：合并掉 1 个旧 id（{@code sharp_bullet}）。
 *
 * <p>变体（id / 稀有度 / 枪型限制 / 对应旧类）：</p>
 * <ul>
 *   <li>{@code sharp_bullet} / minecraft:uncommon / FIVE / {@code SharpBullet}</li>
 * </ul>
 *
 * <p><b>属性</b>：无安装常驻属性（旧实现 {@code declareModifiers} 本就是空体）——
 * 暴击伤害由枪械击杀后施加的 {@code tcclib:sharp_bullet} 效果提供，每级 +13% 暴击伤害。
 * 效果类与数值都在 tcclib：{@code effect/SharpBulletEffect.java:18}；每级数值由
 * {@link LibEffectValues#KEY_SHARP_BULLET} 承载（{@code util/LibEffectValues.java:67}，默认 0.13D）。
 * tooltip 与效果读同一个 key，因此两边天然同源、改配置即同步。</p>
 *
 * <p><b>事件</b>：任意枪械击杀（{@code EntityKillByGunEvent}）时引擎调用本类的 {@link #onGunKill}，
 * 施加 {@code LibMobEffects.SHARP_BULLET}（非叠层，amplifier 0，不判爆头，时长取配置）。</p>
 */
public class SharpBullet extends TccWeaponModItem {

    public SharpBullet(Item.Properties properties) {
        super(properties, "sharp_bullet");
    }

    private static final String VARIANT_SHARP_BULLET = "sharp_bullet";

    /** 任意枪械击杀：非叠层尖锐子弹 Buff。 */
    @Override
    protected void onGunKill(GunKillContext ctx) {
        if (!VARIANT_SHARP_BULLET.equals(ctx.profile().variantId())) {
            return;
        }
        applyNonStackingBuff(ctx.attacker(), LibMobEffects.SHARP_BULLET, TccConfig.SHARP_BULLET_DURATION.get());
    }

    /** 非叠层 Buff：amplifier 固定 0，时长刷新（ambient=false, visible=false, showIcon=true）。 */
    private static void applyNonStackingBuff(Player player, Holder<MobEffect> effect, int durationSeconds) {
        player.addEffect(new MobEffectInstance(effect, durationSeconds * 20, 0, false, false, true));
    }

    @Override
    protected void appendVariantTooltip(ItemStack stack, @Nullable Level level,
                                         List<Component> tooltip, TooltipFlag flag, ItemVariantDefinition definition) {
        double baseCritDamage = FusionData.from(stack)
                .getActualValue(LibEffectValues.value(LibEffectValues.KEY_SHARP_BULLET)) * 100;
        int duration = TccConfig.SHARP_BULLET_DURATION.get();

        tooltip.add(Component.literal(""));

        tooltip.add(Component.translatable("item.tcc.sharp_bullet.effect",
                        String.format("%+.0f", baseCritDamage), duration)
                .withStyle(ChatFormatting.AQUA));

        tooltip.add(Component.literal(""));
    }
}
