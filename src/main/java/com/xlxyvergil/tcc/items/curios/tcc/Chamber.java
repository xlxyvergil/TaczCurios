package com.xlxyvergil.tcc.items.curios.tcc;

import com.xlxyvergil.tcc.config.TccConfig;
import com.xlxyvergil.tcc.items.variants.TccVariantCurioItem;
import com.xlxyvergil.tcc.util.FusionData;
import com.xlxyvergil.tcclib.gun.TaczCache;
import com.xlxyvergil.tcclib.items.BaseCurioItem;
import com.xlxyvergil.tcclib.util.AttributeHelper;
import com.xlxyvergil.tcclib.variant.VariantDefinition;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

/**
 * 宿主物品 {@code chamber}：合并掉 2 个变体（chamber / chamber_prime）。
 *
 * <p>变体（id / 稀有度 / 枪型限制）：</p>
 * <ul>
 *   <li>{@code chamber} / minecraft:rare / sniper</li>
 *   <li>{@code chamber_prime} / minecraft:epic / sniper</li>
 * </ul>
 *
 * <p><b>本宿主不声明任何实体属性</b>：狙击枪伤害加成改为「命中结算时现场判定、直接改这一次伤害」，
 * 见 {@code com.xlxyvergil.tcc.event.TccGunEvents}。原因与等价性：</p>
 * <ul>
 *   <li>旧写法是 {@code BULLET_GUNDAMAGE} 的 {@code MULTIPLY_BASE}（基础值 1.0）→ 伤害 ×(1 + 加成)，
 *       但它必须靠「主手是狙击枪且弹匣已满」的<b>每 tick 声明</b>来开关，而「弹匣已满」在命中/换弹的
 *       任何瞬间都会被打破，于是加成的实际生效时机和「这一发是不是从满匣打出去的」并不对应；</li>
 *   <li>新写法在开火时记「这一发是否来自满匣」（TACZ 扣弹前的 {@code GunFireEvent}），在命中时按
 *       当时的佩戴物与融合等级结算，语义就是「满匣打出的那一发，伤害 ×(1 + 加成)」。</li>
 * </ul>
 */
public class Chamber extends TccVariantCurioItem {

    public Chamber(Item.Properties properties) {
        super(properties, "chamber", "chamber_prime");
    }

    /**
     * 该变体的狙击枪伤害加成基础值（0 级）。
     *
     * <p>不再是属性声明的一部分，而是 {@code TccGunEvents} 在命中结算时读取的等级参数：
     * 调用方会再套一层 {@code FusionData#getActualValue}。公开是刻意的——结算点在事件包里，
     * 变体 → 配置键的映射只有这一份，不复制第二套。</p>
     */
    public static double sniperDamageBoost(String variantId) {
        return "chamber_prime".equals(variantId)
                ? TccConfig.CHAMBER_PRIME_SNIPER_DAMAGE_BOOST.get()
                : TccConfig.CHAMBER_SNIPER_DAMAGE_BOOST.get();
    }

    // ---------------------------------------------------------------- 不再声明属性

    /*
     * 这里原先是 declareProfileModifiers：声明 BULLET_GUNDAMAGE 的 MULTIPLY_BASE，
     * 条件为「手持狙击枪且弹匣已满」，不满足时由 gated(...) 传中性值 0。
     *
     * 已整体删除。因为父类的声明通道是「先收集、再施加」，不声明等于保留上一次的值，
     * 而本宿主现在<b>一次都不声明</b> BULLET_GUNDAMAGE，所以也不需要在收集通道里写中性值——
     * 保持默认空实现即可（见 TccVariantCurioItem#declareProfileModifiers 的默认实现）。
     * 数值现在由命中事件改写这一次伤害，属性面板里不再出现这条加成。
     */

    /** TACZ 缓存刷新是副作用，不能出现在声明里。 */
    @Override
    protected void applySideEffects(LivingEntity entity, ItemStack stack) {
        super.applySideEffects(entity, stack);
        purgeLegacyModifiers(entity);
        updateTaczCache(entity);
    }

    /**
     * 幂等摘除「上一版把加成声明成属性」留下的 {@code BULLET_GUNDAMAGE} 修饰符。
     *
     * <p>上一版通过 {@code AttributeHelper} 写入，而它是 {@code addPermanentModifier}
     * ——<b>会写进实体 NBT</b>，重启不会自己消失。本版改成命中结算后没有摘除点，
     * 若不清理会与命中加成双叠（0.03 与 0.03 → ×1.0609）。
     * 只摘本宿主两个变体的 UUID，对不存在的情况是空操作。</p>
     */
    public static void purgeLegacyModifiers(LivingEntity entity) {
        if (entity == null) {
            return;
        }
        AttributeHelper.removeModifier(entity, AttributeHelper.BULLET_GUNDAMAGE,
                uuidFor("chamber", AttributeHelper.BULLET_GUNDAMAGE));
        AttributeHelper.removeModifier(entity, AttributeHelper.BULLET_GUNDAMAGE,
                uuidFor("chamber_prime", AttributeHelper.BULLET_GUNDAMAGE));
    }

    /*
     * 这里原先是 removeVariantModifiers：摘下时移除 chamber / chamber_prime 两个 BULLET_GUNDAMAGE
     * 修饰符再刷 TACZ 缓存。现在没有声明就不会有残留，摘除是无意义的空操作，已删除；
     * 缓存刷新仍由 applySideEffects 在装备/更新路径上完成。
     */

    /** TACZ 缓存刷新是副作用，不能出现在声明里；统一走 tcclib 的三级兜底出口（主手→副手→空栈）。 */
    private static void updateTaczCache(LivingEntity entity) {
        TaczCache.refreshHands(entity);
    }

    @Override
    protected void appendVariantTooltip(ItemStack stack, @Nullable Level level,
                                        List<Component> tooltip, TooltipFlag flag, VariantDefinition definition) {
        String variantId = definition.id().getPath();
        boolean prime = "chamber_prime".equals(variantId);

        tooltip.add(Component.literal(""));

        // 数值由命中时判定，属性面板不再显示这条加成；文案与配色保持原样，
        // 百分比仍是「满匣狙击枪命中的那一发」的伤害提升幅度。
        double damageBoost = FusionData.from(stack).getActualValue(sniperDamageBoost(variantId)) * 100;
        tooltip.add(BaseCurioItem.formatModifierTooltip(damageBoost, "%.0f%%",
                        Component.translatable(AttributeHelper.BULLET_GUNDAMAGE.getDescriptionId()))
                .withStyle(prime ? ChatFormatting.WHITE : ChatFormatting.GOLD));
        tooltip.add(Component.translatable(prime ? "item.tcc.chamber_prime.note" : "item.tcc.chamber.note")
                .withStyle(ChatFormatting.GRAY));

        tooltip.add(Component.literal(""));
    }
}
