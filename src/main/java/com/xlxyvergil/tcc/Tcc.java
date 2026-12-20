package com.xlxyvergil.tcc;

import com.xlxyvergil.tcclib.fusion.EngineSettings;
import com.xlxyvergil.tcclib.registry.LibContent;
import com.xlxyvergil.tcclib.riven.RivenHosts;
import com.xlxyvergil.tcclib.weapon.WeaponModRules;
import com.xlxyvergil.tcc.config.TccConfig;
import com.xlxyvergil.tcc.config.TccEngineSettings;
import com.xlxyvergil.tcc.items.mods.WeaponModRestrictions;
import com.xlxyvergil.tcc.items.mods.WeaponModSlotRules;
import com.xlxyvergil.tcc.registries.TccItems;
import com.xlxyvergil.tcc.registries.TccSlotGroups;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

/**
 * TCC 2.0.0 入口：只做内容侧注册与向 TCCLib 0.3.0 扩展点登记规则/数值。
 *
 * <p>引擎（改装核心、动态槽组、内融核心/赤毒货币、融合升级规则、裂罅引擎、泰辛/裂罅工作台、商店、
 * 网络与客户端界面）全部在 TCCLib；TCC 只注册自己的 57 个宿主物品、裂罅宿主与数据/配置，
 * 通过公共 API 挂入。</p>
 */
@Mod(Tcc.MODID)
public class Tcc {
    public static final String MODID = "tcc";

    public Tcc(FMLJavaModLoadingContext context) {
        // COMMON 配置（tcc-common.toml）
        TccConfig.register(context);

        // ① 槽组：TCC 自己的特殊槽（tcc:special）与赋能槽（tcc:arcane），核心库只自带 tcclib:normal
        TccSlotGroups.register();

        // ② 资格规则：变体 → 武器类型准入 / 允许槽组（TCC 内容侧静态表，经公共 API 注册）
        WeaponModRules.registerRestrictionResolver(100, WeaponModRestrictions::find);
        WeaponModRules.registerSlotGroupResolver(100, WeaponModSlotRules::groupsOrNull);

        // ③ 数值：把 TCCLib 引擎数值面接到 TccConfig 原有配置键
        EngineSettings.setProvider(TccEngineSettings.INSTANCE);

        // ④ 裂罅宿主：TCC 注册自己的 tcc:riven（继承 lib RivenItem）并成为主宿主（揭示产物用它）
        RivenHosts.register(new ResourceLocation(MODID, "riven"), 100);
        LibContent.registerHost(() -> TccItems.RIVEN);

        // ⑤ 内容物品：57 个宿主 + 裂罅宿主 + 裂罅碎银
        TccItems.ITEMS.register(context.getModEventBus());
    }
}
