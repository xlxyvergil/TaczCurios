package com.xlxyvergil.tcc.items.curios.riven;

import com.xlxyvergil.tcc.items.BaseCurioItem;
import com.xlxyvergil.tcc.registries.TccItems;
import com.xlxyvergil.tcc.util.AttributeHelper;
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

/**
 * 裂罅属性施加：4 个与属性解耦的固定 UUID。
 */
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

    public static void apply(LivingEntity entity, net.minecraft.world.item.ItemStack stack, RivenData data) {
        if (entity == null || data == null) {
            return;
        }
        FusionData fusion = FusionData.from(stack);
        for (int i = 0; i < data.affixes().size() && i < MODIFIER_IDS.length; i++) {
            RivenAffix affix = data.affixes().get(i);
            Attribute attribute = RivenAttributes.resolve(affix.attr());
            if (attribute == null) {
                continue;
            }
            AttributeHelper.applyModifier(entity, attribute, actualValue(affix, fusion),
                    MODIFIER_IDS[i], MODIFIER_NAMES[i], affix.operation());
        }
    }

    /**
     * 词条实际值：走带属性注册名的 {@link FusionUpgradeUtil#getActualValue(double, int, Rarity, String)}。
     * NBT / 数据包里存的是「0 级基础值」，等级缩放（× (等级 + 1)，Lv.0 为 1 倍）只发生在施加 / 显示时。
     * 裂罅固定为 RIFT 稀有度（maxLevel = 12）；level_scale_blacklist 中的开关 / 阈值属性保持基础值。
     */
    public static double actualValue(RivenAffix affix, @Nullable FusionData fusion) {
        int level = fusion == null ? 0 : fusion.level();
        return FusionUpgradeUtil.getActualValue(affix.value(), level, TccItems.RIFT, affix.attr());
    }

    /**
     * 词条 tooltip 行：数值在前、属性名在后，走 {@link BaseCurioItem#formatModifierTooltip}，
     * 与其它饰品的手写属性行同一套翻译键，形如 {@code -14.2% 后坐力}。
     */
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
        // 退化路径：遍历属性注册表，实例不存在则跳过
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

    /** 供外部确认实体身上是否还有裂罅修饰符。 */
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
