package com.xlxyvergil.tcc.items.mods.tcc;

import com.xlxyvergil.tcc.config.TccConfig;
import com.xlxyvergil.tcc.items.mods.TccWeaponModItem;
import com.xlxyvergil.tcclib.weapon.api.WeaponModProfile;
import com.xlxyvergil.tcclib.fusion.FusionData;
import com.xlxyvergil.tcclib.weapon.api.WeaponModTooltips;
import com.xlxyvergil.tcclib.weapon.api.GunKillContext;
import com.xlxyvergil.tcclib.util.AttributeHelper;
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
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;
import com.xlxyvergil.tcclib.weapon.api.ModifierContext;
import com.xlxyvergil.tcclib.weapon.api.ModifierSink;

/**
 * 宿主物品 {@code split_chamber}：合并掉 2 个变体（split_chamber / gilded_split_chamber）。
 *
 * <p>变体（id / 稀有度 / 枪型限制）：</p>
 * <ul>
 *   <li>{@code split_chamber} / minecraft:rare / FIVE —— {@code ADDITION}</li>
 *   <li>{@code gilded_split_chamber} / minecraft:epic / FIVE —— {@code MULTIPLY_BASE}，另带击杀叠加 Buff</li>
 * </ul>
 *
 * <p><b>属性</b>：弹头数量（{@code BULLET_COUNT}）。两个变体运算方式不同，UUID 由变体 id 派生。</p>
 */
public class SplitChamber extends TccWeaponModItem {

    public SplitChamber(Item.Properties properties) {
        super(properties, "split_chamber", "gilded_split_chamber");
    }

    private static boolean gilded(String variantId) {
        return "gilded_split_chamber".equals(variantId);
    }

    private static double bulletCount(String variantId) {
        return gilded(variantId)
                ? TccConfig.GILDED_SPLIT_CHAMBER_BULLET_COUNT_BASE.get()
                : TccConfig.SPLIT_CHAMBER_BULLET_COUNT_BOOST.get();
    }

    @Override
    protected void collectModifiers(ItemStack stack, ItemVariantDefinition definition, WeaponModProfile profile,
                                    ModifierContext ctx, ModifierSink sink) {
        String variantId = profile.variantId();
        boolean isGilded = gilded(variantId);
        double value = FusionData.from(stack).getActualValue(bulletCount(variantId));

        sink.add(AttributeHelper.BULLET_COUNT, isGilded ? AttributeModifier.Operation.ADD_MULTIPLIED_BASE : AttributeModifier.Operation.ADD_VALUE, value, (isGilded ? "base_bullet_count" : "bullet_count"));
    }

    /**
     * 任意枪械击杀（不要求爆头）：镀层变体叠 {@code GILDED_SPLIT_CHAMBER}（每次叠 max(1, 融合等级) 层，
     * 上限按史诗等级表折算，含除零守卫）。
     */
    @Override
    protected void onGunKill(GunKillContext ctx) {
        if (!gilded(ctx.profile().variantId())) {
            return;
        }
        applyGildedStackingBuff(ctx.attacker(), ctx.modStack(), LibMobEffects.GILDED_SPLIT_CHAMBER,
                TccConfig.GILDED_SPLIT_CHAMBER_DURATION.get(), TccConfig.GILDED_SPLIT_CHAMBER_MAX_STACKS.get());
    }

    // ---------------------------------------------------------------- 叠层施加器

    /** 叠层 Buff：已有实例时 min(旧 amp + addAmount, maxStackCount * addAmount)，否则 addAmount。 */
    private static void applyStackingBuff(Player player, Holder<MobEffect> effect, int durationSeconds,
                                          int maxStackCount, int addAmount) {
        int ticks = durationSeconds * 20;
        MobEffectInstance existing = player.getEffect(effect);
        if (existing != null) {
            int maxAmplifier = maxStackCount * addAmount;
            int newAmplifier = Math.min(existing.getAmplifier() + addAmount, maxAmplifier);
            player.addEffect(new MobEffectInstance(effect, ticks, newAmplifier, false, false, true));
        } else {
            player.addEffect(new MobEffectInstance(effect, ticks, addAmount, false, false, true));
        }
    }

    /** 镀层叠层 Buff：每次叠 max(1, 融合等级) 层，上限 maxLevel（该卡变体 JSON）&gt; 0 ? maxStacks / maxLevel : maxStacks。 */
    private static void applyGildedStackingBuff(Player player, ItemStack modStack, Holder<MobEffect> effect,
                                                int durationSeconds, int maxStacks) {
        int level = Math.max(1, FusionData.from(modStack).level());
        int maxLevel = FusionData.from(modStack).maxLevel();
        int maxStackCount = maxLevel > 0 ? maxStacks / maxLevel : maxStacks;
        applyStackingBuff(player, effect, durationSeconds, maxStackCount, level);
    }

    @Override
    protected void appendVariantTooltip(ItemStack stack, @Nullable Level level,
                                        List<Component> tooltip, TooltipFlag flag, ItemVariantDefinition definition) {
        String variantId = definition.id().getPath();
        FusionData data = FusionData.from(stack);

        tooltip.add(Component.literal(""));

        tooltip.add(WeaponModTooltips.formatModifierTooltip(
                        data.getActualValue(bulletCount(variantId)) * 100, "%.0f%%",
                        Component.translatable(AttributeHelper.BULLET_COUNT.value().getDescriptionId()))
                .withStyle(gilded(variantId) ? ChatFormatting.WHITE : ChatFormatting.GOLD));

        if (gilded(variantId)) {
            double buffBulletCount = LibEffectValues.value(LibEffectValues.KEY_GILDED_SPLIT_CHAMBER)
                    * 100 * (data.level() + 1);
            int duration = TccConfig.GILDED_SPLIT_CHAMBER_DURATION.get();
            int maxStacks = TccConfig.GILDED_SPLIT_CHAMBER_MAX_STACKS.get()
                    / Math.max(1, data.maxLevel());
            tooltip.add(Component.translatable("item.tcc.gilded_split_chamber.effect_kill",
                    String.format("%+.0f", buffBulletCount), maxStacks, duration)
                    .withStyle(ChatFormatting.WHITE));
        }

        tooltip.add(Component.literal(""));
    }
}
