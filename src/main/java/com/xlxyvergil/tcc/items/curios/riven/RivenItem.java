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
     * 裂罅的枪械限制写在 NBT 里，所以要带物品栈查询：通用裂罅 → 全部枪械，其余 → 单一枪械类型。
     * 这样「限定」行由 CurioFusionTooltipHandler 统一插入到稀有度之后、词条之前，和普通饰品同源。
     */
    @Override
    public List<String> getWeaponTypeRestriction(ItemStack stack) {
        RivenData data = RivenData.from(stack);
        if (data == null) {
            return List.of();
        }
        return data.type() == RivenType.GENERAL
                ? GunTypeChecker.ALL_GUN_TYPES_LIST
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
