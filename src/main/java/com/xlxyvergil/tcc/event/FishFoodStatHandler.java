package com.xlxyvergil.tcc.event;

import com.xlxyvergil.tcc.TaczCurios;
import com.xlxyvergil.tcc.config.TaczCuriosConfig;
import com.xlxyvergil.tcc.evolution.AchievementConditionMatcher;
import com.xlxyvergil.tcc.evolution.AchievementDefinitions;
import com.xlxyvergil.tcc.evolution.RuleAdvancementMapping;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 鱼类食用次数统计。
 * <p>判定顺序：先查 {@code fish_food_tags} 的物品标签，再查 {@code fish_food_items} 的物品列表，
 * 任意一边命中即算鱼类食物。</p>
 */
@Mod.EventBusSubscriber(modid = TaczCurios.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class FishFoodStatHandler {

    /**
     * 只缓存解析出来的 TagKey，绝不缓存「标签 -> 物品集合」的解析结果：
     * 标签属于服务端数据包内容，{@code /reload} 之后会变，缓存解析结果会让判定在重载后失效。
     */
    private static final Map<String, TagKey<Item>> TAG_KEYS = new ConcurrentHashMap<>();

    private FishFoodStatHandler() {
    }

    @SubscribeEvent
    public static void onItemUseFinish(LivingEntityUseItemEvent.Finish event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        ItemStack stack = event.getItem();
        if (stack.isEmpty()) {
            return;
        }
        if (!isFishFood(stack)) {
            return;
        }

        for (AchievementDefinitions.AchievementDef def : AchievementDefinitions.getByTrigger(AchievementDefinitions.TRIGGER_FISH_FOOD_EATEN)) {
            if (!def.isEnabled()) continue;
            if (RuleAdvancementMapping.isAdvancementDone(player, def.id())) continue;
            if (!RuleAdvancementMapping.arePrerequisitesMet(player, def)) continue;
            if (!AchievementConditionMatcher.matchesStatBiomeConditions(player, def)) continue;

            RuleAdvancementMapping.awardSteps(player, def.id(), def.targetCount(), 1);
        }
    }

    private static boolean isFishFood(ItemStack stack) {
        for (String tagId : TaczCuriosConfig.COMMON.fishFoodTags.get()) {
            TagKey<Item> tag = tagKey(tagId);
            if (tag != null && stack.is(tag)) {
                return true;
            }
        }
        ResourceLocation key = ForgeRegistries.ITEMS.getKey(stack.getItem());
        if (key == null) {
            return false;
        }
        return TaczCuriosConfig.COMMON.fishFoodItems.get().contains(key.toString());
    }

    /** 解析并缓存 TagKey；非法 id 返回 null（当次不匹配）。 */
    private static TagKey<Item> tagKey(String tagId) {
        return TAG_KEYS.computeIfAbsent(tagId, id -> {
            ResourceLocation parsed = ResourceLocation.tryParse(id);
            return parsed == null ? null : TagKey.create(Registries.ITEM, parsed);
        });
    }
}
