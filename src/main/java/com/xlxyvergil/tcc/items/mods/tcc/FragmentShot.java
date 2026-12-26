package com.xlxyvergil.tcc.items.mods.tcc;

import com.xlxyvergil.tcc.config.TccConfig;
import com.xlxyvergil.tcclib.compat.tacz.TaczWeaponModItem;
import com.xlxyvergil.tcclib.weapon.api.WeaponModProfile;
import com.xlxyvergil.tcclib.fusion.FusionData;
import com.xlxyvergil.tcclib.weapon.api.GunKillContext;
import com.xlxyvergil.tcclib.registry.LibMobEffects;
import com.xlxyvergil.tcclib.util.LibEffectValues;
import com.xlxyvergil.tcclib.variant.plain.ItemVariantDefinition;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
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

/**
 * 宿主物品 {@code fragment_shot}。
 *
 * <p>变体（id / 稀有度 / 枪型限制）：</p>
 * <ul>
 *   <li>{@code fragment_shot} / minecraft:common / SHOTGUN</li>
 * </ul>
 *
 * <p><b>属性</b>：无安装常驻属性；效果是「击杀后获得非叠加 Buff」：
 * 任意枪械击杀（{@code EntityKillByGunEvent}）时引擎调用本类的 {@link #onGunKill}，
 * 施加 {@code LibMobEffects.FRAGMENT_SHOT}（非叠层，等级按配置，时长取
 * {@code TccConfig.FRAGMENT_SHOT_DURATION}），该 Buff 自身按层数给霰弹枪暴击伤害（{@code MULTIPLY_BASE}）。</p>
 *
 * <p>每级暴击伤害由 TCCLib 配置决定；TCC 只决定施加的 Buff 等级。</p>
 */
public class FragmentShot extends TaczWeaponModItem {

    public FragmentShot(Item.Properties properties) {
        super(properties, "fragment_shot");
    }

    private static final String VARIANT_FRAGMENT_SHOT = "fragment_shot";

    /** 任意枪械击杀：非叠层破片射击 Buff。 */
    @Override
    protected void onGunKill(GunKillContext ctx) {
        if (!VARIANT_FRAGMENT_SHOT.equals(ctx.profile().variantId())) {
            return;
        }
        applyNonStackingBuff(ctx.attacker(), LibMobEffects.FRAGMENT_SHOT, TccConfig.FRAGMENT_SHOT_DURATION.get(),
                TccConfig.FRAGMENT_SHOT_BUFF_LEVELS.amplifier(FusionData.from(ctx.modStack()).level()));
    }

    /** 非叠层 Buff：等级按配置，时长刷新（ambient=false, visible=false, showIcon=true）。 */
    private static void applyNonStackingBuff(Player player, Holder<MobEffect> effect, int durationSeconds, int amplifier) {
        player.addEffect(new MobEffectInstance(effect, durationSeconds * 20, amplifier, false, false, true));
    }

    @Override
    protected void appendVariantTooltip(ItemStack stack, @Nullable Level level,
                                        List<Component> tooltip, TooltipFlag flag, ItemVariantDefinition definition) {
        double baseCritDamage = LibEffectValues.value(LibEffectValues.KEY_FRAGMENT_SHOT)
                * TccConfig.FRAGMENT_SHOT_BUFF_LEVELS.level(FusionData.from(stack).level()) * 100;
        int duration = TccConfig.FRAGMENT_SHOT_DURATION.get();

        tooltip.add(Component.literal(""));

        tooltip.add(Component.translatable("item.tcc.fragment_shot.effect",
                        String.format("%.1f", baseCritDamage), duration)
                .withStyle(ChatFormatting.BLUE));

        tooltip.add(Component.literal(""));
    }

}
