package com.xlxyvergil.tcc.items.curios.tcc;

import com.xlxyvergil.tcc.config.TccConfig;
import com.xlxyvergil.tcc.items.variants.TccVariantCurioItem;
import com.xlxyvergil.tcc.util.FusionData;
import com.xlxyvergil.tcclib.effect.LaserScopeEffect;
import com.xlxyvergil.tcclib.util.LibEffectValues;
import com.xlxyvergil.tcclib.variant.VariantDefinition;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

/**
 * 宿主物品 {@code laser_scope}：合并掉 1 个变体。
 *
 * <p>变体（id / 稀有度 / 枪型限制）：</p>
 * <ul>
 *   <li>{@code laser_scope} / minecraft:uncommon / SHOTGUN</li>
 * </ul>
 *
 * <p><b>本宿主不声明任何实体属性</b>：旧实现同样是两条空实现（{@code declareModifiers} /
 * {@code removeModifiers} 都只有注释），暴击几率只在<b>爆头 Buff</b> 期间由
 * {@code tcclib:laser_scope} 效果提供（{@code LibMobEffects.LASER_SCOPE} →
 * {@link LaserScopeEffect}，每级 {@code CRIT_CHANCE} 的 {@code MULTIPLY_BASE}）。</p>
 *
 * <p>Buff 的施加时机不在本类：旧工程由 {@code event/CurioCombatEventHandler} 在爆头时施加
 * （{@code applyNonStackingBuff(player, TccMobEffects.LASER_SCOPE.get(), laserScopeDuration)}），
 * 新工程由 {@code event.CurioCombatBuffHandler#applyScopeBuffs} 承担（爆头入口
 * {@code onGunHeadshot} 与爆头击杀入口 {@code onGunKill} 共用同一段），因此本类只负责 tooltip 与配置。</p>
 *
 * <p>每级数值取 {@link LibEffectValues#value(String)}（tcclib 配置，缺省
 * {@link LaserScopeEffect#DEFAULT_VALUE_PER_LEVEL}），不再用旧工程写死的 {@code VALUE_PER_LEVEL}，
 * 因为库已把数值外置到配置，tooltip 必须与效果实际施加的数值同源。</p>
 */
public class LaserScope extends TccVariantCurioItem {

    public LaserScope(Item.Properties properties) {
        super(properties, "laser_scope");
    }

    @Override
    protected void appendVariantTooltip(ItemStack stack, @Nullable Level level,
                                        List<Component> tooltip, TooltipFlag flag, VariantDefinition definition) {
        double baseCrit = FusionData.from(stack)
                .getActualValue(LibEffectValues.value(LibEffectValues.KEY_LASER_SCOPE)) * 100;
        int duration = TccConfig.LASER_SCOPE_DURATION.get();

        tooltip.add(Component.literal(""));

        tooltip.add(Component.translatable("item.tcc.laser_scope.effect",
                        String.format("%+.0f", baseCrit), duration)
                .withStyle(ChatFormatting.AQUA));

        tooltip.add(Component.literal(""));
    }

}
