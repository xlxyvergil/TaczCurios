package com.xlxyvergil.xlcc.firearms.shard.cards;

import com.xlxyvergil.xlcc.Xlcc;
import com.xlxyvergil.xlcc.firearms.CardsService;
import com.xlxyvergil.xlcc.firearms.shard.effects.FirearmBuffs;
import com.xlxyvergil.xlvlib.card.DynamicCardValues;
import com.xlxyvergil.xlvlib.effect.TriggeredEffects;
import com.xlxyvergil.xlvlib.fusion.FusionData;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.RegistryObject;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * cards 分片入口：沿用现有 XLCC 卡牌实现方式注册 44 个枪械改装件宿主
 * （原 60 张枪械卡中，同一 Warframe 冲突组的变体已合并为「同一物品 id + {@code xlvlib_variant} 变体」，
 * 多变体宿主的白名单见 {@link #VARIANTS}）。
 * <ul>
 *   <li>纯静态宿主：与既有卡一致使用 {@link XlccDataCardItem}，属性与 tooltip 全部由数据 JSON 驱动；</li>
 *   <li>含动态/条件机制的宿主（{@link #DYNAMIC}）：使用 {@link FirearmCardItem}，静态部分仍走
 *       {@code XlccStaticModifiers.emit / appendStaticLines}，动态部分按变体 id 追加可翻译效果行。</li>
 * </ul>
 */
public final class CardsEntrypoint implements CardsService {

    private CardsEntrypoint() {
    }

    /** 注册 XLCC 普通卡行为：命名空间默认行为 + 逐完整定义 ID 的特化行为。 */
    public static void register() {
        com.xlxyvergil.xlcc.card.XlccCardBehaviors.register();
    }

    public static double dynamicValue(String id, FusionData fusion, String key, double fallback) {
        ResourceLocation definitionId = Xlcc.definitionId(id);
        if (definitionId == null) {
            return fallback;
        }
        return DynamicCardValues.resolveFromJson(definitionId,
                com.xlxyvergil.xlvlib.weapon.WeaponModDefinitions.source().rawJson(definitionId)).value(key, fusion, fallback);
    }

    private static final String TEMPO_EFFECT = "xlcc:firearm_deft_tempo";
    private static final String EXPANSION_EFFECT = "xlcc:firearm_galvanized_acceleration";

    /**
     * 动态/条件部分的可翻译效果行。药水类触发的等级与固定时长来自卡牌 JSON 的
     * {@code xlvlib_triggered_effects}（与 XLVLib 实际施加同一份定义）；其余非药水动态值仍读
     * {@code xlvlib_dynamic_values}。
     */
    public static void appendEffectTooltip(String id, FusionData data, List<Component> tooltip) {
        String key = "item.xlcc." + id + ".effect";
        switch (id) {
            case "twitch", "soft_hands", "reflex_draw" -> appendEquipTooltip(id, key, data, tooltip);
            case "kill_switch", "emergent_aftermath", "secondary_wind" -> appendReloadTooltip(id, key, data, tooltip);
            case "deft_tempo" -> appendTempoTooltip(id, key, data, tooltip);
            case "spectral_serration" -> tooltip.add(Component.translatable(key,
                    Integer.toString((int) Math.round(dynamicValue(id, data, "spectral_bonus", 0.30D) * 100.0D))).withStyle(ChatFormatting.WHITE));
            case "synth_charge" -> tooltip.add(Component.translatable(key,
                    Integer.toString((int) Math.round(dynamicValue(id, data, "last_bullet_bonus", 0.50D) * 100.0D))).withStyle(ChatFormatting.WHITE));
            case "rifle_elementalist", "shotgun_elementalist", "pistol_elementalist" ->
                    tooltip.add(Component.translatable(key,
                            Integer.toString((int) Math.round(dynamicValue(id, data, "harmful_bonus", 0.15D) * 100.0D))).withStyle(ChatFormatting.WHITE));
            case "galvanized_acceleration" -> appendExpansionTooltip(id, data, tooltip);
            case "semi_rifle_cannonade", "semi_pistol_cannonade", "semi_shotgun_cannonade" -> {
                tooltip.add(Component.translatable(key,
                        Integer.toString((int) Math.round(dynamicValue(id, data, "cannonade_damage", 0.40D) * 100.0D))).withStyle(ChatFormatting.WHITE));
                tooltip.add(Component.translatable("item.xlcc.semi_auto.trigger_note").withStyle(ChatFormatting.GRAY));
            }
            case "primary_acuity", "pistol_acuity" -> {
                tooltip.add(Component.translatable(key,
                        fmt1(dynamicValue(id, data, "primary_crit_bonus", 0.318D) * 100.0D)).withStyle(ChatFormatting.WHITE));
                tooltip.add(Component.translatable("item.xlcc." + id + ".effect_note").withStyle(ChatFormatting.GRAY));
            }
            default -> {
            }
        }
    }

    /** 返回与 effectId 匹配的已校验定义；数据无效时输出一次红色 fail-closed 提示并返回 null。 */
    private static TriggeredEffects.Definition triggeredDefinition(String id, String effectId, List<Component> tooltip) {
        TriggeredEffects.Parsed parsed = TriggeredEffects.resolve(Xlcc.definitionId(id));
        if (parsed.status() == TriggeredEffects.Status.INVALID) {
            tooltip.add(Component.translatable("item.xlcc.triggered_effect.invalid").withStyle(ChatFormatting.RED));
            return null;
        }
        for (TriggeredEffects.Definition definition : parsed.definitions()) {
            if (definition.effectId().toString().equals(effectId)) {
                return definition;
            }
        }
        return null;
    }

    private static void appendEquipTooltip(String id, String key, FusionData data, List<Component> tooltip) {
        TriggeredEffects.Definition definition = triggeredDefinition(id, "xlcc:firearm_equip_rush_" + id, tooltip);
        if (definition == null) return;
        int level = TriggeredEffects.displayLevel(definition, data.level());
        String p = Integer.toString((int) Math.round(FirearmBuffs.EQUIP_PERCENT_PER_STEP * level * 100.0D));
        tooltip.add(Component.translatable(key, p, p, fmt1(definition.durationSeconds())).withStyle(ChatFormatting.WHITE));
    }

    private static void appendReloadTooltip(String id, String key, FusionData data, List<Component> tooltip) {
        TriggeredEffects.Definition definition = triggeredDefinition(id, "xlcc:firearm_reload_rush_" + id, tooltip);
        if (definition == null) return;
        int level = TriggeredEffects.displayLevel(definition, data.level());
        tooltip.add(Component.translatable(key,
                fmt1(FirearmBuffs.RELOAD_PERCENT_PER_STEP * level * 100.0D),
                fmt2(definition.durationSeconds())).withStyle(ChatFormatting.WHITE));
    }

    private static void appendTempoTooltip(String id, String key, FusionData data, List<Component> tooltip) {
        TriggeredEffects.Definition definition = triggeredDefinition(id, TEMPO_EFFECT, tooltip);
        if (definition == null) return;
        int level = TriggeredEffects.displayLevel(definition, data.level());
        tooltip.add(Component.translatable(key,
                fmt1(FirearmBuffs.MOBILITY_PERCENT_PER_STEP * level * 100.0D),
                fmt1(definition.durationSeconds())).withStyle(ChatFormatting.WHITE));
    }

    private static void appendExpansionTooltip(String id, FusionData data, List<Component> tooltip) {
        TriggeredEffects.Definition definition = triggeredDefinition(id, EXPANSION_EFFECT, tooltip);
        if (definition == null) return;
        int level = TriggeredEffects.displayLevel(definition, data.level());
        tooltip.add(Component.translatable("item.xlcc.galvanized_acceleration.effect_kill",
                fmt1(FirearmBuffs.EXPANSION_PERCENT_PER_STEP * level * 100.0D),
                fmt1(definition.durationSeconds())).withStyle(ChatFormatting.WHITE));
    }

    private static String fmt1(double value) {
        return BigDecimal.valueOf(value).setScale(1, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString();
    }

    private static String fmt2(double value) {
        return BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString();
    }
}
