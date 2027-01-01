package com.xlxyvergil.xlcc.items.mods.xlcc;

import com.tacz.guns.api.item.IGun;
import com.tacz.guns.resource.pojo.data.gun.FeedType;
import com.xlxyvergil.xlcc.config.XlccConfig;
import com.xlxyvergil.xlvlib.compat.tacz.TaczWeaponModItem;
import com.xlxyvergil.xlvlib.weapon.api.GunHurtContext;
import com.xlxyvergil.xlvlib.fusion.FusionData;
import com.xlxyvergil.xlvlib.gun.MagazineState;
import com.xlxyvergil.xlvlib.util.GunTypeChecker;
import com.xlxyvergil.xlvlib.variant.plain.ItemVariantDefinition;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;
import com.xlxyvergil.xlvlib.weapon.api.WeaponModTooltips;

/**
 * 宿主物品 {@code chamber}。
 *
 * <p>变体（id / 稀有度 / 枪型限制）：</p>
 * <ul>
 *   <li>{@code chamber} / minecraft:rare / sniper</li>
 *   <li>{@code chamber_prime} / minecraft:epic / sniper</li>
 * </ul>
 *
 * <p><b>本宿主不声明任何常驻属性</b>：狙击枪伤害加成不做开火快照，在命中结算前
 * （{@link #onGunHurtPre}，此时尚未对实体造成伤害）当场检查当前主手狙击枪的弹匣状态：
 * 命中时弹匣已经扣掉这一发，所以「开火前缺弹 ≤ 1」等价于「现在缺弹 1 或 2」；
 * 命中时按当前融合等级直接乘算本次基础伤害 {@code ×(1 + 加成)}。</p>
 */
public class Chamber extends TaczWeaponModItem {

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
                ? XlccConfig.CHAMBER_PRIME_SNIPER_DAMAGE_BOOST.get()
                : XlccConfig.CHAMBER_SNIPER_DAMAGE_BOOST.get();
    }

    // ---------------------------------------------------------------- 特效钩子

    /**
     * 命中结算 Pre（仅服务端，伤害尚未施加）：直接按当前状态判定并乘算基础伤害。
     *
     * <p>条件：攻击者主手就是本次命中的狙击枪（gunId 相等）、弹匣供给不是背包直读、有效容量 &gt; 0、
     * 命中时缺弹数为 1 或 2（对应开火前缺弹 ≤ 1，即这一发来自满匣或只缺一发的弹匣）。</p>
     */
    @Override
    protected void onGunHurtPre(GunHurtContext ctx) {
        Player player = ctx.attacker();
        if (player == null) {
            return;
        }
        ItemStack gun = player.getMainHandItem();
        IGun iGun = IGun.getIGunOrNull(gun);
        if (iGun == null) {
            return;
        }
        ResourceLocation gunId = iGun.getGunId(gun);
        if (gunId == null || !gunId.equals(ctx.gunId())) {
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
        if (missing < 1 || missing > 2) {
            return;
        }
        double boost = ctx.fusion().getActualValue(sniperDamageBoost(ctx.profile().variantId()));
        if (boost <= 0.0D) {
            return;
        }
        ctx.multiplyBaseAmount(1.0D + boost);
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
        tooltip.add(Component.translatable(prime ? "item.xlcc.chamber_prime.hit_bonus" : "item.xlcc.chamber.hit_bonus",
                        amount)
                .withStyle(prime ? ChatFormatting.WHITE : ChatFormatting.GOLD));
        tooltip.add(Component.translatable(prime ? "item.xlcc.chamber_prime.note" : "item.xlcc.chamber.note")
                .withStyle(ChatFormatting.GRAY));

        tooltip.add(Component.literal(""));
    }
}
