package com.xlxyvergil.xlcc.loot;

import com.xlxyvergil.xlcc.Xlcc;
import com.xlxyvergil.xlcc.config.XlccConfig;
import com.xlxyvergil.xlcc.registries.XlccItems;
import com.xlxyvergil.xlvlib.registry.LibContent;
import com.xlxyvergil.xlvlib.workbench.loot.SetFusionCountFunction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;
import net.neoforged.neoforge.event.LootTableLoadEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

import java.util.Set;

/**
 * XLCC 内容侧的战利品注入：在下界要塞、堡垒遗迹、末地城与远古城市的战利品箱中随机添加
 * 融合容器（{@code xlvlib:fusion_vessel}，公共道具由 XLVLib 注册）与未揭秘裂罅（{@code xlvlib:riven_unidentified}，XLVLib 提供的公共道具），
 * 以及 XLCC 的奥罗金催化剂与福马。催化剂和福马分别使用独立可配置战利品池，出现范围与融合容器一致（下界要塞/堡垒遗迹/末地城）；
 * 远古城市不追加这两个新池。战利品函数类型 {@code xlvlib:set_fusion_count} 由 XLVLib 的 {@code LibContent} 注册，
 * 数值（掉落几率/区间）仍读 XLCC 配置。1.21.1 下事件为 NeoForge GAME 总线的 {@link LootTableLoadEvent}。
 */
@EventBusSubscriber(modid = Xlcc.MODID, bus = EventBusSubscriber.Bus.GAME)
public class LootTableEventHandler {

    private static final Set<ResourceLocation> NETHER_TABLES = Set.of(
            ResourceLocation.parse("minecraft:chests/nether_bridge"),
            ResourceLocation.parse("minecraft:chests/bastion_treasure"),
            ResourceLocation.parse("minecraft:chests/bastion_other"),
            ResourceLocation.parse("minecraft:chests/bastion_bridge"),
            ResourceLocation.parse("minecraft:chests/bastion_hoglin_stable")
    );

    private static final ResourceLocation END_CITY_TABLE =
            ResourceLocation.parse("minecraft:chests/end_city_treasure");

    private static final ResourceLocation ANCIENT_CITY_TABLE =
            ResourceLocation.parse("minecraft:chests/ancient_city");

    @SubscribeEvent
    public static void onLootTableLoad(LootTableLoadEvent event) {
        ResourceLocation id = event.getName();
        if (id == null) return;

        float chance;
        int min, max;
        boolean nether;
        boolean ancientCity = ANCIENT_CITY_TABLE.equals(id);

        if (NETHER_TABLES.contains(id)) {
            chance = XlccConfig.FUSION_VESSEL_LOOT_NETHER_CHANCE.get().floatValue();
            min = XlccConfig.FUSION_VESSEL_LOOT_NETHER_MIN.get();
            max = XlccConfig.FUSION_VESSEL_LOOT_NETHER_MAX.get();
            nether = true;
        } else if (END_CITY_TABLE.equals(id)) {
            chance = XlccConfig.FUSION_VESSEL_LOOT_END_CHANCE.get().floatValue();
            min = XlccConfig.FUSION_VESSEL_LOOT_END_MIN.get();
            max = XlccConfig.FUSION_VESSEL_LOOT_END_MAX.get();
            nether = false;
        } else if (ancientCity) {
            chance = 0.0F;
            min = 0;
            max = 0;
            nether = false;
        } else {
            return;
        }

        if (chance > 0 && min <= max) {
            // 将几率转换为负数滚动范围：UniformGenerator.between(minRoll, 1)
            // 只有 roll >= 1 时才生成物品，概率 = 1 / (1 - minRoll + 1) = 1 / (2 - minRoll)
            // 已知 chance = 1/N → minRoll = 2 - N
            int n = (int) Math.round(1.0 / chance);
            int minRoll = 2 - n;

            LootPool pool = LootPool.lootPool()
                    .name("xlcc_fusion_vessel")
                    .setRolls(UniformGenerator.between(minRoll, 1))
                    .add(LootItem.lootTableItem(LibContent.FUSION_VESSEL.get())
                            .apply(SetFusionCountFunction.builder(min, max)))
                    .build();

            event.getTable().addPool(pool);
        }

        float rivenChance;
        if (ancientCity) {
            rivenChance = XlccConfig.RIVEN_LOOT_ANCIENT_CITY_CHANCE.get().floatValue();
            if (XlccConfig.RIVEN_LOOT_ANCIENT_CITY_IS_NETHER_RATIO.get()) {
                rivenChance = XlccConfig.RIVEN_LOOT_NETHER_CHANCE.get().floatValue() * 0.8F;
            }
        } else if (nether) {
            rivenChance = XlccConfig.RIVEN_LOOT_NETHER_CHANCE.get().floatValue();
        } else {
            rivenChance = XlccConfig.RIVEN_LOOT_END_CHANCE.get().floatValue();
        }

        if (rivenChance > 0.0F) {
            int n = (int) Math.round(1.0 / rivenChance);
            int minRoll = 2 - n;
            LootPool rivenPool = LootPool.lootPool()
                    .name("xlcc_riven_unidentified")
                    .setRolls(UniformGenerator.between(minRoll, 1))
                    .add(LootItem.lootTableItem(LibContent.RIVEN_UNIDENTIFIED.get()))
                    .build();
            event.getTable().addPool(rivenPool);
        }
    }

}
