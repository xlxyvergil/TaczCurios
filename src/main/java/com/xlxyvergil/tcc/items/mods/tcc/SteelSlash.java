package com.xlxyvergil.tcc.items.mods.tcc;

import com.xlxyvergil.tcc.config.TccConfig;
import com.xlxyvergil.tcc.items.mods.TccWeaponModItem;
import com.xlxyvergil.tcclib.weapon.api.WeaponModProfile;
import com.xlxyvergil.tcc.registries.TccItems;
import com.xlxyvergil.tcclib.fusion.FusionData;
import com.xlxyvergil.tcclib.weapon.api.WeaponModTooltips;
import com.xlxyvergil.tcclib.weapon.api.OwnerKillContext;
import com.xlxyvergil.tcclib.util.AttributeHelper;
import com.xlxyvergil.tcclib.util.LibEffectValues;
import com.xlxyvergil.tcclib.registry.LibMobEffects;
import com.xlxyvergil.tcclib.variant.plain.ItemVariantDefinition;
import com.xlxyvergil.tcclib.weapon.WeaponModNbt;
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
 * 宿主物品 {@code steel_slash}：合并掉 3 个变体。
 *
 * <p>变体（id / 稀有度 / 枪型限制）：</p>
 * <ul>
 *   <li>{@code steel_slash} / minecraft:common / MELEE（base）</li>
 *   <li>{@code sacrifice_steel} / minecraft:epic / MELEE</li>
 *   <li>{@code gilded_steel_slash} / minecraft:epic / MELEE（效果变体）</li>
 * </ul>
 *
 * <p><b>属性</b>：三者都是暴击几率（{@code CRIT_CHANCE}）的 {@code MULTIPLY_BASE}，按变体取不同配置键，
 * 随融合等级缩放；{@code gilded_steel_slash} 除基础暴击几率外还挂「击杀叠层加暴击伤害」效果
 * （{@code tcclib:gilded_steel_slash}，数值取 {@link LibEffectValues#KEY_GILDED_STEEL_SLASH}，
 * 击杀触发走本类的 {@link #onLivingDeath}）。</p>
 *
 * <p><b>套装</b>：{@code sacrifice_steel} 与 {@code sacrifice_oppression} 互为一对，
 * 同时安装时直接按 {@code sacrifice_set.setBonus} 放大暴击几率（Warframe 套装规则：所有等级统一 ×1.25，不随融合等级插值）。
 * 旧实现用第二个修饰符叠加，这里折进同一个值——两条都是同一属性上的 {@code MULTIPLY_BASE}，
 * 系数线性相加，故 {@code base * setBonus} 与旧实现数值等价，且不额外造 UUID。</p>
 */
public class SteelSlash extends TccWeaponModItem {

    private static final String VARIANT_SACRIFICE_STEEL = "sacrifice_steel";
    private static final String VARIANT_GILDED_STEEL_SLASH = "gilded_steel_slash";

    public SteelSlash(Item.Properties properties) {
        super(properties, "steel_slash", "sacrifice_steel", "gilded_steel_slash");
    }

    /** 该变体的暴击几率加成基础值（0 级）。base 键平铺，非 base 键下沉在各自变体段。 */
    private static double critChanceBoost(String variantId) {
        return switch (variantId) {
            case VARIANT_SACRIFICE_STEEL -> TccConfig.SACRIFICE_STEEL_CRIT_CHANCE.get();
            case VARIANT_GILDED_STEEL_SLASH -> TccConfig.GILDED_STEEL_SLASH_CRIT_CHANCE_BASE.get();
            default -> TccConfig.STEEL_SLASH_CRIT_CHANCE.get();
        };
    }

    /** 短键：{@code gilded_steel_slash} 沿用旧后缀 {@code base_crit_chance}，其余为 {@code crit_chance}。 */
    private static String modifierKey(String variantId) {
        return VARIANT_GILDED_STEEL_SLASH.equals(variantId) ? "base_crit_chance" : "crit_chance";
    }

    /**
     * 该栈是否为 {@code sacrifice_steel} 变体。
     *
     * <p>公开给 {@link SacrificeOppression} 做套装判定：旧实现直接比较物品
     * {@code TccItems.SACRIFICE_STEEL}，合并后同一物品承载三个变体，必须再看变体 id。</p>
     */
    public static boolean isSacrificeSteel(@Nullable ItemStack stack) {
        if (stack == null || stack.isEmpty() || !(stack.getItem() instanceof SteelSlash)) {
            return false;
        }
        net.minecraft.resources.ResourceLocation id = WeaponModNbt.readVariantId(stack);
        return id != null && VARIANT_SACRIFICE_STEEL.equals(id.getPath());
    }

    /** 同一把武器上是否还安装了 {@code sacrifice_oppression}（任一变体）。 */
    private static boolean hasSacrificeOppression(ModifierContext ctx) {
        return ctx.has(TccItems.SACRIFICE_OPPRESSION.get());
    }

    /**
     * 套装倍率：直接返回 {@code sacrifice_set.setBonus}（默认 1.25）。
     *
     * <p>Warframe Wiki（Sacrificial Steel / Sacrificial Pressure）：牺牲套装组合效果为
     * 「提升 25% 组合 MOD 数值」，各等级均按 ×1.25 生效（0 级同样生效）。因此这里不再按融合等级
     * 从 1.0 线性插值——否则 0 级套装加成会变成 +0%，与本体规则不符。</p>
     */
    private static double setBonusMultiplier() {
        return TccConfig.SACRIFICE_SET_BONUS.get();
    }

    @Override
    protected void collectModifiers(ItemStack stack, ItemVariantDefinition definition, WeaponModProfile profile,
                                    ModifierContext ctx, ModifierSink sink) {
        String variantId = profile.variantId();
        double base = FusionData.from(stack).getActualValue(critChanceBoost(variantId));

        double multiplier = 1.0D;
        if (VARIANT_SACRIFICE_STEEL.equals(variantId) && hasSacrificeOppression(ctx)) {
            multiplier = setBonusMultiplier();
        }

        sink.add(AttributeHelper.CRIT_CHANCE, AttributeModifier.Operation.ADD_MULTIPLIED_BASE, base * multiplier, modifierKey(variantId));
    }

    /**
     * 持有者（玩家）击杀任意目标：仅 {@code gilded_steel_slash} 叠 {@code GILDED_STEEL_SLASH}
     * （每次叠 max(1, 融合等级) 层，上限按史诗等级表折算，含除零守卫）。
     */
    @Override
    protected void onLivingDeath(OwnerKillContext ctx) {
        if (!(ctx.attacker() instanceof Player player)) {
            return;
        }
        if (!VARIANT_GILDED_STEEL_SLASH.equals(ctx.profile().variantId())) {
            return;
        }
        applyGildedStackingBuff(player, ctx.modStack(), LibMobEffects.GILDED_STEEL_SLASH,
                TccConfig.GILDED_STEEL_SLASH_DURATION.get(), TccConfig.GILDED_STEEL_SLASH_MAX_STACKS.get());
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

    /** 镀层叠层 Buff：每次叠 max(1, 融合等级) 层，上限 maxLevel &gt; 0 ? maxStacks / maxLevel : maxStacks。 */
    private static void applyGildedStackingBuff(Player player, ItemStack modStack, Holder<MobEffect> effect,
                                                int durationSeconds, int maxStacks) {
        int level = Math.max(1, FusionData.from(modStack).level());
        int maxLevel = TccConfig.MAX_LEVEL_EPIC.get();
        int maxStackCount = maxLevel > 0 ? maxStacks / maxLevel : maxStacks;
        applyStackingBuff(player, effect, durationSeconds, maxStackCount, level);
    }

    @Override
    protected void appendVariantTooltip(ItemStack stack, @Nullable Level level,
                                        List<Component> tooltip, TooltipFlag flag, ItemVariantDefinition definition) {
        String variantId = definition.id().getPath();
        FusionData fusion = FusionData.from(stack);
        double critChance = fusion.getActualValue(critChanceBoost(variantId)) * 100;

        tooltip.add(Component.literal(""));
        tooltip.add(WeaponModTooltips.formatModifierTooltip(critChance, "%.0f%%",
                        Component.translatable(AttributeHelper.CRIT_CHANCE.value().getDescriptionId()))
                .withStyle("steel_slash".equals(variantId) ? ChatFormatting.BLUE : ChatFormatting.WHITE));

        if (VARIANT_SACRIFICE_STEEL.equals(variantId)) {
        double setBonus = setBonusMultiplier() - 1.0D;
            tooltip.add(Component.translatable("item.tcc.sacrifice_steel.set_bonus",
                            String.format("%+.0f", setBonus * 100))
                    .withStyle(ChatFormatting.LIGHT_PURPLE));
        } else if (VARIANT_GILDED_STEEL_SLASH.equals(variantId)) {
            double perLevel = LibEffectValues.value(LibEffectValues.KEY_GILDED_STEEL_SLASH) * 100;
            double bonus = perLevel * (fusion.level() + 1);
            int maxStacks = maxStacks();
            tooltip.add(Component.translatable("item.tcc.gilded_steel_slash.effect_kill",
                            String.format("%+.0f", bonus),
                            maxStacks,
                            TccConfig.GILDED_STEEL_SLASH_DURATION.get())
                    .withStyle(ChatFormatting.WHITE));
        }

        tooltip.add(Component.literal(""));
    }

    /**
     * 叠层上限：旧实现是 {@code maxStacks / fusionMaxLevelEpic}（48/12=4 组），
     * 表达「每个融合等级占一份」。等级表上限为 0 时退回原始叠层数，避免除零。
     */
    private static int maxStacks() {
        int maxLevel = TccConfig.MAX_LEVEL_EPIC.get();
        int stacks = TccConfig.GILDED_STEEL_SLASH_MAX_STACKS.get();
        return maxLevel > 0 ? stacks / maxLevel : stacks;
    }

}
