package com.xlxyvergil.xlcc.firearms.shard.cards;

import com.xlxyvergil.xlcc.Xlcc;
import com.xlxyvergil.xlcc.card.XlccDataCardItem;
import com.xlxyvergil.xlcc.firearms.CardsService;
import com.xlxyvergil.xlcc.registries.XlccItems;
import com.xlxyvergil.xlvlib.fusion.FusionData;
import com.xlxyvergil.xlvlib.variant.plain.ItemVariantStacks;
import com.xlxyvergil.xlvlib.weapon.WeaponModRules;
import com.xlxyvergil.xlvlib.weapon.api.InstalledWeaponMod;
import com.xlxyvergil.xlvlib.weapon.api.InstalledWeaponMods;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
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

    public static void addCreativeItems(CreativeModeTab.Output output) {
        if (HOLDERS.size() != IDS.length) {
            return;
        }
        for (int i = 0; i < IDS.length; i++) {
            ItemStack stack = ItemVariantStacks.of(HOLDERS.get(i).get(),
                    ResourceLocation.fromNamespaceAndPath(Xlcc.MODID, IDS[i]));
            if (stack.isEmpty()) {
                continue;
            }
            if (stack.getCount() != 1) {
                stack.setCount(1);
            }
            output.accept(stack);
        }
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

    /** 动态/条件部分的可翻译效果行，按当前融合等级传入真实计算值；纯静态卡不追加。 */
    public static void appendEffectTooltip(String id, FusionData data, List<Component> tooltip) {
        int rank = Math.max(0, data.level());
        String key = "item.xlcc." + id + ".effect";
        switch (id) {
            case "twitch", "soft_hands", "reflex_draw" -> {
                String pct = Integer.toString(10 * (rank + 1));
                tooltip.add(Component.translatable(key, pct, pct, "8").withStyle(ChatFormatting.WHITE));
            }
            case "kill_switch", "emergent_aftermath", "secondary_wind" -> {
                double[] seconds = "secondary_wind".equals(id)
                        ? new double[]{1.0D, 2.0D, 3.0D, 4.0D}
                        : new double[]{0.75D, 2.0D, 2.0D, 3.0D};
                tooltip.add(Component.translatable(key, fmt1(12.5D * (rank + 1)), fmt2(seconds[Math.min(rank, 3)]))
                        .withStyle(ChatFormatting.WHITE));
            }
            case "deft_tempo" -> tooltip.add(Component.translatable(key, fmt1(2.5D * (rank + 1)), Integer.toString(rank + 1))
                    .withStyle(ChatFormatting.WHITE));
            case "spectral_serration" -> tooltip.add(Component.translatable(key, Integer.toString(30 * (rank + 1)))
                    .withStyle(ChatFormatting.WHITE));
            case "synth_charge" -> tooltip.add(Component.translatable(key, Integer.toString(50 * (rank + 1)))
                    .withStyle(ChatFormatting.WHITE));
            case "rifle_elementalist", "shotgun_elementalist", "pistol_elementalist" ->
                    tooltip.add(Component.translatable(key, Integer.toString(15 * (rank + 1)))
                            .withStyle(ChatFormatting.WHITE));
            case "galvanized_acceleration" -> tooltip.add(Component.translatable("item.xlcc.galvanized_acceleration.effect_kill",
                    fmt1(0.027D * 100.0D * (rank + 1))).withStyle(ChatFormatting.WHITE));
            case "primary_acuity", "pistol_acuity" -> {
                tooltip.add(Component.translatable(key, fmt1(0.318D * 100.0D * (rank + 1)))
                        .withStyle(ChatFormatting.WHITE));
                tooltip.add(Component.translatable("item.xlcc." + id + ".effect_note").withStyle(ChatFormatting.GRAY));
            }
            default -> {
            }
        }
    }

    private static String fmt1(double value) {
        return BigDecimal.valueOf(value).setScale(1, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString();
    }

    private static String fmt2(double value) {
        return BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString();
    }
}
