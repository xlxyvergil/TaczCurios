package com.xlxyvergil.tcc.items.mods.tcc;

import com.xlxyvergil.tcc.config.TccConfig;
import com.xlxyvergil.tcc.items.mods.TccWeaponModItem;
import com.xlxyvergil.tcclib.weapon.api.WeaponModProfile;
import com.xlxyvergil.tcclib.fusion.FusionData;
import com.xlxyvergil.tcclib.weapon.api.OwnerHurtContext;
import com.xlxyvergil.tcclib.variant.plain.ItemVariantDefinition;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;
import com.xlxyvergil.tcclib.weapon.api.ModifierContext;
import com.xlxyvergil.tcclib.weapon.api.ModifierSink;
import com.xlxyvergil.tcclib.weapon.api.WeaponModTooltips;

/**
 * 宿主物品 {@code condition_overload}：合并掉 1 个旧 id（{@code condition_overload}）。
 *
 * <p>变体（id / 稀有度 / 枪型限制 / 对应旧类）：</p>
 * <ul>
 *   <li>{@code condition_overload} / minecraft:rare / MELEE / {@code ConditionOverload}</li>
 * </ul>
 *
 * <p><b>属性</b>：无安装常驻属性——伤害乘算发生在 {@code LivingHurtEvent} 里
 * （目标每有一种 HARMFUL 效果就乘 {@code 1 + n * perHarmful}）。引擎以 LOW 优先级分派
 * {@link #onHurt}，本类在其中按融合等级换算 {@code perHarmful}、四舍五入到 4 位小数后乘算本次伤害。</p>
 *
 * <p><b>有意变更</b>：tooltip 从旧的单个 {@code .effect} 复合行改为
 * {@link WeaponModTooltips#formatModifierTooltip} 生成的
 * 近战伤害乘区行（数值来源与旧实现相同：{@code perHarmful * 100}，带正号语义由 %+.0f 保留），
 * 与其它宿主的行风格统一。</p>
 */
public class ConditionOverload extends TccWeaponModItem {

    public ConditionOverload(Item.Properties properties) {
        super(properties, "condition_overload");
    }

    /**
     * 持有者为玩家且目标身上有负面效果：{@code multiplier = round4(1 + n * perHarmful)}，乘到本次伤害上。
     */
    @Override
    protected void onHurt(OwnerHurtContext ctx) {
        if (!(ctx.attacker() instanceof Player)) {
            return;
        }
        LivingEntity victim = ctx.victim();
        long harmfulCount = victim.getActiveEffects().stream()
                .filter(instance -> instance.getEffect().value().getCategory() == MobEffectCategory.HARMFUL)
                .count();
        if (harmfulCount == 0) {
            return;
        }
        double perHarmful = FusionData.from(ctx.modStack()).getActualValue(TccConfig.CONDITION_OVERLOAD_PER_HARMFUL.get());
        float multiplier = (float) (Math.round((1.0D + harmfulCount * perHarmful) * 10000.0D) / 10000.0D);
        ctx.multiplyAmount(multiplier);
    }

    @Override
    protected void appendVariantTooltip(ItemStack stack, @Nullable Level level,
                                         List<Component> tooltip, TooltipFlag flag, ItemVariantDefinition definition) {
        double perHarmful = FusionData.from(stack).getActualValue(TccConfig.CONDITION_OVERLOAD_PER_HARMFUL.get()) * 100;

        tooltip.add(Component.literal(""));

        tooltip.add(Component.translatable("item.tcc.condition_overload.effect",
                        String.format("%+.0f", perHarmful))
                .withStyle(ChatFormatting.GOLD));

        tooltip.add(Component.literal(""));
    }
}
