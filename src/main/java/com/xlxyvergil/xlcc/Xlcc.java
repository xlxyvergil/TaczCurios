package com.xlxyvergil.xlcc;

import com.xlxyvergil.xlcc.config.XlccConfig;
import com.xlxyvergil.xlcc.firearms.shard.cards.CardsEntrypoint;
import com.xlxyvergil.xlcc.firearms.shard.effects.CannonadeHandler;
import com.xlxyvergil.xlcc.firearms.shard.effects.EffectsEntrypoint;
import com.xlxyvergil.xlcc.firearms.shard.precision.PrecisionEntrypoint;
import com.xlxyvergil.xlcc.config.XlccEngineSettings;
import com.xlxyvergil.xlcc.items.mods.WeaponModRestrictions;
import com.xlxyvergil.xlcc.registries.XlccItems;
import com.xlxyvergil.xlcc.modding.RivenPolarityNbt;
import com.xlxyvergil.xlvlib.fusion.EngineSettings;
import com.xlxyvergil.xlvlib.modding.ModdingMetadataResolver;
import com.xlxyvergil.xlvlib.riven.RivenItem;
import com.xlxyvergil.xlvlib.registry.LibContent;
import com.xlxyvergil.xlvlib.riven.RivenHosts;
import com.xlxyvergil.xlvlib.weapon.WeaponModRules;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;

/**
 * XLCC 2.0.0 入口：只做内容侧注册与向 XLVLib 0.3.0 扩展点登记规则/数值。
 *
 * <p>引擎（改装核心、动态槽组、内融核心/赤毒货币、融合升级规则、裂罅引擎、泰辛/裂罅工作台、商店、
 * 网络与客户端界面）全部在 XLVLib；XLCC 只注册自己的 56 个宿主物品（含裂罅宿主）、材料物品与数据/配置，
 * 通过公共 API 挂入。</p>
 *
 * <p>1.21.1（NeoForge 21.1.x）：构造器注入 {@link IEventBus} 与 {@link ModContainer}；
 * 配置注册走 {@code ModContainer#registerConfig}（在 {@link XlccConfig#register} 内完成）。</p>
 */
@Mod(Xlcc.MODID)
public class Xlcc {
    public static final String MODID = "xlcc";

    public Xlcc(IEventBus modEventBus, ModContainer modContainer) {
        // COMMON 配置（xlcc-common.toml）
        XlccConfig.register(modContainer);

        // ① 资格规则：变体 → 武器类型准入（XLCC 内容侧静态表，经公共 API 注册）
        // 卡牌归属仍由数据包声明：data/xlcc/weapon_mods/*.json 的 slotGroups 只写槽组 id
        // （使用 xlvlib:normal / xlvlib:special 等 XLVLib 代码注册的内置组）；槽组数量/位置/视觉由 XLVLib 代码注册。
        // 命名空间隔离：XLCC 的静态限制表只对 xlcc: 命名空间的卡牌生效，不劫持第三方或库裂罅的同名变体
        WeaponModRules.registerNamespacedRestrictionResolver(100, MODID, WeaponModRestrictions::find);

        // ② 数值：把 XLVLib 引擎数值面接到 XlccConfig 的配置键
        EngineSettings.setProvider(XlccEngineSettings.INSTANCE);

        // ②b 卡槽框架（默认校验器、xlvlib:modding 网络与内置面板）由 XLVLib 构造器统一注册；
        // XLCC 只声明自己的卡牌定义必须携带 xlvlib_modding 元数据，并登记裂罅卡的逐实例极性钩子。
        ModdingMetadataResolver.requireMetadataFor(MODID);
        ModdingMetadataResolver.registerPolarityOverride(stack -> stack.getItem() instanceof RivenItem,
                RivenPolarityNbt::read);

        // ③ 裂罅宿主：XLCC 注册自己的 xlcc:riven（继承 lib RivenItem）并成为主宿主（揭示产物用它）
        RivenHosts.register(ResourceLocation.fromNamespaceAndPath(MODID, "riven"), 100);
        LibContent.registerHost(() -> XlccItems.RIVEN);

        // ④ 枪械改装件：XLCC 硬依赖 TAA，直接注册状态效果；数据卡与精准事件涉及 TaCZ 类
        EffectsEntrypoint.register(modEventBus);
        if (ModList.get().isLoaded("tacz")) {
            CardsEntrypoint.register();
            PrecisionEntrypoint.register();
            CannonadeHandler.register();
        }

        // ⑤ 内容物品：既有宿主 + 裂罅宿主 + 60 张枪械数据卡
        XlccItems.ITEMS.register(modEventBus);
    }
}
