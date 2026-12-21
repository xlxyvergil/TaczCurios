package com.xlxyvergil.tcc;

import com.xlxyvergil.tcc.config.TccConfig;
import com.xlxyvergil.tcc.config.TccEngineSettings;
import com.xlxyvergil.tcc.items.mods.WeaponModRestrictions;
import com.xlxyvergil.tcc.modding.TccCapacityInstallValidator;
import com.xlxyvergil.tcc.modding.net.ModdingNet;
import com.xlxyvergil.tcc.registries.TccItems;
import com.xlxyvergil.tcclib.fusion.EngineSettings;
import com.xlxyvergil.tcclib.registry.LibContent;
import com.xlxyvergil.tcclib.riven.RivenHosts;
import com.xlxyvergil.tcclib.weapon.api.WeaponModInstallRules;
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
        // 槽位归属与槽组定义全部走数据包：data/tcc/weapon_mods/*.json 的 slotGroups +
        // data/tcc/weapon_mod_slots/*.json（tcc:special / tcc:arcane）
        WeaponModRules.registerRestrictionResolver(100, WeaponModRestrictions::find);

        // ② 数值：把 TCCLib 引擎数值面接到 TccConfig 原有配置键
        EngineSettings.setProvider(TccEngineSettings.INSTANCE);

        // ②b 通用安装校验：TCC 容量校验器（优先级 100；30/60、极性匹配、空槽 Forma、fail-closed）
        WeaponModInstallRules.register(TccCapacityInstallValidator.PRIORITY, TccCapacityInstallValidator::canInstall);

        // ②c TCC 自有改装网络载荷 tcc:modding v1：在 mod 总线上注册（不改 TCCLib 的 tcclib:main）
        modEventBus.addListener(ModdingNet::register);

        // ③ 裂罅宿主：TCC 注册自己的 tcc:riven（继承 lib RivenItem）并成为主宿主（揭示产物用它）
        RivenHosts.register(ResourceLocation.fromNamespaceAndPath(MODID, "riven"), 100);
        LibContent.registerHost(() -> TccItems.RIVEN);

        // ④ 内容物品：56 个宿主（55 个改装宿主 + 裂罅宿主）+ 3 个材料（裂罅碎银 / 奥罗金催化剂 / Forma）
        TccItems.ITEMS.register(modEventBus);
    }
}
