package com.xlxyvergil.tcc;

import com.xlxyvergil.tcc.config.TccConfig;
import com.xlxyvergil.tcc.config.TccEngineSettings;
import com.xlxyvergil.tcc.items.mods.WeaponModRestrictions;
import com.xlxyvergil.tcc.registries.TccItems;
import com.xlxyvergil.tcc.modding.RivenPolarityNbt;
import com.xlxyvergil.tcclib.fusion.EngineSettings;
import com.xlxyvergil.tcclib.modding.ModdingMetadataResolver;
import com.xlxyvergil.tcclib.riven.RivenItem;
import com.xlxyvergil.tcclib.registry.LibContent;
import com.xlxyvergil.tcclib.riven.RivenHosts;
import com.xlxyvergil.tcclib.weapon.WeaponModRules;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;

/**
 * TCC 2.0.0 入口：只做内容侧注册与向 TCCLib 0.3.0 扩展点登记规则/数值。
 *
 * <p>引擎（改装核心、动态槽组、内融核心/赤毒货币、融合升级规则、裂罅引擎、泰辛/裂罅工作台、商店、
 * 网络与客户端界面）全部在 TCCLib；TCC 只注册自己的 56 个宿主物品（含裂罅宿主）、材料物品与数据/配置，
 * 通过公共 API 挂入。</p>
 *
 * <p>1.21.1（NeoForge 21.1.x）：构造器注入 {@link IEventBus} 与 {@link ModContainer}；
 * 配置注册走 {@code ModContainer#registerConfig}（在 {@link TccConfig#register} 内完成）。</p>
 */
@Mod(Tcc.MODID)
public class Tcc {
    public static final String MODID = "tcc";

    public Tcc(IEventBus modEventBus, ModContainer modContainer) {
        // COMMON 配置（tcc-common.toml）
        TccConfig.register(modContainer);

        // ① 资格规则：变体 → 武器类型准入（TCC 内容侧静态表，经公共 API 注册）
        // 卡牌归属仍由数据包声明：data/tcc/weapon_mods/*.json 的 slotGroups 只写槽组 id
        // （使用 tcclib:normal / tcclib:special 等 TCCLib 代码注册的内置组）；槽组数量/位置/视觉由 TCCLib 代码注册。
        // 命名空间隔离：TCC 的静态限制表只对 tcc: 命名空间的卡牌生效，不劫持第三方或库裂罅的同名变体
        WeaponModRules.registerNamespacedRestrictionResolver(100, MODID, WeaponModRestrictions::find);

        // ② 数值：把 TCCLib 引擎数值面接到 TccConfig 原有配置键
        EngineSettings.setProvider(TccEngineSettings.INSTANCE);

        // ②b 卡槽框架（默认校验器、tcclib:modding 网络与内置面板）由 TCCLib 构造器统一注册；
        // TCC 只声明自己的卡牌定义必须携带 tcclib_modding 元数据，并登记裂罅卡的逐实例极性钩子。
        ModdingMetadataResolver.requireMetadataFor(MODID);
        ModdingMetadataResolver.registerPolarityOverride(stack -> stack.getItem() instanceof RivenItem,
                RivenPolarityNbt::read);

        // ③ 裂罅宿主：TCC 注册自己的 tcc:riven（继承 lib RivenItem）并成为主宿主（揭示产物用它）
        RivenHosts.register(ResourceLocation.fromNamespaceAndPath(MODID, "riven"), 100);
        LibContent.registerHost(() -> TccItems.RIVEN);

        // ④ 内容物品：56 个宿主（55 个改装宿主 + 裂罅宿主）+ 3 个材料（裂罅碎银 / 奥罗金催化剂 / Forma）
        TccItems.ITEMS.register(modEventBus);
    }
}
