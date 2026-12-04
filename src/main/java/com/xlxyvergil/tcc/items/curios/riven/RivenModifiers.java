package com.xlxyvergil.tcc.items.curios.riven;

import com.xlxyvergil.tcc.items.BaseCurioItem;
import com.xlxyvergil.tcc.registries.TccItems;
import com.xlxyvergil.tcc.util.AttributeHelper;
import com.xlxyvergil.tcc.util.FusionData;
import com.xlxyvergil.tcc.util.FusionUpgradeUtil;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.item.Rarity;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;

/** 裂罅属性施加：4 个固定的修饰符 ID。 */
public final class RivenModifiers {

    public static final ResourceLocation[] MODIFIER_IDS = {
            ResourceLocation.fromNamespaceAndPath("tcc", "riven_pos0"),
            ResourceLocation.fromNamespaceAndPath("tcc", "riven_pos1"),
            ResourceLocation.fromNamespaceAndPath("tcc", "riven_pos2"),
            ResourceLocation.fromNamespaceAndPath("tcc", "riven_neg0")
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
            Holder<Attribute> attribute = RivenAttributes.resolve(affix.attr());
            if (attribute == null) {
                continue;
            }
            AttributeHelper.applyModifier(entity, attribute, actualValue(affix, fusion),
                    MODIFIER_IDS[i], affix.operation());
        }
    }

    /** 词条实际值：基础值按等级缩放。 */
    public static double actualValue(RivenAffix affix, @Nullable FusionData fusion) {
        int level = fusion == null ? 0 : fusion.level();
        return FusionUpgradeUtil.getActualValue(affix.value(), level, TccItems.RIFT, affix.attr());
    }

    /** 格式化一条 tooltip 行。 */
    public static MutableComponent formatTooltipLine(RivenAffix affix, double shown, Component attrName) {
        boolean flat = affix.operation() == AttributeModifier.Operation.ADD_VALUE;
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
                clearInstance(instance);
            }
            return;
        }
        for (Holder<Attribute> holder : BuiltInRegistries.ATTRIBUTE.holders().toList()) {
            AttributeInstance instance = entity.getAttributes().getInstance(holder);
            if (instance == null) {
                continue;
            }
            clearInstance(instance);
        }
    }

    private static void clearInstance(AttributeInstance instance) {
        for (ResourceLocation id : MODIFIER_IDS) {
            if (instance.getModifier(id) != null) {
                instance.removeModifier(id);
            }
        }
    }

    /** 实体身上是否还有裂罅修饰符。 */
    public static boolean hasAny(@Nullable LivingEntity entity) {
        if (entity == null) {
            return false;
        }
        for (AttributeInstance instance : entity.getAttributes().getSyncableAttributes()) {
            for (ResourceLocation id : MODIFIER_IDS) {
                if (instance.getModifier(id) != null) {
                    return true;
                }
            }
        }
        return false;
    }
}
