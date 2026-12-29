package com.xlxyvergil.xlcc.firearms.shard.cards;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.logging.LogUtils;
import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.api.item.gun.FireMode;
import com.tacz.guns.resource.pojo.data.gun.GunData;
import com.xlxyvergil.xlcc.Xlcc;
import com.xlxyvergil.xlvlib.util.GunTypeChecker;
import com.xlxyvergil.xlvlib.variant.plain.ItemVariantDatapackSource;
import com.xlxyvergil.xlvlib.variant.plain.ItemVariantDefinition;
import com.xlxyvergil.xlvlib.weapon.api.WeaponModItem;
import com.xlxyvergil.xlvlib.weapon.api.WeaponRestriction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.slf4j.Logger;

import javax.annotation.Nullable;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * JSON 驱动的枪型与扳机准入规则。卡牌定义 JSON：
 * <pre>
 * "xlcc_weapon_types": {
 *   "gun_types": ["rifle", "smg", "sniper"],
 *   "fire_modes": ["semi"]
 * }
 * </pre>
 * gun_types 必填，限定 TaCZ 枪型（pistol/rifle/shotgun/sniper/smg/mg/rpg）；
 * fire_modes 可选，支持 auto / semi / burst 任意多个；不写表示不限制扳机。
 * 写了 fire_modes 时，要求枪械当前可用的全部扳机都在允许列表内（子集判定），
 * 例如 ["semi"] 只接受纯半自动枪，["auto","semi"] 接受纯自动、纯半自动及可切换枪，
 * 但拒绝含 burst 的枪。任何字段非法都 fail-closed（不允许安装）。
 */
public final class JsonWeaponRestrictions {

    public static final String FIELD = "xlcc_weapon_types";
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Set<String> VALID_GUN_TYPES = Set.copyOf(GunTypeChecker.ALL_GUN_TYPES_LIST);
    private static final Set<String> VALID_FIRE_MODES = Set.of("auto", "semi", "burst");
    private static final WeaponRestriction INVALID = WeaponRestriction.gunTypes("__xlcc_invalid__");

    private record Spec(Set<String> gunTypes, Set<FireMode> fireModes) {
    }

    private JsonWeaponRestrictions() {
    }

    /** 供 WeaponModRules 查询的枪型限制；未声明 xlcc_weapon_types 时返回 null 交由旧表处理。 */
    @Nullable
    public static WeaponRestriction find(@Nullable String variantId) {
        if (variantId == null) {
            return null;
        }
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(Xlcc.MODID, variantId);
        JsonObject raw = ItemVariantDatapackSource.findRawJson(id);
        if (raw == null || !raw.has(FIELD)) {
            return null;
        }
        Spec spec = decode(raw, id);
        return spec == null ? INVALID : WeaponRestriction.gunTypes(spec.gunTypes());
    }

    /** 安装前校验扳机限制；未声明或未限制 fire_modes 时直接通过。 */
    public static boolean acceptsTrigger(@Nullable ItemStack self, @Nullable ItemStack weapon) {
        if (self == null || weapon == null) {
            return false;
        }
        ItemVariantDefinition definition = WeaponModItem.definitionOf(self);
        if (definition == null) {
            return true;
        }
        JsonObject raw = ItemVariantDatapackSource.findRawJson(definition.id());
        if (raw == null || !raw.has(FIELD)) {
            return true;
        }
        Spec spec = decode(raw, definition.id());
        if (spec == null) {
            return false;
        }
        if (spec.fireModes().isEmpty()) {
            return true;
        }
        IGun gun = IGun.getIGunOrNull(weapon);
        if (gun == null) {
            return false;
        }
        ResourceLocation gunId = gun.getGunId(weapon);
        if (gunId == null) {
            return false;
        }
        List<FireMode> actual = TimelessAPI.getCommonGunIndex(gunId)
                .map(index -> index.getGunData())
                .map(GunData::getFireModeSet)
                .orElse(null);
        if (actual == null || actual.isEmpty()) {
            return false;
        }
        for (FireMode mode : actual) {
            if (mode == null || mode == FireMode.UNKNOWN || !spec.fireModes().contains(mode)) {
                return false;
            }
        }
        return true;
    }

    @Nullable
    private static Spec decode(JsonObject raw, ResourceLocation id) {
        JsonElement field = raw.get(FIELD);
        if (field == null || !field.isJsonObject()) {
            LOGGER.warn("{}: {} must be an object", id, FIELD);
            return null;
        }
        JsonObject spec = field.getAsJsonObject();
        Set<String> types = stringSet(spec, "gun_types", id, true, VALID_GUN_TYPES);
        if (types == null || types.isEmpty()) {
            return null;
        }
        Set<String> modeNames = stringSet(spec, "fire_modes", id, false, VALID_FIRE_MODES);
        if (modeNames == null) {
            return null;
        }
        Set<FireMode> modes = new LinkedHashSet<>();
        for (String name : modeNames) {
            try {
                modes.add(FireMode.valueOf(name.toUpperCase(Locale.ROOT)));
            } catch (IllegalArgumentException ex) {
                LOGGER.warn("{}: unsupported fire mode '{}'", id, name);
                return null;
            }
        }
        return new Spec(Set.copyOf(types), Set.copyOf(modes));
    }

    @Nullable
    private static Set<String> stringSet(JsonObject spec, String key, ResourceLocation id, boolean required,
                                         Set<String> valid) {
        if (!spec.has(key)) {
            return required ? missing(id, key) : Set.of();
        }
        JsonElement element = spec.get(key);
        if (!element.isJsonArray() || element.getAsJsonArray().isEmpty()) {
            LOGGER.warn("{}: {} must be a non-empty string array", id, key);
            return null;
        }
        JsonArray array = element.getAsJsonArray();
        Set<String> result = new LinkedHashSet<>();
        for (JsonElement entry : array) {
            if (entry == null || !entry.isJsonPrimitive() || !entry.getAsJsonPrimitive().isString()) {
                LOGGER.warn("{}: {} contains a non-string entry", id, key);
                return null;
            }
            String value = entry.getAsString().trim().toLowerCase(Locale.ROOT);
            if (!valid.contains(value)) {
                LOGGER.warn("{}: {} has unsupported value '{}'", id, key, value);
                return null;
            }
            result.add(value);
        }
        return result;
    }

    @Nullable
    private static Set<String> missing(ResourceLocation id, String key) {
        LOGGER.warn("{}: {} is missing required field {}", id, FIELD, key);
        return null;
    }
}
