package com.xlxyvergil.xlcc.items.mods.xlcc;

import com.xlxyvergil.xlcc.config.XlccConfig;
import com.xlxyvergil.xlcc.effect.ArgonScopeEffect;
import com.xlxyvergil.xlcc.effect.GildedArgonScopeEffect;
import com.xlxyvergil.xlcc.effect.GildedArgonScopeKillEffect;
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
 * 宿主物品 {@code argon_scope}。
 * 暴击几率来自 XLCC 自有状态效果（{@code xlcc:argon_scope} 与镀层系列），
 * 爆头时刷新氩晶/镀层氩晶 Buff，镀层爆头击杀时叠加击杀 Buff。
 */
public class ArgonScope extends TaczWeaponModItem {

    public ArgonScope(Item.Properties properties) {
        super(properties, "argon_scope", "gilded_argon_scope");
    }

    private static final String VARIANT_ARGON_SCOPE = "argon_scope";
    private static final String VARIANT_GILDED_ARGON_SCOPE = "gilded_argon_scope";
    private static final int ARGON_SCOPE_DURATION_SECONDS = 9;

    /** 爆头（含爆头击杀）：普通氩晶非叠层，镀层氩晶 amp = 融合等级。 */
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
        int level = Math.max(0, FusionData.from(ctx.modStack()).level());
        if (VARIANT_GILDED_ARGON_SCOPE.equals(variantId)) {
            applyBuff(player, FirearmBuffs.GILDED_ARGON_SCOPE,
                    XlccConfig.GILDED_ARGON_SCOPE_DURATION.get(), level);
        } else if (VARIANT_ARGON_SCOPE.equals(variantId)) {
            applyBuff(player, FirearmBuffs.ARGON_SCOPE, ARGON_SCOPE_DURATION_SECONDS, level);
        }
    }

    /** 镀层氩晶的爆头击杀叠层（非爆头击杀不叠）。 */
    @Override
    protected void onGunKill(GunKillContext ctx) {
        if (!VARIANT_GILDED_ARGON_SCOPE.equals(ctx.profile().variantId()) || !ctx.headshot()) {
            return;
        }
        if (!FirearmBuffs.bind()) {
            return;
        }
        applyGildedStackingBuff(ctx.attacker(), ctx.modStack(), FirearmBuffs.GILDED_ARGON_SCOPE_KILL,
                XlccConfig.GILDED_ARGON_SCOPE_DURATION.get(), XlccConfig.GILDED_ARGON_SCOPE_MAX_STACKS.get());
    }

    private static void applyBuff(Player player, Holder<MobEffect> effect, int durationSeconds, int amplifier) {
        player.addEffect(new MobEffectInstance(effect, ticksOf(durationSeconds), amplifier, false, false, true));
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

        if (VARIANT_GILDED_ARGON_SCOPE.equals(variantId)) {
            double baseCrit = GildedArgonScopeEffect.DEFAULT_VALUE_PER_LEVEL * 100 * (data.level() + 1);
            double buffCrit = GildedArgonScopeKillEffect.DEFAULT_VALUE_PER_LEVEL * 100 * (data.level() + 1);
            int duration = XlccConfig.GILDED_ARGON_SCOPE_DURATION.get();
            int maxStacks = XlccConfig.GILDED_ARGON_SCOPE_MAX_STACKS.get()
                    / Math.max(1, data.maxLevel());
            tooltip.add(Component.translatable("item.xlcc.gilded_argon_scope.effect_base",
                    String.format("%+.0f", baseCrit), duration)
                    .withStyle(ChatFormatting.WHITE));
            tooltip.add(Component.translatable("item.xlcc.gilded_argon_scope.effect_kill",
                    String.format("%+.0f", buffCrit), maxStacks, duration)
                    .withStyle(ChatFormatting.WHITE));
        } else {
            double value = ArgonScopeEffect.DEFAULT_VALUE_PER_LEVEL * (data.level() + 1) * 100;
            tooltip.add(Component.translatable("item.xlcc.argon_scope.effect",
                    String.format("%.1f", value), ARGON_SCOPE_DURATION_SECONDS).withStyle(ChatFormatting.GOLD));
        }

        tooltip.add(Component.literal(""));
    }
}
