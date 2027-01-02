# 更新日志

发布到 CurseForge 时优先使用本文件中的版本小节，匹配顺序：

1. tag 全名，例如 `## v1.5.6-1.20.1`
2. 去掉前导 `v` 的 tag，例如 `## 1.5.6-1.20.1`
3. gradle.properties 里的 `mod_version`，例如 `## 1.5.6`

同一段落同时用于 GitHub Release 与 CurseForge 的更新说明：发布前改这里就够了，不再从提交历史拼文案。
没有匹配的小节时，站点更新说明回退为按 git 提交生成的分组日志。

发布产物文件名固定为 `<mod_archive_name>-<mod_version>-<minecraft_version>.jar`：`mod_archive_name` 取自 `gradle.properties`（当前为 `Xlvergil Combat Customization`），例如 `Xlvergil Combat Customization-2.0.1-1.20.1.jar`。该前缀只影响出货文件名，与 modid / 资源命名空间解耦。
GitHub Release 附件、CurseForge 文件名统一使用这个名称。
对应的 tag 仍写成 `v<mod_version>-<minecraft_version>`（例如 `v2.0.1-1.20.1`），发布流程用它校验平台。

## v2.0.5-1.20.1

### 中文

适用于 Forge 1.20.1 (Java 17)。建议搭配 XLVLib 0.5.5。

- 冲突组变体合并：14 组 Warframe 互斥改装件改为「同一物品 id + 不同 `xlvlib_variant` 变体」，例如 `primed_counterbalance` 并入 `counterbalance`、`galvanized_acceleration` 并入 `fatal_acceleration`、`spectral_serration` 并入 `rifling`、`ripping_prime` 并入 `shred`、`critical_delay` 并入 `lethal_crit`、`amalgam_barrel_diffusion` 并入 `bullet_spread`、`amalgam_shotgun_barrage` 并入 `shotgun_barrage`、`primed_quickdraw` 并入 `sustained_fire`，以及 `full_capacity` / `loaded_capacity` / `hydraulic_gauge` 各自吸收液压、松弛、极限容量系列变体；同组变体不再能同时安装（17 个独立物品 id 被移除）。
- 半自动炮轰系列（Semi-Rifle / Semi-Pistol / Semi-Shotgun Cannonade）：伤害增幅改为命中结算前（`EntityHurtByGunEvent.Pre`）当场判定——攻击者主手为本次命中的枪、当前扳机为半自动、枪上装有炮轰卡时，按当前融合等级乘算基础伤害；取消 `+伤害` 属性修饰符（`+穿透` 仍为常驻属性修饰符）。安装限制放宽为「枪械可用扳机集合含半自动」（原枪型限制不变），卡面说明更新为「仅半自动扳机生效，其他扳机不生效」。
- Chamber（蓄力装填 / 膛室Prime）与 Synth Charge（合成充能）改为命中 `Pre` 当场判定，不再保留开火快照：Chamber 按主手狙击枪命中时弹匣缺弹 1~2（对应开火前缺弹 ≤ 1）乘算；Synth Charge 按主手手枪命中时弹匣余弹 1 发乘算。

### English

For Forge 1.20.1 (Java 17). Recommended with XLVLib 0.5.5.

- Conflict-group variant merge: 14 Warframe conflict groups now share one item id with different `xlvlib_variant` NBT (e.g. `primed_counterbalance` -> `counterbalance`, `galvanized_acceleration` -> `fatal_acceleration`, `spectral_serration` -> `rifling`, `ripping_prime` -> `shred`, `critical_delay` -> `lethal_crit`, `amalgam_barrel_diffusion` -> `bullet_spread`, `amalgam_shotgun_barrage` -> `shotgun_barrage`, `primed_quickdraw` -> `sustained_fire`; `full_capacity` / `loaded_capacity` / `hydraulic_gauge` absorb the hydraulic / loose / maximum capacity series). Same-group variants can no longer be installed together (17 standalone item ids removed).
- Semi-auto Cannonade series (Semi-Rifle / Semi-Pistol / Semi-Shotgun Cannonade): the damage bonus is now evaluated directly in `EntityHurtByGunEvent.Pre` when the attacker's main-hand gun matches the hit, the current fire mode is Semi-Auto and the card is installed, scaling base damage by the current fusion rank. The `+Damage` attribute modifier is removed (`+Punch Through` remains a permanent attribute modifier). Installation is relaxed to any weapon whose fire mode set contains Semi-Auto (gun-type restriction unchanged); tooltips now state the bonus applies in Semi-Auto only.
- Chamber and Synth Charge are evaluated directly in the hurt `Pre` event without any fire-time snapshot: Chamber applies when the main-hand sniper's magazine is missing 1 or 2 rounds at hit time (equivalent to <= 1 missing before firing); Synth Charge applies when the main-hand pistol's magazine holds 1 round at hit time.

## v2.0.4-1.20.1

### 中文

适用于 Forge 1.20.1 (Java 17)。建议搭配 XLVLib 0.5.3。

- 修正「敏锐主武」和「敏锐手枪」的“多重射击无法变动”实现：改由卡牌数据声明 `taa:bullet_count` 的 ×0 总乘属性修饰符，随卡牌安装挂到武器属性上，不再每 tick 轮询玩家属性。

### English

For Forge 1.20.1 (Java 17). Recommended with XLVLib 0.5.3.

- Fixed the "Multishot cannot be modified" effect on Primary Acuity and Pistol Acuity: it is now a data-driven `taa:bullet_count` multiply-total (×0) weapon attribute modifier attached through the card's attribute modifiers, instead of a per-tick player attribute modifier.

## v2.0.3-1.20.1

### 中文

适用于 Forge 1.20.1 (Java 17)。建议搭配 XLVLib 0.5.3。

- 新增 60 张枪械改装卡，扩充商店卡池和特殊槽组（Exilus）。商店和创造模式物品栏按 XLVLib 的稀有度顺序排列。
- 常见、罕见品质的商店卡不再进入裂罅碎银掉落池。
- 修正「敏锐手枪」和「敏锐主武」的爆头暴击率加成及说明，更新卡牌贴图。增益图标现在显示触发该效果的卡牌。
- 枪械卡的动态数值和触发效果改由 JSON 定义。五张镀层卡恢复叠层，每个强化等级对应独立的状态效果。

### English

For Forge 1.20.1 (Java 17). Recommended with XLVLib 0.5.3.

- Added 60 firearm mods, expanded the shop selection and introduced Exilus slot groups. The shop and creative tab now use XLVLib rarity ordering.
- Common and uncommon shop cards no longer drop from Rift Silver.
- Corrected the headshot critical chance bonuses and tooltips for Pistol Acuity and Primary Acuity. Updated card textures and made buff icons match their source cards.
- Firearm cards now define dynamic values and triggered effects in JSON. Five gilded cards stack again, with a separate status effect for each upgrade rank.

## v2.0.2-1.20.1

### 中文

- 出货 jar 文件名改为 `Xlvergil Combat Customization-<mod_version>-<minecraft_version>.jar`（由 `gradle.properties` 的 `mod_archive_name` 控制）。
- modid 由 `tcc` 改为 `xlcc`：资源命名空间（`assets/xlcc`、`data/xlcc`、`xlcc:` 物品／配方／标签／属性 id）、翻译键前缀（`item.xlcc.*`、`tooltip.xlcc.*` 等）、配置文件（`xlcc-common.toml`）、mixin／refmap 名、数据包与 NBT 字段（`xlvlib_*`、`xlcc_*`）以及 Java 包／类（`com.xlxyvergil.xlcc`、`Xlcc*`）一并迁移。
- 依赖库 modid 由 `tcclib` 改为 `xlvlib`，需搭配新版 XLVLib（0.5.1+）。
- 依赖更新为已发布的 XLVLib 0.5.1（CurseMaven 坐标 `curse.maven:xlvlib-1853695`）；随库获得泰辛工作台极性更换改进：更换极性不再要求槽位为空，改后容量不足时只自动卸下被改极性槽位的卡牌。
- CurseForge 项目 slug 改为 `xlvergilcombatcustomization`：<https://www.curseforge.com/minecraft/mc-mods/xlvergilcombatcustomization>。
- 模组列表描述与 CurseForge 项目简介改写为当前「武器改装卡」定位：不再需要 Curios API，也没有饰品栏／饰品槽。
- 破坏性变更：旧的 `tcc:` 物品、旧数据包与旧配置不会自动迁移，请先备份存档。

### English

- Released jar file name is now `Xlvergil Combat Customization-<mod_version>-<minecraft_version>.jar` (controlled by `mod_archive_name` in `gradle.properties`).
- The mod id changed from `tcc` to `xlcc`: resource namespaces (`assets/xlcc`, `data/xlcc`, `xlcc:` item/recipe/tag/attribute ids), translation key prefixes (`item.xlcc.*`, `tooltip.xlcc.*`, ...), config file (`xlcc-common.toml`), mixin/refmap names, datapack and NBT fields (`xlvlib_*`, `xlcc_*`) and Java packages/classes (`com.xlxyvergil.xlcc`, `Xlcc*`) were migrated together.
- The library mod id changed from `tcclib` to `xlvlib`; install the new XLVLib build (0.5.1+).
- Dependency updated to the published XLVLib 0.5.1 (CurseMaven coordinate `curse.maven:xlvlib-1853695`); includes the library's Teshin workbench polarity change: polarizing no longer requires an empty slot, and when capacity is exceeded only the card in the changed slot is uninstalled automatically.
- CurseForge project slug is now `xlvergilcombatcustomization`: <https://www.curseforge.com/minecraft/mc-mods/xlvergilcombatcustomization>.
- Mod-list description and CurseForge overview rewritten for the current weapon-mod-card version: no Curios API and no accessory slots are required.
- Breaking change: old `tcc:` items, datapacks and configs are not migrated automatically; back up saves first.

## v2.0.1-1.20.1

### 中文

适用于 Forge 1.20.1。需要 XLVLib 0.5.0、TaCZ 1.2.0 或更高、Tacz Attribute Add 1.4.10 或更高。

- 氩晶瞄具、液压准心、雷射瞄具、碎裂射击、尖锐弹药、尖锐子弹的普通触发效果改由卡牌 JSON 的 `xlvlib_triggered_effects` 声明：触发时机、Buff、持续时间、基础等级和每 Rank 增量均可配置；镀层与叠层逻辑保持原实现。
- 裂罅碎银改用 XLVLib 的共享 `xlvlib:rift_silver`，XLCC 通过数据包贡献原有橙卡与枪械卡权重；旧碎银与战利品表不再保留，不迁移旧存档。
- 裂罅池 JSON 必须声明 `result.item` 与 `result.variant`，工作台先抽池再生成对应枪械裂罅。
- 12 个近战卡牌变体及近战裂罅迁至独立模组 XLCustom，其中 6 张近战卡牌的碎银权重由 XLCustom 数据包接回；XLCC 保留枪械与其他改装内容。
- 修复模组显示名中的弯引号编码，修正后为 `Xlvergil’s Combat Customization`。

### English

For Forge 1.20.1. Requires XLVLib 0.5.0, TaCZ 1.2.0 or later, and Tacz Attribute Add 1.4.10 or later.

- Argon Scope, Hydraulic Crosshair, Laser Scope, Fragment Shot, Sharp Ammo, and Sharp Bullet now declare their ordinary triggered buffs in card JSON under `xlvlib_triggered_effects`, including trigger, buff, duration, base level, and per-rank level gain. Gilded and stacking behavior stays on its specialized implementation.
- Rift Silver now uses XLVLib's shared `xlvlib:rift_silver`; XLCC contributes its previous card weights through datapack entries. The legacy silver item and loot table are removed without save migration.
- Riven pools must declare `result.item` and `result.variant`; the workbench reveals the outcome of the pool it rolled.
- The 12 melee card variants and the melee Riven moved to the standalone XLCustom add-on. XLCustom contributes the six melee Rift Silver weights, while XLCC keeps its guns and other modifications.
- Fixed the curly apostrophe encoding in the mod display name to `Xlvergil’s Combat Customization`.

## v2.0.0-1.20.1

### 中文

适用于 Forge 1.20.1。需要 XLVLib 0.4.0、TaCZ 1.2.0 或更高、Tacz Attribute Add 1.4.10 或更高。

- 卡牌从 Curios 饰品迁为可安装到武器的改装件。泰辛工作台提供 8 个普通、1 个特殊、1 个赋能槽；改装属性和效果仅在主手生效。
- XLCC 继续提供卡牌、限制、数值和特殊效果；通用安装、槽位、容量与极性由 XLVLib 提供。普通卡牌宿主直接继承 XLVLib 的 TaCZ 改装件基类。
- 破坏性升级：不迁移旧 Curios 饰品与数据包，或旧库级改装数据。请先备份存档。

### English

For Forge 1.20.1. Requires XLVLib 0.4.0, TaCZ 1.2.0 or later, and Tacz Attribute Add 1.4.10 or later.

- Cards are now installed as weapon mods instead of Curios accessories. The Teshin workbench provides eight normal, one special, and one exilus slot; mod effects apply in the main hand only.
- XLCC still provides cards, restrictions, stats, and special effects. Installation, slots, capacity, and polarity are provided by XLVLib. Standard card hosts extend its TaCZ item base directly.
- Breaking upgrade: old Curios items, datapacks, and legacy library-level modding data are not migrated. Back up your world first.

## v1.6.5-1.20.1

### 中文

适用于 Forge 1.20.1。

#### 修复

- **拆除泰辛工作台会丢失池里的内融核心**：池只存在方块实体的 NBT（`xlvlib_fusion_pool`）里，拆掉时掉落的是不含 NBT 的默认方块物品，池随之销毁。现在与裂罅工作台同一套处理：掉落时把池写进方块物品，重新放置后数字原样回来。
- **泰辛工作台的内融核心池在界面上最多只显示 65535**：池在服务端是 `int`（本身没有实际上的上限），但同步给客户端的数据槽只有 16 位，超过 65535 的部分客户端永远收不到。于是池里攒了几十万核心时界面仍停在 65535，而且「本次消耗」大于 65535 的升级（例如 EPIC 满级 163800）按钮一直是灰的、点了没反应。现在池按完整 32 位同步，读数与可升级判定都跟服务端真实余额一致。
- **裂罅工作台的赤毒超过 42.9 亿后显示回绕**：赤毒在服务端是 `long`（无上限），但同步只用了 2 个 16 位通道（32 位）。赤毒到达 4,294,967,296 时客户端显示归零，洗练按钮随之误判余额不足。现在按完整 64 位同步。

#### 调整

- **内融核心池改为 `long`**：工作台池从 `int`（21 亿上限）改为 `long`，界面读数与「池够不够本次升级」的判定也按完整 64 位同步，不再是 32 位或 16 位。
- **移除融合容器的「取出」功能**：强化页不再接受融合容器，也不能把池里的内融核心灌进容器。核心的流向收拢成两条——卖饰品 / 卖容器入池，升饰品消耗池。容器改为纯战利品：捡到后直接卖掉换成池里的内融核心。
- 融合升级的封顶等级配置上限收紧为 16（取值 0-16；默认值不变：COMMON / UNCOMMON 为 10，RARE / EPIC / RIFT 为 12）。

### English

Supported version: Forge 1.20.1.

#### Fixed

- **Breaking a Teshin Workbench destroyed the Core Fusion stored in its pool**: the pool lives only in the block entity's NBT (`xlvlib_fusion_pool`), and the default block drop carried none of it. It now follows the same rule as the Riven Workbench: the pool is written into the dropped block item and restored when the block is placed again.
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

- **内融核心改为纯数值**：删除物品 `xlcc:core_fusion`，内融核心只作为数值存在（工作台池、融合容器内已存数量）。出售饰品获得的核心数、升级消耗、容器容量都照旧；旧存档背包中的核心物品会消失（原版对缺失物品的处理），数值本身不受影响。
- **融合容器改为纯数值存取**：不再接受右击存入/取出核心，也没有自动吸收模式。存入改走「强化」页从工作台池灌入，取出改走「出售」页卖容器回池。容器合成配方移除，容器只通过战利品获得（下界要塞 / 堡垒遗迹、末地城）。
- **商店购买页改为数据包驱动**：商品、货币、价格全部由 `data/<ns>/recipes/shop/*.json`（`type: xlcc:shop_entry`）决定，默认仍是原来的 36 件商品。每条商品可各自指定 `currency` 与 `price`（不再有全局配置项 `teshin_shop.currencyItem`）；排序为「价格升序 → 同价按道具 id（modid 之后那段）」；购买请求按商品配方 id 发送，客户端与服务端读同一份数据。
- **界面调整**：购买页与购买预览的单价列前增加货币图标，直接看出这一行付什么；移除底部「需要支付」文本。
- 出售（饰品换内融核心）与强化页逻辑保持不变。

### English

Supported version: Forge 1.20.1.

#### Changed

- **Core Fusion is now a plain number**: item `xlcc:core_fusion` removed; Core Fusion exists only as a value (workbench pool, stored amount in the Fusion Vessel). Sell values, upgrade costs and vessel capacity stay the same. Core item stacks in old saves disappear (vanilla handling of removed items); the numeric value is unaffected.
- **Fusion Vessel now only stores/withdraws a number**: no more right-click deposit/extract and no auto-absorb mode. Deposit via the "Upgrade" tab (fill from the workbench pool); withdraw by selling the vessel on the "Sell" tab. The vessel crafting recipe is removed; vessels are loot-only (nether fortress / bastion, end city).
- **Shop "Buy" page is datapack-driven**: items, currencies and prices all come from `data/<ns>/recipes/shop/*.json` (`type: xlcc:shop_entry`), defaulting to the original 36 entries. Each entry carries its own `currency` and `price` (global `teshin_shop.currencyItem` config removed); ordering is price ascending, ties by item id (the part after the modid); purchases are sent by recipe id and the client reads the same data as the server.
- **UI**: the unit-price column on both the shop list and the purchase preview now shows the currency icon; the bottom "Need to pay" text is removed.
- Selling (curios to Core Fusion) and the upgrade logic are unchanged.

## v1.6.3-1.20.1

### 中文

适用于 Forge 1.20.1。**强依赖 xlvlib 0.1.7**（客户端另需 Photon 1.1.17 + LDLib 1.0.52，经 xlvlib 必需前置带出）。

#### 变更

- **工作台进阶特效（Photon）**：舍弃旧 dust 粒子与手绘光柱。泰辛/裂罅四立柱(管线)→核心改**光束**（宽度脉动+UV 流动，裂罅更粗更浓稠）；核心上移并保留自旋+bob+环绕卫星立方体；光刃环改**几何细线环**，卫星沿轨道线环行动；裂罅中心改**深色光柱**（仅工作态）+**间歇细拖尾盘旋入核心**；泰辛保留星火+细线环。全部参数外置 `.fx`（`/photon_editor` 调参 + `/xlcc fx reload` 热重载）。
- **GUI 主题重设计（LDLib 增强）**：泰辛商店改**奥罗金浅色圣所**（象牙白/珍珠底+暖金饰边+深青蓝字）并**缩小为合身紧凑面板**；裂罅改**氧化红铁**（maroon-oxblood 底+黄铜/余烬饰边）+ProgressTexture 进度+工作态边缘脉动。浅底文字**去投影**消除虚影；输入框文字加内边距+垂直居中。全部交易逻辑/命中区不变。
- **依赖**：xlvlib 改走自有 maven 0.1.7（强依赖）；Photon/LDLib 编译期显式声明、运行期不内嵌（CC BY-NC-SA）。

### English

Supported version: Forge 1.20.1. **Requires xlvlib 0.1.7** (client also needs Photon 1.1.17 + LDLib 1.0.52, pulled in as xlvlib required deps).

#### Changed

- **Advanced workbench VFX (Photon)**: removed legacy dust particles and hand-drawn pillars. Four pillars/pipes→core now use **beams** (pulsing width + UV flow; Kuva thicker/viscous); core raised, keeps spin+bob+orbiting satellite cubes; blade-ring replaced by **thin geometric line rings** with satellites riding the orbit line; Kuva center now a **deep-colored beam** (working state only) + **intermittent thin trails spiraling into the core**; Teshin keeps sparks + line ring. All params externalized to `.fx` (`/photon_editor` + `/xlcc fx reload`).
- **GUI theme redesign (LDLib-enhanced)**: Teshin shop restyled to an **Orokin light sanctum** (ivory/pearl base + warm-gold trim + deep-teal text) and **compacted to a fit-size panel**; Riven restyled to **oxblood iron** (maroon base + brass/ember trim) + ProgressTexture bars + working-state edge pulse. Light-base text **drop-shadow removed** (no ghosting); edit-box text padded + vertically centered. All transaction logic/hitboxes unchanged.
- **Dependencies**: xlvlib now via own maven 0.1.7 (required); Photon/LDLib compile-time explicit, not bundled at runtime (CC BY-NC-SA).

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

- **适配 XLV Lib 0.1.5 的变体 id 改造**：变体 id 在库内已收口为 `ResourceLocation`——在 NBT 读取边界一次性 `tryParse`，解析失败即视为「无变体」，`VariantDatapackSource.get(String)` 与裸 path 支持（含跨命名空间按 path 兜底匹配）一并移除。
  - `RivenData.typeOfVariant` / `variantIdFor` 改为收发 `ResourceLocation`。
  - `XlccShopEntry`、`XlccCreativeTab`、`TeshinJeiRecipes` 的 `VariantStacks.of` 调用改用 `ResourceLocation`。
  - `CurioCombatBuffHandler` 与 `SteelSlash` 里那两个「归一化变体 id、去掉命名空间」的 `pathOf` 辅助已删除，改用 `ResourceLocation#getPath`。
- Fused Critical Core 改为独立必需依赖（随 XLV Lib 0.1.5 一起改走 CurseForge 坐标），不再由 XLV Lib 以 jarJar 内嵌。
- 开发环境修复：本模组没有任何 mixin 类，但 `xlcc.mixins.json` 声明了不存在的 `package` 且 `required: true`，会让 dev 服务端在 pre-load 阶段直接失败；已停止注入该配置（将来加 mixin 时按注释恢复）。JEI 的 `mezz_config`（POM 里是 `scope=runtime`）在 `fg.deobf` 包装后不会进 `runtimeClasspath`，已显式补依赖。

#### 注意

- **必须同时把 XLV Lib 升到 0.1.5**：0.1.4 及更早的库没有本次使用的类型，混装会在启动时抛 `NoSuchMethodError`。
- **需要新建存档**：旧存档里以裸 path 保存的 `xlvlib_variant` 值不再被解析，对应饰体会变成无效变体。

### English

Supported version: Forge 1.20.1.

#### Changed

- **Adapted to the XLV Lib 0.1.5 variant-id rework**: variant ids are now narrowed to `ResourceLocation` — parsed once at the NBT read boundary, with a parse failure meaning "no variant". `VariantDatapackSource.get(String)` and bare-path support (including the cross-namespace path fallback) are gone.
  - `RivenData.typeOfVariant` / `variantIdFor` now take and return `ResourceLocation`.
  - `VariantStacks.of` call sites in `XlccShopEntry`, `XlccCreativeTab` and `TeshinJeiRecipes` now pass a `ResourceLocation`.
  - The two `pathOf` helpers in `CurioCombatBuffHandler` and `SteelSlash` (which stripped the namespace off a variant id) were removed in favour of `ResourceLocation#getPath`.
- Fused Critical Core is now a standalone required dependency (moved to CurseForge coordinates together with XLV Lib 0.1.5); it is no longer jarJar-embedded by the library.
- Dev-environment fixes: this mod has no mixin classes at all, yet `xlcc.mixins.json` declared a non-existent `package` with `required: true`, which made the dev server fail during pre-load; that config is no longer injected (see the comment for how to restore it when mixins are added). JEI's `mezz_config` (`scope=runtime` in its POM) does not reach `runtimeClasspath` once JEI is wrapped in `fg.deobf`, so it is now declared explicitly.

#### Note

- **XLV Lib must be upgraded to 0.1.5**: 0.1.4 and earlier lack the types used here; mixing versions throws `NoSuchMethodError` at startup.
- **A fresh world is required**: `xlvlib_variant` values saved as bare paths are no longer parsed, so those items become invalid variants.

## v1.6.0-1.20.1

### 中文

适用于 Forge 1.20.1。

#### 变更

- **拆分为三个模组**：本模组只保留枪械饰品线（TACZ Curios），神之键 / 崩坏结晶等饰品迁到 [XLVerGil Baubles](https://www.curseforge.com/minecraft/mc-mods/xlvergil-baubles)，两者共用的基础代码抽成 [XLV Lib](https://www.curseforge.com/minecraft/mc-mods/xlvlib)（`xlvlib`）。三个 jar 需要一起安装。下载地址：[Xlvergil’s Combat Customization](https://www.curseforge.com/minecraft/mc-mods/xlvergilcombatcustomization) / [XLVerGil Baubles](https://www.curseforge.com/minecraft/mc-mods/xlvergil-baubles) / [XLV Lib](https://www.curseforge.com/minecraft/mc-mods/xlvlib)。
- 依赖结构调整：Fused Critical Core 改为内嵌在 XLV Lib 中，不再需要单独下载；本模组不再内嵌 XLV Lib，改为把 `xlvlib` 声明为必需依赖。
- **饰品改为数据包驱动的变体体系**：一个物品按变体定义出多个档位（88 个变体 / 58 个宿主物品），稀有度、栏位、贴图、属性全部由 `data/xlcc/curio_variants/*.json` 决定，不再为每个档位单独注册物品。
- 变体贴图改为双层：底层图标 + 稀有度边框（常见 / 罕见 / 稀有 / 史诗 / 裂罅五档），按变体定义的 `rarity` 自动上边框。
- 裂罅改为变体：通用与各枪型的裂罅是 `riven_*` 变体，裂罅类型不再存进 NBT。
- 创造模式物品栏重整：工作方块 + 材料 + 裂罅 + 全部变体，共 94 条，变体条目自带完整 NBT，可直接取用。
- JEI：新增赤毒转换、融合升级、融合容器合成三个配方页；变体注册为物品子类型，不再每个物品只显示一条。
- 商店货币改为由服务端同步到客户端，避免两端显示不一致。
- 新增饰品栏白名单标签 `xlcc:common_curios` / `uncommon_curios` / `rare_curios` / `epic_curios` / `rift_curios`，供 L2Hostility 防封印与 GoetyRevelation 防窃取引用。

#### 注意

- **数据格式不兼容**：1.5.7 及更早版本里的独立物品 id（如 `*_prime`）在 1.6.0 中已变成宿主的变体，存档中的旧物品会被视为未知物品；裂罅类型也改由变体 id 表达。建议新开存档，或自行把旧物品换成对应变体。
- 必须同时安装 `xlvlib` 0.1.0 及以上版本，缺失时游戏会提示缺少必需依赖。
- 变体定义由客户端直接读取模组 jar 内的资源，服务端下发的数据包仅用于服务端逻辑。

### English

Supported version: Forge 1.20.1.

#### Changes

- **Split into three mods**: this mod keeps only the gun-accessory line (TACZ Curios); the Divine Key / Collapse Crystal curios moved to [XLVerGil Baubles](https://www.curseforge.com/minecraft/mc-mods/xlvergil-baubles), and the shared base code became [XLV Lib](https://www.curseforge.com/minecraft/mc-mods/xlvlib) (`xlvlib`). All three jars must be installed together. Downloads: [Xlvergil’s Combat Customization](https://www.curseforge.com/minecraft/mc-mods/xlvergilcombatcustomization) / [XLVerGil Baubles](https://www.curseforge.com/minecraft/mc-mods/xlvergil-baubles) / [XLV Lib](https://www.curseforge.com/minecraft/mc-mods/xlvlib).
- Dependency layout changed: Fused Critical Core is now bundled inside XLV Lib and no longer needs a separate download; this mod no longer bundles XLV Lib and instead declares `xlvlib` as a required dependency.
- **Curios are now a datapack-driven variant system**: one item defines multiple tiers through variant definitions (88 variants over 58 host items). Rarity, slot, texture and stats all come from `data/xlcc/curio_variants/*.json`, so each tier no longer needs its own registered item.
- Variant textures are now two-layered: base icon plus a rarity border (common / uncommon / rare / epic / rift), applied automatically from the variant's `rarity`.
- Rivens are now variants: the generic and per-weapon-type rivens are `riven_*` variants, so the riven type is no longer stored in NBT.
- Reworked the creative tab: workstations, materials, rivens and every variant, 94 entries in total, with each variant entry carrying its full NBT.
- JEI: added Kuva conversion, fusion upgrade and fusion vessel combine categories; variants are registered as item subtypes instead of collapsing to one entry per item.
- Shop currency is now synced from the server instead of being recomputed client-side.
- Added the curio tag whitelists `xlcc:common_curios` / `uncommon_curios` / `rare_curios` / `epic_curios` / `rift_curios`, used by L2Hostility's seal protection and GoetyRevelation's steal protection.

#### Notes

- **Incompatible data format**: standalone item ids from 1.5.7 and earlier (e.g. `*_prime`) are now variants of their host item, so old items in a world are seen as unknown items; the riven type is expressed by the variant id as well. Starting a fresh world is recommended, or convert the old items to the matching variants yourself.
- `xlvlib` 0.1.0 or newer is required; the loader blocks startup when it is missing.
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
