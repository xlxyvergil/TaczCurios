package com.xlxyvergil.xlcc.items.mods.xlcc;

import com.xlxyvergil.xlcc.config.XlccConfig;
import com.xlxyvergil.xlcc.effect.GildedHydraulicCrosshairEffect;
import com.xlxyvergil.xlcc.effect.GildedHydraulicCrosshairKillEffect;
import com.xlxyvergil.xlcc.effect.HydraulicCrosshairEffect;
import com.xlxyvergil.xlcc.firearms.shard.effects.FirearmBuffs;
import com.xlxyvergil.xlvlib.compat.tacz.TaczWeaponModItem;
import com.xlxyvergil.xlvlib.fusion.FusionData;
import com.xlxyvergil.xlvlib.variant.plain.ItemVariantDefinition;
import com.xlxyvergil.xlvlib.weapon.api.GunHeadshotContext;
import com.xlxyvergil.xlvlib.weapon.api.GunKillContext;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

/**
 * 宿主物品 {@code hydraulic_crosshair}。
 * 变体：{@code hydraulic_crosshair} / {@code gilded_hydraulic_crosshair}。
 * 暴击几率来自 XLCC 自有状态效果（{@code xlcc:hydraulic_crosshair} 与镀层系列）：
 * 爆头刷新液压准心/镀层液压准心 Buff，镀层爆头击杀时叠加击杀 Buff。
 */
public class HydraulicCrosshair extends TaczWeaponModItem {

    public HydraulicCrosshair(Item.Properties properties) {
        super(properties, "hydraulic_crosshair", "gilded_hydraulic_crosshair");
    }

    private static final String VARIANT_HYDRAULIC_CROSSHAIR = "hydraulic_crosshair";
    private static final String VARIANT_GILDED_HYDRAULIC_CROSSHAIR = "gilded_hydraulic_crosshair";
    private static final int HYDRAULIC_CROSSHAIR_DURATION_SECONDS = 9;

    private static boolean gilded(String variantId) {
        return VARIANT_GILDED_HYDRAULIC_CROSSHAIR.equals(variantId);
    }

    /** 爆头（含爆头击杀）：普通液压准心非叠层，镀层液压准心 amp = 融合等级。 */
    @Override
    protected void onGunHeadshot(GunHeadshotContext ctx) {
        Player player = ctx.attacker();
        if (player == null) {
            return;
        }
        String variantId = ctx.profile().variantId();
        if (!FirearmBuffs.bind()) {
            return;
        }
        if (VARIANT_GILDED_HYDRAULIC_CROSSHAIR.equals(variantId)) {
            applyBuff(player, ctx.modStack(), FirearmBuffs.GILDED_HYDRAULIC_CROSSHAIR,
                    XlccConfig.GILDED_HYDRAULIC_CROSSHAIR_DURATION.get());
        } else if (VARIANT_HYDRAULIC_CROSSHAIR.equals(variantId)) {
            applyBuff(player, ctx.modStack(), FirearmBuffs.HYDRAULIC_CROSSHAIR,
                    HYDRAULIC_CROSSHAIR_DURATION_SECONDS);
        }
    }

    /** 镀层液压准心的爆头击杀叠层（非爆头击杀不叠）。 */
    @Override
    protected void onGunKill(GunKillContext ctx) {
        if (!VARIANT_GILDED_HYDRAULIC_CROSSHAIR.equals(ctx.profile().variantId()) || !ctx.headshot()) {
            return;
        }
        if (!FirearmBuffs.bind()) {
            return;
        }
        applyGildedStackingBuff(ctx.attacker(), ctx.modStack(), FirearmBuffs.GILDED_HYDRAULIC_CROSSHAIR_KILL,
                XlccConfig.GILDED_HYDRAULIC_CROSSHAIR_DURATION.get(),
                XlccConfig.GILDED_HYDRAULIC_CROSSHAIR_MAX_STACKS.get());
    }

    /** amp 直接取融合等级。 */
    private static void applyBuff(Player player, ItemStack modStack, Holder<MobEffect> effect, int durationSeconds) {
        int level = Math.max(0, FusionData.from(modStack).level());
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

    private static void applyGildedStackingBuff(Player player, ItemStack modStack, Holder<MobEffect> effect,
                                                int durationSeconds, int maxStacks) {
        int level = Math.max(1, FusionData.from(modStack).level());
        int maxLevel = FusionData.from(modStack).maxLevel();
        int maxStackCount = maxLevel > 0 ? maxStacks / maxLevel : maxStacks;
        applyStackingBuff(player, effect, durationSeconds, maxStackCount, level);
    }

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
            double baseCrit = GildedHydraulicCrosshairEffect.DEFAULT_VALUE_PER_LEVEL * 100 * (data.level() + 1);
            double buffCrit = GildedHydraulicCrosshairKillEffect.DEFAULT_VALUE_PER_LEVEL * 100 * (data.level() + 1);
            int duration = XlccConfig.GILDED_HYDRAULIC_CROSSHAIR_DURATION.get();
            int maxStacks = XlccConfig.GILDED_HYDRAULIC_CROSSHAIR_MAX_STACKS.get()
                    / Math.max(1, data.maxLevel());
            tooltip.add(Component.translatable("item.xlcc.gilded_hydraulic_crosshair.effect_base",
                    String.format("%+.0f", baseCrit), duration).withStyle(ChatFormatting.WHITE));
            tooltip.add(Component.translatable("item.xlcc.gilded_hydraulic_crosshair.effect_kill",
                    String.format("%+.0f", buffCrit), maxStacks, duration).withStyle(ChatFormatting.WHITE));
        } else {
            double value = HydraulicCrosshairEffect.DEFAULT_VALUE_PER_LEVEL * (data.level() + 1) * 100;
            tooltip.add(Component.translatable("item.xlcc.hydraulic_crosshair.effect",
                    String.format("%.1f", value), HYDRAULIC_CROSSHAIR_DURATION_SECONDS).withStyle(ChatFormatting.BLUE));
        }

        tooltip.add(Component.literal(""));
    }
}
