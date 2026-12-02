package com.xlxyvergil.tcc;

import com.xlxyvergil.tcc.capability.CurioAdaptationCapability;
import com.xlxyvergil.tcc.capability.TccPlayerDataCapability;
import com.xlxyvergil.tcc.config.TaczCuriosConfig;
import com.xlxyvergil.tcc.event.HeavenFireSettlementHandler;
import com.xlxyvergil.tcc.loot.LootTableEventHandler;
import com.xlxyvergil.tcc.network.NetworkHandler;
import com.xlxyvergil.tcc.registries.*;
import com.xlxyvergil.tcc.creativetab.TccCreativeTab;
import com.xlxyvergil.tcc.attribute.TccAttributes;
import com.xlxyvergil.tcc.evolution.AchievementDefinitions;
import com.xlxyvergil.tcc.evolution.EvolutionRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.event.lifecycle.InterModEnqueueEvent;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.registries.RegisterEvent;
import top.theillusivec4.curios.api.SlotTypeMessage;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.InterModComms;

@Mod(TaczCurios.MODID)
public class TaczCurios
{
    public static final String MODID = "tcc";

    public TaczCurios(IEventBus modEventBus, ModContainer container) throws ClassNotFoundException
    {
        modEventBus.addListener(this::commonSetup);
        modEventBus.addListener(this::intermodStuff);

        CurioAdaptationCapability.ATTACHMENT_TYPES.register(modEventBus);
        TccPlayerDataCapability.ATTACHMENT_TYPES.register(modEventBus);

        modEventBus.addListener((RegisterEvent event) -> {
            event.register(Registries.BLOCK, TccBlocks::init);
            event.register(Registries.ITEM, TccItems::init);
            event.register(Registries.ITEM, TccBlocks::initItem);
            event.register(Registries.MENU, TccMenus::init);
        });

        modEventBus.addListener(NetworkHandler::registerPayloads);

        TccCreativeTab.CREATIVE_MODE_TABS.register(modEventBus);
        TccBlockEntities.BLOCK_ENTITIES.register(modEventBus);
        TccMobEffects.MOB_EFFECTS.register(modEventBus);
        TccAttributes.register(modEventBus);
        TccRecipeSerializers.RECIPE_SERIALIZERS.register(modEventBus);
        TccRecipeTypes.RECIPE_TYPES.register(modEventBus);
        LootTableEventHandler.LOOT_FUNCTION_TYPES.register(modEventBus);
        TccSounds.SOUND_EVENTS.register(modEventBus);

        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedInEvent event) -> {
            if (event.getEntity() instanceof ServerPlayer sp) {
                NetworkHandler.syncAllForPlayer(sp);
                NetworkHandler.syncConfig(sp);
                NetworkHandler.syncDataFiles(sp);
                NetworkHandler.syncAttributeLinks(sp);
                sendUpdateNotice(sp);
            }
        });
        
        
        NeoForge.EVENT_BUS.addListener((PlayerEvent.Clone event) -> {
            // 数据附件已由 NeoForge 按 copyOnDeath 自动继承，这里只需重新同步给客户端
            if (event.getEntity() instanceof ServerPlayer sp) {
                sp.server.execute(() ->
                    NetworkHandler.syncAllForPlayer(sp));
            }
        });
        
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerChangedDimensionEvent event) -> {
            if (event.getEntity() instanceof ServerPlayer sp) {
                
                sp.server.execute(() ->
                    NetworkHandler.syncAllForPlayer(sp));
            }
        });
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.AddReloadListenerEvent event) -> {
            event.addListener(com.xlxyvergil.tcc.items.curios.riven.RivenPoolManager.INSTANCE);
        });

        NeoForge.EVENT_BUS.register(new HeavenFireSettlementHandler());
        
        container.registerConfig(ModConfig.Type.COMMON, TaczCuriosConfig.COMMON_SPEC);

        // 配置在构造器之后才载入，依赖配置的静态数据只能在这两个事件里重建
        modEventBus.addListener((ModConfigEvent.Loading event) -> TaczCuriosConfig.onConfigChanged(event));
        modEventBus.addListener((ModConfigEvent.Reloading event) -> TaczCuriosConfig.onConfigChanged(event));

        registerClientEventsSafely();
        
    }

    
    private void commonSetup(final FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            this.loadClass(LootTableEventHandler.class);
            NeoForge.EVENT_BUS.addListener(LootTableEventHandler::onLootTableLoad);
            EvolutionRegistry.loadOnce();
            AchievementDefinitions.loadOnce();
        });
    }

    private void intermodStuff(InterModEnqueueEvent event) {
        registerCurioType("tcc_slot", 8, false, ResourceLocation.fromNamespaceAndPath(MODID, "slot/tcc_slot"));
        registerCurioType("tcc_3rd", 1, false, ResourceLocation.fromNamespaceAndPath(MODID, "slot/tcc_3rd"));
        registerCurioType("tcc_tdk", 1, false, ResourceLocation.fromNamespaceAndPath(MODID, "slot/tcc_tdk"));
        // 空白之键槽位图标直接采用该道具自身的图标（空槽时按 16x16 缩放渲染该贴图）
        registerCurioType("tcc_kb", 1, false, ResourceLocation.fromNamespaceAndPath(MODID, "item/kongbai_zhijian"));
    }

    @SuppressWarnings("removal")
    private void registerCurioType(final String identifier, final int slots, final boolean isHidden, final ResourceLocation icon) {
        final SlotTypeMessage.Builder message = new SlotTypeMessage.Builder(identifier);
        message.size(slots);
        if (isHidden) {
            message.hide();
        }
        if (icon != null) {
            message.icon(icon);
        }
        InterModComms.sendTo("curios", SlotTypeMessage.REGISTER_TYPE, () -> message.build());
    }
    
    private void registerClientEventsSafely() throws ClassNotFoundException {
        if (FMLEnvironment.dist == Dist.CLIENT) {
            Class.forName("com.xlxyvergil.tcc.client.ClientEventHandler");
            Class.forName("com.xlxyvergil.tcc.client.renderer.ZhenWoBarrierRenderer");
            Class.forName("com.xlxyvergil.tcc.client.renderer.LootrHighlightsRenderer");
            Class.forName("com.xlxyvergil.tcc.client.renderer.SpawnerHighlightsRenderer");
            // 饰品技能的按键注册（高亮 / 真我结界 / 伊甸系列，三个独立键位，默认都是 V）
            Class.forName("com.xlxyvergil.tcc.client.HighlightSkillKeys");
            Class.forName("com.xlxyvergil.tcc.client.ZhenWoBarrierKeys");
            Class.forName("com.xlxyvergil.tcc.client.EdenSeriesSkillKeys");
            // 三个键位的统一输入处理
            Class.forName("com.xlxyvergil.tcc.client.SkillInput");
        }
    }

    @SuppressWarnings("SameParameterValue")
    private void loadClass(Class<?> theClass) {
        try {
            Class.forName(theClass.getName());
        } catch (ClassNotFoundException ex) {
            throw new IllegalStateException("This can't be happening.", ex);
        }
    }

    /**
     * 玩家真正进入世界时提示一次：旧版本配置需要手动迁移。
     * 正文绿色，四个关键片段红色；文案全部来自 lang（message.tcc.update_notice*）。
     */
    private static void sendUpdateNotice(ServerPlayer player) {
        player.sendSystemMessage(Component.translatable("message.tcc.update_notice",
                        updateNoticePart("message.tcc.update_notice.from_version"),
                        updateNoticePart("message.tcc.update_notice.manual_adjust"),
                        updateNoticePart("message.tcc.update_notice.regen_config"),
                        updateNoticePart("message.tcc.update_notice.inflation"))
                .withStyle(ChatFormatting.GREEN));
    }

    private static Component updateNoticePart(String translationKey) {
        return Component.translatable(translationKey).withStyle(ChatFormatting.RED);
    }
}
