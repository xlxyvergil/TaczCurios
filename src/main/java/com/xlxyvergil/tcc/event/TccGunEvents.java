package com.xlxyvergil.tcc.event;

import com.tacz.guns.api.event.common.EntityHurtByGunEvent;
import com.tacz.guns.api.event.common.GunFireEvent;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.resource.pojo.data.gun.FeedType;
import com.xlxyvergil.tcc.items.curios.tcc.Chamber;
import com.xlxyvergil.tcc.items.variants.TccVariantProfile;
import com.xlxyvergil.tcc.util.FusionData;
import com.xlxyvergil.tcclib.gun.MagazineState;
import com.xlxyvergil.tcclib.util.CurioSearchHelper;
import com.xlxyvergil.tcclib.util.GunTypeChecker;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.LogicalSide;

import javax.annotation.Nullable;
import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * tcc 的枪械伤害结算：把「饰品加成」从实体属性搬到命中现场。
 *
 * <p>本类只处理 {@code chamber} / {@code chamber_prime}（{@link Chamber}）的狙击枪伤害加成，
 * 其余宿主仍走属性声明通道，两套口径不交叉。</p>
 *
 * <h2>为什么是「开火快照 + 命中结算」两段，而不是全在命中里判</h2>
 * <p>TACZ 的弹药是在<b>开火时</b>扣掉的，而 {@code EntityHurtByGunEvent.Pre} 发生在子弹飞行之后：</p>
 * <ul>
 *   <li>{@code ModernKineticGunScriptAPI#shootOnce}：{@code GunFireEvent}（第 171 行）→ 扣弹
 *       {@code reduceAmmoOnce()}（第 175-178 行）→ 之后才 {@code new EntityKineticBullet(...)} 并
 *       {@code addFreshEntity}（第 196-205 行）。</li>
 *   <li>所以命中时读到的弹匣数<b>已经少了一发</b>，且少几发取决于 bolt 类型与当时膛内有没有弹：
 *       开膛/闭膛每次射击弹匣 -1，闭膛枪膛内为空时开火前还会先上膛再 -1，栓动枪射击只清膛内
 *       标记、弹匣数不动（{@code reduceAmmoOnce} 第 284-325 行）。</li>
 * </ul>
 * <p>用「命中后弹匣数 + 1」反推开火前状态在闭膛枪上系统性错位（首发实际是 -2），会把这个加成
 * 变成永远不生效；因此在 {@link GunFireEvent}（TACZ 注释明确写着「服务端在弹药校验和扣弹前触发」）
 * 里把「这一发是否来自满匣」记下来，命中时只消费这个结论，不再猜弹匣。</p>
 *
 * <h2>数值等价推导（旧 → 新）</h2>
 * <p>旧的声明是 {@code BULLET_GUNDAMAGE} 的 {@code MULTIPLY_BASE}，数值 {@code A = 配置值 × 融合等级系数}：</p>
 * <ol>
 *   <li>TAA 的 {@code BULLET_GUNDAMAGE} 基础值 {@code B = 1.0}；</li>
 *   <li>{@code MULTIPLY_BASE} 的合成规则是 {@code value = B + A × B = 1.0 + A}；</li>
 *   <li>TAA 的 {@code calculateGunDamageBonus()} 在默认 {@code MULTIPLY} 模式下把「通用伤害属性」
 *       与「枪型专属伤害属性」相乘，本宿主<b>只动通用那一项</b>（枪型专属保持 1.0），
 *       于是最终子弹伤害 = 基础 × (1.0 + A) × 1.0；</li>
 *   <li>所以旧实现的真实效果就是 <b>伤害 ×(1 + A)</b>（{@code A = 0.03} → ×1.03，{@code 0.08} → ×1.08）。</li>
 * </ol>
 * <p>新实现在命中时 {@code setBaseAmount(base × (1 + A))}。{@code Pre} 的改写发生在 TACZ 应用爆头倍率之前
 * （{@code EntityKineticBullet#onHitEntity} 第 416-446 行：先发 Pre，后 {@code damage *= headShotMultiplier}），
 * 乘法可交换，最终伤害与旧实现一致。</p>
 *
 * <h2>为什么不担心重复叠乘</h2>
 * <p>本类<b>不持有任何按子弹状态</b>，每次 {@code Pre} 都从事件当前的 {@code getBaseAmount()} 出发乘一次并
 * 直接 {@code setBaseAmount}（绝对值覆盖，不是累加）。穿透时同一颗子弹每命中一个实体都会单独投递一次
 * {@code Pre}（{@code EntityKineticBullet#onHitEntity} 在穿透循环里被逐个调用），每份伤害各乘一次，
 * 与旧实现「子弹生成时就带加成」的多次命中表现一致；同一次伤害实例绝不可能被乘两遍。</p>
 *
 * <p><b>致死命中不会被跳过</b>：{@code Pre} 在伤害判定前无条件投递（致死与否只看事后发
 * {@code EntityHurtByGunEvent.Post} 还是 {@code EntityKillByGunEvent}），所以斩杀那一枪同样带加成。</p>
 */
public final class TccGunEvents {

    /**
     * 一次击发的快照：只记「哪把枪 / 哪一刻 / 开火那一瞬间弹匣缺几发」，不记数值。
     *
     * <p>数值在命中时才读（融合等级、配置值都可能变），佩戴判定也在命中时才做，
     * 这样「摘下饰品 / 改配置」会立刻生效，不需要额外的缓存失效逻辑。</p>
     */
    private record ShotSnapshot(ResourceLocation gunId, long gameTime, int missingRounds) {
    }

    /**
     * 每个玩家最近一次狙击枪击发的快照。
     *
     * <p>用 {@link WeakHashMap} 以玩家实例为键：玩家退出后自动释放，不需要登出钩子。
     * 与 {@code CurioSearchHelper} 的快照容器同一写法。</p>
     *
     * <p><b>只有一个槽位是刻意的取舍</b>：TACZ 不把子弹和「击发序号」绑定，模组侧无法在命中时反查
     * 「这颗子弹是第几发」；栓动/闭膛狙击枪的循环时间远大于子弹飞行时间，正常战斗里同一时刻只有一发在途。
     * 极端情况（两发同时在途且恰好一发满匣一发不满）下，两发都按最新一发结算 —— 误差上限就是这一次加成，
     * 且窗口外的快照一律作废，不会长期挂着错误的结论。</p>
     */
    private static final Map<Player, ShotSnapshot> LAST_SNIPER_SHOT =
            Collections.synchronizedMap(new WeakHashMap<>());

    /**
     * 快照的最长有效期（tick）。子弹存活时间由枪械数据里的 {@code lifeSecond} 决定
     * （{@code EntityKineticBullet} 第 187 行），这里取 10 秒的保守上限：超过这个时间还在飞的子弹
     * 一定不是那次击发产生的，宁可漏加成，也不要拿旧结论误伤。
     */
    private static final long MAX_FLIGHT_TICKS = 200L;

    private TccGunEvents() {
    }

    // ------------------------------------------------------------------ 开火：记录弹匣状态

    /**
     * 记录「这一发是否来自满匣」。必须在扣弹前读，理由见类注释。
     *
     * <p>只对<b>手持狙击枪</b>的击发生效（{@link GunTypeChecker#isHoldingSniper}，与旧实现
     * {@code GunTypeChecker.isHoldingGunWithFullMagazine} 同为「主手」口径）：其它枪型的快照没有意义，
     * 也能让非狙击枪射击不产生任何额外开销。</p>
     *
     * <p>这里<b>不判饰品</b>：饰品是命中时才读的（见类注释），开火阶段只回答弹匣问题。</p>
     */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onGunFire(GunFireEvent event) {
        if (event.getLogicalSide() != LogicalSide.SERVER) {
            return;
        }
        if (!(event.getShooter() instanceof Player player) || player.level().isClientSide) {
            return;
        }
        if (!GunTypeChecker.isHoldingSniper(player)) {
            return;
        }
        ItemStack gun = event.getGunItemStack();
        IGun iGun = IGun.getIGunOrNull(gun);
        if (iGun == null) {
            return;
        }
        ResourceLocation gunId = iGun.getGunId(gun);
        if (gunId == null) {
            return;
        }
        // 弹匣口径：不看「是否满」，看「缺几发」。开火这一刻已经可能少了一发（闭膛枪上膛占一发、
        // 非战术换弹留一发空位），只判满会把这两种常见状态误判成「不满」而永久拿不到加成。
        // 判据 = 总容量 - 当前弹量 <= 1（可为负数：被扩容/超装顶满时 diff < 0，同样算）。
        MagazineState state = MagazineState.of(player, gun);
        if (!state.hasGun() || state.feedType() == null
                || state.feedType() == FeedType.INVENTORY || state.magCapacity() <= 0) {
            return;
        }
        int missingRounds = state.magCapacity() - state.magInside();
        LAST_SNIPER_SHOT.put(player, new ShotSnapshot(gunId, player.level().getGameTime(), missingRounds));
    }

    // ------------------------------------------------------------------ 命中：现场结算伤害

    /**
     * 命中时才落地的那一次乘法：{@code base × (1 + 配置值经融合换算后的实际值)}。
     *
     * <p>守卫顺序（命中结算的全部条件）：</p>
     * <ol>
     *   <li>仅服务端（{@code Pre} 在服务端与客户端都会投递，客户端改写毫无意义且会与服务端不一致）；</li>
     *   <li>攻击者是 {@link Player}，且与该玩家最近一次狙击枪击发对得上（枪械 id 相同、在有效窗口内）；</li>
     *   <li>那一发来自「接近满匣」（开火前的弹匣缺弹数 {@code <= 1}，见 {@link #onGunFire}）；</li>
     *   <li>子弹来源枪型属于 {@link GunTypeChecker#SNIPER_GUN_TYPES}（用子弹自己的 gunId 判定，
     *       这样命中瞬间换手/换枪不会影响已在飞的子弹，与旧实现「击发时定值」一致）；</li>
     *   <li>玩家身上佩戴着 {@link Chamber}，且该变体的融合换算后的加成 &gt; 0。</li>
     * </ol>
     */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onGunHurtPre(EntityHurtByGunEvent.Pre event) {
        if (event.getLogicalSide() != LogicalSide.SERVER) {
            return;
        }
        if (!(event.getAttacker() instanceof Player player) || player.level().isClientSide) {
            return;
        }
        if (!firedFromNearlyFullMagazine(player, event.getGunId())) {
            return;
        }
        if (!GunTypeChecker.matchesGunTypes(event.getGunId(), java.util.List.copyOf(GunTypeChecker.SNIPER_GUN_TYPES))) {
            return;
        }
        float multiplier = sniperDamageMultiplier(player);
        if (multiplier == 1.0F) {
            return;
        }
        // 绝对值覆盖：以事件当前的基础伤害为基准乘一次，天然不会重复叠乘
        event.setBaseAmount(event.getBaseAmount() * multiplier);
    }

    // ------------------------------------------------------------------ 内部

    /**
     * 该玩家最近一次击发是不是「接近满匣的狙击枪」——缺弹数 {@code <= 1}，
     * 且与本次命中的枪械 id 对得上、仍在有效窗口内。
     */
    private static boolean firedFromNearlyFullMagazine(Player player, @Nullable ResourceLocation gunId) {
        if (gunId == null) {
            return false;
        }
        ShotSnapshot shot = LAST_SNIPER_SHOT.get(player);
        if (shot == null || shot.missingRounds() > 1 || !gunId.equals(shot.gunId())) {
            return false;
        }
        return player.level().getGameTime() - shot.gameTime() <= MAX_FLIGHT_TICKS;
    }

    /**
     * 玩家佩戴的 {@link Chamber} 当前提供的伤害倍率（{@code 1 + 加成}，无加成时返回 {@code 1.0}）。
     *
     * <p>佩戴判定复用工程既有入口 {@code CurioSearchHelper#findFirstEquippedStack}（与
     * {@code TccVariantCurioItem#findSameItemWorn} 同一个出口，按 tick 快照，不重复全槽扫描）；
     * 变体由佩戴栈的 NBT 决定（{@link Chamber#profileOf} → {@link TccVariantProfile#variantId()}）；
     * 数值走 {@link FusionData#from} → {@code getActualValue}，即旧的
     * {@link Chamber#sniperDamageBoost(String)} × 融合等级系数。</p>
     */
    private static float sniperDamageMultiplier(Player player) {
        ItemStack worn = CurioSearchHelper.findFirstEquippedStack(player, stack -> stack.getItem() instanceof Chamber);
        if (worn.isEmpty()) {
            return 1.0F;
        }
        TccVariantProfile profile = ((Chamber) worn.getItem()).profileOf(worn);
        if (profile == null) {
            // 无效变体（NBT 缺失 / 数据包查不到定义）：与属性通道同口径，一律不生效
            return 1.0F;
        }
        // MULTIPLY_BASE 的 0.03 在基础值 1.0 上等于 +3%，因此这里是 1 + A，而不是 A
        double boost = FusionData.from(worn).getActualValue(Chamber.sniperDamageBoost(profile.variantId()));
        return boost <= 0.0D ? 1.0F : (float) (1.0D + boost);
    }
}
