package com.xlxyvergil.tcc.items.curios.tcc;

import com.xlxyvergil.tcc.config.TccConfig;
import com.xlxyvergil.tcc.items.variants.TccVariantCurioItem;
import com.xlxyvergil.tcc.items.variants.TccVariantProfile;
import com.xlxyvergil.tcc.util.FusionData;
import com.xlxyvergil.tcclib.items.BaseCurioItem;
import com.xlxyvergil.tcclib.util.AttributeHelper;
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
 * 宿主物品 {@code careful_heart}：合并掉 1 个旧 id（{@code careful_heart}）。
 *
 * <p>变体（id / 稀有度 / 枪型限制 / 对应旧类）：</p>
 * <ul>
 *   <li>{@code careful_heart} / minecraft:epic / RPG+MG / {@code CarefulHeart}</li>
 * </ul>
 *
 * <p><b>属性</b>：{@code BULLET_GUNDAMAGE_LAUNCHER}（重型武器伤害）、
 * {@code EXPLOSION_DAMAGE}（爆炸伤害）、{@code EXPLOSION_RADIUS}（爆炸范围）与
 * {@code EXPLOSION_ENABLED}（爆炸启用阈值）均为 <b>{@code ADDITION}</b>。
 * 前三条随融合等级缩放；{@code EXPLOSION_ENABLED} 是开关/阈值型属性，
 * 按旧实现<b>直接取配置原值、不乘融合等级</b>（与 {@code BlazeStorm} 同口径）。</p>
 *
 * <p><b>有意变更</b>：旧实现把四条声明包在 {@code matchesRestriction} 里，不满足时直接 return
 * 且不 remove；现在恒声明，条件不满足由 {@code gated(...)} 传中性值 0.0
 * （收集模式下 {@code AttributeHelper.removeModifier} 是空操作）。
 * RPG+MG 枪型守卫由基类按 profile 判定。旧类无 {@code @SubscribeEvent}。
 * tooltip 只展示三条可命名百分比属性，{@code EXPLOSION_ENABLED} 是阈值不展示（与旧类一致）。</p>
 */
public class CarefulHeart extends TccVariantCurioItem {

    public CarefulHeart(Item.Properties properties) {
        super(properties, "careful_heart");
    }

    @Override
    protected void declareProfileModifiers(LivingEntity entity, ItemStack stack,
                                            VariantDefinition definition, TccVariantProfile profile) {
        String variantId = profile.variantId();
        FusionData data = FusionData.from(stack);

        AttributeHelper.applyModifier(entity, AttributeHelper.BULLET_GUNDAMAGE_LAUNCHER,
                gated(entity, profile, data.getActualValue(TccConfig.CAREFUL_HEART_LAUNCHER_DAMAGE_BOOST.get())),
                uuidFor(variantId, AttributeHelper.BULLET_GUNDAMAGE_LAUNCHER),
                "tcc." + variantId + ".launcher_damage",
                AttributeModifier.Operation.ADD_VALUE);

        AttributeHelper.applyModifier(entity, AttributeHelper.EXPLOSION_DAMAGE,
                gated(entity, profile, data.getActualValue(TccConfig.CAREFUL_HEART_EXPLOSION_DAMAGE_BOOST.get())),
                uuidFor(variantId, AttributeHelper.EXPLOSION_DAMAGE),
                "tcc." + variantId + ".explosion_damage",
                AttributeModifier.Operation.ADD_VALUE);

        AttributeHelper.applyModifier(entity, AttributeHelper.EXPLOSION_RADIUS,
                gated(entity, profile, data.getActualValue(TccConfig.CAREFUL_HEART_EXPLOSION_RADIUS_BOOST.get())),
                uuidFor(variantId, AttributeHelper.EXPLOSION_RADIUS),
                "tcc." + variantId + ".explosion_radius",
                AttributeModifier.Operation.ADD_VALUE);

        // 阈值型属性：不随融合等级缩放，直接取配置原值
        AttributeHelper.applyModifier(entity, AttributeHelper.EXPLOSION_ENABLED,
                gated(entity, profile, TccConfig.CAREFUL_HEART_EXPLOSION_ENABLED.get()),
                uuidFor(variantId, AttributeHelper.EXPLOSION_ENABLED),
                "tcc." + variantId + ".explosion_enabled",
                AttributeModifier.Operation.ADD_VALUE);
    }

    @Override
    protected void removeVariantModifiers(LivingEntity entity) {
        for (String variantId : this.variantIds()) {
            AttributeHelper.removeModifier(entity, AttributeHelper.BULLET_GUNDAMAGE_LAUNCHER,
                    uuidFor(variantId, AttributeHelper.BULLET_GUNDAMAGE_LAUNCHER));
            AttributeHelper.removeModifier(entity, AttributeHelper.EXPLOSION_DAMAGE,
                    uuidFor(variantId, AttributeHelper.EXPLOSION_DAMAGE));
            AttributeHelper.removeModifier(entity, AttributeHelper.EXPLOSION_RADIUS,
                    uuidFor(variantId, AttributeHelper.EXPLOSION_RADIUS));
            AttributeHelper.removeModifier(entity, AttributeHelper.EXPLOSION_ENABLED,
                    uuidFor(variantId, AttributeHelper.EXPLOSION_ENABLED));
        }
    }

    @Override
    protected void appendVariantTooltip(ItemStack stack, @Nullable Level level,
                                         List<Component> tooltip, TooltipFlag flag, VariantDefinition definition) {
        FusionData data = FusionData.from(stack);

        tooltip.add(Component.literal(""));

        tooltip.add(BaseCurioItem.formatModifierTooltip(
                        data.getActualValue(TccConfig.CAREFUL_HEART_LAUNCHER_DAMAGE_BOOST.get()) * 100, "%.0f%%",
                        Component.translatable(AttributeHelper.BULLET_GUNDAMAGE_LAUNCHER.value().getDescriptionId()))
                .withStyle(ChatFormatting.WHITE));
        tooltip.add(BaseCurioItem.formatModifierTooltip(
                        data.getActualValue(TccConfig.CAREFUL_HEART_EXPLOSION_DAMAGE_BOOST.get()) * 100, "%.0f%%",
                        Component.translatable(AttributeHelper.EXPLOSION_DAMAGE.value().getDescriptionId()))
                .withStyle(ChatFormatting.WHITE));
        tooltip.add(BaseCurioItem.formatModifierTooltip(
                        data.getActualValue(TccConfig.CAREFUL_HEART_EXPLOSION_RADIUS_BOOST.get()) * 100, "%.0f%%",
                        Component.translatable(AttributeHelper.EXPLOSION_RADIUS.value().getDescriptionId()))
                .withStyle(ChatFormatting.WHITE));

        tooltip.add(Component.literal(""));
    }
}
