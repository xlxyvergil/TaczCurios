package com.xlxyvergil.tcc.items.curios.riven;

import com.xlxyvergil.tcclib.items.BaseCurioItem;
import com.xlxyvergil.tcclib.registry.LibRarities;
import com.xlxyvergil.tcclib.util.AttributeHelper;
import com.xlxyvergil.tcc.util.FusionData;
import com.xlxyvergil.tcc.util.FusionUpgradeUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeMap;

import javax.annotation.Nullable;
import java.util.Collection;
import java.util.UUID;

/** 裂罅属性施加：4 个固定的修饰符 ID。 */
public final class RivenModifiers {

    public static final UUID[] MODIFIER_IDS = {
            UUID.fromString("e75f6286-e9aa-4571-a640-34df59d18532"),
            UUID.fromString("6c8b24cc-843d-40f2-8064-1c845283d278"),
            UUID.fromString("d93ab499-b751-43be-b6e8-3b4cd6a3d25a"),
            UUID.fromString("8155d216-9129-43e9-a016-1f6bebf4aa5f")
    };

    public static final String[] MODIFIER_NAMES = {
            "tcc_riven_pos0", "tcc_riven_pos1", "tcc_riven_pos2", "tcc_riven_neg0"
    };

    private RivenModifiers() {
    }

    /**
     * 施加 4 个词条的属性修饰符（UUID 固定，与 {@link #clear} 对称）。
     *
     * <p><b>恒声明</b>：{@code allowed} 为假（没拿对应枪型）时写入中性值 {@code 0.0D}，
     * 而不是跳过 —— 声明通道收集模式下无法撤销，跳过就等于保留上一次的值。</p>
     *
     * @param allowed 枪型门禁是否满足；{@code false} 时全部写中性值
     */
    public static void apply(LivingEntity entity, net.minecraft.world.item.ItemStack stack, RivenData data,
                             boolean allowed) {
        if (entity == null || data == null) {
            return;
        }
        FusionData fusion = FusionData.from(stack);
        int written = 0;
        for (int i = 0; i < data.affixes().size() && i < MODIFIER_IDS.length; i++) {
            written = i + 1;
            RivenAffix affix = data.affixes().get(i);
            Attribute attribute = RivenAttributes.resolve(affix.attr());
            if (attribute == null) {
                continue;
            }
            double value = allowed ? actualValue(affix, fusion) : 0.0D;
            AttributeHelper.applyModifier(entity, attribute, value,
                    MODIFIER_IDS[i], MODIFIER_NAMES[i], affix.operation());
        }
        // 词条不足 4 条时（布局只有 2/3 条，或数据包把词条改少）把多出来的槽位显式摘掉：
        // 否则上一次的 3/4 号修饰符会留在实体身上，表现为「多了一条看不见的词条」。
        // 收集模式下无法撤销（{@code AttributeHelper.removeModifier} 首行直接 return），
        // 这里只在非收集写入路径生效，收集期残留由 {@link #clear} 负责。
        for (int i = written; i < MODIFIER_IDS.length; i++) {
            removeSlotEverywhere(entity, MODIFIER_IDS[i]);
        }
    }

    /** 把某个槽位的固定 UUID 从实体所有属性上摘掉（收集期跳过）。 */
    private static void removeSlotEverywhere(LivingEntity entity, UUID modifierId) {
        if (AttributeHelper.isCollecting()) {
            return;
        }
        Collection<AttributeInstance> instances = entity.getAttributes().getSyncableAttributes();
        for (AttributeInstance instance : instances) {
            instance.removeModifier(modifierId);
        }
    }

    /** 词条实际值：基础值按等级缩放。 */
    public static double actualValue(RivenAffix affix, @Nullable FusionData fusion) {
        int level = fusion == null ? 0 : fusion.level();
        return FusionUpgradeUtil.getActualValue(affix.value(), level, LibRarities.RIFT, affix.attr());
    }

    /** 格式化一条 tooltip 行。 */
    public static MutableComponent formatTooltipLine(RivenAffix affix, double shown, Component attrName) {
        boolean flat = affix.operation() == AttributeModifier.Operation.ADDITION;
        return BaseCurioItem.formatModifierTooltip(flat ? shown : shown * 100.0D,
                flat ? "%.1f" : "%.1f%%", attrName);
    }

    public static void clear(LivingEntity entity) {
        if (entity == null) {
            return;
        }
        Collection<AttributeInstance> instances = entity.getAttributes().getSyncableAttributes();
        if (instances != null && !instances.isEmpty()) {
            for (AttributeInstance instance : instances) {
                for (UUID id : MODIFIER_IDS) {
                    instance.removeModifier(id);
                }
            }
            return;
        }
        for (Attribute attribute : net.minecraftforge.registries.ForgeRegistries.ATTRIBUTES.getValues()) {
            AttributeInstance instance = entity.getAttributes().getInstance(attribute);
            if (instance == null) {
                continue;
            }
            for (UUID id : MODIFIER_IDS) {
                instance.removeModifier(id);
            }
        }
    }

    /** 实体身上是否还有裂罅修饰符。 */
    public static boolean hasAny(LivingEntity entity) {
        AttributeMap map = entity.getAttributes();
        for (AttributeInstance instance : map.getSyncableAttributes()) {
            for (UUID id : MODIFIER_IDS) {
                if (instance.getModifier(id) != null) {
                    return true;
                }
            }
        }
        return false;
    }
}
