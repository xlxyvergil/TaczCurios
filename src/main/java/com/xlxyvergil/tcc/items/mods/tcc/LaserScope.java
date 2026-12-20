package com.xlxyvergil.tcc.items.mods.tcc;

import com.xlxyvergil.tcc.config.TccConfig;
import com.xlxyvergil.tcc.items.mods.TccWeaponModItem;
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
 * 宿主物品 {@code laser_scope}：合并掉 1 个变体。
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
 * {@code LASER_SCOPE}（amplifier 0，时长取配置）。</p>
 *
 * <p>每级数值取 {@link LibEffectValues#value(String)}（tcclib 配置，缺省
 * {@link LaserScopeEffect#DEFAULT_VALUE_PER_LEVEL}），不再用旧工程写死的 {@code VALUE_PER_LEVEL}，
 * 因为库已把数值外置到配置，tooltip 必须与效果实际施加的数值同源。</p>
 */
public class LaserScope extends TccWeaponModItem {

    public LaserScope(Item.Properties properties) {
        super(properties, "laser_scope");
    }

    private static final String VARIANT_LASER_SCOPE = "laser_scope";

    /** 爆头（含爆头击杀）：非叠层雷射瞄具 Buff，amplifier 固定 0。 */
    @Override
    protected void onGunHeadshot(GunHeadshotContext ctx) {
        if (!VARIANT_LASER_SCOPE.equals(ctx.profile().variantId())) {
            return;
        }
        Player player = ctx.attacker();
        int ticks = TccConfig.LASER_SCOPE_DURATION.get() * 20;
        player.addEffect(new MobEffectInstance(LibMobEffects.LASER_SCOPE.get(), ticks, 0, false, false, true));
    }

    @Override
    protected void appendVariantTooltip(ItemStack stack, @Nullable Level level,
                                        List<Component> tooltip, TooltipFlag flag, ItemVariantDefinition definition) {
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
