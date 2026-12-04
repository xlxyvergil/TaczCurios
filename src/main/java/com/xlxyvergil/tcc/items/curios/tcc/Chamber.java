package com.xlxyvergil.tcc.items.curios.tcc;

import com.xlxyvergil.tcc.config.TccConfig;
import com.xlxyvergil.tcc.items.variants.TccVariantCurioItem;
import com.xlxyvergil.tcc.items.variants.TccVariantProfile;
import com.xlxyvergil.tcc.util.FusionData;
import com.xlxyvergil.tcclib.gun.TaczCache;
import com.xlxyvergil.tcclib.items.BaseCurioItem;
import com.xlxyvergil.tcclib.util.AttributeHelper;
import com.xlxyvergil.tcclib.util.GunTypeChecker;
import com.xlxyvergil.tcclib.variant.VariantDefinition;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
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
 * <p><b>属性</b>：{@code BULLET_GUNDAMAGE} 的 {@code MULTIPLY_BASE}，仅当手持狙击枪且弹匣已满时给值，
 * 否则由 {@code gated(...)} 声明中性值 0（声明通道必需「恒声明」，收集模式下 remove 是空操作）。</p>
 */
public class Chamber extends TccVariantCurioItem {

    public Chamber(Item.Properties properties) {
        super(properties, "chamber", "chamber_prime");
    }

    /** 该变体的狙击枪伤害加成基础值（0 级）。 */
    private static double sniperDamageBoost(String variantId) {
        return "chamber_prime".equals(variantId)
                ? TccConfig.CHAMBER_PRIME_SNIPER_DAMAGE_BOOST.get()
                : TccConfig.CHAMBER_SNIPER_DAMAGE_BOOST.get();
    }

    @Override
    protected void declareProfileModifiers(LivingEntity entity, ItemStack stack,
                                           VariantDefinition definition, TccVariantProfile profile) {
        String variantId = profile.variantId();
        // isHoldingGunWithFullMagazine 只判主手（GunTypeChecker 内部是 getMainHandItem()），与旧实现一致
        boolean shouldApply = GunTypeChecker.isHoldingGunWithFullMagazine(entity);
        // 枪型限制与「弹匣已满」通过 gated 的 extraCondition 一次性合并，不嵌套两次中性值判断
        AttributeHelper.applyModifier(entity, AttributeHelper.BULLET_GUNDAMAGE,
                gated(entity, profile, shouldApply,
                        FusionData.from(stack).getActualValue(sniperDamageBoost(variantId))),
                uuidFor(variantId, AttributeHelper.BULLET_GUNDAMAGE),
                "tcc." + variantId + ".damage",
                AttributeModifier.Operation.MULTIPLY_BASE);
    }

    /** TACZ 缓存刷新是副作用，不能出现在声明里。 */
    @Override
    protected void applySideEffects(LivingEntity entity, ItemStack stack) {
        super.applySideEffects(entity, stack);
        updateTaczCache(entity);
    }

    @Override
    protected void removeVariantModifiers(LivingEntity entity) {
        AttributeHelper.removeModifier(entity, AttributeHelper.BULLET_GUNDAMAGE,
                uuidFor("chamber", AttributeHelper.BULLET_GUNDAMAGE));
        AttributeHelper.removeModifier(entity, AttributeHelper.BULLET_GUNDAMAGE,
                uuidFor("chamber_prime", AttributeHelper.BULLET_GUNDAMAGE));
        updateTaczCache(entity);
    }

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

        double damageBoost = FusionData.from(stack).getActualValue(sniperDamageBoost(variantId)) * 100;
        tooltip.add(BaseCurioItem.formatModifierTooltip(damageBoost, "%.0f%%",
                        Component.translatable(AttributeHelper.BULLET_GUNDAMAGE.getDescriptionId()))
                .withStyle(prime ? ChatFormatting.WHITE : ChatFormatting.GOLD));
        tooltip.add(Component.translatable(prime ? "item.tcc.chamber_prime.note" : "item.tcc.chamber.note")
                .withStyle(ChatFormatting.GRAY));

        tooltip.add(Component.literal(""));
    }
}
