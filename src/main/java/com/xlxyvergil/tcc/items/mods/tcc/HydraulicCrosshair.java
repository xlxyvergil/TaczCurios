package com.xlxyvergil.tcc.items.mods.tcc;

import com.xlxyvergil.tcc.config.TccConfig;
import com.xlxyvergil.tcclib.compat.tacz.TaczWeaponModItem;
import com.xlxyvergil.tcclib.weapon.api.WeaponModProfile;
import com.xlxyvergil.tcclib.fusion.FusionData;
import com.xlxyvergil.tcclib.weapon.api.GunHeadshotContext;
import com.xlxyvergil.tcclib.weapon.api.GunKillContext;
import com.xlxyvergil.tcclib.util.LibEffectValues;
import com.xlxyvergil.tcclib.registry.LibMobEffects;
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
 * 宿主物品 {@code hydraulic_crosshair}。
 *
 * <p>变体（id / 稀有度 / 枪型限制）：</p>
 * <ul>
 *   <li>{@code hydraulic_crosshair} / minecraft:common / PISTOL</li>
 *   <li>{@code gilded_hydraulic_crosshair} / minecraft:epic / PISTOL</li>
 * </ul>
 *
 * <p><b>属性</b>：无安装常驻属性，暴击几率全部来自 tcclib 的效果类。效果钩子：
 * {@link #onGunHeadshot} 刷新液压准心/镀层液压准心 Buff；{@link #onGunKill} 在镀层爆头击杀时叠加击杀 Buff。</p>
 */
public class HydraulicCrosshair extends TaczWeaponModItem {

    public HydraulicCrosshair(Item.Properties properties) {
        super(properties, "hydraulic_crosshair", "gilded_hydraulic_crosshair");
    }

    /** 第二档（gilded）。 */
    private static boolean gilded(String variantId) {
        return "gilded_hydraulic_crosshair".equals(variantId);
    }

    private static final String VARIANT_HYDRAULIC_CROSSHAIR = "hydraulic_crosshair";
    private static final String VARIANT_GILDED_HYDRAULIC_CROSSHAIR = "gilded_hydraulic_crosshair";

    /** 爆头（含爆头击杀）：普通液压准心非叠层，等级按配置；镀层液压准心 amp = 融合等级。 */
    @Override
    protected void onGunHeadshot(GunHeadshotContext ctx) {
        Player player = ctx.attacker();
        String variantId = ctx.profile().variantId();
        if (VARIANT_HYDRAULIC_CROSSHAIR.equals(variantId)) {
            applyNonStackingBuff(player, LibMobEffects.HYDRAULIC_CROSSHAIR,
                    TccConfig.HYDRAULIC_CROSSHAIR_DURATION.get(),
                    TccConfig.HYDRAULIC_CROSSHAIR_BUFF_LEVELS.amplifier(FusionData.from(ctx.modStack()).level()));
        } else if (VARIANT_GILDED_HYDRAULIC_CROSSHAIR.equals(variantId)) {
            applyGildedBuff(player, ctx.modStack(), LibMobEffects.GILDED_HYDRAULIC_CROSSHAIR,
                    TccConfig.GILDED_HYDRAULIC_CROSSHAIR_DURATION.get());
        }
    }

    /** 镀层液压准心的爆头击杀叠层（非爆头击杀不叠）。 */
    @Override
    protected void onGunKill(GunKillContext ctx) {
        if (!VARIANT_GILDED_HYDRAULIC_CROSSHAIR.equals(ctx.profile().variantId()) || !ctx.headshot()) {
            return;
        }
        applyGildedStackingBuff(ctx.attacker(), ctx.modStack(), LibMobEffects.GILDED_HYDRAULIC_CROSSHAIR_KILL,
                TccConfig.GILDED_HYDRAULIC_CROSSHAIR_DURATION.get(),
                TccConfig.GILDED_HYDRAULIC_CROSSHAIR_MAX_STACKS.get());
    }

    // ---------------------------------------------------------------- 施加器

    /** 非叠层 Buff：等级按配置，时长刷新（ambient=false, visible=false, showIcon=true）。 */
    private static void applyNonStackingBuff(Player player, Holder<MobEffect> effect, int durationSeconds, int amplifier) {
        player.addEffect(new MobEffectInstance(effect, ticksOf(durationSeconds), amplifier, false, false, true));
    }

    /** 镀层基础 Buff：amplifier 直接取融合等级。 */
    private static void applyGildedBuff(Player player, ItemStack modStack, Holder<MobEffect> effect, int durationSeconds) {
        int level = FusionData.from(modStack).level();
        player.addEffect(new MobEffectInstance(effect, ticksOf(durationSeconds), level, false, false, true));
    }

    /** 叠层 Buff：已有实例时 min(旧 amp + addAmount, maxStackCount * addAmount)，否则 addAmount。 */
    private static void applyStackingBuff(Player player, Holder<MobEffect> effect, int durationSeconds,
                                          int maxStackCount, int addAmount) {
        MobEffectInstance existing = player.getEffect(effect);
        if (existing != null) {
            int maxAmplifier = maxStackCount * addAmount;
            int newAmplifier = Math.min(existing.getAmplifier() + addAmount, maxAmplifier);
            player.addEffect(new MobEffectInstance(effect, ticksOf(durationSeconds), newAmplifier, false, false, true));
        } else {
            player.addEffect(new MobEffectInstance(effect, ticksOf(durationSeconds), addAmount, false, false, true));
        }
    }

    /**
     * 镀层叠层 Buff：每次叠 max(1, 融合等级) 层，上限按该卡变体 JSON 的 maxLevel 折算
     * （maxLevel &gt; 0 ? maxStacks / maxLevel : maxStacks，含除零守卫）。
     */
    private static void applyGildedStackingBuff(Player player, ItemStack modStack, Holder<MobEffect> effect,
                                                int durationSeconds, int maxStacks) {
        int level = Math.max(1, FusionData.from(modStack).level());
        int maxLevel = FusionData.from(modStack).maxLevel();
        int maxStackCount = maxLevel > 0 ? maxStacks / maxLevel : maxStacks;
        applyStackingBuff(player, effect, durationSeconds, maxStackCount, level);
    }

    /** 配置值单位是秒，MobEffectInstance 单位是 tick。 */
    private static int ticksOf(int durationSeconds) {
        return durationSeconds * 20;
    }

    @Override
    protected void appendVariantTooltip(ItemStack stack, @Nullable Level level,
                                        List<Component> tooltip, TooltipFlag flag, ItemVariantDefinition definition) {
        String variantId = definition.id().getPath();
        FusionData data = FusionData.from(stack);

        tooltip.add(Component.literal(""));

        if (gilded(variantId)) {
            double baseCrit = LibEffectValues.value(LibEffectValues.KEY_GILDED_HYDRAULIC_CROSSHAIR)
                    * 100 * (data.level() + 1);
            double buffCrit = LibEffectValues.value(LibEffectValues.KEY_GILDED_HYDRAULIC_CROSSHAIR_KILL)
                    * 100 * (data.level() + 1);
            int duration = TccConfig.GILDED_HYDRAULIC_CROSSHAIR_DURATION.get();
            // 按该卡变体 maxLevel 折算；无等级（0）时退回原始叠层数，避免除零
            int maxStacks = TccConfig.GILDED_HYDRAULIC_CROSSHAIR_MAX_STACKS.get()
                    / Math.max(1, data.maxLevel());
            tooltip.add(Component.translatable("item.tcc.gilded_hydraulic_crosshair.effect_base",
                    String.format("%+.0f", baseCrit), duration)
                    .withStyle(ChatFormatting.WHITE));
            tooltip.add(Component.translatable("item.tcc.gilded_hydraulic_crosshair.effect_kill",
                    String.format("%+.0f", buffCrit), maxStacks, duration)
                    .withStyle(ChatFormatting.WHITE));
        } else {
            double baseCrit = LibEffectValues.value(LibEffectValues.KEY_HYDRAULIC_CROSSHAIR)
                    * TccConfig.HYDRAULIC_CROSSHAIR_BUFF_LEVELS.level(data.level()) * 100;
            int duration = TccConfig.HYDRAULIC_CROSSHAIR_DURATION.get();
            tooltip.add(Component.translatable("item.tcc.hydraulic_crosshair.effect",
                    String.format("%.1f", baseCrit), duration)
                    .withStyle(ChatFormatting.BLUE));
        }

        tooltip.add(Component.literal(""));
    }
}
