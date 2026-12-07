package com.xlxyvergil.tcc.items.curios.riven;

import com.xlxyvergil.tcclib.variant.VariantDefinition;
import com.xlxyvergil.tcclib.variant.VariantNbt;
import com.xlxyvergil.tcc.items.variants.TccVariantCurioItem;
import com.xlxyvergil.tcc.items.variants.TccVariantProfile;
import com.xlxyvergil.tcc.util.FusionData;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

/**
 * 已揭示的裂罅饰品（变体宿主）。
 *
 * <p>并入变体体系后，<b>类型只由 {@code tcc_variant} 表达</b>：
 * {@code tcc:riven_pistol} … {@code tcc:riven_general} 共 8 个变体，与
 * {@code data/tcc/curio_variants/riven_*.json} 一一对应。词条（affix / rolls / lock）仍走
 * {@link RivenData} 写在同一个根 tag 上，两者互不覆盖（都用 {@code ItemNbtHelper.updateTag} 合并写）。</p>
 *
 * <p>没有变体定义的栈（旧存档、裸 {@code /give}、数据包缺失）一律按无效裂罅处理：
 * 父类 {@code canEquip} 直接拒绝、名字走红字 / 变体译名，不做任何兜底。</p>
 */
public class RivenItem extends TccVariantCurioItem {

    /** 8 个裂罅变体 id，顺序与 {@link RivenType} 声明顺序一致。 */
    private static final String[] RIVEN_VARIANTS = {
            "riven_pistol",
            "riven_rifle",
            "riven_shotgun",
            "riven_sniper",
            "riven_smg",
            "riven_mg",
            "riven_rpg",
            "riven_general"
    };

    public RivenItem(Item.Properties properties) {
        super(properties, RIVEN_VARIANTS);
    }

    /**
     * 属性声明：走父类唯一入口 {@code declareProfileModifiers}（不再覆写 {@code declareModifiers}）。
     *
     * <p>父类契约要求<b>恒声明</b>：枪型不满足时由 {@link RivenModifiers#apply} 写中性值 {@code 0.0D}，
     * 不在这里早退 —— 早退等于保留上一把枪的残值。4 个固定 UUID 与 apply 一一对称。</p>
     */
    @Override
    protected void declareProfileModifiers(LivingEntity entity, ItemStack stack,
                                           VariantDefinition definition, TccVariantProfile profile) {
        RivenData data = RivenData.from(stack);
        if (data == null) {
            // 变体合法但词条缺失（例如创造页样品）：没有可声明的值，也就没有历史残值要清。
            return;
        }
        RivenModifiers.apply(entity, stack, data, data.matches(entity));
    }

    /** 卸下：摘掉 4 个固定 UUID（与 apply 对称，父类的 removeModifiers 转调本方法）。 */
    @Override
    protected void removeVariantModifiers(LivingEntity entity) {
        RivenModifiers.clear(entity);
    }

    /**
     * 按变体 id 返回该类型的枪型列表；通用裂罅返回空表（不设限），与旧版语义一致。
     *
     * <p>只读变体 id，不要求词条数据齐全 —— 创造页样品、{@code /give} 的栈也能拿到正确限制。</p>
     */
    @Override
    public List<String> getWeaponTypeRestriction(ItemStack stack) {
        VariantNbt variant = VariantNbt.read(stack);
        if (variant == null) {
            return List.of();
        }
        RivenType type = RivenData.typeOfVariant(variant.variantId());
        if (type == null || type == RivenType.GENERAL) {
            return List.of();
        }
        return List.of(type.id());
    }

    /** 动态名：词条数据齐全时用「类型名 + 裂罅」的旧写法，否则退回变体译名。 */
    @Override
    public Component getName(ItemStack stack) {
        RivenData data = RivenData.from(stack);
        return data == null ? super.getName(stack) : data.displayName();
    }

    /**
     * 词条 / rolls 行；blank 与「变体无效」提示由父类负责。
     *
     * <p>词条行由这里自己画：{@code BaseCurioItem#getAttributesTooltip} 把 Curios 官方属性段
     * 整段关掉了（官方段位置不可控、会按「当前是否生效」整段消失），所以属性只在这条路径出现一次。</p>
     */
    @Override
    protected void appendVariantTooltip(ItemStack stack, @Nullable Level level,
                                        List<Component> tooltip, TooltipFlag flag, VariantDefinition definition) {
        RivenData data = RivenData.from(stack);
        if (data == null) {
            return;
        }
        FusionData fusion = FusionData.from(stack);
        tooltip.addAll(data.tooltipLines(fusion));
        if (fusion != null) {
            tooltip.add(Component.translatable("tooltip.tcc.riven.rolls", data.rolls())
                    .withStyle(ChatFormatting.DARK_GRAY));
        }
    }
}
