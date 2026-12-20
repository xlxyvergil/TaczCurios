package com.xlxyvergil.tcc.items.mods.tcc;

import com.tacz.guns.api.item.IGun;
import com.tacz.guns.resource.pojo.data.gun.FeedType;
import com.xlxyvergil.tcc.config.TccConfig;
import com.xlxyvergil.tcc.items.mods.TccWeaponModItem;
import com.xlxyvergil.tcclib.weapon.api.GunFireContext;
import com.xlxyvergil.tcclib.weapon.api.GunHurtContext;
import com.xlxyvergil.tcclib.fusion.FusionData;
import com.xlxyvergil.tcclib.gun.MagazineState;
import com.xlxyvergil.tcclib.util.GunTypeChecker;
import com.xlxyvergil.tcclib.variant.plain.ItemVariantDefinition;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import com.xlxyvergil.tcclib.weapon.api.WeaponModTooltips;

/**
 * 宿主物品 {@code chamber}：合并掉 2 个变体（chamber / chamber_prime）。
 *
 * <p>变体（id / 稀有度 / 枪型限制）：</p>
 * <ul>
 *   <li>{@code chamber} / minecraft:rare / sniper</li>
 *   <li>{@code chamber_prime} / minecraft:epic / sniper</li>
 * </ul>
 *
 * <p><b>本宿主不声明任何常驻属性</b>：狙击枪伤害加成在「开火时记录这一发是否来自满匣、命中结算时
 * 直接改这一次伤害」两段完成（{@link #onGunFire} / {@link #onGunHurtPre}，由
 * {@code event.WeaponModEffectHandler} 分派）。原因与等价性：</p>
 * <ul>
 *   <li>旧写法是 {@code BULLET_GUNDAMAGE} 的 {@code MULTIPLY_BASE}（基础值 1.0）→ 伤害 ×(1 + 加成)，
 *       但它必须靠「主手是狙击枪且弹匣已满」的<b>每 tick 声明</b>来开关，而「弹匣已满」在命中/换弹的
 *       任何瞬间都会被打破，于是加成的实际生效时机和「这一发是不是从满匣打出去的」并不对应；</li>
 *   <li>新写法在开火时记「这一发是否来自满匣」（TACZ 扣弹前的 {@code GunFireEvent}），在命中时按
 *       当时的佩戴物与融合等级结算，语义就是「满匣打出的那一发，伤害 ×(1 + 加成)」。</li>
 * </ul>
 */
public class Chamber extends TccWeaponModItem {

    public Chamber(Item.Properties properties) {
        super(properties, "chamber", "chamber_prime");
    }

    /**
     * 该变体的狙击枪伤害加成基础值（0 级）。
     *
     * <p>不再是属性声明的一部分，而是本类命中结算时读取的等级参数：
     * 调用方会再套一层 {@code FusionData#getActualValue}。公开是刻意的——结算点在事件包里，
     * 变体 → 配置键的映射只有这一份，不复制第二套。</p>
     */
    public static double sniperDamageBoost(String variantId) {
        return "chamber_prime".equals(variantId)
                ? TccConfig.CHAMBER_PRIME_SNIPER_DAMAGE_BOOST.get()
                : TccConfig.CHAMBER_SNIPER_DAMAGE_BOOST.get();
    }

    // ---------------------------------------------------------------- 特效钩子

    /** 快照的最长有效期（tick）：超过 10 秒还在飞的子弹不再吃这次击发的结论。 */
    private static final long MAX_FLIGHT_TICKS = 200L;

    /**
     * 一次合格击发的快照：哪把枪 / 哪一刻 / 这一发的伤害倍率（开火时按当时融合等级算定）。
     */
    private record ChamberShot(ResourceLocation gunId, long gameTime, float multiplier) {
    }

    /**
     * 每个玩家最近一次由本改装件分派到的击发记录。WeakHashMap：玩家退出后自动释放。
     * 每次分派到 {@link #onGunFire} 都先清掉旧记录，再按本次是否合格写入，避免上一次满匣击发的结论
     * 落到随后一次不满匣 / 无加成的击发上。
     */
    private static final Map<Player, ChamberShot> LAST_CHAMBER_SHOT =
            Collections.synchronizedMap(new WeakHashMap<>());

    /**
     * 开火（服务端、扣弹前）：只有「玩家 + 狙击枪 + 弹匣供给非背包直读 + 容量 &gt; 0 + 缺弹数 &lt;= 1」
     * 且融合换算后的加成 &gt; 0 的击发才会记录倍率 {@code (float)(1 + boost)}。
     */
    @Override
    protected void onGunFire(GunFireContext ctx) {
        if (!(ctx.shooter() instanceof Player player)) {
            return;
        }
        // 无论本次是否合格，都先作废该玩家之前的开火记录（以最新一发为准）。
        LAST_CHAMBER_SHOT.remove(player);
        String variantId = ctx.profile().variantId();
        ItemStack gun = ctx.gunStack();
        IGun iGun = IGun.getIGunOrNull(gun);
        if (iGun == null) {
            return;
        }
        ResourceLocation gunId = iGun.getGunId(gun);
        if (gunId == null) {
            return;
        }
        if (!GunTypeChecker.matchesGunTypes(gunId, List.copyOf(GunTypeChecker.SNIPER_GUN_TYPES))) {
            return;
        }
        MagazineState state = MagazineState.of(player, gun);
        if (!state.hasGun() || state.feedType() == null
                || state.feedType() == FeedType.INVENTORY || state.magCapacity() <= 0) {
            return;
        }
        int missing = state.magCapacity() - state.magInside();
        if (missing > 1) {
            return;
        }
        double boost = FusionData.from(ctx.modStack()).getActualValue(sniperDamageBoost(variantId));
        if (boost <= 0.0D) {
            return;
        }
        LAST_CHAMBER_SHOT.put(player, new ChamberShot(gunId, player.level().getGameTime(),
                (float) (1.0D + boost)));
    }

    /**
     * 命中结算 Pre（仅服务端）：记录非空、枪械 id 相同、距开火不超过 {@value #MAX_FLIGHT_TICKS} tick 时，
     * 以绝对值覆盖的方式把本次基础伤害乘上快照倍率。
     */
    @Override
    protected void onGunHurtPre(GunHurtContext ctx) {
        // GunHurtContext#attacker() 的静态类型已是 Player（由分派器保证只为 Player 构造），不能再写 instanceof 模式匹配。
        Player player = ctx.attacker();
        if (player == null) {
            return;
        }
        ChamberShot shot = LAST_CHAMBER_SHOT.get(player);
        if (shot == null) {
            return;
        }
        if (ctx.gunId() == null || !ctx.gunId().equals(shot.gunId())) {
            return;
        }
        if (player.level().getGameTime() - shot.gameTime() > MAX_FLIGHT_TICKS) {
            return;
        }
        ctx.multiplyBaseAmount(shot.multiplier());
    }

    @Override
    protected void appendVariantTooltip(ItemStack stack, @Nullable Level level,
                                        List<Component> tooltip, TooltipFlag flag, ItemVariantDefinition definition) {
        String variantId = definition.id().getPath();
        boolean prime = "chamber_prime".equals(variantId);

        tooltip.add(Component.literal(""));

        // 数值由命中时判定，属性面板不再显示这条加成，所以这一行<b>不能</b>再用
        // WeaponModTooltips 的 formatModifierTooltip：那个助手渲染的是「属性修饰符」句式
        // （「+39% 枪械伤害倍率」+ 属性名），会被读成「戴着就一直有这条属性加成」，
        // 与现在的实现（命中瞬间按融合等级改这一次伤害）不符。改用专用键写清「哪一发、加多少」。
        double damageBoost = FusionData.from(stack).getActualValue(sniperDamageBoost(variantId)) * 100;
        String amount = String.format(java.util.Locale.ROOT, "%.0f", damageBoost);
        tooltip.add(Component.translatable(prime ? "item.tcc.chamber_prime.hit_bonus" : "item.tcc.chamber.hit_bonus",
                        amount)
                .withStyle(prime ? ChatFormatting.WHITE : ChatFormatting.GOLD));
        tooltip.add(Component.translatable(prime ? "item.tcc.chamber_prime.note" : "item.tcc.chamber.note")
                .withStyle(ChatFormatting.GRAY));

        tooltip.add(Component.literal(""));
    }
}
