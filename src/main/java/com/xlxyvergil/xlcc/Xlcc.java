package com.xlxyvergil.xlcc;

import com.xlxyvergil.xlcc.config.XlccConfig;
import com.xlxyvergil.xlcc.config.XlccEngineSettings;
import com.xlxyvergil.xlcc.firearms.shard.cards.CardsEntrypoint;
import com.xlxyvergil.xlcc.firearms.shard.effects.CannonadeHandler;
import com.xlxyvergil.xlcc.firearms.shard.effects.EffectsEntrypoint;
import com.xlxyvergil.xlcc.firearms.shard.precision.PrecisionEntrypoint;
import com.xlxyvergil.xlvlib.fusion.EngineSettings;
import com.xlxyvergil.xlvlib.modding.ModdingMetadataResolver;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;

/**
 * XLCC 入口：普通改装件宿主由 XLVLib 的槽组物品提供（xlvlib:normal / xlvlib:special），
 * 本模组只提供普通卡定义数据、按完整定义 ID 注册的行为、武器类型数据与配置。
 */
@Mod(Xlcc.MODID)
public class Xlcc {
    public static final String MODID = "xlcc";

    /** 普通卡定义在数据包中的命名空间与路径前缀：完整定义 ID 为 {@code xlvlib:xlcc/<path>}。 */
    public static final String DEFINITION_NAMESPACE = "xlvlib";
    public static final String DEFINITION_PREFIX = "xlcc/";

    /** 裸变体名 → 完整定义 ID。 */
    public static ResourceLocation definitionId(String barePath) {
        return ResourceLocation.tryParse(DEFINITION_NAMESPACE + ":" + DEFINITION_PREFIX + barePath);
    }

    /** 完整定义 ID → 去掉 {@code xlcc/} 前缀的裸变体名。 */
    public static String barePath(ResourceLocation definitionId) {
        return definitionId == null ? null : barePath(definitionId.getPath());
    }

    /** 变体 id 的 path 部分（{@code profile.variantId()}）→ 去掉 {@code xlcc/} 前缀的裸变体名。 */
    public static String barePath(String variantPath) {
        if (variantPath == null) {
            return null;
        }
        return variantPath.startsWith(DEFINITION_PREFIX)
                ? variantPath.substring(DEFINITION_PREFIX.length()) : variantPath;
    }

    public Xlcc(IEventBus modEventBus, ModContainer modContainer) {
        // COMMON 配置（xlcc-common.toml）
        XlccConfig.register(modContainer);

        // 数值：把 XLVLib 引擎数值面接到 XlccConfig 的配置键
        EngineSettings.setProvider(XlccEngineSettings.INSTANCE);

        // 卡牌定义必须携带 xlvlib_modding 元数据
        ModdingMetadataResolver.requireMetadataFor(MODID);

        // 普通卡行为：命名空间默认行为 + 逐完整定义 ID 的特化行为（静态属性/Tooltip 不依赖 TaCZ）
        CardsEntrypoint.register();

        // 状态效果；枪械事件在安装 TaCZ 时注册
        EffectsEntrypoint.register(modEventBus);
        if (ModList.get().isLoaded("tacz")) {
            PrecisionEntrypoint.register();
            CannonadeHandler.register();
        }
    }
}
