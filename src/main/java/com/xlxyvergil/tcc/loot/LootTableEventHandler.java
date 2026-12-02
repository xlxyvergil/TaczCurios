package com.xlxyvergil.tcc.loot;

import com.xlxyvergil.tcc.TaczCurios;
import com.xlxyvergil.tcc.config.TaczCuriosConfig;
import com.xlxyvergil.tcc.registries.TccItems;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;
import net.neoforged.neoforge.event.LootTableLoadEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.bus.api.SubscribeEvent;

import java.util.Set;

/** 在下界要塞、堡垒遗迹、末地城与远古城市战利品箱中添加融合容器与未揭秘裂隙。 */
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

    /**
     * 自定义战利品函数类型。注册表在 RegisterEvent 后冻结，因此必须交由 DeferredRegister。
     */
    public static final DeferredRegister<LootItemFunctionType<?>> LOOT_FUNCTION_TYPES =
            DeferredRegister.create(BuiltInRegistries.LOOT_FUNCTION_TYPE, TaczCurios.MODID);

    public static final DeferredHolder<LootItemFunctionType<?>, LootItemFunctionType<SetFusionCountFunction>> SET_FUSION_COUNT =
            LOOT_FUNCTION_TYPES.register("set_fusion_count", () -> new LootItemFunctionType<>(SetFusionCountFunction.CODEC));

    @SubscribeEvent
    public static void onLootTableLoad(LootTableLoadEvent event) {
        ResourceLocation id = event.getName();
        if (id == null) return;

        float vesselChance = 0.0F;
        int min = 0;
        int max = 0;
        float rivenChance;

        if (NETHER_TABLES.contains(id)) {
            vesselChance = TaczCuriosConfig.COMMON.fusionVesselNetherChance.get().floatValue();
            min = TaczCuriosConfig.COMMON.fusionVesselNetherMin.get();
            max = TaczCuriosConfig.COMMON.fusionVesselNetherMax.get();
            rivenChance = TaczCuriosConfig.COMMON.rivenNetherChance.get().floatValue();
        } else if (END_CITY_TABLE.equals(id)) {
            vesselChance = TaczCuriosConfig.COMMON.fusionVesselEndChance.get().floatValue();
            min = TaczCuriosConfig.COMMON.fusionVesselEndMin.get();
            max = TaczCuriosConfig.COMMON.fusionVesselEndMax.get();
            rivenChance = TaczCuriosConfig.COMMON.rivenEndChance.get().floatValue();
        } else if (ANCIENT_CITY_TABLE.equals(id)) {
            rivenChance = TaczCuriosConfig.COMMON.rivenAncientCityChance.get().floatValue();
            if (TaczCuriosConfig.COMMON.rivenAncientCityIsNetherRatio.get()) {
                rivenChance *= 0.8F;
            }
        } else {
            return;
        }

        if (vesselChance > 0 && min <= max) {
            // 将几率转换为负数滚动范围：UniformGenerator.between(minRoll, 1)
            // 只有 roll >= 1 时才生成物品，概率 = 1 / (1 - minRoll + 1) = 1 / (2 - minRoll)
            int n = (int) Math.round(1.0 / vesselChance);
            int minRoll = 2 - n;

            LootPool vesselPool = LootPool.lootPool()
                    .name("tcc_fusion_vessel")
                    .setRolls(UniformGenerator.between(minRoll, 1))
                    .add(LootItem.lootTableItem(TccItems.FUSION_VESSEL)
                            .apply(SetFusionCountFunction.builder(min, max)))
                    .build();

            event.getTable().addPool(vesselPool);
        }

        if (rivenChance > 0) {
            int n = (int) Math.round(1.0 / rivenChance);
            int minRoll = 2 - n;

            LootPool rivenPool = LootPool.lootPool()
                    .name("tcc_riven")
                    .setRolls(UniformGenerator.between(minRoll, 1))
                    .add(LootItem.lootTableItem(TccItems.RIVEN_UNIDENTIFIED))
                    .build();

            event.getTable().addPool(rivenPool);
        }
    }
}
