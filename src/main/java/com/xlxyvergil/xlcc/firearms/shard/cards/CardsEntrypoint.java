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
import com.xlxyvergil.xlvlib.weapon.api.InstalledWeaponMod;
import com.xlxyvergil.xlvlib.weapon.api.InstalledWeaponMods;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * cards 分片入口：沿用现有 XLCC 卡牌实现方式注册 60 张枪械改装件。
 * <ul>
 *   <li>45 张纯静态卡：与既有卡一致使用 {@link XlccDataCardItem}，属性与 tooltip 全部由数据 JSON 驱动；</li>
 *   <li>15 张含动态/条件机制的卡：使用 {@link FirearmCardItem}，静态部分仍走
 *       {@code XlccStaticModifiers.emit / appendStaticLines}，动态部分追加可翻译效果行。</li>
 * </ul>
 */
public final class CardsEntrypoint implements CardsService {

    private static final String[] IDS = {
            "vigilante_armaments", "vigilante_fervor", "vigilante_offense", "semi_rifle_cannonade", "lucky_shot", "spectral_serration",
            "shred", "primary_acuity", "rifle_elementalist", "hush", "speed_trigger", "stabilizer",
            "primed_stabilizer", "twitch", "loose_hatch", "maximum_capacity", "hydraulic_gauge", "deft_tempo",
            "counterbalance", "primed_counterbalance", "loaded_capacity", "semi_shotgun_cannonade", "silent_battery", "kill_switch",
            "amalgam_shotgun_barrage", "loose_chamber", "tainted_shell", "hydraulic_chamber", "seeking_fury", "seeking_force",
            "soft_hands", "fatal_acceleration", "frail_momentum", "galvanized_acceleration", "shotgun_barrage", "shotgun_elementalist",
            "emergent_aftermath", "anemic_agility", "full_capacity", "semi_pistol_cannonade", "reflex_draw", "synth_charge",
            "secondary_wind", "amalgam_barrel_diffusion", "seeker", "pistol_elementalist", "primed_quickdraw", "pistol_acuity",
            "merciless_gunfight", "loose_magazine", "suppress", "hydraulic_barrel", "fulmination", "primed_fulmination",
            "blind_shot", "gunslinger", "steady_hands", "primed_steady_hands", "lethal_momentum", "heavy_warhead"
    };

    /** 含动态或条件机制的 15 张卡；其余 45 张为纯静态数据卡。 */
    private static final Set<String> DYNAMIC = Set.of(
            "spectral_serration", "primary_acuity", "rifle_elementalist", "twitch", "deft_tempo", "kill_switch",
            "soft_hands", "galvanized_acceleration", "shotgun_elementalist", "emergent_aftermath", "reflex_draw",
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
            if (DYNAMIC.contains(id)) {
                XlccItems.registerFirearmCard(id, () -> new FirearmCardItem(new Item.Properties().stacksTo(1), id));
            } else {
                XlccItems.registerFirearmCard(id, () -> new XlccDataCardItem(new Item.Properties().stacksTo(1), id));
            }
        }
        List<DeferredHolder<Item, Item>> all = XlccItems.ordered();
        HOLDERS.clear();
        HOLDERS.addAll(all.subList(all.size() - IDS.length, all.size()));
        WeaponModRules.registerNamespacedRestrictionResolver(90, Xlcc.MODID, JsonWeaponRestrictions::find);
    }

    /** @return 该卡在武器上的融合等级（0..maxLevel）；未安装返回 -1。 */
    public static int installedLevel(ItemStack weapon, String id) {
        if (weapon == null || weapon.isEmpty()) {
            return -1;
        }
        for (InstalledWeaponMod inst : InstalledWeaponMods.installedOn(weapon)) {
            ItemStack modStack = inst.stack();
            if (modStack.getItem() instanceof FirearmCardItem card && id.equals(card.cardId())) {
                return Math.max(0, FusionData.from(modStack).level());
            }
        }
        return -1;
    }

    public static double dynamicValue(String id, FusionData fusion, String key, double fallback) {
        return DynamicCardValues.resolve(ResourceLocation.fromNamespaceAndPath(Xlcc.MODID, id)).value(key, fusion, fallback);
    }

    private static final String EQUIP_EFFECT = "xlcc:firearm_equip_rush";
    private static final String RELOAD_EFFECT = "xlcc:firearm_reload_rush";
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
        TriggeredEffects.Definition definition = triggeredDefinition(id, EQUIP_EFFECT, tooltip);
        if (definition == null) return;
        int level = TriggeredEffects.displayLevel(definition, data.level());
        String p = Integer.toString((int) Math.round(FirearmBuffs.EQUIP_PERCENT_PER_STEP * level * 100.0D));
        tooltip.add(Component.translatable(key, p, p, fmt1(definition.durationSeconds())).withStyle(ChatFormatting.WHITE));
    }

    private static void appendReloadTooltip(String id, String key, FusionData data, List<Component> tooltip) {
        TriggeredEffects.Definition definition = triggeredDefinition(id, RELOAD_EFFECT, tooltip);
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
