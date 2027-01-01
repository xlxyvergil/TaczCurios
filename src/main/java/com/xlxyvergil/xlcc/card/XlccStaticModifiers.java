package com.xlxyvergil.xlcc.card;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.mojang.logging.LogUtils;
import com.xlxyvergil.xlvlib.attribute.StaticAttributeModifiers;
import com.xlxyvergil.xlvlib.fusion.FusionData;
import com.xlxyvergil.xlvlib.util.AttributeHelper;
import com.xlxyvergil.xlvlib.weapon.WeaponModDefinitions;
import com.xlxyvergil.xlvlib.weapon.api.ModifierSink;
import com.xlxyvergil.xlvlib.weapon.api.WeaponModTooltips;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attribute;
import org.slf4j.Logger;

import javax.annotation.Nullable;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 通用静态修饰符入口（GENERIC_STATIC_PLAN §4.2）。
 *
 * <p>无 key 白名单、无 {@code View.amount}：{@link #emit} 直接委托 XLVLib；
 * {@link #appendLines}/{@link #appendStaticLines} 用同一条 XLVLib {@code Result} 按
 * {@code display} 元数据渲染 tooltip，属性名解析失败时该条 emit 与显示同时跳过。</p>
 *
 * <p>{@code xlcc_static_hints}（GENERIC_STATIC_PLAN §2.3）非法时整卡 fail-closed：
 * {@link #emit} 返回 0（服务端不生效），tooltip 只出红字——与「未知键/错类型 → 该卡 INVALID」
 * 一致，避免客户端红字停用而服务端仍生效的分叉。hints 合法时无论 modifier 是否 INVALID 都照常渲染。</p>
 */
public final class XlccStaticModifiers {

    /** XLCC 侧可选顶层灰色提示字段（GENERIC_STATIC_PLAN §2.3），不进 XLVLib 公共 schema。 */
    public static final String HINTS_FIELD = "xlcc_static_hints";

    private static final Logger LOGGER = LogUtils.getLogger();

    private record Hint(String translate, ChatFormatting color) { }

    /** 解析结果：absent=true → 无字段（合法，无提示）；valid=false → 非法（fail-closed）；否则为合法提示列表（可为空）。 */
    private record Hints(boolean absent, boolean valid, @Nullable List<Hint> hints) { }

    private record HintsCacheEntry(WeakReference<JsonObject> raw, Map<ResourceLocation, Hints> variants) { }

    private static final List<HintsCacheEntry> HINTS_CACHE = new ArrayList<>();
    private static final Map<String, Boolean> WARNED = new LinkedHashMap<>(128, 0.75f, true) {
        @Override protected boolean removeEldestEntry(Map.Entry<String, Boolean> eldest) { return size() > 1024; }
    };

    private XlccStaticModifiers() { }

    /** 对迁移变体调用 XLVLib.require，并委托 XLVLib.emit；返回实际输出条数。hints 非法时整卡 fail-closed，返回 0。 */
    public static int emit(ResourceLocation variantId, FusionData fusion, ModifierSink sink) {
        if (!resolveHints(variantId).valid()) {
            return 0;
        }
        return StaticAttributeModifiers.emit(StaticAttributeModifiers.resolveFromJson(variantId, WeaponModDefinitions.source().rawJson(variantId), fusion), sink);
    }

    /** 首空行 + [modifier 行（同序，display 驱动）] + [hints 行] + 尾空行；INVALID 时只红字替代 modifier 行。 */
    public static void appendLines(ResourceLocation variantId, FusionData fusion, List<Component> tooltip) {
        tooltip.add(Component.literal(""));
        appendStaticLines(variantId, fusion, tooltip);
        tooltip.add(Component.literal(""));
    }

    /**
     * 仅 modifier 行 + hints 行（无首尾空行），供混合宿主在动态行之间插值。
     *
     * <p>modifier 数据或 hints 数据任一 INVALID 时只输出红字 {@code tooltip.xlcc.card_data_invalid}，
     * 不输出任何 modifier 行；hints 自身合法时无论 modifier 是否 INVALID 都照常渲染。</p>
     */
    public static void appendStaticLines(ResourceLocation variantId, FusionData fusion, List<Component> tooltip) {
        StaticAttributeModifiers.Result result = StaticAttributeModifiers.resolveFromJson(variantId, WeaponModDefinitions.source().rawJson(variantId), fusion);
        Hints hints = resolveHints(variantId);

        // 字段省略（ABSENT）按规划等同空数组：合法且无静态属性行，不显示红字。
        if ((result.isValid() || result.isAbsent()) && hints.valid()) {
            for (StaticAttributeModifiers.Resolved resolved : result.modifiers()) {
                StaticAttributeModifiers.Declaration declaration = resolved.declaration();
                StaticAttributeModifiers.Display display = declaration.display();
                if (display == null || display.hidden()) {
                    continue;
                }
                Holder<Attribute> attribute = AttributeHelper.resolveAttribute(declaration.attributeId().toString());
                if (attribute == null) {
                    continue;
                }
                double value = resolved.amount() * display.scale();
                if (display.absolute()) {
                    value = Math.abs(value);
                }
                tooltip.add(WeaponModTooltips.formatModifierTooltip(value, display.format(),
                                Component.translatable(attribute.value().getDescriptionId()))
                        .withStyle(style(display.color())));
            }
        } else {
            tooltip.add(Component.translatable("tooltip.xlcc.card_data_invalid").withStyle(ChatFormatting.RED));
        }

        if (hints.hints() != null) {
            for (Hint hint : hints.hints()) {
                tooltip.add(Component.translatable(hint.translate()).withStyle(hint.color()));
            }
        }
    }

    private static ChatFormatting style(@Nullable StaticAttributeModifiers.Color color) {
        if (color == null) {
            return ChatFormatting.WHITE;
        }
        return switch (color) {
            case GOLD -> ChatFormatting.GOLD;
            case WHITE -> ChatFormatting.WHITE;
            case GRAY -> ChatFormatting.GRAY;
            case BLUE -> ChatFormatting.BLUE;
            case AQUA -> ChatFormatting.AQUA;
            case LIGHT_PURPLE -> ChatFormatting.LIGHT_PURPLE;
            case DARK_PURPLE -> ChatFormatting.DARK_PURPLE;
        };
    }

    /** 读取（含缓存）并校验 {@code xlcc_static_hints}；无字段 → absent（合法）。 */
    private static Hints resolveHints(ResourceLocation variantId) {
        JsonObject raw = WeaponModDefinitions.source().rawJson(variantId);
        if (raw == null || !raw.has(HINTS_FIELD)) {
            return new Hints(true, true, null);
        }
        return cachedHints(raw, variantId);
    }

    /** 身份缓存：键用当前 raw {@link JsonObject} 身份，raw 被 reload 替换成新对象后自然重解析。 */
    private static synchronized Hints cachedHints(JsonObject raw, ResourceLocation variant) {
        HintsCacheEntry found = null;
        for (Iterator<HintsCacheEntry> it = HINTS_CACHE.iterator(); it.hasNext();) {
            HintsCacheEntry entry = it.next();
            JsonObject existing = entry.raw().get();
            if (existing == null) {
                it.remove();
            } else if (existing == raw) {
                found = entry;
            }
        }
        if (found == null) {
            found = new HintsCacheEntry(new WeakReference<>(raw), new HashMap<>());
            HINTS_CACHE.add(found);
        }
        return found.variants().computeIfAbsent(variant, id -> parseHints(id, raw));
    }

    private static Hints parseHints(ResourceLocation variant, JsonObject raw) {
        JsonElement field = raw.get(HINTS_FIELD);
        if (!field.isJsonArray()) {
            return invalid(variant, "xlcc_static_hints must be an array");
        }
        try {
            JsonArray array = field.getAsJsonArray();
            List<Hint> hints = new ArrayList<>(array.size());
            for (int i = 0; i < array.size(); i++) {
                JsonElement entry = array.get(i);
                if (!entry.isJsonObject()) {
                    throw new IllegalArgumentException("hint " + i + " must be an object");
                }
                JsonObject obj = entry.getAsJsonObject();
                if (obj.size() != 2 || !obj.has("translate") || !obj.has("color")) {
                    throw new IllegalArgumentException("hint " + i + " must have exactly translate and color");
                }
                String translate = string(obj, "translate");
                if (translate.isEmpty()) {
                    throw new IllegalArgumentException("hint " + i + " translate must be non-empty");
                }
                hints.add(new Hint(translate, hintColor(string(obj, "color"))));
            }
            return new Hints(false, true, List.copyOf(hints));
        } catch (IllegalArgumentException ex) {
            return invalid(variant, ex.getMessage());
        }
    }

    private static Hints invalid(ResourceLocation variant, String reason) {
        warn("hints " + variant + " " + reason, "Invalid {} for variant {}: {}", HINTS_FIELD, variant, reason);
        return new Hints(false, false, null);
    }

    private static synchronized void warn(String key, String message, Object... args) {
        if (WARNED.putIfAbsent(key, Boolean.TRUE) == null) {
            LOGGER.warn(message, args);
        }
    }

    private static ChatFormatting hintColor(String name) {
        return switch (name) {
            case "gold" -> ChatFormatting.GOLD;
            case "white" -> ChatFormatting.WHITE;
            case "gray" -> ChatFormatting.GRAY;
            case "blue" -> ChatFormatting.BLUE;
            case "aqua" -> ChatFormatting.AQUA;
            case "light_purple" -> ChatFormatting.LIGHT_PURPLE;
            case "dark_purple" -> ChatFormatting.DARK_PURPLE;
            default -> throw new IllegalArgumentException("invalid hint color: " + name);
        };
    }

    private static String string(JsonObject obj, String name) {
        JsonElement value = obj.get(name);
        if (!(value instanceof JsonPrimitive primitive) || !primitive.isString()) {
            throw new IllegalArgumentException(name + " must be a string");
        }
        return primitive.getAsString();
    }
}
