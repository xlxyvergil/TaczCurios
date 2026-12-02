package com.xlxyvergil.tcc.items.curios.riven;

import com.xlxyvergil.tcc.items.BaseCurioItem;
import com.xlxyvergil.tcc.util.FusionData;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

/**
 * 已解密的裂隙饰品。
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

    @Override
    public List<String> getWeaponTypeRestriction() {
        return List.of();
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
            tooltip.add(Component.translatable("tooltip.tcc.riven.broken").withStyle(ChatFormatting.DARK_GRAY));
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
