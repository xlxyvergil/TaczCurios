package com.xlxyvergil.xlcc.items.mods.xlcc;

import com.xlxyvergil.xlcc.config.XlccConfig;
import com.xlxyvergil.xlcc.effect.GildedInfernalChamberEffect;
import com.xlxyvergil.xlcc.firearms.shard.effects.FirearmBuffs;
import com.xlxyvergil.xlcc.card.XlccStaticModifiers;
import com.xlxyvergil.xlvlib.compat.tacz.TaczWeaponModItem;
import com.xlxyvergil.xlvlib.weapon.api.WeaponModProfile;
import com.xlxyvergil.xlvlib.fusion.FusionData;
import com.xlxyvergil.xlvlib.weapon.api.GunKillContext;
import com.xlxyvergil.xlvlib.util.LibEffectValues;
import com.xlxyvergil.xlvlib.registry.LibMobEffects;
import com.xlxyvergil.xlvlib.variant.plain.ItemVariantDefinition;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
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
 * 宿主物品 {@code infernal_chamber}。
 *
 * <p>变体（id / 稀有度 / 枪型限制）：</p>
 * <ul>
 *   <li>{@code infernal_chamber} / minecraft:common / SHOTGUN</li>
 *   <li>{@code gilded_infernal_chamber} / minecraft:epic / SHOTGUN</li>
 * </ul>
 *
 * <p><b>属性</b>：霰弹枪弹头数量（{@code BULLET_COUNT}）。静态条目由
 * {@code xlvlib_attribute_modifiers} 数据驱动；镀层击杀叠层 Buff 仍走 Java。</p>
 */
public class InfernalChamber extends TaczWeaponModItem {

    public InfernalChamber(Item.Properties properties) {
        super(properties, "infernal_chamber", "gilded_infernal_chamber");
    }

    /** 第二档（gilded）。 */
    private static boolean gilded(String variantId) {
        return "gilded_infernal_chamber".equals(variantId);
    }

    @Override
    protected void collectModifiers(ItemStack stack, ItemVariantDefinition definition, WeaponModProfile profile,
                                    ModifierContext ctx, ModifierSink sink) {
        XlccStaticModifiers.emit(definition.id(), FusionData.from(stack), sink);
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
        if (!FirearmBuffs.bind()) {
            return;
        }
        applyGildedStackingBuff(ctx.attacker(), ctx.modStack(), FirearmBuffs.GILDED_INFERNAL_CHAMBER,
                XlccConfig.GILDED_INFERNAL_CHAMBER_DURATION.get(), XlccConfig.GILDED_INFERNAL_CHAMBER_MAX_STACKS.get());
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
        boolean isGilded = gilded(variantId);

        tooltip.add(Component.literal(""));

        XlccStaticModifiers.appendStaticLines(definition.id(), data, tooltip);

        if (isGilded) {
            double buffBulletCount = GildedInfernalChamberEffect.DEFAULT_VALUE_PER_LEVEL
                    * 100 * (data.level() + 1);
            int duration = XlccConfig.GILDED_INFERNAL_CHAMBER_DURATION.get();
            int maxStacks = XlccConfig.GILDED_INFERNAL_CHAMBER_MAX_STACKS.get()
                    / Math.max(1, data.maxLevel());
            tooltip.add(Component.translatable("item.xlcc.gilded_infernal_chamber.effect_kill",
                    String.format("%+.0f", buffBulletCount), maxStacks, duration)
                    .withStyle(ChatFormatting.WHITE));
        }

        tooltip.add(Component.literal(""));
    }

}
