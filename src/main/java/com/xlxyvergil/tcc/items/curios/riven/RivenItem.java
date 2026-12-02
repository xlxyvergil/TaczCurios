package com.xlxyvergil.tcc.items.curios.riven;

import com.xlxyvergil.tcc.items.BaseCurioItem;
import com.xlxyvergil.tcc.util.FusionData;
import com.xlxyvergil.tcc.util.GunTypeChecker;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

/**
 * 已揭示的裂罅饰品。
 */
public class RivenItem extends BaseCurioItem {

    public RivenItem(Properties properties) {
        super(properties);
    }

    @Override
    protected void declareModifiers(LivingEntity entity, ItemStack stack) {
        RivenData data = RivenData.from(stack);
        if (data == null || !data.matches(entity)) {
            return;
        }
        RivenModifiers.apply(entity, stack, data);
    }

    @Override
    protected void removeModifiers(LivingEntity entity) {
        RivenModifiers.clear(entity);
    }

    /**
     * 枪械限制存在 NBT 里，所以要带物品栈查询：通用裂罅返回空列表（无限制），其余返回单一枪械类型。
     * 「限定」行由 CurioFusionTooltipHandler 统一插到稀有度之后、词条之前，与普通饰品同一路径。
     */
    @Override
    public List<String> getWeaponTypeRestriction(ItemStack stack) {
        RivenData data = RivenData.from(stack);
        if (data == null) {
            return List.of();
        }
        // 通用裂罅不限枪种，与「真我」系列一致：返回空列表，tooltip 不出现「限定」行。
        return data.type() == RivenType.GENERAL
                ? List.of()
                : List.of(data.type().id());
    }

    @Override
    public Component getName(ItemStack stack) {
        RivenData data = RivenData.from(stack);
        return data == null ? super.getName(stack) : data.displayName();
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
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
