package com.xlxyvergil.tcc.items.mods.tcc;

import com.xlxyvergil.tcc.config.TccConfig;
import com.xlxyvergil.tcclib.compat.tacz.TaczWeaponModItem;
import com.xlxyvergil.tcclib.fusion.FusionData;
import com.xlxyvergil.tcclib.weapon.api.GunHeadshotContext;
import com.xlxyvergil.tcclib.effect.LaserScopeEffect;
import com.xlxyvergil.tcclib.registry.LibMobEffects;
import com.xlxyvergil.tcclib.util.LibEffectValues;
import com.xlxyvergil.tcclib.variant.plain.ItemVariantDefinition;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

/**
 * 宿主物品 {@code laser_scope}。
 *
 * <p>变体（id / 稀有度 / 枪型限制）：</p>
 * <ul>
 *   <li>{@code laser_scope} / minecraft:uncommon / SHOTGUN</li>
 * </ul>
 *
 * <p><b>本宿主不声明任何常驻属性</b>，暴击几率只在<b>爆头 Buff</b> 期间由
 * {@code tcclib:laser_scope} 效果提供（{@code LibMobEffects.LASER_SCOPE} →
 * {@link LaserScopeEffect}，每级 {@code CRIT_CHANCE} 的 {@code MULTIPLY_BASE}）。</p>
 *
 * <p>Buff 的施加时机：引擎在爆头（{@code EntityHurtByGunEvent.Post}）与爆头击杀
 * （{@code EntityKillByGunEvent}）时调用本类的 {@link #onGunHeadshot}，施加非叠层
 * {@code LASER_SCOPE}（等级按配置，时长取配置）。</p>
 *
 * <p>每级数值取 {@link LibEffectValues#value(String)}（tcclib 配置，缺省
 * {@link LaserScopeEffect#DEFAULT_VALUE_PER_LEVEL}）；数值外置到配置，tooltip 与效果实际施加的数值同源。</p>
 */
public class LaserScope extends TaczWeaponModItem {

    public LaserScope(Item.Properties properties) {
        super(properties, "laser_scope");
    }

    private static final String VARIANT_LASER_SCOPE = "laser_scope";

    /** 爆头（含爆头击杀）：非叠层雷射瞄具 Buff，等级按配置。 */
    @Override
    protected void onGunHeadshot(GunHeadshotContext ctx) {
        if (!VARIANT_LASER_SCOPE.equals(ctx.profile().variantId())) {
            return;
        }
        Player player = ctx.attacker();
        int ticks = TccConfig.LASER_SCOPE_DURATION.get() * 20;
        player.addEffect(new MobEffectInstance(LibMobEffects.LASER_SCOPE.get(), ticks,
                TccConfig.LASER_SCOPE_BUFF_LEVELS.amplifier(FusionData.from(ctx.modStack()).level()), false, false, true));
    }

    @Override
    protected void appendVariantTooltip(ItemStack stack, @Nullable Level level,
                                        List<Component> tooltip, TooltipFlag flag, ItemVariantDefinition definition) {
        double baseCrit = LibEffectValues.value(LibEffectValues.KEY_LASER_SCOPE)
                * TccConfig.LASER_SCOPE_BUFF_LEVELS.level(FusionData.from(stack).level()) * 100;
        int duration = TccConfig.LASER_SCOPE_DURATION.get();

        tooltip.add(Component.literal(""));

        tooltip.add(Component.translatable("item.tcc.laser_scope.effect",
                        String.format("%.1f", baseCrit), duration)
                .withStyle(ChatFormatting.AQUA));

        tooltip.add(Component.literal(""));
    }

}
