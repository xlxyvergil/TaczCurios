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
 * 宿主物品 {@code infernal_chamber}：合并掉 2 个变体（infernal_chamber / gilded_infernal_chamber）。
 *
 * <p>变体（id / 稀有度 / 枪型限制）：</p>
 * <ul>
 *   <li>{@code infernal_chamber} / minecraft:common / SHOTGUN</li>
 *   <li>{@code gilded_infernal_chamber} / minecraft:epic / SHOTGUN</li>
 * </ul>
 *
 * <p><b>属性</b>：霰弹枪弹头数量（{@code BULLET_COUNT}）。两档运算方式不同——基础档 {@code ADDITION}，
 * 镀层档 {@code MULTIPLY_BASE}，所以是同一属性、两个独立的声明分支。镀层档另有击杀叠层效果
 * （tcclib {@code GildedInfernalChamberEffect}），那部分不在这里声明，只体现在 tooltip。</p>
 */
public class InfernalChamber extends TccWeaponModItem {

    public InfernalChamber(Item.Properties properties) {
        super(properties, "infernal_chamber", "gilded_infernal_chamber");
    }

    /** 第二档（gilded）：旧类 {@code GildedInfernalChamber}。 */
    private static boolean gilded(String variantId) {
        return "gilded_infernal_chamber".equals(variantId);
    }

    /** 该变体的弹头数量加成基础值（0 级）。 */
    private static double bulletCountBoost(String variantId) {
        return gilded(variantId)
                ? TccConfig.GILDED_INFERNAL_CHAMBER_BULLET_COUNT_BASE.get()
                : TccConfig.INFERNAL_CHAMBER_BULLET_COUNT_BOOST.get();
    }

    @Override
    protected void collectModifiers(ItemStack stack, ItemVariantDefinition definition, WeaponModProfile profile,
                                    ModifierContext ctx, ModifierSink sink) {
        String variantId = profile.variantId();
        boolean isGilded = gilded(variantId);
        double value = FusionData.from(stack).getActualValue(bulletCountBoost(variantId));

        sink.add(AttributeHelper.BULLET_COUNT, isGilded ? AttributeModifier.Operation.ADD_MULTIPLIED_BASE : AttributeModifier.Operation.ADD_VALUE, value, (isGilded ? "base_bullet_count" : "bullet_count"));
    }

    /**
     * 任意枪械击杀：镀层变体叠 {@code GILDED_INFERNAL_CHAMBER}（每次叠 max(1, 融合等级) 层，
     * 上限按史诗等级表折算，含除零守卫）。
     */
    @Override
    protected void onGunKill(GunKillContext ctx) {
        if (!gilded(ctx.profile().variantId())) {
            return;
        }
        applyGildedStackingBuff(ctx.attacker(), ctx.modStack(), LibMobEffects.GILDED_INFERNAL_CHAMBER,
                TccConfig.GILDED_INFERNAL_CHAMBER_DURATION.get(), TccConfig.GILDED_INFERNAL_CHAMBER_MAX_STACKS.get());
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

        double bulletCount = data.getActualValue(bulletCountBoost(variantId)) * 100;
        tooltip.add(WeaponModTooltips.formatModifierTooltip(bulletCount, "%.0f%%",
                        Component.translatable(AttributeHelper.BULLET_COUNT.value().getDescriptionId()))
                .withStyle(gilded(variantId) ? ChatFormatting.WHITE : ChatFormatting.GOLD));

        if (gilded(variantId)) {
            double killBoost = LibEffectValues.value(LibEffectValues.KEY_GILDED_INFERNAL_CHAMBER)
                    * 100 * (data.level() + 1);
            int duration = TccConfig.GILDED_INFERNAL_CHAMBER_DURATION.get();
            // 按该卡变体 maxLevel 折算；无等级（0）时退回原始叠层数，避免除零
            int maxStacks = TccConfig.GILDED_INFERNAL_CHAMBER_MAX_STACKS.get()
                    / Math.max(1, data.maxLevel());
            tooltip.add(Component.translatable("item.tcc.gilded_infernal_chamber.effect_kill",
                    String.format("%+.0f", killBoost), maxStacks, duration)
                    .withStyle(ChatFormatting.WHITE));
        }

        tooltip.add(Component.literal(""));
    }

}
