# 更新日志

发布到 Modrinth / CurseForge 时优先使用本文件中的版本小节，匹配顺序：

1. tag 全名，例如 `## v1.5.6-1.20.1`
2. 去掉前导 `v` 的 tag，例如 `## 1.5.6-1.20.1`
3. gradle.properties 里的 `mod_version`，例如 `## 1.5.6`

同一段落同时用于 GitHub Release、Modrinth 与 CurseForge 的更新说明：发布前改这里就够了，不再从提交历史拼文案。
没有匹配的小节时，站点更新说明回退为按 git 提交生成的分组日志。

发布产物文件名固定为 `tcc-<mod_version>.jar`（例如 `tcc-1.6.0.jar`）——1.6.0 起按游戏版本拆分支发布，MC 版本由分支决定，不再写进文件名。
GitHub Release 附件、Modrinth 版本名称与 CurseForge 文件名统一使用这个名称。
对应的 tag 仍写成 `v<mod_version>-<minecraft_version>`（例如 `v1.6.0-1.20.1`），发布流程用它校验平台。

## v2.0.0-1.20.1

### 中文

适用于 Forge 1.20.1（需要 TCC Lib 0.2.0 或更高）。

> **破坏性更新，不兼容旧存档与旧数据包，不提供迁移或兼容层。** 旧 Curios 已装备的饰品、旧 `data/*/curio_variants` 数据包、旧 `tcc_slot` 槽位数据与旧版物品栈均不再被识别；需要继续旧内容的请留在 1.6.x。

#### 重大变更

- **彻底舍弃饰品 / Curios 模型**：原有 57 个宿主与裂罅全部改为普通物品「武器改装件」（`WeaponModItem`），只能安装到武器自身的 8 个改装位（`tcc_mods`），不再占用任何饰品栏；TCC 不再编译依赖 Curios，相关饰品类、槽位注册、饰品种族与数据标签全部删除。
- **泰辛工作台新增「改装」页**：放入 TACZ 枪械或近战武器后显示 2×4 改装位；武器类型/枪型限制与「同本体只能装 1 件、至多 1 张裂罅」在安装时由服务端校验。改装位内容实时写回武器 NBT，关闭界面、走远或死亡时武器连同全部已装件归还玩家。
- **属性改装件改为原生物品属性修饰符**：仅在武器拿在主手时生效，不再写实体属性、不再依赖全局槽位；所有数值公式、`TccConfig` 键与默认值、融合等级、裂罅词条、商店与裂罅工作台功能语义保持不变。
- **特效改装件改由触发武器上的安装项驱动**：爆头、击杀、命中、受伤、死亡等事件只分派给触发武器上安装的对应改装件；`Chamber` 以开火瞬间的快照为准（开火后切枪/换手不影响在途子弹，之后再次开火以最新一发为准）。
- **数据与资源**：变体定义迁到 `data/<ns>/weapon_mods/*.json`，模型谓词改为 `tcc:weapon_mod_variant`，改装件清单标签为 `tcc:weapon_mods`；需要 TCC Lib 0.2.0（协议版本 6）。

#### 语义变化（升级前请阅读）

1. 不再有饰品与穿戴：原来的改装件都是普通武器改装件，只能装进泰辛工作台改装的武器。
2. 每把武器的加成只在它拿在主手时生效；收起或换枪即失效。
3. 每把武器有各自的 8 个改装位与组合，不再是一个全局共享的 8 槽。
4. 触发效果只由装着对应改装件的触发武器造成的击杀/爆头/命中触发；`Chamber` 按开火快照绑定开火枪。
5. 同一把武器上同本体互斥，一把武器至多安装 1 张裂罅。
6. 旧 Curios 已装备物品不会迁移；升级前请先卸下旧饰品，希望保留旧内容的请停留在 1.6.x。

### English

Supported version: Forge 1.20.1 (requires TCC Lib 0.2.0 or newer).

> **Breaking update. Incompatible with old saves and old datapacks; no migration or compatibility layer is provided.** Curios-equipped curios from old saves, old `data/*/curio_variants` datapacks, old `tcc_slot` slot data and old item stacks are no longer recognized. Stay on 1.6.x if you need the old content.

#### Highlights

- **Curios / trinket model removed entirely**: all 57 hosts and the Riven item are now plain "weapon mods" (`WeaponModItem`) that can only be installed into a weapon's own 8 mod slots (`tcc_mods`) and never occupy a curio slot. TCC no longer compiles against Curios; trinket classes, slot registration, slot tags and related data were removed.
- **New "Modify" tab in the Teshin workbench**: insert a TACZ gun or a melee weapon to reveal the 2×4 mod slots. Weapon category/gun-type restrictions and the "one mod per item type, at most one Riven per weapon" rules are validated on the server at install time. Slots are written back to the weapon's NBT immediately, and the weapon with every installed mod is returned to the player when the screen closes, the player walks away or dies.
- **Attribute mods use native item attribute modifiers**: they only apply while the weapon is held in the main hand and no longer write entity attributes or rely on a global slot. All numeric formulas, `TccConfig` keys/defaults, fusion levels, Riven affixes, shop and Riven workbench semantics are unchanged.
- **Effect mods are dispatched from the installed mods of the triggering weapon**: headshot, kill, hit, hurt and death events only reach the matching mods installed on that weapon. `Chamber` uses a snapshot taken at the moment of firing (switching weapons afterwards does not affect bullets in flight; the latest shot always replaces the snapshot).
- **Data and resources**: variant definitions moved to `data/<ns>/weapon_mods/*.json`, the model predicate is now `tcc:weapon_mod_variant`, the weapon-mod item tag is `tcc:weapon_mods`, and TCC Lib 0.2.0 (protocol version 6) is required.

#### Semantic changes

1. There are no trinkets or equipping anymore: every former mod is a plain weapon mod installed into a weapon.
2. A weapon's bonuses only apply while that weapon is held in the main hand; holstering or switching removes them.
3. Every weapon owns its own 8 mod slots and combination instead of one shared global 8-slot set.
4. Triggered effects only come from kill / headshot / hit events caused by the weapon carrying the matching mod; `Chamber` is bound to the firing weapon by its shot snapshot.
5. One mod per item type per weapon, and at most one Riven per weapon.
6. Items equipped in Curios are not migrated; unequip them before upgrading, or stay on 1.6.x to keep the old content.

## v1.6.5-1.20.1

### 中文

适用于 Forge 1.20.1。

#### 修复

- **拆除泰辛工作台会丢失池里的内融核心**：池只存在方块实体的 NBT（`tcc_fusion_pool`）里，拆掉时掉落的是不含 NBT 的默认方块物品，池随之销毁。现在与裂罅工作台同一套处理：掉落时把池写进方块物品，重新放置后数字原样回来。
- **泰辛工作台的内融核心池在界面上最多只显示 65535**：池在服务端是 `int`（本身没有实际上的上限），但同步给客户端的数据槽只有 16 位，超过 65535 的部分客户端永远收不到。于是池里攒了几十万核心时界面仍停在 65535，而且「本次消耗」大于 65535 的升级（例如 EPIC 满级 163800）按钮一直是灰的、点了没反应。现在池按完整 32 位同步，读数与可升级判定都跟服务端真实余额一致。
- **裂罅工作台的赤毒超过 42.9 亿后显示回绕**：赤毒在服务端是 `long`（无上限），但同步只用了 2 个 16 位通道（32 位）。赤毒到达 4,294,967,296 时客户端显示归零，洗练按钮随之误判余额不足。现在按完整 64 位同步。

#### 调整

- **内融核心池改为 `long`**：工作台池从 `int`（21 亿上限）改为 `long`，界面读数与「池够不够本次升级」的判定也按完整 64 位同步，不再是 32 位或 16 位。
- **移除融合容器的「取出」功能**：强化页不再接受融合容器，也不能把池里的内融核心灌进容器。核心的流向收拢成两条——卖饰品 / 卖容器入池，升饰品消耗池。容器改为纯战利品：捡到后直接卖掉换成池里的内融核心。
- 融合升级的封顶等级配置上限收紧为 16（取值 0-16；默认值不变：COMMON / UNCOMMON 为 10，RARE / EPIC / RIFT 为 12）。

### English

Supported version: Forge 1.20.1.

#### Fixed

- **Breaking a Teshin Workbench destroyed the Core Fusion stored in its pool**: the pool lives only in the block entity's NBT (`tcc_fusion_pool`), and the default block drop carried none of it. It now follows the same rule as the Riven Workbench: the pool is written into the dropped block item and restored when the block is placed again.
- **The Teshin workbench Core Fusion pool read 65535 at most in the UI**: the pool is an `int` on the server (no practical cap), but only one 16-bit slot was synced to the client, so anything above 65535 never arrived. The readout stayed at 65535 and any upgrade costing more than that (e.g. EPIC max level, 163800) stayed greyed out and unclickable. The pool now syncs as a full 32-bit value, so both the readout and the affordability check match the server.
- **Riven workbench Kuva wrapped around past 4,294,967,295**: Kuva is a `long` on the server (no cap), but only 2 of the 4 needed 16-bit slots were synced. At 4,294,967,296 the client showed 0 and the reroll button wrongly reported insufficient funds. It now syncs as a full 64-bit value.

#### Changed

- **The Core Fusion pool is now a `long`**: the workbench pool moved from `int` (2.1B cap) to `long`, and both the readout and the "is the pool enough" check sync the full 64 bits — no 32-bit or 16-bit ceiling anymore.
- **Removed the "extract" feature for Fusion Vessels**: the Upgrade tab no longer accepts a vessel, and Core Fusion can no longer be poured from the pool into one. The only two flows left are selling curios or vessels into the pool, and spending the pool on curio upgrades. Vessels are now pure loot: sell them for their stored Core Fusion.
- The max fusion level config is now capped at 16 (range 0-16; defaults unchanged: COMMON / UNCOMMON 10, RARE / EPIC / RIFT 12).

## v1.6.4-1.20.1

### 中文

适用于 Forge 1.20.1。

#### 变更

- **内融核心改为纯数值**：删除物品 `tcc:core_fusion`，内融核心只作为数值存在（工作台池、融合容器内已存数量）。出售饰品获得的核心数、升级消耗、容器容量都照旧；旧存档背包中的核心物品会消失（原版对缺失物品的处理），数值本身不受影响。
- **融合容器改为纯数值存取**：不再接受右击存入/取出核心，也没有自动吸收模式。存入改走「强化」页从工作台池灌入，取出改走「出售」页卖容器回池。容器合成配方移除，容器只通过战利品获得（下界要塞 / 堡垒遗迹、末地城）。
- **商店购买页改为数据包驱动**：商品、货币、价格全部由 `data/<ns>/recipes/shop/*.json`（`type: tcc:shop_entry`）决定，默认仍是原来的 36 件商品。每条商品可各自指定 `currency` 与 `price`（不再有全局配置项 `teshin_shop.currencyItem`）；排序为「价格升序 → 同价按道具 id（modid 之后那段）」；购买请求按商品配方 id 发送，客户端与服务端读同一份数据。
- **界面调整**：购买页与购买预览的单价列前增加货币图标，直接看出这一行付什么；移除底部「需要支付」文本。
- 出售（饰品换内融核心）与强化页逻辑保持不变。

### English

Supported version: Forge 1.20.1.

#### Changed

- **Core Fusion is now a plain number**: item `tcc:core_fusion` removed; Core Fusion exists only as a value (workbench pool, stored amount in the Fusion Vessel). Sell values, upgrade costs and vessel capacity stay the same. Core item stacks in old saves disappear (vanilla handling of removed items); the numeric value is unaffected.
- **Fusion Vessel now only stores/withdraws a number**: no more right-click deposit/extract and no auto-absorb mode. Deposit via the "Upgrade" tab (fill from the workbench pool); withdraw by selling the vessel on the "Sell" tab. The vessel crafting recipe is removed; vessels are loot-only (nether fortress / bastion, end city).
- **Shop "Buy" page is datapack-driven**: items, currencies and prices all come from `data/<ns>/recipes/shop/*.json` (`type: tcc:shop_entry`), defaulting to the original 36 entries. Each entry carries its own `currency` and `price` (global `teshin_shop.currencyItem` config removed); ordering is price ascending, ties by item id (the part after the modid); purchases are sent by recipe id and the client reads the same data as the server.
- **UI**: the unit-price column on both the shop list and the purchase preview now shows the currency icon; the bottom "Need to pay" text is removed.
- Selling (curios to Core Fusion) and the upgrade logic are unchanged.

## v1.6.3-1.20.1

### 中文

适用于 Forge 1.20.1。**强依赖 tcclib 0.1.7**（客户端另需 Photon 1.1.17 + LDLib 1.0.52，经 tcclib 必需前置带出）。

#### 变更

- **工作台进阶特效（Photon）**：舍弃旧 dust 粒子与手绘光柱。泰辛/裂罅四立柱(管线)→核心改**光束**（宽度脉动+UV 流动，裂罅更粗更浓稠）；核心上移并保留自旋+bob+环绕卫星立方体；光刃环改**几何细线环**，卫星沿轨道线环行动；裂罅中心改**深色光柱**（仅工作态）+**间歇细拖尾盘旋入核心**；泰辛保留星火+细线环。全部参数外置 `.fx`（`/photon_editor` 调参 + `/tcc fx reload` 热重载）。
- **GUI 主题重设计（LDLib 增强）**：泰辛商店改**奥罗金浅色圣所**（象牙白/珍珠底+暖金饰边+深青蓝字）并**缩小为合身紧凑面板**；裂罅改**氧化红铁**（maroon-oxblood 底+黄铜/余烬饰边）+ProgressTexture 进度+工作态边缘脉动。浅底文字**去投影**消除虚影；输入框文字加内边距+垂直居中。全部交易逻辑/命中区不变。
- **依赖**：tcclib 改走自有 maven 0.1.7（强依赖）；Photon/LDLib 编译期显式声明、运行期不内嵌（CC BY-NC-SA）。

### English

Supported version: Forge 1.20.1. **Requires tcclib 0.1.7** (client also needs Photon 1.1.17 + LDLib 1.0.52, pulled in as tcclib required deps).

#### Changed

- **Advanced workbench VFX (Photon)**: removed legacy dust particles and hand-drawn pillars. Four pillars/pipes→core now use **beams** (pulsing width + UV flow; Kuva thicker/viscous); core raised, keeps spin+bob+orbiting satellite cubes; blade-ring replaced by **thin geometric line rings** with satellites riding the orbit line; Kuva center now a **deep-colored beam** (working state only) + **intermittent thin trails spiraling into the core**; Teshin keeps sparks + line ring. All params externalized to `.fx` (`/photon_editor` + `/tcc fx reload`).
- **GUI theme redesign (LDLib-enhanced)**: Teshin shop restyled to an **Orokin light sanctum** (ivory/pearl base + warm-gold trim + deep-teal text) and **compacted to a fit-size panel**; Riven restyled to **oxblood iron** (maroon base + brass/ember trim) + ProgressTexture bars + working-state edge pulse. Light-base text **drop-shadow removed** (no ghosting); edit-box text padded + vertically centered. All transaction logic/hitboxes unchanged.
- **Dependencies**: tcclib now via own maven 0.1.7 (required); Photon/LDLib compile-time explicit, not bundled at runtime (CC BY-NC-SA).

## v1.6.2-1.20.1

### 中文

适用于 Forge 1.20.1。

#### 变更

- **方块模型 / GUI 与特效更新**：泰辛工作台与裂罅（赤毒）工作台整体视觉重制。
  - 模型与材质：泰辛台改为奥罗金风（象牙大理石 + 金饰 + 蓝晶立柱 + 悬浮金环），裂罅台改为赤毒风（炮铜铁 + 黄铜 + 红色散热格栅 + 发光管线 + 悬浮红环）；材质图集程序化重绘。
  - 特效：核心贴图改为逐帧脉动的动画能量纹理；悬浮核心新增上下浮动、三颗环绕公转的能量卫星与基座能量光柱；粒子环改为螺旋上升收向核心，泰辛台点缀金色火花。
  - GUI：裂罅工作台界面改赤毒深红主题（渐变面板、饰角、锁定标记、发光进度条），泰辛商店改奥罗金蓝金主题（渐变面板、金色页签下划线与按钮描边）；商店页签条下移，金色顶线成为独立 header。

### English

Supported version: Forge 1.20.1.

#### Changed

- **Block model / GUI and effects update**: full visual revamp of the Teshin and Riven (Kuva) workbenches.
  - Models & textures: Teshin workbench now Orokin-themed (ivory marble + gold trim + blue-crystal pillars + floating gold ring); Riven workbench now Kuva-themed (gunmetal + brass + red heat vents + glowing pipes + floating red ring); texture atlases procedurally repainted.
  - Effects: the core texture is now an animated pulsing energy texture; the floating core gains vertical bob, three orbiting energy satellites and a base energy pillar; particle rings now spiral upward toward the core, with golden sparks on the Teshin bench.
  - GUI: the Riven workbench screen is restyled to a Kuva crimson theme (gradient panel, corner accents, lock glyphs, glowing progress bars); the Teshin shop is restyled to an Orokin blue-gold theme (gradient panel, gold tab underline and button borders); the shop tab bar is shifted down so the gold top line reads as a clean header.

## v1.6.1-1.20.1

### 中文

适用于 Forge 1.20.1。

#### 变更

- **适配 TCC Lib 0.1.5 的变体 id 改造**：变体 id 在库内已收口为 `ResourceLocation`——在 NBT 读取边界一次性 `tryParse`，解析失败即视为「无变体」，`VariantDatapackSource.get(String)` 与裸 path 支持（含跨命名空间按 path 兜底匹配）一并移除。
  - `RivenData.typeOfVariant` / `variantIdFor` 改为收发 `ResourceLocation`。
  - `TccShopEntry`、`TccCreativeTab`、`TeshinJeiRecipes` 的 `VariantStacks.of` 调用改用 `ResourceLocation`。
  - `CurioCombatBuffHandler` 与 `SteelSlash` 里那两个「归一化变体 id、去掉命名空间」的 `pathOf` 辅助已删除，改用 `ResourceLocation#getPath`。
- Fused Critical Core 改为独立必需依赖（随 TCC Lib 0.1.5 一起改走 CurseForge 坐标），不再由 TCC Lib 以 jarJar 内嵌。
- 开发环境修复：本模组没有任何 mixin 类，但 `tcc.mixins.json` 声明了不存在的 `package` 且 `required: true`，会让 dev 服务端在 pre-load 阶段直接失败；已停止注入该配置（将来加 mixin 时按注释恢复）。JEI 的 `mezz_config`（POM 里是 `scope=runtime`）在 `fg.deobf` 包装后不会进 `runtimeClasspath`，已显式补依赖。

#### 注意

- **必须同时把 TCC Lib 升到 0.1.5**：0.1.4 及更早的库没有本次使用的类型，混装会在启动时抛 `NoSuchMethodError`。
- **需要新建存档**：旧存档里以裸 path 保存的 `tcc_variant` 值不再被解析，对应饰体会变成无效变体。

### English

Supported version: Forge 1.20.1.

#### Changed

- **Adapted to the TCC Lib 0.1.5 variant-id rework**: variant ids are now narrowed to `ResourceLocation` — parsed once at the NBT read boundary, with a parse failure meaning "no variant". `VariantDatapackSource.get(String)` and bare-path support (including the cross-namespace path fallback) are gone.
  - `RivenData.typeOfVariant` / `variantIdFor` now take and return `ResourceLocation`.
  - `VariantStacks.of` call sites in `TccShopEntry`, `TccCreativeTab` and `TeshinJeiRecipes` now pass a `ResourceLocation`.
  - The two `pathOf` helpers in `CurioCombatBuffHandler` and `SteelSlash` (which stripped the namespace off a variant id) were removed in favour of `ResourceLocation#getPath`.
- Fused Critical Core is now a standalone required dependency (moved to CurseForge coordinates together with TCC Lib 0.1.5); it is no longer jarJar-embedded by the library.
- Dev-environment fixes: this mod has no mixin classes at all, yet `tcc.mixins.json` declared a non-existent `package` with `required: true`, which made the dev server fail during pre-load; that config is no longer injected (see the comment for how to restore it when mixins are added). JEI's `mezz_config` (`scope=runtime` in its POM) does not reach `runtimeClasspath` once JEI is wrapped in `fg.deobf`, so it is now declared explicitly.

#### Note

- **TCC Lib must be upgraded to 0.1.5**: 0.1.4 and earlier lack the types used here; mixing versions throws `NoSuchMethodError` at startup.
- **A fresh world is required**: `tcc_variant` values saved as bare paths are no longer parsed, so those items become invalid variants.

## v1.6.0-1.20.1

### 中文

适用于 Forge 1.20.1。

#### 变更

- **拆分为三个模组**：本模组只保留枪械饰品线（TACZ Curios），神之键 / 崩坏结晶等饰品迁到 [XLVerGil Baubles](https://www.curseforge.com/minecraft/mc-mods/xlvergil-baubles)，两者共用的基础代码抽成 [TCC Lib](https://www.curseforge.com/minecraft/mc-mods/tcc-lib)（`tcclib`）。三个 jar 需要一起安装。下载地址：[TaczCurios](https://www.curseforge.com/minecraft/mc-mods/taczcurios) / [XLVerGil Baubles](https://www.curseforge.com/minecraft/mc-mods/xlvergil-baubles) / [TCC Lib](https://www.curseforge.com/minecraft/mc-mods/tcc-lib)。
- 依赖结构调整：Fused Critical Core 改为内嵌在 TCC Lib 中，不再需要单独下载；本模组不再内嵌 TCC Lib，改为把 `tcclib` 声明为必需依赖。
- **饰品改为数据包驱动的变体体系**：一个物品按变体定义出多个档位（88 个变体 / 58 个宿主物品），稀有度、栏位、贴图、属性全部由 `data/tcc/curio_variants/*.json` 决定，不再为每个档位单独注册物品。
- 变体贴图改为双层：底层图标 + 稀有度边框（常见 / 罕见 / 稀有 / 史诗 / 裂罅五档），按变体定义的 `rarity` 自动上边框。
- 裂罅改为变体：通用与各枪型的裂罅是 `riven_*` 变体，裂罅类型不再存进 NBT。
- 创造模式物品栏重整：工作方块 + 材料 + 裂罅 + 全部变体，共 94 条，变体条目自带完整 NBT，可直接取用。
- JEI：新增赤毒转换、融合升级、融合容器合成三个配方页；变体注册为物品子类型，不再每个物品只显示一条。
- 商店货币改为由服务端同步到客户端，避免两端显示不一致。
- 新增饰品栏白名单标签 `tcc:common_curios` / `uncommon_curios` / `rare_curios` / `epic_curios` / `rift_curios`，供 L2Hostility 防封印与 GoetyRevelation 防窃取引用。

#### 注意

- **数据格式不兼容**：1.5.7 及更早版本里的独立物品 id（如 `*_prime`）在 1.6.0 中已变成宿主的变体，存档中的旧物品会被视为未知物品；裂罅类型也改由变体 id 表达。建议新开存档，或自行把旧物品换成对应变体。
- 必须同时安装 `tcclib` 0.1.0 及以上版本，缺失时游戏会提示缺少必需依赖。
- 变体定义由客户端直接读取模组 jar 内的资源，服务端下发的数据包仅用于服务端逻辑。

### English

Supported version: Forge 1.20.1.

#### Changes

- **Split into three mods**: this mod keeps only the gun-accessory line (TACZ Curios); the Divine Key / Collapse Crystal curios moved to [XLVerGil Baubles](https://www.curseforge.com/minecraft/mc-mods/xlvergil-baubles), and the shared base code became [TCC Lib](https://www.curseforge.com/minecraft/mc-mods/tcc-lib) (`tcclib`). All three jars must be installed together. Downloads: [TaczCurios](https://www.curseforge.com/minecraft/mc-mods/taczcurios) / [XLVerGil Baubles](https://www.curseforge.com/minecraft/mc-mods/xlvergil-baubles) / [TCC Lib](https://www.curseforge.com/minecraft/mc-mods/tcc-lib).
- Dependency layout changed: Fused Critical Core is now bundled inside TCC Lib and no longer needs a separate download; this mod no longer bundles TCC Lib and instead declares `tcclib` as a required dependency.
- **Curios are now a datapack-driven variant system**: one item defines multiple tiers through variant definitions (88 variants over 58 host items). Rarity, slot, texture and stats all come from `data/tcc/curio_variants/*.json`, so each tier no longer needs its own registered item.
- Variant textures are now two-layered: base icon plus a rarity border (common / uncommon / rare / epic / rift), applied automatically from the variant's `rarity`.
- Rivens are now variants: the generic and per-weapon-type rivens are `riven_*` variants, so the riven type is no longer stored in NBT.
- Reworked the creative tab: workstations, materials, rivens and every variant, 94 entries in total, with each variant entry carrying its full NBT.
- JEI: added Kuva conversion, fusion upgrade and fusion vessel combine categories; variants are registered as item subtypes instead of collapsing to one entry per item.
- Shop currency is now synced from the server instead of being recomputed client-side.
- Added the curio tag whitelists `tcc:common_curios` / `uncommon_curios` / `rare_curios` / `epic_curios` / `rift_curios`, used by L2Hostility's seal protection and GoetyRevelation's steal protection.

#### Notes

- **Incompatible data format**: standalone item ids from 1.5.7 and earlier (e.g. `*_prime`) are now variants of their host item, so old items in a world are seen as unknown items; the riven type is expressed by the variant id as well. Starting a fresh world is recommended, or convert the old items to the matching variants yourself.
- `tcclib` 0.1.0 or newer is required; the loader blocks startup when it is missing.
- Variant definitions are read by the client straight out of the mod jar; server-sent datapacks only drive server-side logic.
## v1.5.7fix-1.20.1

### 中文

适用于 Forge 1.20.1。

#### 修复

- 内嵌的 Fused Critical Core 升级到 1.0.3。1.0.2 只提供带参构造器，在 Forge 47.3.0 及更早的 1.20.1 版本上会以 `NoSuchMethodException` 创建 mod 实例失败，导致 `fusedcritical` 从未加载、暴击相关属性不可用。1.0.3 补上了无参构造器，在全部 1.20.1 Forge 版本上都能正常加载。
- 修复内嵌库元数据中的中文乱码。

#### 注意

- 没有任何游戏内容、数值或数据格式改动。直接替换 1.5.7 的 jar 即可，存档与配置无需处理。

### English

Supported version: Forge 1.20.1.

#### Fixes

- Bundled Fused Critical Core upgraded to 1.0.3. Version 1.0.2 only shipped a parameterized constructor, so on Forge 47.3.0 and earlier 1.20.1 builds the mod container failed to instantiate it with a `NoSuchMethodException` — `fusedcritical` was never loaded and its crit attributes were unavailable. 1.0.3 adds the no-arg constructor and loads on every 1.20.1 Forge build.
- Fixed mojibake in the bundled library's metadata.

#### Notes

- No gameplay, balance or data-format changes. Drop-in replacement for 1.5.7; existing worlds and configs need no action.

## 1.5.7

### 中文

适用于 Forge 1.20.1 / NeoForge 1.21.1（每个平台独立 jar）。

#### 变更

- 重做裂罅词条的刷新算法：词条质量改由「质量落点」决定（`a×b + 0.1×e − 0.1×f + c`）。红条越狠，同一张裂罅上的绿条越强；已锁定的词条不再重掷，只按质量折算进本次计算。落点贴近区间两端时有 50% 几率被直接推到极值。
- 调整裂罅数据包的属性数值池结构：词条由单区间改为 `buff` / `debuff` 两个区间（`debuff` 写成 `buff` 的负值），`sign` 只表示方向，`weight` / `bias` 移除。旧格式数据包不再兼容，8 个内置池已全部重写。
- 调整裂罅工作台的费用：揭晓不再消耗赤毒；循环消耗随循环次数线性递增到上限，每多锁一条词条再翻倍，两者都可在配置里调整。
- 创造模式下揭晓与循环裂罅均不消耗赤毒。

#### 注意

- 1.5.6 及更早版本生成的裂罅词条没有 `ben` 标记，升级后一律按红条显示与结算。

### English

Supported versions: Forge 1.20.1 / NeoForge 1.21.1 (one jar per platform)

#### Changes

- Reworked the riven affix roll algorithm: affix quality now comes from a single landing value (`a×b + 0.1×e − 0.1×f + c`). A harsher red affix lifts the green affixes on the same riven, and locked affixes are never rerolled — only their quality is folded into the calculation. A landing close to either end of the window has a 50% chance to snap to the absolute extreme.
- Restructured the riven datapack pools: each affix now carries a `buff` and a `debuff` band (`debuff` written as the negative of `buff`) instead of a single range, `sign` only marks the direction, and `weight` / `bias` are gone. Datapacks in the old format are no longer supported; all eight bundled pools were rewritten.
- Adjusted riven workbench costs: revealing no longer consumes Kuva; the reroll cost climbs with the roll count up to a cap and doubles for every locked affix, both adjustable in the config.
- Creative mode never consumes Kuva when revealing or rerolling.

#### Note

- Rivens rolled on 1.5.6 or earlier carry no `ben` marker and are treated as red affixes after upgrading.

## 1.5.6hotfix

### 中文

适用于 Forge 1.20.1 / NeoForge 1.21.1（每个平台独立 jar）。

#### 修复

- 补上裂罅工作台（riven_workbench）的合成配方：7 个下界合金块 + 1 个龙首 + 1 个泰辛工作台。1.5.6 的发布 jar 缺这条数据，导致工作台无法合成、JEI 里查不到。
- 调整部分裂罅词条数据包的数值。

### English

Supported versions: Forge 1.20.1 / NeoForge 1.21.1 (one jar per platform)

#### Fixes

- Added the crafting recipe for the riven workbench that was missing from the 1.5.6 release jar: 7 netherite blocks + 1 dragon head + 1 teshin workbench.
- Adjusted some values in the riven affix datapacks.

## 1.5.6

### 中文

适用于 Forge 1.20.1 / NeoForge 1.21.1（每个平台独立 jar）。

#### 更新前必读

等级系统的属性计算方式已变更。从低于 1.5.6 的版本升级时，现有配置中的数值会至少膨胀 10 倍。请检查数据配置，必要时重新生成默认配置。

#### 新内容

##### 裂罅饰品

新增一种饰品类型，分为 7 种武器类型——手枪、步枪、霰弹枪、狙击枪、冲锋枪、机枪与发射器——外加一种通用类型，每种类型拥有独立的词条池。

裂罅掉落时为未揭秘状态，揭示了才会显示词条。未揭秘的裂罅可在下界要塞、堡垒遗迹、末地城和远古城市的战利品箱中找到；掉落概率可配置。

##### 裂罅工作台

- **赤毒转换**：向工作台投入指定材料，即可当场转化为赤毒。下界之星产出 2000 赤毒，龙头 4000，龙蛋 6000，且可一次处理多个。
- **揭示**：揭开一张未揭秘的裂罅，随机生成其词条与数值。
- **循环**：消耗赤毒循环裂罅上的全部词条。每次循环价格都会上涨，也可以额外消耗赤毒锁定部分词条，让它们在循环后保留。

##### JEI 集成

- 新增赤毒转换页面，展示每种材料值多少赤毒。
- 饰品进化路径改为铁砧式布局：左侧为饰品与崩坏结晶，右侧为进化结果，并标注铁砧等级消耗、绑定要求与所需成就。

#### 修复

- 补上裂罅工作台的合成配方。

### English

Supported versions: Forge 1.20.1 / NeoForge 1.21.1 (one jar per platform)

#### Read before updating

The attribute calculation of the level system has changed. When upgrading from a version older than 1.5.6, values in your existing configs will inflate by at least 10x. Please review your data configs and, if necessary, regenerate the default ones.

#### New content

##### Riven curios

A new curio type, split into 7 weapon types — pistol, rifle, shotgun, sniper, SMG, machine gun and launcher — plus one general type, each with its own affix pool.

Rivens drop unidentified, so their affixes stay hidden until revealed. Unidentified rivens can be found in the loot chests of nether fortresses, bastion remnants, end cities and ancient cities; the drop chance is configurable.

##### Riven workbench

- **Kuva conversion**: feed the workbench designated materials to convert them into Kuva on the spot. A nether star yields 2000 Kuva, a dragon head 4000 and a dragon egg 6000, and several can be processed at once.
- **Reveal**: unveil an unidentified riven, rolling its affixes and values.
- **Reroll**: spend Kuva to reroll every affix on a riven. The price rises with each reroll, and you may spend extra Kuva to lock some affixes so they survive the reroll.

##### JEI integration

- New Kuva conversion pages showing how much Kuva each material is worth.
- The curio evolution path now uses an anvil-style layout: the curio and a collapse crystal on the left, the evolution result on the right, with the anvil level cost, the binding requirement and the required advancement spelled out.

#### Fixes

- Added the missing crafting recipe for the Riven Workbench.
