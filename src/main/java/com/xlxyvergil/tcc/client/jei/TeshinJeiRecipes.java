package com.xlxyvergil.tcc.client.jei;

import com.xlxyvergil.tcc.items.curios.riven.RivenType;
import com.xlxyvergil.tcc.items.materials.FusionVesselItem;
import com.xlxyvergil.tcc.registries.TccItems;
import com.xlxyvergil.tcc.shop.ShopCurrency;
import com.xlxyvergil.tcc.shop.TccShopCatalog;
import com.xlxyvergil.tcc.shop.TccShopEntry;
import com.xlxyvergil.tcc.util.FusionData;
import com.xlxyvergil.tcc.util.FusionUpgradeUtil;
import com.xlxyvergil.tcclib.items.BaseCurioItem;
import com.xlxyvergil.tcclib.variant.VariantStacks;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

/**
 * 泰辛工作台三个页签与裂罅揭示的 JEI 条目生成器（纯工具类；除每页行数缓存外无状态）。
 *
 * <p>这些列表都是**本地推导**出来的，不从 {@code RecipeManager} 取：
 * 商店购买读静态目录 {@link TccShopCatalog}，可出售 / 可强化按变体栈现算判定，
 * 裂罅揭示按 {@link RivenType#values()} 与变体定义拼出。
 * 因此它们不依赖数据包里的配方，任何一行服务端逻辑都不需要改。</p>
 *
 * <p><b>为什么判定不走 {@link FusionUpgradeUtil#isDecomposable}：</b>
 * 那个方法的第一关是 {@code stack.is(curios:tcc_slot)}，而 JEI 是在**客户端**跑的：
 * 实测客户端物品的标签绑定是空的（{@code item.builtInRegistryHolder().tags()} 返回空表），
 * 标签判定会全盘 false —— 结果是可出售只剩一个容器示例、可强化整类为空被 JEI 隐藏，
 * 玩家按 U 什么也看不到。但本类的枚举来源 {@link #allVariants()} 只遍历
 * {@link TccItems#ordered()}，而这 58 个宿主正好就是 {@code tcc_slot} 标签的内容，
 * 标签在这一步是冗余的。所以这里改用「{@link BaseCurioItem} + 封顶等级 &gt; 0」判，
 * 与服务端口径等价，且不依赖客户端的标签同步。</p>
 *
 * <p><b>无变体数据时返回空表而不是抛异常：</b>变体定义尚未到达客户端时
 * {@link VariantStacks#build(Item, String)} 返回空表（不是 null），这里直接顺着空表走，
 * 类别暂时为空即可 —— 不允许 NPE。</p>
 *
 * <p><b>一页多槽：</b>旧版每个物品占一页（购买 37 页、可出售 88 页、可强化 87 页），
 * 翻页本身就是折磨。现在按 JEI 允许的最大配方高度反算行数（见 {@link #rows()}），
 * 一页铺 8 列 × N 行的网格，数据放不下时才切页。行数跟着用户的 JEI 配置走，
 * 所以高分辨率 / 调小高度的客户端都能正确利用可用空间。</p>
 */
public final class TeshinJeiRecipes {

    /** 内融容器示例里预置的核心数：容器「有核心才值钱」，放 1 个刚好表达「装了核心就能卖」。 */
    private static final int DEMO_VESSEL_CORES = 1;

    /** 网格列数：固定 8 列，一页宽度 = 8 + 8 × 18 + 8 = 160。 */
    public static final int COLUMNS = 8;

    /** 槽位间距（18 = 16 像素图标 + 2 像素间隔），类别里的网格必须与它一致。 */
    private static final int ROW_STEP = 18;

    /** 行数以外的纵向预算：类别标题 + 上下边距。 */
    /**
     * 行数以外的纵向预算：类别标题 + 上下边距 + 一行余量。
     *
     * <p>比「标题 + 边距」的实际占用多留一行（+18）：实测按满高算时，最后一行的图标会贴着
     * 面板底边，视觉上像被切掉一截；留一行余量后每页少一行、页面更矮也更好看。
     * 175（config/jei/client/jei-client.ini 的最小值）→ 6 行；350（默认）→ 16 行。</p>
     */
    private static final int HEIGHT_PADDING = 58;

    /** 购买页最多几行：37 条商品 5 行就够，撑到满高只会让空槽占满屏幕。 */
    private static final int PURCHASE_MAX_ROWS = 5;

    /**
     * 可出售 / 可强化各自实际需要几行（8 列）。
     *
     * <p>类别高度按「实际行数」而不是「JEI 允许的最大行数」算：默认配置能放 17 行，
     * 而 89 个物品只排 12 行，按 17 行画会在底部留一大片空白（实测很难看）。
     * 配置被调小、装不下时由 {@code Math.min(rows(), 这里)} 自动退回分页。</p>
     *
     * <p><b>数据量变化时这两个值要同步</b>：可出售 = 变体数 + 1（容器示例），可强化 = 变体数 − 1（星辉档）。</p>
     */
    public static final int SELLABLE_MAX_ROWS = 12;
    public static final int UPGRADEABLE_MAX_ROWS = 11;

    /**
     * JEI 允许的配方 GUI 高度兜底值，等于 {@code IClientConfig.defaultRecipeGuiHeight}。
     *
     * <p>JEI 的配置类不住在 {@code jei-*-api} 工件里，编译期取不到，所以走下面的反射；
     * 反射失败（JEI 未安装 / 版本换了包名 / runtime 未就绪）时用这个默认值。</p>
     */
    private static final int DEFAULT_RECIPE_GUI_HEIGHT = 350;

    private static final Logger LOGGER = LoggerFactory.getLogger("tcc-jei");

    /** 行数缓存：{@code -1} = 还没算过。分页与定高必须用同一份结果，所以只算一次。 */
    private static volatile int cachedRows = -1;

    private TeshinJeiRecipes() {
    }

    /**
     * 一页最多能放几行：按 JEI 允许的最大配方高度反算。
     *
     * <p>为什么读 JEI 配置而不是写死：类别高度受客户端屏幕与 JEI 的
     * {@code maxRecipeGuiHeight}（默认 350、最小 175）限制，写死一个值在低分辨率 / 小窗口下会被裁掉，
     * 在高分辨率下又白白浪费半个屏幕。</p>
     *
     * <p><b>为什么走反射：</b>{@code mezz.jei.common.Internal} 与 {@code IClientConfig} 属于
     * JEI 的实现模块（{@code jei-1.21.1-neoforge}），而本工程编译期只有
     * {@code jei-1.21.1-common-api} / {@code jei-1.21.1-neoforge-api} 两个 API 工件；
     * 直接 import 会「程序包 mezz.jei.common 不存在」。反射调用同一个方法，
     * 运行期 JEI 本体一定在，且失败时退回 {@value #DEFAULT_RECIPE_GUI_HEIGHT}，永不炸。</p>
     *
     * <p>只在客户端（{@code registerRecipes} 与类别的 {@code getHeight()}）调用；
     * 服务端不加载 JEI，这些方法也不会被执行到。</p>
     */
    public static int rows() {
        int cached = cachedRows;
        if (cached > 0) {
            return cached;
        }
        // -HEIGHT_PADDING 留给标题与边距，/ROW_STEP 得行数；至少 2 行，否则类别退化成一个空框。
        int rows = Math.max(2, (maxRecipeGuiHeight() - HEIGHT_PADDING) / ROW_STEP);
        cachedRows = rows;
        return rows;
    }

    /** 可出售 / 可强化的一页槽位数：8 列 × {@link #rows()} 行。 */
    public static int pageSize() {
        return COLUMNS * rows();
    }

    /**
     * 反射读 JEI 的 {@code maxRecipeGuiHeight}。
     *
     * <p>调用链与 JEI 内部完全一致：{@code Internal.getOptionalJeiClientConfigs()}（Optional 版，
     * 避免 runtime 未就绪时抛异常）→ {@code IJeiClientConfigs#getClientConfig()} →
     * 调用链：{@code Internal.getOptionalJeiClientConfigs()}（Optional 版，runtime 未就绪时返回空）
     * → {@code IJeiClientConfigs#getClientConfig()} → {@code IClientConfig#getMaxRecipeGuiHeight()}。</p>
     *
     * <p>这几个类在 JEI 的<b>实现包</b> {@code mezz.jei.common} 里，不是稳定的 {@code mezz.jei.api}。
     * 能直接 bind 是因为 build.gradle 把完整 jar 也放进 compileOnly 了；<b>软依赖性质不变</b>：
     * compileOnly 不进运行时 classpath，运行时仍由玩家装的 JEI 提供，本模组不打包它，
     * {@code TccJeiPlugin} 也只在 JEI 存在时才会被扫描加载。</p>
     *
     * <p>拿不到就退回 {@value #DEFAULT_RECIPE_GUI_HEIGHT}：版本换了包名、运行期尚未初始化，
     * 都只该让页面按默认行数排，而不是让 JEI 加载崩掉。</p>
     */
    private static int maxRecipeGuiHeight() {
        try {
            // JEI 19.76 的入口：Internal.getOptionalClientConfigs() → IClientConfigs
            // → IClientConfig#maxRecipeGuiHeight()（返回 mezz_config 的 IConfigValue<Integer>）。
            return mezz.jei.common.Internal.getOptionalClientConfigs()
                    .map(configs -> configs.getClientConfig().maxRecipeGuiHeight().get())
                    .orElse(DEFAULT_RECIPE_GUI_HEIGHT);
        } catch (LinkageError | RuntimeException e) {
            // 记 debug 就够：rows() 会缓存结果，失败不会每帧刷屏。
            LOGGER.debug("无法读取 JEI 的 maxRecipeGuiHeight，按默认 {} 布局", DEFAULT_RECIPE_GUI_HEIGHT, e);
            return DEFAULT_RECIPE_GUI_HEIGHT;
        }
    }

    /** 购买页的行数：不超过 {@value #PURCHASE_MAX_ROWS} 行，也不超过客户端允许的行数。 */
    public static int purchaseRows() {
        return Math.min(PURCHASE_MAX_ROWS, rows());
    }

    /** 购买页的一页槽位数：8 列 × {@link #purchaseRows()} 行。 */
    public static int purchasePageSize() {
        return COLUMNS * purchaseRows();
    }

    /**
     * 商店购买：37 条，顺序与 {@link TccShopCatalog#entries()} 完全一致（已按价格稳定排序）。
     * 默认 JEI 配置下一页装得下，即 1 条配方；数据变多时自动切页。
     *
     * <p>商品栈一律取 {@link TccShopEntry#stack()}（带变体 {@code tcc_variant}），绝不能 {@code new ItemStack(host)}：
     * 合并后的装饰品是「宿主 + 变体数据」，裸栈在 JEI 里是紫黑格，也搜不到。</p>
     */
    public static List<ShopPurchasePageRecipe> purchases() {
        List<TccShopEntry> entries = TccShopCatalog.entries();
        // 商品与单价平行收集，切页时按下标对齐，避免两列错位。
        List<ItemStack> results = new ArrayList<>(entries.size());
        List<Integer> costs = new ArrayList<>(entries.size());
        // 货币物品可能来自配置/服务端同步，每次现取；数量 = 站点价格（多少个货币物品）。
        Item currencyItem = ShopCurrency.item();
        // 去重键：商品栈 + 单价。目录里 37 条互不重复，保留去重是为了目录将来增删时不出重复条目。
        List<ItemStack> seenResults = new ArrayList<>();
        List<Integer> seenCounts = new ArrayList<>();
        for (TccShopEntry entry : entries) {
            ItemStack result = entry.stack();
            if (result.isEmpty()) {
                // 变体定义缺失时 stack() 会退化成宿主本体，理论上不会为空；真为空就跳过这条。
                continue;
            }
            if (alreadySeen(seenResults, seenCounts, result, entry.cost())) {
                continue;
            }
            results.add(result);
            costs.add(entry.cost());
        }
        int pageSize = purchasePageSize();
        List<List<ItemStack>> pages = paginate(results, pageSize);
        List<ShopPurchasePageRecipe> recipes = new ArrayList<>(pages.size());
        for (int page = 0; page < pages.size(); page++) {
            int from = page * pageSize;
            // 最后一页可能不满，to 直接由该页实际长度算，避免越界。
            int to = from + pages.get(page).size();
            recipes.add(new ShopPurchasePageRecipe(pages.get(page), costs.subList(from, to),
                    new ItemStack(currencyItem)));
        }
        return List.copyOf(recipes);
    }

    /**
     * 可出售：全部变体里能换到内融核心的，再加**一个**带 {@value #DEMO_VESSEL_CORES} 个核心的内融容器示例。
     *
     * <p>内融容器的售价等于内部核心数，空容器卖不掉（sellValue 为 0），所以不能列空容器；
     * 但容器也是「能卖的东西」，不列出来玩家就不知道容器本身也能出手 —— 用一个装了核心的
     * 示例栈表达这一点即可，伤害条会显示出核心数。</p>
     *
     * <p>容器示例仍然走 {@link FusionUpgradeUtil#sellValue(ItemStack)}：容器不在这批宿主里，
     * 它的售价只看自身的数据组件（核心数），不经过 {@code tcc_slot} 标签那一关，客户端判定是可靠的。</p>
     */
    public static List<ShopPageRecipe> sellables() {
        List<ItemStack> stacks = new ArrayList<>();
        for (ItemStack variant : allVariants()) {
            if (coreValue(variant) > 0) {
                addIfNew(stacks, variant);
            }
        }
        // 容器示例：核心数写进真实数据（数据组件），玩家能看到耐久条；容量为 0（配置异常）时
        // sellValue 会是 0，这种容器其实卖不掉，加了反而误导，所以只在「装上核心后确实可卖」时才补。
        ItemStack vessel = new ItemStack(TccItems.FUSION_VESSEL.get());
        FusionVesselItem.setFusionCount(vessel, DEMO_VESSEL_CORES);
        if (FusionUpgradeUtil.sellValue(vessel) > 0) {
            addIfNew(stacks, vessel);
        }
        return pagesOf(stacks, SELLABLE_MAX_ROWS);
    }

    /**
     * 可强化：全部变体里「能升级」的（{@link #decomposable(ItemStack)} 为真，即封顶等级 &gt; 0）。
     *
     * <p>星辉档（{@code kikaku_ichijin}，封顶等级 0）天然被排除 —— 与服务端工作台口径一致。</p>
     */
    public static List<ShopPageRecipe> upgradeables() {
        List<ItemStack> stacks = new ArrayList<>();
        for (ItemStack variant : allVariants()) {
            if (decomposable(variant)) {
                addIfNew(stacks, variant);
            }
        }
        return pagesOf(stacks, UPGRADEABLE_MAX_ROWS);
    }

    /**
     * 裂罅揭示：{@link RivenType} 的 8 个类型合成**一页**「未揭秘的裂罅 → 8 个类型的裂罅」。
     *
     * <p>为什么按类型全部列出：揭示的真实产物是「随机类型 + 随机词条」，没法穷举成一条真配方；
     * 列出 8 个类型后玩家能在 JEI 左侧按类型检索，也看得出来「每一种裂罅都能从同一个未揭秘物开出来」。
     * 输入对每个类型都相同，所以只画一次输入槽，8 个类型一起摆在输出网格里。</p>
     *
     * <p>产物必须带变体数据：变体 id 形如 {@code riven_pistol}，第二个参数是变体 id 而不是系列名
     * （系列 {@code riven} 是 {@link VariantStacks#build} 的入参，两者别混）。
     * 用 {@code new ItemStack(host)} 造裸栈在 JEI 里是紫黑格，也搜不到。</p>
     *
     * <p>变体数据未就绪时跳过该类型，不抛异常：客户端还没收到变体定义时
     * {@link VariantStacks#of} 返回 {@link ItemStack#EMPTY}（不是 null）。这里直接跳过这一条，
     * 其它类型照常输出 —— 少一格总比整页消失好。</p>
     *
     * <p>不消耗赤毒：揭示在 {@code RivenWorkbenchMenu#reveal} 里是免费的，
     * 所以输入恒为单个未揭秘裂罅，没有货币槽。</p>
     */
    public static List<RivenRevealPageRecipe> rivenReveals() {
        List<ItemStack> outputs = new ArrayList<>();
        for (RivenType type : RivenType.values()) {
            ItemStack output = VariantStacks.of(TccItems.RIVEN.get(), "riven_" + type.id());
            if (output.isEmpty()) {
                continue;
            }
            outputs.add(output);
        }
        List<RivenRevealPageRecipe> recipes = new ArrayList<>();
        for (List<ItemStack> page : paginate(outputs, pageSize())) {
            // 每页都新建输入栈：共享同一个 ItemStack 实例的话，任何一处改动会串到所有条目上。
            recipes.add(new RivenRevealPageRecipe(new ItemStack(TccItems.RIVEN_UNIDENTIFIED.get()), page));
        }
        return List.copyOf(recipes);
    }

    // ------------------------------------------------------------------ 内部

    /** 把一组物品按每页上限切成若干页，每页包成一个 {@link ShopPageRecipe}。 */
    private static List<ShopPageRecipe> pagesOf(List<ItemStack> stacks, int maxRows) {
        // 页大小取「实际需要的行数」与「JEI 允许的行数」的较小值：
        // 装得下就是一页（高度不浪费），装不下就按后者分页。
        int pageSize = COLUMNS * Math.min(rows(), maxRows);
        List<ShopPageRecipe> recipes = new ArrayList<>();
        for (List<ItemStack> page : paginate(stacks, pageSize)) {
            recipes.add(new ShopPageRecipe(page));
        }
        return List.copyOf(recipes);
    }

    /**
     * 通用分页：把列表按 {@code pageSize} 切成若干页。
     *
     * <p>每页都用 {@code new ArrayList<>(subList(...))} 复制一份，**不是**返回 subList 视图：
     * 视图会跟着源列表一起变，而源列表在生成过程中还在被修改，JEI 缓存下来的页就会出现
     * 「后来多出来的条目」。空列表返回空的分页列表（零条配方），不是包含一个空页。</p>
     */
    private static <T> List<List<T>> paginate(List<T> items, int pageSize) {
        if (items == null || items.isEmpty() || pageSize <= 0) {
            return List.of();
        }
        List<List<T>> pages = new ArrayList<>((items.size() + pageSize - 1) / pageSize);
        for (int from = 0; from < items.size(); from += pageSize) {
            pages.add(new ArrayList<>(items.subList(from, Math.min(from + pageSize, items.size()))));
        }
        return List.copyOf(pages);
    }

    /**
     * 能不能当内融核心的分解源：可升级饰品。
     *
     * <p>判据是「{@link BaseCurioItem} + 封顶等级 &gt; 0」，而不是
     * {@link FusionUpgradeUtil#isDecomposable}，原因见类注释：JEI 跑在客户端，
     * {@code tcc_slot} 标签在客户端是空表，标签那一关必然 false；而本例的候选集本来就只来自
     * {@link TccItems#ordered()}，等价于标签内容，去掉标签判定不会放大范围。</p>
     */
    private static boolean decomposable(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        if (!(stack.getItem() instanceof BaseCurioItem)) {
            return false;
        }
        return FusionData.from(stack).isUpgradeable();
    }

    /**
     * 单件能换多少内融核心；公式与服务端 {@link FusionUpgradeUtil#sellValue(ItemStack)} 一致
     * （稀有度 + 等级），只是绕开了客户端的标签判定。
     */
    private static int coreValue(ItemStack stack) {
        if (!decomposable(stack)) {
            return 0;
        }
        FusionData data = FusionData.from(stack);
        return Math.max(0, FusionUpgradeUtil.getDecompositionOutput(data.rarity(), data.level()));
    }

    /**
     * 全部宿主 × 全部变体栈。
     *
     * <p>变体定义由数据包同步到客户端；未就绪时 {@link VariantStacks#build} 返回空表，
     * 这里得到的就是空列表（不会 NPE）。宿主的注册名拿不到时跳过该宿主而非中断整轮
     * —— 一个物品的 id 异常不该让整页消失。</p>
     */
    private static List<ItemStack> allVariants() {
        List<ItemStack> variants = new ArrayList<>();
        for (DeferredHolder<Item, Item> host : TccItems.ordered()) {
            Item item = host.get();
            ResourceLocation id = BuiltInRegistries.ITEM.getKey(item);
            if (id == null) {
                continue;
            }
            // 第二个参数是「系列」= 变体 JSON 里的 series 原值，即宿主物品的注册名路径。
            variants.addAll(VariantStacks.build(item, id.getPath()));
        }
        return variants;
    }

    /** 按「物品 + 数据组件全等」判断是否已收录（变体 id、等级、词条都算在内）。 */
    private static void addIfNew(List<ItemStack> seen, ItemStack candidate) {
        if (candidate.isEmpty()) {
            return;
        }
        for (ItemStack existing : seen) {
            // 1.21.1 起没有 NBT 标签比较，等价的判断是「物品 + 数据组件」。
            if (ItemStack.isSameItemSameComponents(existing, candidate)) {
                return;
            }
        }
        seen.add(candidate);
    }

    /** 购买条目的去重：同商品 + 同单价才算重复（同商品不同价是两条独立交易）。 */
    private static boolean alreadySeen(List<ItemStack> seenResults, List<Integer> seenCounts,
                                       ItemStack result, int currencyCount) {
        for (int i = 0; i < seenResults.size(); i++) {
            if (seenCounts.get(i) == currencyCount
                    && ItemStack.isSameItemSameComponents(seenResults.get(i), result)) {
                return true;
            }
        }
        seenResults.add(result);
        seenCounts.add(currencyCount);
        return false;
    }
}
