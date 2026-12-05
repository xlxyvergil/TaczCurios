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
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

/**
 * 宿主物品 {@code rifling}：合并掉 2 个变体（rifling / merged_rifling）。
 *
 * <p>变体（id / 稀有度 / 枪型限制）：</p>
 * <ul>
 *   <li>{@code rifling} / minecraft:uncommon / FIVE —— 5 条伤害线 {@code ADDITION}</li>
 *   <li>{@code merged_rifling} / minecraft:epic / FIVE —— 5 条伤害线 + 持枪移动速度 {@code ADDITION}</li>
 * </ul>
 *
 * <p><b>属性</b>：{@code BULLET_GUNDAMAGE_*} 五条线（步枪 / 狙击枪 / 冲锋枪 / 机枪 / 重型武器）
 * 与 {@code MOVE_SPEED}。枪型守卫由父类负责，本类只做声明、移除与 tooltip。</p>
 */
public class Rifling extends TccVariantCurioItem {

    public Rifling(Item.Properties properties) {
        super(properties, "rifling", "merged_rifling");
    }

    private static boolean merged(String variantId) {
        return "merged_rifling".equals(variantId);
    }

    /** 五条伤害线的属性，顺序固定：步枪 / 狙击枪 / 冲锋枪 / 机枪 / 重型武器。 */
    private static List<net.minecraft.core.Holder<Attribute>> damageAttributes() {
        return List.of(
                AttributeHelper.BULLET_GUNDAMAGE_RIFLE,
                AttributeHelper.BULLET_GUNDAMAGE_SNIPER,
                AttributeHelper.BULLET_GUNDAMAGE_SMG,
                AttributeHelper.BULLET_GUNDAMAGE_LMG,
                AttributeHelper.BULLET_GUNDAMAGE_LAUNCHER);
    }

    /** 五条伤害线对应的名字路径，与属性顺序一一对应。 */
    private static List<String> damageNamePaths() {
        return List.of("rifle_damage", "sniper_damage", "smg_damage", "lmg_damage", "launcher_damage");
    }

    /** 该变体的伤害加成基础值（0 级）。 */
    private static double damageBoost(String variantId) {
        return merged(variantId)
                ? TccConfig.MERGED_RIFLING_DAMAGE_BOOST.get()
                : TccConfig.RIFLING_DAMAGE_BOOST.get();
    }

    @Override
    protected void declareProfileModifiers(LivingEntity entity, ItemStack stack,
                                           VariantDefinition definition, TccVariantProfile profile) {
        String variantId = profile.variantId();
        double damage = FusionData.from(stack).getActualValue(damageBoost(variantId));

        List<net.minecraft.core.Holder<Attribute>> attributes = damageAttributes();
        List<String> namePaths = damageNamePaths();
        for (int i = 0; i < attributes.size(); i++) {
            net.minecraft.core.Holder<Attribute> attribute = attributes.get(i);
            // 枪型不满足时由 gated(...) 恒声明中性值 0.0（收集模式无法撤销，「不声明」会保留旧值）
            AttributeHelper.applyModifier(entity, attribute, gated(entity, profile, damage),
                    uuidFor(variantId, attribute),
                    "tcc." + variantId + "." + namePaths.get(i),
                    AttributeModifier.Operation.ADD_VALUE);
        }

        if (merged(variantId)) {
            double speed = FusionData.from(stack).getActualValue(TccConfig.MERGED_RIFLING_MOVEMENT_SPEED_BOOST.get());
            AttributeHelper.applyModifier(entity, AttributeHelper.MOVE_SPEED,
                    gated(entity, profile, speed),
                    uuidFor(variantId, AttributeHelper.MOVE_SPEED),
                    "tcc." + variantId + ".movement_speed",
                    AttributeModifier.Operation.ADD_VALUE);
        }
    }

    @Override
    protected void removeVariantModifiers(LivingEntity entity) {
        for (String variantId : this.variantIds()) {
            for (net.minecraft.core.Holder<Attribute> attribute : damageAttributes()) {
                AttributeHelper.removeModifier(entity, attribute, uuidFor(variantId, attribute));
            }
            AttributeHelper.removeModifier(entity, AttributeHelper.MOVE_SPEED,
                    uuidFor(variantId, AttributeHelper.MOVE_SPEED));
        }
    }

    @Override
    protected void appendVariantTooltip(ItemStack stack, @Nullable Level level,
                                        List<Component> tooltip, TooltipFlag flag, VariantDefinition definition) {
        String variantId = definition.id().getPath();
        boolean isMerged = merged(variantId);
        FusionData data = FusionData.from(stack);
        ChatFormatting color = isMerged ? ChatFormatting.WHITE : ChatFormatting.AQUA;

        tooltip.add(Component.literal(""));

        double damage = data.getActualValue(damageBoost(variantId)) * 100;
        for (net.minecraft.core.Holder<Attribute> attribute : damageAttributes()) {
            tooltip.add(BaseCurioItem.formatModifierTooltip(damage, "%.0f%%",
                            Component.translatable(attribute.value().getDescriptionId()))
                    .withStyle(color));
        }

        if (isMerged) {
            double speed = data.getActualValue(TccConfig.MERGED_RIFLING_MOVEMENT_SPEED_BOOST.get()) * 100;
            tooltip.add(BaseCurioItem.formatModifierTooltip(speed, "%.0f%%",
                            Component.translatable(AttributeHelper.MOVE_SPEED.value().getDescriptionId()))
                    .withStyle(color));
        }

        tooltip.add(Component.translatable("item.tcc." + variantId + ".note").withStyle(ChatFormatting.GRAY));

        tooltip.add(Component.literal(""));
    }
}
