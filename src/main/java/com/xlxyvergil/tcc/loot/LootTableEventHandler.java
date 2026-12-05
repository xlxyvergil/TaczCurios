package com.xlxyvergil.tcc.loot;

import com.xlxyvergil.tcc.Tcc;
import com.xlxyvergil.tcc.config.TccConfig;
import com.xlxyvergil.tcc.registries.TccItems;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;
import net.neoforged.neoforge.event.LootTableLoadEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.Set;

/**
 * 在下界要塞、堡垒遗迹、末地城与远古城市的战利品箱中随机添加
 * 融合容器（FusionVessel）与未揭秘裂罅（RivenUnidentified）。
 *
 * <p>本类由 {@code @EventBusSubscriber(Bus.FORGE)} 自动挂到游戏事件总线，
 * 由 {@code Tcc} 构造器把 {@link #LOOT_FUNCTIONS} 挂到 mod 事件总线。</p>
 *
 * <p>注意：1.20.1 的 {@code BuiltInRegistries} 在 mod 构造期已冻结，
 * 旧 1.12.2 版本里裸 {@code Registry.register(...)} 会在 CONSTRUCT 阶段抛
 * {@code IllegalStateException: Registry is already frozen}。这里改用 Forge 官方的
 * {@link DeferredRegister}，它在 {@code RegisterEvent}（注册表解冻窗口）里写入。</p>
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

    /** tcc 的战利品函数类型注册器，由 {@code Tcc} 构造器挂到 mod 事件总线。 */
    public static final DeferredRegister<LootItemFunctionType<?>> LOOT_FUNCTIONS =
            DeferredRegister.create(Registries.LOOT_FUNCTION_TYPE, Tcc.MODID);

    /** 自定义战利品函数类型 {@code tcc:set_fusion_count}。 */
    public static final DeferredHolder<LootItemFunctionType<?>, LootItemFunctionType<SetFusionCountFunction>> SET_FUSION_COUNT =
            LOOT_FUNCTIONS.register("set_fusion_count",
                    () -> new LootItemFunctionType<>(SetFusionCountFunction.CODEC));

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
                    .add(LootItem.lootTableItem(TccItems.FUSION_VESSEL.get())
                            .apply(SetFusionCountFunction.builder(min, max)))
                    .build();

            event.getTable().addPool(pool);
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
                    .add(LootItem.lootTableItem(TccItems.RIVEN_UNIDENTIFIED.get()))
                    .build();
            event.getTable().addPool(rivenPool);
        }
    }
}
