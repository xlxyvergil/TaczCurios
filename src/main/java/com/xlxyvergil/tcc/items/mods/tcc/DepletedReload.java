package com.xlxyvergil.tcc.items.mods.tcc;

import com.xlxyvergil.tcc.config.TccConfig;
import com.xlxyvergil.tcc.items.mods.TccWeaponModItem;
import com.xlxyvergil.tcclib.weapon.api.WeaponModProfile;
import com.xlxyvergil.tcclib.fusion.FusionData;
import com.xlxyvergil.tcclib.weapon.api.WeaponModTooltips;
import com.xlxyvergil.tcclib.util.AttributeHelper;
import com.xlxyvergil.tcclib.variant.plain.ItemVariantDefinition;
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
import com.xlxyvergil.tcclib.weapon.api.ModifierContext;
import com.xlxyvergil.tcclib.weapon.api.ModifierSink;

/**
 * 宿主物品 {@code depleted_reload}：合并掉 1 个旧 id（{@code depleted_reload}）。
 *
 * <p>变体（id / 稀有度 / 枪型限制 / 对应旧类）：</p>
 * <ul>
 *   <li>{@code depleted_reload} / minecraft:rare / SNIPER / {@code DepletedReload}</li>
 * </ul>
 *
 * <p><b>属性</b>：{@code MAGAZINE_CAPACITY}（容量惩罚，负值）与 {@code RELOAD_TIME}
 * （装填时间加成，负值 = 更快）均为 <b>{@code ADDITION}</b>，随融合等级缩放。</p>
 *
 * <p><b>说明</b>：属性以原生物品属性修饰符输出（由 {@code WeaponModAttributeHandler}
 * 在主手事件中追加）；武器类型/枪型准入在安装时校验，属性只在武器位于主手时生效。</p>
 */
public class DepletedReload extends TccWeaponModItem {

    public DepletedReload(Item.Properties properties) {
        super(properties, "depleted_reload");
    }

    @Override
    protected void collectModifiers(ItemStack stack, ItemVariantDefinition definition, WeaponModProfile profile,
                                    ModifierContext ctx, ModifierSink sink) {
        String variantId = profile.variantId();
        FusionData data = FusionData.from(stack);

        sink.add(AttributeHelper.MAGAZINE_CAPACITY, AttributeModifier.Operation.ADD_VALUE, data.getActualValue(TccConfig.DEPLETED_RELOAD_MAGAZINE_CAPACITY_PENALTY.get()), "magazine_capacity");

        sink.add(AttributeHelper.RELOAD_TIME, AttributeModifier.Operation.ADD_VALUE, data.getActualValue(TccConfig.DEPLETED_RELOAD_RELOAD_SPEED_BOOST.get()), "reload");
    }

    @Override
    protected void appendVariantTooltip(ItemStack stack, @Nullable Level level,
                                         List<Component> tooltip, TooltipFlag flag, ItemVariantDefinition definition) {
        FusionData data = FusionData.from(stack);

        // 旧实现第一行取绝对值展示：容量惩罚本身是负数，绝对值才是玩家看到的「减少 X%」
        double magazinePenalty =
                Math.abs(data.getActualValue(TccConfig.DEPLETED_RELOAD_MAGAZINE_CAPACITY_PENALTY.get()) * 100);

        tooltip.add(Component.literal(""));

        tooltip.add(WeaponModTooltips.formatModifierTooltip(magazinePenalty, "%.0f%%",
                        Component.translatable(AttributeHelper.MAGAZINE_CAPACITY.value().getDescriptionId()))
                .withStyle(ChatFormatting.GOLD));
        tooltip.add(WeaponModTooltips.formatModifierTooltip(
                        data.getActualValue(TccConfig.DEPLETED_RELOAD_RELOAD_SPEED_BOOST.get()) * 100, "%.0f%%",
                        Component.translatable(AttributeHelper.RELOAD_TIME.value().getDescriptionId()))
                .withStyle(ChatFormatting.GOLD));

        tooltip.add(Component.literal(""));
    }
}
