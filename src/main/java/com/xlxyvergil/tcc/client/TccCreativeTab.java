package com.xlxyvergil.tcc.client;

import com.mojang.logging.LogUtils;
import com.xlxyvergil.tcc.Tcc;
import com.xlxyvergil.tcc.items.curios.riven.RivenData;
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
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.RegisterEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slf4j.Logger;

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
 * <p>裂罅（{@code tcc:riven}）已并入变体体系：类型不再写在独立的类型键上，
 * 而是 8 个变体 {@code tcc:riven_pistol} … {@code tcc:riven_general}。所以裂罅段同样用
 * {@link VariantStacks#build(Item, String)} 按系列 {@code riven} 造 8 条栈，再补一条未揭秘的裸栈；
 * 每条样品再写入两条最低档绿词条（见 {@link RivenCreativeSamples}），只为让人在创造页看出
 * 「裂罅的词条长什么样」。真实词条由工作台揭示/战利品生成，随机、带 rolls、通常还带一条红。</p>
 */
@EventBusSubscriber(modid = Tcc.MODID, bus = EventBusSubscriber.Bus.MOD)
public final class TccCreativeTab {

    private static final Logger LOGGER = LogUtils.getLogger();

    /** 已警告过的变体 id，避免每开一次创造栏就刷一行日志。 */
    private static final java.util.Set<String> WARNED_VARIANTS = java.util.concurrent.ConcurrentHashMap.newKeySet();

    /** 裂罅样品词条自检是否已经打过日志（只打一次）。 */
    private static volatile boolean SAMPLE_CHECKED;

    /** 展示条目总数（工作方块 2 + 材料 3 + 裂罅 9（变体 8 + 未揭秘 1）+ 变体 80）。 */
    public static final int ENTRY_COUNT = 94;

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
        ItemStack variant = VariantStacks.of(TccItems.SOLDIER_BASIC_TAG.get(),
                ResourceLocation.fromNamespaceAndPath(Tcc.MODID, "soldier_basic_tag"));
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
     * 裂罅段：按变体系列 {@code riven} 出 8 条栈（类型 = 变体 id，{@code tcc:riven_pistol} … {@code tcc:riven_general}）。
     *
     * <p>变体定义由服务端同步到客户端，数据没到之前 {@link VariantStacks#build(Item, String)} 返回空表：
     * 此时退化成一条裸栈（渲染 {@code invalid_variant} 贴图）并只警告一次 —— 不能因为数据没到就让整段消失。</p>
     *
     * <p>词条按「两条绿、全部取该词条的最低值」预置：取池里该类型可用的<b>前 2 条</b>词条，
     * 都用 {@code buffMin()}（最小的增益），布局为「2 条、无负面」（{@code RivenLayout.of(2, -1)}）。
     * 这样 8 条样品固定可复现、不依赖随机源，玩家一眼能看出「这个类型能出什么词条、下限是多少」。</p>
     */
    private static void addRivenSamples(CreativeModeTab.Output output) {
        List<ItemStack> stacks = VariantStacks.build(TccItems.RIVEN.get(), RivenData.SERIES_ID);
        boolean any = false;
        for (ItemStack stack : stacks) {
            if (stack.isEmpty()) {
                continue;
            }
            // 非空但数量不为 1 的栈会被 ForgeHooks 拒绝（The stack count must be 1），这里裁到 1。
            if (stack.getCount() != 1) {
                stack.setCount(1);
            }
            output.accept(withSampleAffixes(stack));
            any = true;
        }
        if (!any) {
            warnMissingVariantOnce(RivenData.SERIES_ID);
            output.accept(TccItems.RIVEN.get());
        }
    }

    /**
     * 给裂罅样品补上确定性词条：两条绿（最低档），不带红条。
     *
     * <p>词条表是硬编码的（见 {@link RivenCreativeSamples}）：词条池只挂在服务端重载器上，
     * 客户端内存里是空表，创造页这个纯客户端界面拿不到池数据。</p>
     */
    private static ItemStack withSampleAffixes(ItemStack stack) {
        ItemStack filled = RivenCreativeSamples.fill(stack);
        // 一次性自检：确认样品真的带上了两条词条（客户端没有词条池，词条是这张硬编码表写进去的）。
        if (!SAMPLE_CHECKED && !filled.isEmpty()) {
            SAMPLE_CHECKED = true;
            RivenData data = RivenData.from(filled);
            LOGGER.debug("创造页裂罅样品自检：词条数={} 布局={} 负面下标={}",
                    data == null ? "解析失败" : String.valueOf(data.affixes().size()),
                    data == null ? "解析失败" : data.layout().id(),
                    data == null ? "解析失败" : String.valueOf(data.layout().negativeIndex()));
        }
        return filled;
    }

    private static void warnMissingVariantOnce(String variantId) {
        if (WARNED_VARIANTS.add(variantId)) {
            LOGGER.warn("创造页跳过变体 {}：本地变体定义里找不到它（检查 data/tcc/curio_variants 是否被打包或数据包删除）", variantId);
        }
    }

    private static void put(CreativeModeTab.Output output, DeferredHolder<Item, Item> host, String variantId) {
        ItemStack stack = VariantStacks.of(host.get(), ResourceLocation.fromNamespaceAndPath(Tcc.MODID, variantId));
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
