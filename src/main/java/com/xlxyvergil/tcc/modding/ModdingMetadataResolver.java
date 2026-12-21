package com.xlxyvergil.tcc.modding;

import com.google.gson.JsonObject;
import com.xlxyvergil.tcclib.variant.plain.ItemVariantDatapackSource;
import com.xlxyvergil.tcclib.variant.plain.ItemVariantDefinition;
import com.xlxyvergil.tcclib.riven.RivenItem;
import com.xlxyvergil.tcclib.weapon.api.WeaponModItem;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;

/**
 * TCC 改装件静态元数据解析器：从 TCCLib 保留的原始定义 JSON 读取 {@code tcc_modding}。
 *
 * <p>三态结果（fail-closed）：</p>
 * <ul>
 *   <li>{@link Kind#VALID}：TCC 命名空间的改装件定义，{@code tcc_modding} 存在且严格合法 → 参与计费/匹配。</li>
 *   <li>{@link Kind#MISSING_TCC}：TCC 自己的改装件，但定义缺失或 {@code tcc_modding} 缺失/字段非法 →
 *       拒绝新安装/替换、标红诊断；已有卡不改变效果，但计入 {@code hasInvalidTcc}。</li>
 *   <li>{@link Kind#EXEMPT_NON_TCC}：非 TCC 卡（其他模组的 {@code WeaponModItem}、空栈、普通物品）→
 *       极性 none、实际消耗 0，完全豁免，绝不计为数据缺失。</li>
 * </ul>
 *
 * <p>读取路径：{@link WeaponModItem#definitionOf(ItemStack)} → 定义 id →
 * {@link ItemVariantDatapackSource#findRawJson(ResourceLocation)}（登录/重载时由 TCCLib 同步的原始 JSON）。
 * 每次调用实时读取，无缓存、不修改原文。</p>
 */
public final class ModdingMetadataResolver {

    /** 只有该命名空间下 {@code weapon_mods} 定义的改装件受 TCC 元数据规则约束。 */
    public static final String TCC_NAMESPACE = "tcc";

    /** 三态分类。 */
    public enum Kind {
        /** TCC 卡且元数据合法。 */
        VALID,
        /** TCC 卡但定义/元数据缺失或非法（fail-closed）。 */
        MISSING_TCC,
        /** 非 TCC 卡，完全豁免。 */
        EXEMPT_NON_TCC
    }

    /**
     * 一次解析的完整结果。
     *
     * @param kind         三态分类（永不为 null）
     * @param metadata     仅 {@link Kind#VALID} 时非 null
     * @param definitionId 解析到的变体定义 id（可能为 null，例如无变体 NBT 的卡）
     */
    public record Resolution(Kind kind, @Nullable ModdingMetadata metadata, @Nullable ResourceLocation definitionId) {

        public Resolution {
            if (kind == null) {
                kind = Kind.MISSING_TCC;
            }
            if (kind == Kind.VALID && metadata == null) {
                kind = Kind.MISSING_TCC;
            }
            if (kind != Kind.VALID) {
                metadata = null;
            }
        }

        /** 是否为元数据合法的 TCC 卡。 */
        public boolean isValid() {
            return this.kind == Kind.VALID;
        }

        /** 是否为缺失/非法元数据的 TCC 卡。 */
        public boolean isMissingTcc() {
            return this.kind == Kind.MISSING_TCC;
        }

        /** 是否为豁免的非 TCC 卡（或其他模组物品）。 */
        public boolean isExemptNonTcc() {
            return this.kind == Kind.EXEMPT_NON_TCC;
        }

        /** 合法元数据或 {@code null}。 */
        @Nullable
        public ModdingMetadata metadataOrNull() {
            return this.metadata;
        }
    }

    private static final Resolution EXEMPT_EMPTY = new Resolution(Kind.EXEMPT_NON_TCC, null, null);

    private ModdingMetadataResolver() {
    }

    /**
     * 解析一张卡（物品栈可为任意物品）。永不抛异常、永不修改栈。
     */
    public static Resolution resolve(@Nullable ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return EXEMPT_EMPTY;
        }
        if (!(stack.getItem() instanceof WeaponModItem item)) {
            return EXEMPT_EMPTY;
        }
        ItemVariantDefinition definition = WeaponModItem.definitionOf(stack);
        ResourceLocation definitionId = definition == null ? null : definition.id();
        ResourceLocation itemKey = BuiltInRegistries.ITEM.getKey(item);
        boolean tccItem = itemKey != null && TCC_NAMESPACE.equals(itemKey.getNamespace());
        if (!tccItem) {
            // 其他模组的 WeaponModItem：即使带 tcc_modding 字段或没有元数据，也完全豁免
            return new Resolution(Kind.EXEMPT_NON_TCC, null, definitionId);
        }
        if (definitionId == null || !TCC_NAMESPACE.equals(definitionId.getNamespace())) {
            // TCC 自己的改装件却拿不到 tcc 命名空间的合法定义：按缺失处理（fail-closed）
            return new Resolution(Kind.MISSING_TCC, null, definitionId);
        }
        JsonObject raw = ItemVariantDatapackSource.findRawJson(definitionId);
        ModdingMetadata metadata = ModdingMetadata.fromDefinitionJson(raw);
        if (metadata == null) {
            return new Resolution(Kind.MISSING_TCC, null, definitionId);
        }
        if (item instanceof RivenItem) {
            ModdingPolarity instancePolarity = RivenPolarityNbt.read(stack);
            if (instancePolarity != null) {
                metadata = new ModdingMetadata(instancePolarity, metadata.capacityCost(),
                        metadata.capacityPerLevel());
            }
        }
        return new Resolution(Kind.VALID, metadata, definitionId);
    }

    /**
     * 兼容/语义化别名：与 {@link #resolve(ItemStack)} 完全等价，返回三态结果。
     */
    public static Resolution classify(@Nullable ItemStack stack) {
        return resolve(stack);
    }

    /** 仅返回合法元数据；缺失/非法 TCC 卡或豁免的非 TCC 卡返回 {@code null}。 */
    @Nullable
    public static ModdingMetadata metadataOf(@Nullable ItemStack stack) {
        return resolve(stack).metadata();
    }

    /** 该卡是否为元数据合法的 TCC 卡。 */
    public static boolean isValidTccCard(@Nullable ItemStack stack) {
        return resolve(stack).isValid();
    }
}
