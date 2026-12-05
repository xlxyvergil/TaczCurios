package com.xlxyvergil.tcc.event;

import com.tacz.guns.api.event.common.EntityHurtByGunEvent;
import com.tacz.guns.api.event.common.EntityKillByGunEvent;
import com.xlxyvergil.tcc.Tcc;
import com.xlxyvergil.tcc.config.TccConfig;
import com.xlxyvergil.tcc.items.variants.TccVariantCurioItem;
import com.xlxyvergil.tcc.registries.TccItems;
import com.xlxyvergil.tcc.util.FusionData;
import com.xlxyvergil.tcclib.items.BaseCurioItem;
import com.xlxyvergil.tcclib.registry.LibMobEffects;
import com.xlxyvergil.tcclib.util.CurioSearchHelper;
import com.xlxyvergil.tcclib.variant.VariantNbt;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.LogicalSide;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.DeferredHolder;

import javax.annotation.Nullable;

/**
 * tcc 的「战斗 Buff 触发链」：爆头 / 击杀 / 死亡 / 命中四类事件 → 给玩家挂 {@code tcclib} 的移动状态效果。
 *
 * <p><b>来源</b>：旧工程 {@code event/CurioCombatEventHandler}（252 行）整块移植，四条链与八个私有辅助
 * 一一对应，行号对照见各方法注释。</p>
 *
 * <h2>与旧实现的四处分歧（都是为了适配合并后的变体体系，逻辑等价）</h2>
 * <ol>
 *   <li><b>装备判定从「物品实例」改为「宿主物品 + 变体 id」</b>。旧工程 {@code argon_scope} 与
 *       {@code gilded_argon_scope} 是两个独立物品，因此一次 {@code findFirstCurio(item)} 就够了；
 *       新工程把它们合并成同一宿主（{@code TccItems.ARGON_SCOPE}）的两个 NBT 变体，
 *       只比物品会把「镀层与非镀层」混成一件事，所以判定必须再看 NBT 变体 id
 *       （{@link VariantNbt#read} → 取 path 段 → 用 {@link TccVariantCurioItem#variantIds()}
 *       挡住跨物品伪造）。这类合并组共 6 个：argon_scope、hydraulic_crosshair、split_chamber、
 *       infernal_chamber、bullet_spread、steel_slash。</li>
 *   <li><b>饰品扫描走 {@link CurioSearchHelper}</b>，不再直接 {@code CuriosApi.getCuriosInventory}：
 *       与 {@code TccVariantCurioItem}、{@code TccGunEvents} 同一个出口（按实体 + tick 快照，
 *       同一 tick 内多次判定不重复全槽扫描）。</li>
 *   <li><b>融合等级从「按物品再去查栈」改为「直接用查到的栈」</b>。旧实现是
 *       {@code getCurioFusionLevel(entity, item)} 内部再查一次；这里装备栈本来就在手上，
 *       少一次扫描且语义更紧（同一个栈既判限制又算等级）。</li>
 *   <li><b>叠层上限加了除零守卫</b>：旧 {@code applyGildedStackingBuff} 直接
 *       {@code maxStacks / fusionMaxLevelEpic}，而 {@code MAX_LEVEL_EPIC} 允许配成 0，
 *       这里与 {@code SteelSlash#maxStacks()} 取同一口径（上限为 0 时退回原始叠层数）。</li>
 * </ol>
 *
 * <h2>注册方式</h2>
 * <p>{@code @EventBusSubscriber(modid = Tcc.MODID, bus = EventBusSubscriber.Bus.GAME)} 自注册，
 * 主类 {@link Tcc} 对本类零引用（{@code event/TccEvents} 只负责需要显式注册的宿主事件，
 * 两条路径不交叉）。</p>
 *
 * <h2>LaserScope 为什么只在这里施加</h2>
 * <p>旧 {@code :103-104}、{@code :134-135} 是本链唯一的两处雷射瞄具施加点；新宿主
 * {@code items/curios/tcc/LaserScope} 的 javadoc 也写明「Buff 的施加时机不在本类」。
 * 因此<b>宿主类不再写一份</b>，否则一次爆头会施加两次（{@code addEffect} 会把时长刷新两次，
 * 叠加 Buff 还会多吃一层）。</p>
 *
 * <h2>KikakuIchijin 为什么不在本类</h2>
 * <p>本链（旧 {@code CurioCombatEventHandler}）里<b>完全没有 kikaku 相关逻辑</b>，它的命中结算是
 * 宿主 {@code items/curios/tcc/KikakuIchijin#onLivingHurt}（由 {@code TccEvents} 注册）。
 * 本类新增的 {@code LivingIncomingDamageEvent} 监听因此不会与它撞车，也不重复施加。</p>
 */
@EventBusSubscriber(modid = Tcc.MODID, bus = EventBusSubscriber.Bus.GAME)
public final class CurioCombatBuffHandler {

    // ---------------------------------------------------------------- 变体 id 常量

    /** 合并组 1：氩晶瞄具。 */
    private static final String VARIANT_ARGON_SCOPE = "argon_scope";
    private static final String VARIANT_GILDED_ARGON_SCOPE = "gilded_argon_scope";

    /** 合并组 2：液压准心。 */
    private static final String VARIANT_HYDRAULIC_CROSSHAIR = "hydraulic_crosshair";
    private static final String VARIANT_GILDED_HYDRAULIC_CROSSHAIR = "gilded_hydraulic_crosshair";

    /** 合并组 3~6：分裂膛室 / 地狱弹膛 / 弹头扩散 / 斩铁。 */
    private static final String VARIANT_GILDED_SPLIT_CHAMBER = "gilded_split_chamber";
    private static final String VARIANT_GILDED_INFERNAL_CHAMBER = "gilded_infernal_chamber";
    private static final String VARIANT_GILDED_BULLET_SPREAD = "gilded_bullet_spread";
    private static final String VARIANT_GILDED_STEEL_SLASH = "gilded_steel_slash";

    /** 单变体宿主（合并后仍只有一个变体，但判定口径与合并组保持一致，便于以后再加变体）。 */
    private static final String VARIANT_LASER_SCOPE = "laser_scope";
    private static final String VARIANT_SHARP_BULLET = "sharp_bullet";
    private static final String VARIANT_SHARP_AMMO = "sharp_ammo";
    private static final String VARIANT_FRAGMENT_SHOT = "fragment_shot";
    private static final String VARIANT_GILDED_MARKSMAN = "gilded_marksman";
    private static final String VARIANT_GILDED_RIFLE_APTITUDE = "gilded_rifle_aptitude";
    private static final String VARIANT_GILDED_SHOTGUN_SAVVY = "gilded_shotgun_savvy";
    private static final String VARIANT_CONDITION_OVERLOAD = "condition_overload";

    private CurioCombatBuffHandler() {
    }

    // ---------------------------------------------------------------- 入口 1：爆头

    /**
     * 枪械爆头（非致死）→ 瞄具类 Buff。对应旧 {@code :86-115}。
     *
     * <p>致死一击 TACZ 只发 {@link EntityKillByGunEvent} 不发 {@code Post}，两条入口共用
     * {@link #applyScopeBuffs(Player)}，与旧实现「两处各写一遍、内容完全一致」等价。</p>
     */
    @SubscribeEvent
    public static void onGunHeadshot(final EntityHurtByGunEvent.Post event) {
        if (event.getLogicalSide() != LogicalSide.SERVER) {
            return;
        }
        if (!event.isHeadShot()) {
            return;
        }
        if (!(event.getAttacker() instanceof Player player)) {
            return;
        }
        if (player.level().isClientSide) {
            return;
        }
        applyScopeBuffs(player);
    }

    // ---------------------------------------------------------------- 入口 2：击杀

    /**
     * 枪械击杀 → 瞄具 Buff（仅爆头）、击杀叠层、弹药类 Buff。对应旧 {@code :120-188}。
     *
     * <p>叠层 Buff 的顺序与旧实现一致（氩晶击杀 → 液压击杀 → 尖刃弹头 → 分裂膛室 → 破片射击 →
     * 地狱弹膛 → 尖锐子弹 → 弹头扩散），叠层次序不影响结果，但保持同序便于逐条对照。</p>
     */
    @SubscribeEvent
    public static void onGunKill(final EntityKillByGunEvent event) {
        if (event.getLogicalSide() != LogicalSide.SERVER) {
            return;
        }
        if (!(event.getAttacker() instanceof Player player)) {
            return;
        }
        if (player.level().isClientSide) {
            return;
        }

        if (event.isHeadShot()) {
            // 旧 :126-144：爆头击杀同样刷新瞄具类 Buff
            applyScopeBuffs(player);
            // 旧 :146-151：镀层氩晶瞄具的击杀叠层
            applyGildedStackingIfWorn(player, TccItems.ARGON_SCOPE, VARIANT_GILDED_ARGON_SCOPE,
                    LibMobEffects.GILDED_ARGON_SCOPE_KILL,
                    TccConfig.GILDED_ARGON_SCOPE_DURATION.get(),
                    TccConfig.GILDED_ARGON_SCOPE_MAX_STACKS.get());
            // 旧 :152-157：镀层液压准心的击杀叠层
            applyGildedStackingIfWorn(player, TccItems.HYDRAULIC_CROSSHAIR, VARIANT_GILDED_HYDRAULIC_CROSSHAIR,
                    LibMobEffects.GILDED_HYDRAULIC_CROSSHAIR_KILL,
                    TccConfig.GILDED_HYDRAULIC_CROSSHAIR_DURATION.get(),
                    TccConfig.GILDED_HYDRAULIC_CROSSHAIR_MAX_STACKS.get());
        }

        // 旧 :158-161：尖刃弹头
        applyNonStackingIfWorn(player, TccItems.SHARP_BULLET, VARIANT_SHARP_BULLET,
                LibMobEffects.SHARP_BULLET, TccConfig.SHARP_BULLET_DURATION.get());
        // 旧 :162-167：镀层分裂膛室
        applyGildedStackingIfWorn(player, TccItems.SPLIT_CHAMBER, VARIANT_GILDED_SPLIT_CHAMBER,
                LibMobEffects.GILDED_SPLIT_CHAMBER,
                TccConfig.GILDED_SPLIT_CHAMBER_DURATION.get(),
                TccConfig.GILDED_SPLIT_CHAMBER_MAX_STACKS.get());
        // 旧 :168-171：破片射击
        applyNonStackingIfWorn(player, TccItems.FRAGMENT_SHOT, VARIANT_FRAGMENT_SHOT,
                LibMobEffects.FRAGMENT_SHOT, TccConfig.FRAGMENT_SHOT_DURATION.get());
        // 旧 :172-177：镀层地狱弹膛
        applyGildedStackingIfWorn(player, TccItems.INFERNAL_CHAMBER, VARIANT_GILDED_INFERNAL_CHAMBER,
                LibMobEffects.GILDED_INFERNAL_CHAMBER,
                TccConfig.GILDED_INFERNAL_CHAMBER_DURATION.get(),
                TccConfig.GILDED_INFERNAL_CHAMBER_MAX_STACKS.get());
        // 旧 :178-181：尖锐子弹
        applyNonStackingIfWorn(player, TccItems.SHARP_AMMO, VARIANT_SHARP_AMMO,
                LibMobEffects.SHARP_AMMO, TccConfig.SHARP_AMMO_DURATION.get());
        // 旧 :182-187：镀层弹头扩散
        applyGildedStackingIfWorn(player, TccItems.BULLET_SPREAD, VARIANT_GILDED_BULLET_SPREAD,
                LibMobEffects.GILDED_BULLET_SPREAD,
                TccConfig.GILDED_BULLET_SPREAD_DURATION.get(),
                TccConfig.GILDED_BULLET_SPREAD_MAX_STACKS.get());
    }

    // ---------------------------------------------------------------- 入口 3：死亡

    /**
     * 任意来源击杀（不限于枪械）→ 镀层斩铁的击杀叠层。对应旧 {@code :190-200}。
     *
     * <p>旧实现只判 {@code getSource().getEntity()} 是玩家，没有补 {@code getDirectEntity()} 的
     * 弹射物换算，这里保持同一口径（换成更宽松的判定会改变行为，不属于移植）。</p>
     */
    @SubscribeEvent
    public static void onDeath(final LivingDeathEvent event) {
        if (!(event.getSource().getEntity() instanceof Player player)) {
            return;
        }
        if (player.level().isClientSide) {
            return;
        }
        applyGildedStackingIfWorn(player, TccItems.STEEL_SLASH, VARIANT_GILDED_STEEL_SLASH,
                LibMobEffects.GILDED_STEEL_SLASH,
                TccConfig.GILDED_STEEL_SLASH_DURATION.get(),
                TccConfig.GILDED_STEEL_SLASH_MAX_STACKS.get());
    }

    // ---------------------------------------------------------------- 入口 4：命中乘算

    /**
     * 命中时的「每负面效果乘算」：镀层步枪才能 / 镀层通晓霰弹枪 / 镀层准确射手 / 异况超量。
     * 对应旧 {@code :202-251}。
     *
     * <p>优先级 {@link EventPriority#LOW}：与旧实现一致，让其它（NORMAL 及更早）的伤害改写先落地，
     * 本类只在其结果上乘一次。四段乘算各自独立、逐段相乘（不做合并），这样每一步的
     * {@code Math.round(... * 10000) / 10000} 舍入位置与旧实现逐位一致。</p>
     */
    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onLivingHurt(final LivingIncomingDamageEvent event) {
        LivingEntity target = event.getEntity();
        if (target.level().isClientSide) {
            return;
        }
        if (!(event.getSource().getEntity() instanceof Player player)) {
            return;
        }

        long harmfulCount = target.getActiveEffects().stream()
                .filter(instance -> instance.getEffect().value().getCategory() == MobEffectCategory.HARMFUL)
                .count();
        if (harmfulCount == 0) {
            return;
        }

        // 旧 :216-223：镀层步枪才能
        applyHarmfulMultiplier(event, player, TccItems.GILDED_RIFLE_APTITUDE,
                VARIANT_GILDED_RIFLE_APTITUDE, TccConfig.GILDED_RIFLE_APTITUDE_PER_HARMFUL.get(), harmfulCount);
        // 旧 :225-232：镀层通晓霰弹枪
        applyHarmfulMultiplier(event, player, TccItems.GILDED_SHOTGUN_SAVVY,
                VARIANT_GILDED_SHOTGUN_SAVVY, TccConfig.GILDED_SHOTGUN_SAVVY_PER_HARMFUL.get(), harmfulCount);
        // 旧 :234-241：镀层准确射手
        applyHarmfulMultiplier(event, player, TccItems.GILDED_MARKSMAN,
                VARIANT_GILDED_MARKSMAN, TccConfig.GILDED_MARKSMAN_PER_HARMFUL.get(), harmfulCount);
        // 旧 :243-250：异况超量
        applyHarmfulMultiplier(event, player, TccItems.CONDITION_OVERLOAD,
                VARIANT_CONDITION_OVERLOAD, TccConfig.CONDITION_OVERLOAD_PER_HARMFUL.get(), harmfulCount);
    }

    /** 单段「每负面效果」乘算：佩戴（且枪型限制满足）时把事件伤害乘一次。 */
    private static void applyHarmfulMultiplier(final LivingIncomingDamageEvent event, Player player,
                                               DeferredHolder<Item, Item> host, String variantId,
                                               double perHarmfulBase, long harmfulCount) {
        ItemStack worn = wornWithRestriction(player, host, variantId);
        if (worn == null) {
            return;
        }
        // 旧 :220-222：按融合等级换算后四舍五入到 4 位小数，再整体乘算
        double perHarmful = FusionData.from(worn).getActualValue(perHarmfulBase);
        float multiplier = (float) (Math.round((1.0D + harmfulCount * perHarmful) * 10000.0D) / 10000.0D);
        event.setAmount(event.getAmount() * multiplier);
    }

    // ---------------------------------------------------------------- 瞄具类公共段

    /** 爆头（含爆头击杀）时刷新的五个瞄具 Buff，对应旧 {@code :94-114} 与 {@code :127-143}。 */
    private static void applyScopeBuffs(Player player) {
        // 旧 :94-96：氩晶瞄具 —— 非叠层，amplifier 固定 0
        applyNonStackingIfWorn(player, TccItems.ARGON_SCOPE, VARIANT_ARGON_SCOPE,
                LibMobEffects.ARGON_SCOPE, TccConfig.ARGON_SCOPE_DURATION.get());
        // 旧 :97-101：镀层氩晶瞄具 —— amplifier = 融合等级
        applyGildedIfWorn(player, TccItems.ARGON_SCOPE, VARIANT_GILDED_ARGON_SCOPE,
                LibMobEffects.GILDED_ARGON_SCOPE, TccConfig.GILDED_ARGON_SCOPE_DURATION.get());
        // 旧 :102-105：雷射瞄具 —— 本链唯一施加点之一（旧 :103-104）
        applyNonStackingIfWorn(player, TccItems.LASER_SCOPE, VARIANT_LASER_SCOPE,
                LibMobEffects.LASER_SCOPE, TccConfig.LASER_SCOPE_DURATION.get());
        // 旧 :106-109：液压准心
        applyNonStackingIfWorn(player, TccItems.HYDRAULIC_CROSSHAIR, VARIANT_HYDRAULIC_CROSSHAIR,
                LibMobEffects.HYDRAULIC_CROSSHAIR, TccConfig.HYDRAULIC_CROSSHAIR_DURATION.get());
        // 旧 :110-114：镀层液压准心
        applyGildedIfWorn(player, TccItems.HYDRAULIC_CROSSHAIR, VARIANT_GILDED_HYDRAULIC_CROSSHAIR,
                LibMobEffects.GILDED_HYDRAULIC_CROSSHAIR, TccConfig.GILDED_HYDRAULIC_CROSSHAIR_DURATION.get());
    }

    // ---------------------------------------------------------------- 施加器（对应旧 :54-84）

    /** 非叠层 Buff：保留已有更高 amplifier，时长刷新。对应旧 {@code :54-56}。 */
    private static void applyNonStackingBuff(Player player, net.minecraft.core.Holder<MobEffect> effect, int durationSeconds) {
        player.addEffect(new MobEffectInstance(effect, ticksOf(durationSeconds), 0, false, false, true));
    }

    /**
     * 叠层 Buff：每次叠加 {@code addAmount} 层，封顶 {@code maxStackCount * addAmount}。
     * 对应旧 {@code :58-67}。
     */
    private static void applyStackingBuff(Player player, net.minecraft.core.Holder<MobEffect> effect, int durationSeconds,
                                          int maxStackCount, int addAmount) {
        MobEffectInstance existing = player.getEffect(effect);
        if (existing != null) {
            int maxAmplifier = maxStackCount * addAmount;
            int newAmplifier = Math.min(existing.getAmplifier() + addAmount, maxAmplifier);
            player.addEffect(new MobEffectInstance(effect, ticksOf(durationSeconds), newAmplifier, false, false, true));
        } else {
            player.addEffect(new MobEffectInstance(effect, ticksOf(durationSeconds), addAmount, false, false, true));
        }
    }

    /** amplifier 直接取融合等级。对应旧 {@code :69-75}。 */
    private static void applyGildedBuff(Player player, ItemStack curioStack, net.minecraft.core.Holder<MobEffect> effect, int durationSeconds) {
        int level = FusionData.from(curioStack).level();
        player.addEffect(new MobEffectInstance(effect, ticksOf(durationSeconds), level, false, false, true));
    }

    /**
     * 镀层叠层 Buff：每次叠 {@code max(1, 融合等级)} 层，叠层上限按等级表折算。
     * 对应旧 {@code :77-84}。
     */
    private static void applyGildedStackingBuff(Player player, ItemStack curioStack, net.minecraft.core.Holder<MobEffect> effect,
                                                int durationSeconds, int maxStacks) {
        int level = Math.max(1, FusionData.from(curioStack).level());
        int maxLevel = TccConfig.MAX_LEVEL_EPIC.get();
        // 除零守卫：MAX_LEVEL_EPIC 允许配成 0，此时退回原始叠层数（与 SteelSlash#maxStacks 同口径）
        int maxStackCount = maxLevel > 0 ? maxStacks / maxLevel : maxStacks;
        applyStackingBuff(player, effect, durationSeconds, maxStackCount, level);
    }

    /** 配置值单位是秒，1.20.1 的 {@link MobEffectInstance} 单位是 tick（旧实现同样是 {@code * 20}）。 */
    private static int ticksOf(int durationSeconds) {
        return durationSeconds * 20;
    }

    // ---------------------------------------------------------------- 佩戴判定（对应旧 :27-53）

    /** 非叠层施加器 + 佩戴判定。 */
    private static void applyNonStackingIfWorn(Player player, DeferredHolder<Item, Item> host, String variantId,
                                               net.minecraft.core.Holder<MobEffect> effect, int durationSeconds) {
        if (wornWithRestriction(player, host, variantId) == null) {
            return;
        }
        applyNonStackingBuff(player, effect, durationSeconds);
    }

    /** 融合等级施加器 + 佩戴判定。 */
    private static void applyGildedIfWorn(Player player, DeferredHolder<Item, Item> host, String variantId,
                                          net.minecraft.core.Holder<MobEffect> effect, int durationSeconds) {
        ItemStack worn = wornWithRestriction(player, host, variantId);
        if (worn == null) {
            return;
        }
        applyGildedBuff(player, worn, effect, durationSeconds);
    }

    /** 镀层叠层施加器 + 佩戴判定。 */
    private static void applyGildedStackingIfWorn(Player player, DeferredHolder<Item, Item> host, String variantId,
                                                  net.minecraft.core.Holder<MobEffect> effect, int durationSeconds, int maxStacks) {
        ItemStack worn = wornWithRestriction(player, host, variantId);
        if (worn == null) {
            return;
        }
        applyGildedStackingBuff(player, worn, effect, durationSeconds, maxStacks);
    }

    /**
     * 「佩戴着该宿主的该变体，且枪型限制满足」→ 返回那件已装备栈；任一条件不满足返回 {@code null}。
     *
     * <p>对应旧 {@code hasCurioWithRestriction}（{@code :36-39}）与 {@code findCurioStack}
     * （{@code :41-48}）两段：新实现只要一次扫描就同时拿到「是否佩戴」与「融合等级所需的栈」。</p>
     */
    @Nullable
    private static ItemStack wornWithRestriction(LivingEntity entity, DeferredHolder<Item, Item> host, String variantId) {
        ItemStack worn = CurioSearchHelper.findFirstEquippedStack(entity,
                stack -> isVariantOf(stack, host.get(), variantId));
        if (worn.isEmpty()) {
            return null;
        }
        // 旧 :38 的 curio.matchesRestriction(entity)：枪型限制由 TccVariantCurioItem 按变体画像重算
        if (worn.getItem() instanceof BaseCurioItem curio && !curio.matchesRestriction(entity)) {
            return null;
        }
        return worn;
    }

    /**
     * 该栈是不是「宿主物品 {@code host} 的 {@code variantId} 变体」。
     *
     * <p>两道校验缺一不可：</p>
     * <ol>
     *   <li>NBT 变体 id 与目标一致（{@link VariantNbt#read} 可能返回带命名空间的全名，先取 path 段）；</li>
     *   <li>该 id 在本宿主的 {@link TccVariantCurioItem#variantIds()} 名单内 —— 挡住把
     *       {@code tcc_variant=gilded_argon_scope} 硬塞到别的物品上伪造变体。</li>
     * </ol>
     */
    private static boolean isVariantOf(ItemStack stack, Item host, String variantId) {
        if (stack.isEmpty() || stack.getItem() != host) {
            return false;
        }
        VariantNbt variant = VariantNbt.read(stack);
        if (variant == null || !variantId.equals(pathOf(variant.variantId()))) {
            return false;
        }
        return stack.getItem() instanceof TccVariantCurioItem item && item.variantIds().contains(variantId);
    }

    /** 把可能带命名空间的变体 id 归一成路径段（与 {@code SteelSlash#pathOf} 同口径）。 */
    private static String pathOf(String variantId) {
        int colon = variantId.indexOf(':');
        return colon >= 0 ? variantId.substring(colon + 1) : variantId;
    }
}
