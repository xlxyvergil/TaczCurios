package com.xlxyvergil.tcc.client;

import com.mojang.logging.LogUtils;
import com.xlxyvergil.tcc.Tcc;
import com.xlxyvergil.tcc.items.curios.riven.RivenAffix;
import com.xlxyvergil.tcc.items.curios.riven.RivenAffixDef;
import com.xlxyvergil.tcc.items.curios.riven.RivenData;
import com.xlxyvergil.tcc.items.curios.riven.RivenLayout;
import com.xlxyvergil.tcc.items.curios.riven.RivenPool;
import com.xlxyvergil.tcc.items.curios.riven.RivenPoolManager;
import com.xlxyvergil.tcc.items.curios.riven.RivenType;
import com.xlxyvergil.tcc.registries.TccBlocks;
import com.xlxyvergil.tcc.registries.TccItems;
import com.xlxyvergil.tcclib.variant.VariantStacks;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.RegisterEvent;
import net.minecraftforge.registries.RegistryObject;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.List;

/**
 * 创造模式物品栏「TACZ Curios」。
 *
 * <p>合并后 57 个宿主物品、80 个变体全部挂在同一个物品上，裸 {@code new ItemStack(item)}
 * 会得到没有任何 NBT 的物品（模型走 {@code tcc:item/invalid_variant} 贴图，即「变体未设置」），
 * 所以每个条目一律用 {@link VariantStacks#of(Item, String)} 造带 {@code tcc_variant} 的栈。</p>
 *
 * <p>分段与排布沿用旧工程的 {@code creativetab.TccCreativeTab}：工作方块 → 材料 → 普通 →
 * 罕见 → 稀有 → 史诗 → 镀层 → 裂罅。前两段是普通物品 / 方块物品，直接 {@code output.accept}
 * 注册表项，不能走变体栈助手。旧版材料段的 {@code COLLAPSE_CRYSTAL}（崩坏结晶）归 xlvb，这里不收。</p>
 *
 * <p>裂罅（{@code tcc:riven}）没有「变体」概念，区分信息全在 NBT（{@code tcc_riven_type} 等）。旧工程
 * 这里只放一条裸栈，按类型取值看不出区别；现在改为<b>每种枪械类型各一条带完整 NBT 的样品</b>
 * （{@link RivenType#gunTypes()} 七型 + {@link RivenType#GENERAL}），与变体物品「一个 NBT 一条」的口径一致。
 * 样品取该池词条表的前若干条，首条按有害（红）出、其余按有益（绿）出，数值取各词条区间下界，
 * 不引入随机数 —— 每次开创造栏看到的是同一批栈。</p>
 */
@Mod.EventBusSubscriber(modid = Tcc.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class TccCreativeTab {

    private static final Logger LOGGER = LogUtils.getLogger();

    /** 已警告过的变体 id，避免每开一次创造栏就刷一行日志。 */
    private static final java.util.Set<String> WARNED_VARIANTS = java.util.concurrent.ConcurrentHashMap.newKeySet();

    /** 展示条目总数（工作方块 2 + 材料 3 + 裂罅 9（样品 8 + 未揭秘 1）+ 变体 80）。 */
    public static final int ENTRY_COUNT = 94;

    /** 裂罅样品按此顺序生成：七种枪械类型在前，通用型收尾。 */
    private static final List<RivenType> RIVEN_SAMPLE_TYPES;

    static {
        List<RivenType> types = new ArrayList<>(RivenType.gunTypes());
        types.add(RivenType.GENERAL);
        RIVEN_SAMPLE_TYPES = List.copyOf(types);
    }

    public static final ResourceLocation TAB_ID = ResourceLocation.fromNamespaceAndPath(Tcc.MODID, "tacz_curio_tab");

    public static final ResourceKey<CreativeModeTab> TAB_KEY =
            ResourceKey.create(Registries.CREATIVE_MODE_TAB, TAB_ID);

    private TccCreativeTab() {
    }

    /**
     * 页签图标。优先用基础变体栈（有正确贴图）；万一变体数据没到（客户端没收到同步 / 数据包被删），
     * 退化成裸栈 —— 裸栈渲染的是 {@code tcc:item/invalid_variant} 贴图，至少是「看得见」的图标，
     * 不会像空栈那样被画成一个空框，让整个页签像是没注册。
     */
    private static ItemStack iconStack() {
        ItemStack variant = VariantStacks.of(TccItems.SOLDIER_BASIC_TAG.get(), "soldier_basic_tag");
        if (variant != null && !variant.isEmpty()) {
            return variant;
        }
        return new ItemStack(TccItems.SOLDIER_BASIC_TAG.get());
    }

    @SubscribeEvent
    public static void onRegister(RegisterEvent event) {
        if (!event.getRegistryKey().equals(Registries.CREATIVE_MODE_TAB)) {
            return;
        }
        event.register(Registries.CREATIVE_MODE_TAB, TAB_ID, TccCreativeTab::create);
        LOGGER.info("创造模式物品栏已注册: {} ({} 个条目)", TAB_ID, ENTRY_COUNT);
    }

    private static CreativeModeTab create() {
        return CreativeModeTab.builder()
                .title(Component.translatable("itemGroup.tcc.tacz_curio_tab"))
                .icon(TccCreativeTab::iconStack)
                // ---- 排序锚点（为什么必须写两条边）
                // Forge 的 CreativeModeTabRegistry.sortTabs() 给「没声明顺序」的模组页签只补一条
                // 「最后一个原版页签 -> 自己」的边，之后用 TopologicalSort 按注册名（ResourceLocation
                // 全名）字典序破同层：curios:* < fusedcrit:* < tacz:* < tcc:*。
                // 也就是说只写单条边的话，本页签永远排在所有模组页签的最后（实测落到第 3/3 页），
                // 用户开创造栏停在第 1 页，观感就是「页签不见了」。
                // 因此这里同时声明「在 COMBAT 之后」与「FOOD_AND_DRINKS 在我之后」，
                // 把本页签钉死在原版 剑(COMBAT) 与 苹果(FOOD_AND_DRINKS) 之间，稳定出现在第 1 页。
                .withTabsBefore(CreativeModeTabs.COMBAT)
                .withTabsAfter(CreativeModeTabs.FOOD_AND_DRINKS)
                .displayItems((parameters, output) -> {
                    // ---- 工作方块 (2)
                    output.accept(TccBlocks.TESHIN_WORKBENCH_ITEM.get());
                    output.accept(TccBlocks.RIVEN_WORKBENCH_ITEM.get());

                    // ---- 材料 (3)；崩坏结晶归 xlvb，这里不收
                    output.accept(TccItems.CORE_FUSION.get());
                    output.accept(TccItems.FUSION_VESSEL.get());
                    output.accept(TccItems.RIFT_SILVER.get());

                    // ---- 裂罅 (9)：八条带 NBT 的类型样品 + 未揭秘（未揭秘没有 NBT，保持裸栈）
                    addRivenSamples(output);
                    output.accept(TccItems.RIVEN_UNIDENTIFIED.get());

                    // ---- 普通 (15)
                    put(output, TccItems.PROPHECY_PACT, "prophecy_pact");
                    put(output, TccItems.BURST_RELOAD, "burst_reload");
                    put(output, TccItems.SUSTAINED_FIRE, "sustained_fire");
                    put(output, TccItems.OPPRESSION_POINT, "oppression_point");
                    put(output, TccItems.SWORD_WIND, "sword_wind");
                    put(output, TccItems.SHOTGUN_EXPANSION, "shotgun_expansion");
                    put(output, TccItems.MAGAZINE_BOOST, "magazine_boost");
                    put(output, TccItems.TANDEM_MAGAZINE, "tandem_magazine");
                    put(output, TccItems.LETHAL_CRIT, "lethal_crit");
                    put(output, TccItems.THUNDER_BARREL, "thunder_barrel");
                    put(output, TccItems.PISTOL_MASTERY, "pistol_mastery");
                    put(output, TccItems.STEEL_SLASH, "steel_slash");
                    put(output, TccItems.DISMEMBERMENT, "dismemberment");
                    put(output, TccItems.FRAGMENT_SHOT, "fragment_shot");
                    put(output, TccItems.HYDRAULIC_CROSSHAIR, "hydraulic_crosshair");

                    // ---- 罕见 (13)
                    put(output, TccItems.SOLDIER_BASIC_TAG, "soldier_basic_tag");
                    put(output, TccItems.RED_MOVEMENT_TAG, "red_movement_tag");
                    put(output, TccItems.URAL_WOLF_TAG, "ural_wolf_tag");
                    put(output, TccItems.LIMIT_SPEED, "limit_speed");
                    put(output, TccItems.FEROCIOUS_EXTENSION, "ferocious_extension");
                    put(output, TccItems.RIFLING, "rifling");
                    put(output, TccItems.CLOSE_RANGE_SHOT, "close_range_shot");
                    put(output, TccItems.WASP_STINGER, "wasp_stinger");
                    put(output, TccItems.TACTICAL_RELOAD, "tactical_reload");
                    put(output, TccItems.WEAKNESS_MASTERY, "weakness_mastery");
                    put(output, TccItems.SHARP_BULLET, "sharp_bullet");
                    put(output, TccItems.LASER_SCOPE, "laser_scope");
                    put(output, TccItems.SHARP_AMMO, "sharp_ammo");

                    // ---- 稀有 (22)
                    put(output, TccItems.HEAVY_CALIBER_TAG, "heavy_caliber_tag");
                    put(output, TccItems.DESPICABLE_ACCELERATION, "despicable_acceleration");
                    put(output, TccItems.ALLOY_DRILL, "alloy_drill");
                    put(output, TccItems.BLAZE_STORM, "blaze_storm");
                    put(output, TccItems.EVIL_ACCURACY, "evil_accuracy");
                    put(output, TccItems.HEAVY_FIREPOWER, "heavy_firepower");
                    put(output, TccItems.MALIGNANT_SPREAD, "malignant_spread");
                    put(output, TccItems.CHAMBER, "chamber");
                    put(output, TccItems.CORRUPT_MAGAZINE, "corrupt_magazine");
                    put(output, TccItems.SPLIT_CHAMBER, "split_chamber");
                    put(output, TccItems.OVERLOADED_MAGAZINE, "overloaded_magazine");
                    put(output, TccItems.INFERNAL_CHAMBER, "infernal_chamber");
                    put(output, TccItems.INFECTED_MAGAZINE, "infected_magazine");
                    put(output, TccItems.DEADLY_SURGE, "deadly_surge");
                    put(output, TccItems.BULLET_SPREAD, "bullet_spread");
                    put(output, TccItems.DEPLETED_RELOAD, "depleted_reload");
                    put(output, TccItems.CRITICAL_DELAY, "critical_delay");
                    put(output, TccItems.WEAKNESS_SENSE, "weakness_sense");
                    put(output, TccItems.DESTRUCTION, "destruction");
                    put(output, TccItems.HOLLOW_POINT, "hollow_point");
                    put(output, TccItems.ARGON_SCOPE, "argon_scope");
                    put(output, TccItems.CONDITION_OVERLOAD, "condition_overload");

                    // ---- 史诗 (20)
                    put(output, TccItems.SOLDIER_BASIC_TAG, "soldier_specific_tag");
                    put(output, TccItems.RIFLING, "merged_rifling");
                    put(output, TccItems.CAREFUL_HEART, "careful_heart");
                    put(output, TccItems.BLAZE_STORM, "blaze_storm_prime");
                    put(output, TccItems.RIPPING_PRIME, "ripping_prime");
                    put(output, TccItems.CLOSE_RANGE_SHOT, "close_combat_prime");
                    put(output, TccItems.CHAMBER, "chamber_prime");
                    put(output, TccItems.OPPRESSION_POINT, "oppression_point_prime");
                    put(output, TccItems.SWORD_WIND, "sword_wind_prime");
                    put(output, TccItems.BURST_RELOAD, "burst_reload_prime");
                    put(output, TccItems.TACTICAL_RELOAD, "tactical_reload_prime");
                    put(output, TccItems.SHOTGUN_EXPANSION, "shotgun_expansion_prime");
                    put(output, TccItems.MAGAZINE_BOOST, "magazine_boost_prime");
                    put(output, TccItems.TANDEM_MAGAZINE, "tandem_magazine_prime");
                    put(output, TccItems.DESTRUCTION, "destruction_prime");
                    put(output, TccItems.THUNDER_BARREL, "thunder_barrel_prime");
                    put(output, TccItems.WEAKNESS_MASTERY, "weakness_mastery_prime");
                    put(output, TccItems.PISTOL_MASTERY, "pistol_mastery_prime");
                    put(output, TccItems.SACRIFICE_OPPRESSION, "sacrifice_oppression");
                    put(output, TccItems.STEEL_SLASH, "sacrifice_steel");

                    // ---- 镀层 (9)
                    put(output, TccItems.ARGON_SCOPE, "gilded_argon_scope");
                    put(output, TccItems.SPLIT_CHAMBER, "gilded_split_chamber");
                    put(output, TccItems.INFERNAL_CHAMBER, "gilded_infernal_chamber");
                    put(output, TccItems.HYDRAULIC_CROSSHAIR, "gilded_hydraulic_crosshair");
                    put(output, TccItems.BULLET_SPREAD, "gilded_bullet_spread");
                    put(output, TccItems.STEEL_SLASH, "gilded_steel_slash");
                    put(output, TccItems.GILDED_RIFLE_APTITUDE, "gilded_rifle_aptitude");
                    put(output, TccItems.GILDED_SHOTGUN_SAVVY, "gilded_shotgun_savvy");
                    put(output, TccItems.GILDED_MARKSMAN, "gilded_marksman");

                    // ---- 裂罅 (1)
                    put(output, TccItems.KIKAKU_ICHIJIN, "kikaku_ichijin");
                })
                .build();
    }

    /**
     * 生成裂罅样品并逐个塞进创造栏。
     *
     * <p>词条数据来自数据包（{@link RivenPoolManager}）。客户端在数据包同步完成前可能还没有池数据，
     * 此时退化成一个裸栈（旧版行为），并只警告一次 —— 不能因为数据没到就让整段消失。</p>
     */
    private static void addRivenSamples(CreativeModeTab.Output output) {
        boolean any = false;
        for (RivenType type : RIVEN_SAMPLE_TYPES) {
            ItemStack stack = rivenSample(type);
            if (stack.isEmpty()) {
                continue;
            }
            output.accept(stack);
            any = true;
        }
        if (!any) {
            warnMissingRivenPoolsOnce();
            output.accept(TccItems.RIVEN.get());
        }
    }

    /**
     * 造一条指定类型的裂罅样品：词条取该池前若干条，首条按有害出、其余按有益出，数值全部取区间下界。
     *
     * <p>走与 {@code RivenGenerator} 相同的数据通道（{@link RivenData#write(ItemStack)}），
     * 不手写 NBT 结构，避免 {@code tcc_riven_type/affixes/layout} 的键名或格式漂移。</p>
     *
     * @return 池数据缺失或词条不足两条时返回 {@link ItemStack#EMPTY}
     */
    private static ItemStack rivenSample(RivenType type) {
        RivenPool pool = RivenPoolManager.poolFor(type);
        if (pool == null) {
            return ItemStack.EMPTY;
        }
        List<RivenAffixDef> defs = pool.affixesFor(type);
        if (defs.size() < 2) {
            return ItemStack.EMPTY;
        }
        int count = Math.min(4, defs.size());
        List<RivenAffix> affixes = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            RivenAffixDef def = defs.get(i);
            // 首条用有害词条（红），其余有益（绿）：一眼能看出既不是全增益也不是全惩罚。
            boolean harmful = i == 0;
            double value = harmful ? def.debuffMin() : def.buffMin();
            affixes.add(new RivenAffix(def.id(), def.attrFor(type), value, !harmful, def.compute()));
        }
        ItemStack stack = new ItemStack(TccItems.RIVEN.get());
        new RivenData(type, pool.id(), RivenLayout.of(count, 0), affixes, 0, 0).write(stack);
        if (RivenData.from(stack) == null) {
            return ItemStack.EMPTY;
        }
        stack.setCount(1);
        return stack;
    }

    private static volatile boolean rivenPoolsWarned;

    private static void warnMissingRivenPoolsOnce() {
        if (rivenPoolsWarned) {
            return;
        }
        rivenPoolsWarned = true;
        LOGGER.warn("创造页的裂罅样品退回裸栈：客户端还没有 riven_pools 数据（等数据包同步后重开创造栏即可）");
    }

    private static void warnMissingVariantOnce(String variantId) {
        if (WARNED_VARIANTS.add(variantId)) {
            LOGGER.warn("创造页跳过变体 {}：客户端尚未收到该变体定义（等待服务端同步后重开创造栏即可）", variantId);
        }
    }

    private static void put(CreativeModeTab.Output output, RegistryObject<Item> host, String variantId) {
        ItemStack stack = VariantStacks.of(host.get(), variantId);
        // 变体定义还没到达客户端时，VariantStacks.of 返回 ItemStack.EMPTY。
        // 1.20.1 Forge 的创造模式标签页只接受数量为 1 的栈（ForgeHooks 会抛
        // IllegalArgumentException: The stack count must be 1），而 EMPTY 是全局单例，
        // 对它 setCount(1) 会把「空栈」污染成数量 1，后果比崩溃更严重 —— 只能跳过，不能改数量。
        if (stack.isEmpty()) {
            warnMissingVariantOnce(variantId);
            return;
        }
        // 非空但数量 > 1 的变体栈同样会被 ForgeHooks 拒绝（The stack count must be 1），
        // 这里裁到 1 —— 只动非空栈，不会污染 ItemStack.EMPTY 单例。
        if (stack.getCount() != 1) {
            stack.setCount(1);
        }
        output.accept(stack);
    }
}
