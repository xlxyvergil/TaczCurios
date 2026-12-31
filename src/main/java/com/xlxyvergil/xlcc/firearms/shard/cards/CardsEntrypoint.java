package com.xlxyvergil.xlcc.firearms.shard.cards;

import com.xlxyvergil.xlcc.Xlcc;
import com.xlxyvergil.xlcc.card.XlccDataCardItem;
import com.xlxyvergil.xlcc.firearms.CardsService;
import com.xlxyvergil.xlcc.firearms.shard.effects.FirearmBuffs;
import com.xlxyvergil.xlcc.registries.XlccItems;
import com.xlxyvergil.xlvlib.card.DynamicCardValues;
import com.xlxyvergil.xlvlib.effect.TriggeredEffects;
import com.xlxyvergil.xlvlib.fusion.FusionData;
import com.xlxyvergil.xlvlib.weapon.WeaponModRules;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * cards 分片入口：沿用现有 XLCC 卡牌实现方式注册 44 个枪械改装件宿主
 * （原 60 张枪械卡中，同一 Warframe 冲突组的变体已合并为「同一物品 id + {@code xlcc_variant} 变体」，
 * 多变体宿主的白名单见 {@link #VARIANTS}）。
 * <ul>
 *   <li>纯静态宿主：与既有卡一致使用 {@link XlccDataCardItem}，属性与 tooltip 全部由数据 JSON 驱动；</li>
 *   <li>含动态/条件机制的宿主（{@link #DYNAMIC}）：使用 {@link FirearmCardItem}，静态部分仍走
 *       {@code XlccStaticModifiers.emit / appendStaticLines}，动态部分按变体 id 追加可翻译效果行。</li>
 * </ul>
 */
public final class CardsEntrypoint implements CardsService {

    private static final String[] IDS = {
            "vigilante_armaments", "vigilante_fervor", "vigilante_offense", "semi_rifle_cannonade", "lucky_shot", "primary_acuity",
            "rifle_elementalist", "hush", "speed_trigger", "stabilizer", "twitch", "hydraulic_gauge",
            "deft_tempo", "counterbalance", "loaded_capacity", "semi_shotgun_cannonade", "silent_battery", "kill_switch",
            "tainted_shell", "seeking_fury", "seeking_force", "soft_hands", "fatal_acceleration", "frail_momentum",
            "shotgun_barrage", "shotgun_elementalist", "emergent_aftermath", "anemic_agility", "full_capacity",
            "semi_pistol_cannonade", "reflex_draw", "synth_charge", "secondary_wind", "seeker", "pistol_elementalist",
            "pistol_acuity", "merciless_gunfight", "suppress", "fulmination", "blind_shot", "gunslinger",
            "steady_hands", "lethal_momentum", "heavy_warhead"
    };

    /** 各宿主物品 id → 该宿主承载的变体 id 白名单；同组（Warframe 冲突组）变体共用一个物品 id。 */
    private static final Map<String, String[]> VARIANTS = Map.of(
            "counterbalance", new String[]{"counterbalance", "primed_counterbalance"},
            "fatal_acceleration", new String[]{"fatal_acceleration", "galvanized_acceleration"},
            "fulmination", new String[]{"fulmination", "primed_fulmination"},
            "stabilizer", new String[]{"stabilizer", "primed_stabilizer"},
            "steady_hands", new String[]{"steady_hands", "primed_steady_hands"},
            "shotgun_barrage", new String[]{"shotgun_barrage", "amalgam_shotgun_barrage"},
            "full_capacity", new String[]{"full_capacity", "hydraulic_barrel", "loose_magazine"},
            "loaded_capacity", new String[]{"loaded_capacity", "hydraulic_chamber", "loose_chamber"},
            "hydraulic_gauge", new String[]{"hydraulic_gauge", "loose_hatch", "maximum_capacity"}
    );

    /** 含动态或条件机制的宿主；其余宿主为纯静态数据卡。 */
    private static final Set<String> DYNAMIC = Set.of(
            "primary_acuity", "rifle_elementalist", "twitch", "deft_tempo", "kill_switch",
            "soft_hands", "fatal_acceleration", "shotgun_elementalist", "emergent_aftermath", "reflex_draw",
            "synth_charge", "secondary_wind", "pistol_elementalist", "pistol_acuity");

    private static final List<DeferredHolder<Item, Item>> HOLDERS = new ArrayList<>();

    private CardsEntrypoint() {
    }

    /** 必须在 XlccItems.ITEMS.register(modBus) 之前调用；未安装 TaCZ 时不注册任何枪械卡。 */
    public static void register() {
        if (!ModList.get().isLoaded("tacz")) {
            return;
        }
        for (String id : IDS) {
            String[] variantIds = VARIANTS.getOrDefault(id, new String[]{id});
            if (DYNAMIC.contains(id)) {
                XlccItems.registerFirearmCard(id, () -> new FirearmCardItem(new Item.Properties().stacksTo(1), variantIds));
            } else {
                XlccItems.registerFirearmCard(id, () -> new XlccDataCardItem(new Item.Properties().stacksTo(1), variantIds));
            }
        }
        List<DeferredHolder<Item, Item>> all = XlccItems.ordered();
        HOLDERS.clear();
        HOLDERS.addAll(all.subList(all.size() - IDS.length, all.size()));
        WeaponModRules.registerNamespacedRestrictionResolver(90, Xlcc.MODID, JsonWeaponRestrictions::find);
    }

    public static double dynamicValue(String id, FusionData fusion, String key, double fallback) {
        return DynamicCardValues.resolve(ResourceLocation.fromNamespaceAndPath(Xlcc.MODID, id)).value(key, fusion, fallback);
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
            case "semi_rifle_cannonade", "semi_pistol_cannonade", "semi_shotgun_cannonade" -> tooltip.add(Component.translatable(key,
                    Integer.toString((int) Math.round(dynamicValue(id, data, "cannonade_damage", 0.40D) * 100.0D))).withStyle(ChatFormatting.WHITE));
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
        TriggeredEffects.Parsed parsed = TriggeredEffects.resolve(ResourceLocation.fromNamespaceAndPath(Xlcc.MODID, id));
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
