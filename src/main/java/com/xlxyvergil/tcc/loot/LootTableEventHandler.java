package com.xlxyvergil.tcc.loot;

import com.xlxyvergil.tcc.Tcc;
import com.xlxyvergil.tcc.config.TccConfig;
import com.xlxyvergil.tcc.registries.TccItems;
import com.xlxyvergil.tcclib.registry.LibContent;
import com.xlxyvergil.tcclib.workbench.loot.SetFusionCountFunction;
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
 * TCC 内容侧的战利品注入：在下界要塞、堡垒遗迹、末地城与远古城市的战利品箱中随机添加
 * 融合容器（{@code tcclib:fusion_vessel}，公共道具由 TCCLib 注册）与未揭秘裂罅（{@code tcclib:riven_unidentified}，TCCLib 提供的公共道具），
 * 以及 TCC 的奥罗金催化剂与福马。催化剂和福马分别使用独立可配置战利品池，出现范围与融合容器一致（下界要塞/堡垒遗迹/末地城）；
 * 远古城市不追加这两个新池。战利品函数类型 {@code tcclib:set_fusion_count} 由 TCCLib 的 {@code LibContent} 注册，
 * 数值（掉落几率/区间）仍读 TCC 配置。1.21.1 下事件为 NeoForge GAME 总线的 {@link LootTableLoadEvent}。
 */
@EventBusSubscriber(modid = Tcc.MODID, bus = EventBusSubscriber.Bus.GAME)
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
            chance = TccConfig.FUSION_VESSEL_LOOT_NETHER_CHANCE.get().floatValue();
            min = TccConfig.FUSION_VESSEL_LOOT_NETHER_MIN.get();
            max = TccConfig.FUSION_VESSEL_LOOT_NETHER_MAX.get();
            nether = true;
        } else if (END_CITY_TABLE.equals(id)) {
            chance = TccConfig.FUSION_VESSEL_LOOT_END_CHANCE.get().floatValue();
            min = TccConfig.FUSION_VESSEL_LOOT_END_MIN.get();
            max = TccConfig.FUSION_VESSEL_LOOT_END_MAX.get();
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
                    .name("tcc_fusion_vessel")
                    .setRolls(UniformGenerator.between(minRoll, 1))
                    .add(LootItem.lootTableItem(LibContent.FUSION_VESSEL.get())
                            .apply(SetFusionCountFunction.builder(min, max)))
                    .build();

            event.getTable().addPool(pool);
        }

        // 奥罗金催化剂与福马：与融合容器相同的箱子范围（下界五表 + 末地城）与独立概率池，数量由各自配置决定。
        // ancientCity 时 nether=false 且 END_CITY_TABLE.equals(id)=false，不会追加这两个新池。
        if (nether || END_CITY_TABLE.equals(id)) {
            float catalystChance;
            int catalystMin;
            int catalystMax;
            float formaChance;
            int formaMin;
            int formaMax;
            if (nether) {
                catalystChance = TccConfig.OROKIN_CATALYST_LOOT_NETHER_CHANCE.get().floatValue();
                catalystMin = TccConfig.OROKIN_CATALYST_LOOT_NETHER_MIN.get();
                catalystMax = TccConfig.OROKIN_CATALYST_LOOT_NETHER_MAX.get();
                formaChance = TccConfig.FORMA_LOOT_NETHER_CHANCE.get().floatValue();
                formaMin = TccConfig.FORMA_LOOT_NETHER_MIN.get();
                formaMax = TccConfig.FORMA_LOOT_NETHER_MAX.get();
            } else {
                catalystChance = TccConfig.OROKIN_CATALYST_LOOT_END_CHANCE.get().floatValue();
                catalystMin = TccConfig.OROKIN_CATALYST_LOOT_END_MIN.get();
                catalystMax = TccConfig.OROKIN_CATALYST_LOOT_END_MAX.get();
                formaChance = TccConfig.FORMA_LOOT_END_CHANCE.get().floatValue();
                formaMin = TccConfig.FORMA_LOOT_END_MIN.get();
                formaMax = TccConfig.FORMA_LOOT_END_MAX.get();
            }
            addItemPool(event.getTable(), "tcc_orokin_catalyst", TccItems.OROKIN_CATALYST.get(),
                    catalystChance, catalystMin, catalystMax);
            addItemPool(event.getTable(), "tcc_forma", TccItems.FORMA.get(),
                    formaChance, formaMin, formaMax);
        }

        float rivenChance;
        if (ancientCity) {
            rivenChance = TccConfig.RIVEN_LOOT_ANCIENT_CITY_CHANCE.get().floatValue();
            if (TccConfig.RIVEN_LOOT_ANCIENT_CITY_IS_NETHER_RATIO.get()) {
                rivenChance = TccConfig.RIVEN_LOOT_NETHER_CHANCE.get().floatValue() * 0.8F;
            }
        } else if (nether) {
            rivenChance = TccConfig.RIVEN_LOOT_NETHER_CHANCE.get().floatValue();
        } else {
            rivenChance = TccConfig.RIVEN_LOOT_END_CHANCE.get().floatValue();
        }

        if (rivenChance > 0.0F) {
            int n = (int) Math.round(1.0 / rivenChance);
            int minRoll = 2 - n;
            LootPool rivenPool = LootPool.lootPool()
                    .name("tcc_riven_unidentified")
                    .setRolls(UniformGenerator.between(minRoll, 1))
                    .add(LootItem.lootTableItem(LibContent.RIVEN_UNIDENTIFIED.get()))
                    .build();
            event.getTable().addPool(rivenPool);
        }
    }

    /**
     * 追加一个独立稀有物品池：沿用融合容器的 {@code UniformGenerator.between(2-n,1)} 低几率模型，
     * 每次命中随机产生 {@code min..max} 个普通可堆叠物品。
     */
    private static void addItemPool(LootTable table, String name, Item item, float chance, int minCount, int maxCount) {
        if (chance <= 0.0F || minCount <= 0 || minCount > maxCount) {
            return;
        }
        int n = (int) Math.round(1.0 / chance);
        int minRoll = 2 - n;
        LootPool pool = LootPool.lootPool()
                .name(name)
                .setRolls(UniformGenerator.between(minRoll, 1))
                .add(LootItem.lootTableItem(item)
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(minCount, maxCount))))
                .build();
        table.addPool(pool);
    }
}
