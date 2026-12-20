package com.xlxyvergil.tcc.items.mods.tcc;

import com.xlxyvergil.tcc.config.TccConfig;
import com.xlxyvergil.tcc.items.mods.TccWeaponModItem;
import com.xlxyvergil.tcclib.weapon.api.WeaponModProfile;
import com.xlxyvergil.tcclib.fusion.FusionData;
import com.xlxyvergil.tcclib.weapon.api.GunKillContext;
import com.xlxyvergil.tcclib.registry.LibMobEffects;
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
 * 宿主物品 {@code fragment_shot}：合并掉 1 个旧 id（{@code fragment_shot}）。
 *
 * <p>变体（id / 稀有度 / 枪型限制 / 对应旧类）：</p>
 * <ul>
 *   <li>{@code fragment_shot} / minecraft:common / SHOTGUN / {@code FragmentShot}</li>
 * </ul>
 *
 * <p><b>属性</b>：无安装常驻属性；效果是「击杀后获得非叠加 Buff」：
 * 任意枪械击杀（{@code EntityKillByGunEvent}）时引擎调用本类的 {@link #onGunKill}，
 * 施加 {@code LibMobEffects.FRAGMENT_SHOT}（非叠层，amplifier 0，时长取
 * {@code TccConfig.FRAGMENT_SHOT_DURATION}），该 Buff 自身按层数给霰弹枪暴击伤害（{@code MULTIPLY_BASE}）。</p>
 *
 * <p><b>数值来源</b>：效果由 {@code tcclib} 提供——{@code registry/LibMobEffects.java:64} 的
 * {@code LibMobEffects.FRAGMENT_SHOT}（效果类 {@code effect/FragmentShotEffect.java}），
 * 每级数值由 {@code util/LibEffectValues.java:41} 的 {@code KEY_FRAGMENT_SHOT} 承载（默认 0.11）。
 * 本类的 {@link #CRIT_DAMAGE_PER_STACK} 是该默认值的镜像常量，只用于 tooltip 的融合前基础值；
 * 改数值需同步库侧默认值（{@code config/LibConfig.java:101} 的
 * {@code defineEffectValue(builder, "fragment_shot", 0.11D)} 与
 * {@code util/LibEffectValues.java:102}），否则 tooltip 与实际施加的数值会漂移。</p>
 */
public class FragmentShot extends TccWeaponModItem {

    /** 镜像 {@code tcclib} 的 {@code KEY_FRAGMENT_SHOT} 默认值：每层霰弹枪暴击伤害加成（tooltip 基础值）。 */
    private static final double CRIT_DAMAGE_PER_STACK = 0.11D;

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
        applyNonStackingBuff(ctx.attacker(), LibMobEffects.FRAGMENT_SHOT, TccConfig.FRAGMENT_SHOT_DURATION.get());
    }

    /** 非叠层 Buff：amplifier 固定 0，时长刷新（ambient=false, visible=false, showIcon=true）。 */
    private static void applyNonStackingBuff(Player player, Holder<MobEffect> effect, int durationSeconds) {
        player.addEffect(new MobEffectInstance(effect, durationSeconds * 20, 0, false, false, true));
    }

    @Override
    protected void appendVariantTooltip(ItemStack stack, @Nullable Level level,
                                        List<Component> tooltip, TooltipFlag flag, ItemVariantDefinition definition) {
        double baseCritDamage = FusionData.from(stack).getActualValue(CRIT_DAMAGE_PER_STACK) * 100;
        int duration = TccConfig.FRAGMENT_SHOT_DURATION.get();

        tooltip.add(Component.literal(""));

        tooltip.add(Component.translatable("item.tcc.fragment_shot.effect",
                        String.format("%+.0f", baseCritDamage), duration)
                .withStyle(ChatFormatting.BLUE));

        tooltip.add(Component.literal(""));
    }

}
