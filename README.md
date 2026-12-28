# Xlvergil’s Combat Customization (TCC) 2.0.1

Xlvergil’s Combat Customization（TCC，显示名 **xl的战斗改装**，CurseForge slug `xlvergilcombatcustomization`）是面向 **TACZ（Timeless and Classics Zero）** 的武器改装件内容模组，运行于 **TCCLib 0.5.0**。TCC 提供自己的卡牌宿主、裂罅卡与词条池、卡面资源、数值配置；通用改装引擎、卡牌基类、槽位、容量与极性、奥罗金催化剂和 Forma、安装事务、泰辛／裂罅工作台和客户端界面都在 **TCCLib**。项目页：<https://www.curseforge.com/minecraft/mc-mods/xlvergilcombatcustomization>。

当前目标为 **Minecraft 1.21.1 / NeoForge 21.1.x / Java 21**。2.0.0 不再使用 Curios 饰品模型，不兼容旧饰品存档与旧 `curio_variants` 数据包，也不自动迁移旧版 `tcc:` 库级改装 NBT；升级前请先备份。

## 玩家概览（对应 CurseForge 项目页）

Xlvergil’s Combat Customization 为 **TACZ** 提供 Warframe 风格的武器改装卡：卡牌直接安装到武器的改装槽上，**不需要 Curios API，也没有饰品栏 / 饰品槽**；容量与极性、奥罗金催化剂和 Forma、泰辛／裂罅工作台等引擎均由 **TCCLib** 提供。

- **前置**：TCCLib 0.5.0、TACZ 1.2.0+、Tacz Attribute Add 1.4.10+；可选 JEI。不需要 Curios API。
- **内容**：48 个改装卡宿主 + 1 个裂罅宿主（共 49 个物品，覆盖枪械与特殊功能槽，含 Prime／镀层变体，共 73 个变体定义）、7 种枪型裂罅与 7 个裂罅词条池、裂罅碎银抽取；卡牌属性与触发效果由数据包驱动。
- **系统**：30／60 容量、奥罗金催化剂、Forma 极化、融合升级（内融核心）、赤毒转换、泰辛商店与裂罅工作台、泰辛工作台与 JEI 展示。
- **配置**：全局数值在 `tcc-common.toml`；卡牌属性、词条池、商店与裂罅池由数据包定义。

完整文案见 [CURSEFORGE_DESCRIPTION.md](CURSEFORGE_DESCRIPTION.md)。

## 给其他模组作者：制作自己的卡牌

**不要依赖 TCC 来制作卡牌。** TCC 是官方内容示例，不是基类库；第三方只依赖 TCCLib 0.5.0。通用卡不需要 TCC、TaCZ 或 TAA。

完整、可复制的中英文教程见：

- [TCCLib 0.5.0 卡牌开发指南（1.21.1 分支）](https://github.com/xlxyvergil/tcclib/blob/1.21.1/README_ADDON.md)

最短流程：

1. **继承正确基类。** 普通第三方卡直接继承 `com.xlxyvergil.tcclib.weapon.api.WeaponModItem`。只有需要响应 TaCZ 枪械事件时才继承 `com.xlxyvergil.tcclib.compat.tacz.TaczWeaponModItem`；它已在 TCCLib 中，钩子上下文引用 TaCZ 类型，所以不要在没有 TaCZ 的环境加载它。
2. **注册自己的物品。** 用你模组的 `DeferredRegister<Item>` 注册，物品使用 `.stacksTo(1)`，构造器 `super(properties, "my_card")` 中的 path 必须与你的变体 JSON 路径对应。
3. **实现效果。** 属性在 `collectModifiers(...)` 中通过 `ModifierSink.add(...)` 输出；注意 1.21.1 的属性类型是 `Holder<Attribute>`，运算枚举为 `ADD_VALUE` / `ADD_MULTIPLIED_BASE` / `ADD_MULTIPLIED_TOTAL`。通用事件可覆写 `onHurt` / `onLivingDeath`；枪械事件才使用 `TaczWeaponModItem` 的 `onGunFire` / `onGunHeadshot` / `onGunKill` / `onGunHurtPre`。不要覆写 `final` 的 `*For` 桥。
4. **写变体 JSON。** `data/<你的命名空间>/weapon_mods/<path>.json` 至少提供 `series`、`translationKey`、`rarity`、`icon`、`modelPredicateValue`，武器卡必须显式写非空 `slotGroups`，例如 `["tcclib:normal"]`。融合等级上限只来自顶层可选整数 `maxLevel`；要参与通用容量／极性计费时写 `tcclib_modding`（不要再写 `tcc_modding`），并在模组初始化时用 `ModdingRules.requireMetadataFor(你的MODID)` 做缺字段 fail-closed。TCC 的 `tcc-common.toml` 不是第三方卡牌的数值入口。
5. **发放有效变体栈。** 用 `com.xlxyvergil.tcclib.variant.plain.ItemVariantStacks.of(item, variantId)` 或 `.build(item, series)`；返回空栈／空表时跳过。不要发裸 `new ItemStack(item)`，否则会红名“数据缺失，此物品无效”且不能安装。模型谓词（多变体外观时才必需）、中英文语言键和贴图由你放置在 `assets/<你的命名空间>/`。

TCCLib 的 CurseMaven 正式依赖（0.5.0，文件号 `10638477`）：

```groovy
repositories {
    maven { url = "https://www.cursemaven.com" }
}
dependencies {
    implementation "curse.maven:tcc-lib-1853695:10638477"
}
```

纯数据包只能给已注册且已在构造器白名单中的宿主提供／重载变体定义及数值，不能新增物品、Java 类或效果，也不能通过旧的 `weapon_mod_slots/*.json` 注册槽组。

## TCC 自己的卡牌如何组织

TCC 自身的普通卡在 `src/main/java/com/xlxyvergil/tcc/items/mods/tcc/`，由 TCCLib 的安装事件驱动。它们**直接继承** `com.xlxyvergil.tcclib.compat.tacz.TaczWeaponModItem`；项目中没有 `TccWeaponModItem` 中间基类。

- [`TccDataCardItem.java`](src/main/java/com/xlxyvergil/tcc/card/TccDataCardItem.java)：通用数据卡宿主，38 个纯静态属性卡由它承载；属性条目、数值、运算、缩放与 tooltip 显示元数据全部来自 `tcclib_attribute_modifiers` JSON（见下文）。
- [`ArgonScope.java`](src/main/java/com/xlxyvergil/tcc/items/mods/tcc/ArgonScope.java)：双变体、枪械事件型示例，覆写 `onGunHeadshot` 与 `onGunKill`，用 `ctx.profile().variantId()` 区分普通／镀层变体。
- [`TccItems.java`](src/main/java/com/xlxyvergil/tcc/registries/TccItems.java)：TCC 自己的物品注册。
- [`TccClientSetup.java`](src/main/java/com/xlxyvergil/tcc/client/TccClientSetup.java)：仅为 TCC 宿主注册 `tcc:weapon_mod_variant` 模型谓词。

第三方不要继承 `com.xlxyvergil.tcc.*`，也不要引用 `TccConfig` / `TccItems`。在 `Tcc` 入口中，TCC 通过公共 API 向 TCCLib 登记 `tcc` 命名空间限制解析器、要求 `tcc` 卡牌携带合法 `tcclib_modding` 元数据、登记裂罅实例极性钩子，并注册自己的 `tcc:riven` 宿主与物品。配置 `TccConfig` 与 `TccEngineSettings` 只服务 TCC 自己的卡牌和引擎数值。

TCC 的数据位于 `src/main/resources/data/tcc/`：

- `weapon_mods/*.json`：卡牌变体定义，使用 `slotGroups`、`tcclib_modding` 和顶层 `maxLevel`；60 个变体还带 `tcclib_attribute_modifiers`（见下文）。
- `riven_pools/*.json`：TCC 的裂罅词条池。
- 没有 `weapon_mod_slots/*.json`：槽组由 TCCLib 代码注册，不通过数据包定义。

### `tcclib_attribute_modifiers`（TCCLib 0.5.0 公共格式）

TCC 的 38 个纯静态属性卡已合并为通用宿主 `TccDataCardItem`，其常驻属性修饰符不再写死在 Java 里，而是由数据包 `weapon_mods/*.json` 顶层的可选数组 `tcclib_attribute_modifiers` 决定。每条声明含：

| 键 | 说明 |
|---|---|
| `id` | `tcc:<变体>/<key>` 形式的稳定数据标识 |
| `key` | 传给 `ModifierSink.add` 的稳定短键（身份的一部分，不可改名） |
| `attribute` | 目标属性注册名（如 `taa:bullet_gundamage`） |
| `operation` | `add_value` / `add_multiplied_base` / `add_multiplied_total` |
| `base` | Rank 0 原始数值（有限 JSON 数字） |
| `scaling` | `flat`（恒为 base）或 `fusion_rank`（随融合等级缩放） |
| `display` | 可选：`format`（`%.0f%%` / `%.1f`）、`scale`、`color`、`absolute`、`hidden` |

空数组合法（0 条，即删除某卡全部静态条目）；未知键／错类型／坏枚举／非有限数／重复 key 会让整组失效（fail-closed，不回退 TOML）。tooltip 行顺序、颜色、格式与缩放完全由 `display` 驱动。另有 4 个卡（`blaze_storm`、`blaze_storm_prime`、`rifling`、`merged_rifling`）带顶层 `tcc_static_hints`（灰色互斥提示行）。

数据包可以增删／替换这些条目，无需改代码；动态 Buff、事件条件、全属性、套装与全局配置仍在 Java 与 `tcc-common.toml`。

## 槽位、容量与极性

TCCLib 0.5.0 内置三组代码注册槽位，固定 **8 / 1 / 1**，两版相同：

| 槽组 id | 数量 | 用途 |
|---|---:|---|
| `tcclib:normal` | 8 | 普通改装槽，计入容量 |
| `tcclib:special` | 1 | 特殊功能槽，计入容量 |
| `tcclib:arcane` | 1 | 赋能槽，不计入容量、不可极化 |

TCC 的卡牌在变体 JSON 中声明槽组归属，例如普通卡用 `["tcclib:normal"]`，特殊卡用 `["tcclib:special"]`。不存在 `tcc:special` 或 `tcc:arcane` 槽组。

通用安装校验、30／60 基础与催化容量、极性折扣与惩罚、安装事务、面板绘制和网络协议均由 TCCLib 提供；`tcclib:orokin_catalyst` 与 `tcclib:forma` 也由 TCCLib 注册。TCC 自身只声明本命名空间卡牌的元数据要求、枪型限制表与卡牌数值。卡牌数据只在登录／重载时从服务端同步，变体定义修改后需 `/reload` 并重开改装界面；槽位集合不随数据包或 `/reload` 改变。

## 前置与安装

| 项目 | 版本 |
|---|---|
| Minecraft | 1.21.1 |
| 加载器 | NeoForge 21.1.x |
| Java | 21 |
| 必需 | TCCLib 0.5.0、TACZ 1.2.0+、TAA 1.4.10+；共享前置由 TCCLib 声明与打包 |
| 可选 | JEI |

把 `Xlvergil Combat Customization-2.0.1-1.21.1.jar`、`tcclib-0.5.0-1.21.1.jar`、TACZ、TAA 放入 `mods/`（不需要 Curios API）。玩家只装 TCCLib 就能使用其通用卡牌能力；TCC 自己的所有卡牌需要 TACZ 环境。

## 构建与发布

默认构建从 CurseMaven 解析已发布的 TCCLib 0.5.0（`tcclib_cf=10638477`）：

```sh
gradlew.bat build     # Windows
./gradlew build       # macOS / Linux
```

产物为 `build/libs/Xlvergil Combat Customization-2.0.1-1.21.1.jar`（出货文件名前缀取自 `gradle.properties` 的 `mod_archive_name`，与 modid `tcc` 解耦）。本地联调可用 `-PtccLocalTcclibJar=<Mojmap jar>`（或 `-PlocalTcclibJar=...`）显式覆盖；普通构建不需要本地 TCCLib 工程。推送 `v2.0.1-1.21.1` 这类标签会运行 `.github/workflows/build.yml`，构建并发布 GitHub Release、CurseForge。更新说明来自 [CHANGELOG.md](CHANGELOG.md)。

## 许可

GPL-3.0，见 [LICENSE.md](LICENSE.md)。

---

## English summary

TCC 2.0.1 is TACZ content for Minecraft 1.21.1 NeoForge on TCCLib 0.5.0. Xlvergil’s Combat Customization adds Warframe-inspired weapon mod cards for TaCZ; cards are installed into weapon mod slots, and Curios API / accessory slots are **not** used. The engine, generic `WeaponModItem`, TaCZ-capable `TaczWeaponModItem`, slot groups, capacity/polarity rules, `tcclib:orokin_catalyst`, `tcclib:forma` and workbench UI live in TCCLib. TCC's own host items directly extend `TaczWeaponModItem`; there is no `TccWeaponModItem`. CurseForge: <https://www.curseforge.com/minecraft/mc-mods/xlvergilcombatcustomization>.

Third-party card authors depend on TCCLib only. Do not extend or import TCC classes/config. Follow the [TCCLib card-author guide](https://github.com/xlxyvergil/tcclib/blob/1.21.1/README_ADDON.md): your own `.stacksTo(1)` `WeaponModItem`/`TaczWeaponModItem`, JSON under your own namespace with non-empty `slotGroups` and optional `maxLevel`/`tcclib_modding`, `ItemVariantStacks` for every issued stack, and resources under your own namespace. The old `tcc_modding` key, `tcc:special`/`tcc:arcane` ids and datapack slot definitions are not current APIs.
