package com.xlxyvergil.tcc.items.curios.tcc;

import com.xlxyvergil.tcc.config.TccConfig;
import com.xlxyvergil.tcc.items.variants.TccVariantCurioItem;
import com.xlxyvergil.tcc.items.variants.TccVariantProfile;
import com.xlxyvergil.tcc.util.FusionData;
import com.xlxyvergil.tcclib.util.LibEffectValues;
import com.xlxyvergil.tcclib.variant.VariantDefinition;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

/**
 * 宿主物品 {@code sharp_bullet}：合并掉 1 个旧 id（{@code sharp_bullet}）。
 *
 * <p>变体（id / 稀有度 / 枪型限制 / 对应旧类）：</p>
 * <ul>
 *   <li>{@code sharp_bullet} / minecraft:uncommon / FIVE / {@code SharpBullet}</li>
 * </ul>
 *
 * <p><b>属性</b>：无装备常驻属性（旧实现 {@code declareModifiers} 本就是空体）——
 * 暴击伤害由枪械击杀后施加的 {@code tcclib:sharp_bullet} 效果提供，每级 +13% 暴击伤害。
 * 效果类与数值都在 tcclib：{@code effect/SharpBulletEffect.java:18}；每级数值由
 * {@link LibEffectValues#KEY_SHARP_BULLET} 承载（{@code util/LibEffectValues.java:67}，默认 0.13D）。
 * tooltip 与效果读同一个 key，因此两边天然同源、改配置即同步。</p>
 *
 * <p><b>事件（不在本类实现）</b>：击杀触发已由 {@code event.CurioCombatBuffHandler#onGunKill}
 * （{@code EntityKillByGunEvent}，默认优先级）接线：判到 {@code TccItems.SHARP_BULLET} 的
 * {@code sharp_bullet} 变体后，经 {@code applyNonStackingIfWorn} 施加 {@code LibMobEffects.SHARP_BULLET}
 * （非叠层，不判爆头）。旧实现对应 {@code CurioCombatEventHandler#onGunKill} 里的
 * {@code addEffect(sharp_bullet, duration * 20, amplifier 0)}。</p>
 */
public class SharpBullet extends TccVariantCurioItem {

    public SharpBullet(Item.Properties properties) {
        super(properties, "sharp_bullet");
    }

    @Override
    protected void declareProfileModifiers(LivingEntity entity, ItemStack stack,
                                            VariantDefinition definition, TccVariantProfile profile) {
        // 不声明任何常驻属性：+13%/级 暴击伤害由击杀 Buff 提供（与旧实现一致）。
    }

    @Override
    protected void appendVariantTooltip(ItemStack stack, @Nullable Level level,
                                         List<Component> tooltip, TooltipFlag flag, VariantDefinition definition) {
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
