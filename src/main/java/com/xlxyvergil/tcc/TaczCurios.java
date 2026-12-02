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
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.config.ModConfigEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.event.lifecycle.InterModEnqueueEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.registries.RegisterEvent;
import top.theillusivec4.curios.api.SlotTypeMessage;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.InterModComms;

@Mod(TaczCurios.MODID)
public class TaczCurios
{
    public static final String MODID = "tcc";

    public TaczCurios() throws ClassNotFoundException
    {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();

        modEventBus.addListener(this::commonSetup);
        modEventBus.addListener(this::intermodStuff);

        modEventBus.addListener((RegisterCapabilitiesEvent e) -> {
            e.register(CurioAdaptationCapability.Handler.class);
            e.register(TccPlayerDataCapability.Handler.class);
        });

        
        modEventBus.addListener((RegisterEvent event) -> {
            if (!event.getRegistryKey().equals(Registries.BLOCK)) {
                return;
            }
            TccBlocks.init(ForgeRegistries.BLOCKS);
            TccItems.init(ForgeRegistries.ITEMS);
        });

        TccMenus.MENU_TYPES.register(modEventBus);
        TccBlockEntities.init(modEventBus);
        TccCreativeTab.CREATIVE_MODE_TABS.register(modEventBus);
        TccMobEffects.MOB_EFFECTS.register(modEventBus);
        TccAttributes.register(modEventBus);
        TccRecipeSerializers.RECIPE_SERIALIZERS.register(modEventBus);
        TccRecipeTypes.RECIPE_TYPES.register(modEventBus);
        TccSounds.SOUND_EVENTS.register(modEventBus);

        
        MinecraftForge.EVENT_BUS.register(this);

        MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.AddReloadListenerEvent event) -> {
            event.addListener(com.xlxyvergil.tcc.items.curios.riven.RivenPoolManager.INSTANCE);
        });
        
        MinecraftForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedInEvent event) -> {
            if (event.getEntity() instanceof ServerPlayer sp) {
                NetworkHandler.syncAllForPlayer(sp);
                NetworkHandler.syncConfig(sp);
                NetworkHandler.syncDataFiles(sp);
                NetworkHandler.syncAttributeLinks(sp);
                sendUpdateNotice(sp);
            }
        });
        
        
        MinecraftForge.EVENT_BUS.addListener((PlayerEvent.Clone event) -> {
            Player original = event.getOriginal();
            Player entity = event.getEntity();
            original.reviveCaps();
            
            var oldHandler = original.getCapability(TccPlayerDataCapability.CAPABILITY).orElse(null);
            if (oldHandler != null) {
                entity.getCapability(TccPlayerDataCapability.CAPABILITY).ifPresent(newHandler ->
                    newHandler.copyFrom(oldHandler));
            }
            
            if (entity instanceof ServerPlayer sp) {
                sp.server.execute(() ->
                    NetworkHandler.syncAllForPlayer(sp));
            }
        });
        
        MinecraftForge.EVENT_BUS.addListener((PlayerEvent.PlayerChangedDimensionEvent event) -> {
            if (event.getEntity() instanceof ServerPlayer sp) {
                
                sp.server.execute(() ->
                    NetworkHandler.syncAllForPlayer(sp));
            }
        });
        MinecraftForge.EVENT_BUS.register(new HeavenFireSettlementHandler());
        
        TaczCuriosConfig.registerConfigs();

        // 配置在 CONSTRUCT 之后才载入，依赖配置的静态数据只能在这两个事件里重建
        modEventBus.addListener((ModConfigEvent.Loading event) -> TaczCuriosConfig.onConfigChanged(event));
        modEventBus.addListener((ModConfigEvent.Reloading event) -> TaczCuriosConfig.onConfigChanged(event));

        registerClientEventsSafely();
        
    }

    
    private void commonSetup(final FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            this.loadClass(LootTableEventHandler.class);
            MinecraftForge.EVENT_BUS.addListener(LootTableEventHandler::onLootTableLoad);
            EvolutionRegistry.loadOnce();
            AchievementDefinitions.loadOnce();
        });

        NetworkHandler.init();
    }

    private void intermodStuff(InterModEnqueueEvent event) {
        registerCurioType("tcc_slot", 8, false, new ResourceLocation(MODID, "slot/tcc_slot"));
        registerCurioType("tcc_3rd", 1, false, new ResourceLocation(MODID, "slot/tcc_3rd"));
        registerCurioType("tcc_tdk", 1, false, new ResourceLocation(MODID, "slot/tcc_tdk"));
        // 空白之键槽位图标直接采用该道具自身的图标（空槽时按 16x16 缩放渲染该贴图）
        registerCurioType("tcc_kb", 1, false, new ResourceLocation(MODID, "item/kongbai_zhijian"));
    }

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
