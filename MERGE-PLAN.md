# tcc 1.20.1 迁移方案：互斥组 → 变体物品（80 → 57 物品，86 → 63 注册项）

> 本文只描述方案，不含任何落地代码。所有「旧代码是这么做的」均给出 `文件:行`；标「未查到」的是我没有读到证据的地方；标「实测」的是我在本机跑命令/字节码核对过的数据。
>
> 路径约定：
> - 旧工程 `OLD` = `D:\Mods Engineering\TaczCurios\TaczCurios 1.20.1\TaczCurios`
> - 目标工程 `NEW` = `D:\Mods Engineering\TccMods\1.20.1\tcc`
> - 参照工程 `LIB` = `D:\Mods Engineering\TccMods\1.20.1\tcclib`
> - 分析材料 `A1` = `D:\Mods Engineering\TccMods\_split-analysis\conflict-merge-plan.md`，`A2` = `...\variant-porting-contract.md`

---

## 0. 口径、账目与事实核对

### 0.1 数字账（实测，逐项可复核）

| 项 | 旧值 | 新值 | 依据 |
|---|---|---|---|
| `curios:tcc_slot` 标签值 | 81（80 饰品 + `tcc:riven`） | 81 → 57 + `tcc:riven` | `OLD/data/curios/tags/items/tcc_slot.json:4-84`（实测 81 个值，末项 `tcc:riven`） |
| tcc_slot 饰品物品 | 80 | **57** | 80 − 23 合并节省 |
| 互斥组 | 24 条（21 对 + 3 条三成员） | 2 条显式规则 | `OLD/src/main/java/com/xlxyvergil/tcc/config/TaczCuriosConfig.java:2325-2348`（实测 24 行） |
| 组内成员（去重） | 49 | — | 47 在 `tcc_slot` 内 + 2 个神之键不在（见 §0.4） |
| 注册项 | 86 | **63** | 86 = 80 饰品 + 6 个非 `tcc_slot` 注册项（`riven`、`riven_unidentified`、`kongbai_zhijian`、`heaven_fire_judgment`、`heaven_fire_apocalypse`、`heaven_fire_apocalypse_endless`）；63 = 57 + 6，与 86 − 23 = 63 自洽（实测） |

> **订正（Lead 审计）**：注册项一栏原写「85 → 62」。**原 85/62 的偏差来源是漏算 `heaven_fire_apocalypse_endless`** —— 它在 `OLD/src/main/java/com/xlxyvergil/tcc/registries/TccItems.java:233` 是独立字段、`:949` 是独立注册，不属于 `tcc_slot` 的 80 个饰品，但同样是 `Item` 注册项。正确账目：旧 **86 = 80 + 6**，新 **63 = 57 + 6**（23 个旧 id 降级为变体 id，注册项同步减少 23）。全文凡出现「85/62」的账目一律按 86/63 读。

**57 的构成**（把 C14 按裁决拆开之后）：

- 21 个「一对成员」的宿主物品：每个吞掉 1 个成员 → 21 件
- 1 个「三成员」宿主 `steel_slash`：吞掉 2 个成员 → 1 件（steel_slash + sacrifice_steel + gilded_steel_slash）
- 2 个「原 C14 单飞」物品：`lethal_crit`、`critical_delay` → 2 件
- 33 个单变体物品 → 33 件
- 合计 21 + 1 + 2 + 33 = **57**，节省 **23**（即 23 个旧 id 降级为变体 id）

**关键取舍（需上级确认，否则会与「57」对不上）**：`critical_delay` 出现在 3 个组里（`TaczCuriosConfig.java:2338/2339/2340`）。按裁决 2「不据此做连通分量合并」+ 裁决 3 的同类逻辑，本文把 `critical_delay` 从 `lethal_crit` 那一组里也摘出来单飞，只保留 2 条跨物品规则（§2）。若按「一组=一物品」的字面把 `lethal_crit + critical_delay` 也并成一件，结果会是 58 物品 / 64 注册项，与用户给的 57/63 不符。**本文按 57/63 写。**

### 0.2 新物品 id 的命名规则

新物品 id **一律复用「基础变体」的旧 id**，变体 id **一律等于旧 id**。因此：

- 没有引入任何全新 id；57 个新 id 全是旧 id 的子集；
- 消失的 23 个旧 id 仍存在，但只是 `tcc_variant` NBT 里的字符串，不再是 `Item` 注册名；
- 贴图/模型/lang 键/配方名的重命名成本接近 0（§6）。

新物品 id 清单（57）：
`alloy_drill, argon_scope, blaze_storm, bullet_spread, burst_reload, careful_heart, chamber, close_range_shot, condition_overload, corrupt_magazine, critical_delay, deadly_surge, depleted_reload, despicable_acceleration, destruction, dismemberment, evil_accuracy, ferocious_extension, fragment_shot, gilded_marksman, gilded_rifle_aptitude, gilded_shotgun_savvy, heavy_caliber_tag, heavy_firepower, hollow_point, hydraulic_crosshair, infected_magazine, infernal_chamber, kikaku_ichijin, laser_scope, lethal_crit, limit_speed, magazine_boost, malignant_spread, oppression_point, overloaded_magazine, pistol_mastery, prophecy_pact, red_movement_tag, rifling, ripping_prime, sacrifice_oppression, sharp_ammo, sharp_bullet, shotgun_expansion, soldier_basic_tag, split_chamber, steel_slash, sustained_fire, sword_wind, tactical_reload, tandem_magazine, thunder_barrel, ural_wolf_tag, wasp_stinger, weakness_mastery, weakness_sense`（按字母序，57 个）。

### 0.3 稀疏度速查（本方案定义的记号）

| 记号 | 含义 | 旧代码出处 |
|---|---|---|
| `ALL7` | `List.of("pistol","rifle","shotgun","sniper","smg","mg","rpg")` | `OLD/src/main/java/com/xlxyvergil/tcc/util/GunTypeChecker.java:36`（`ALL_GUN_TYPES_LIST`，顺序敏感，`matchesRestriction` 用 `equals` 判定，`BASE:346-355`） |
| `FIVE` | `List.of("rifle","sniper","smg","mg","rpg")` | 各饰品类内联（例 `OLD/src/main/java/com/xlxyvergil/tcc/items/curios/tcc/LethalCrit.java:45`） |
| `MELEE` | `List.of("melee")` | 例 `OLD/src/main/java/com/xlxyvergil/tcc/items/curios/tcc/SteelSlash.java:45` |
| `PISTOL` / `SHOTGUN` / `SNIPER` / `RPG+MG` | 单元素或双元素列表 | 例 `PistolMastery.java:45`、`ThunderBarrel.java:45`、`Chamber.java:67`、`CarefulHeart.java:64` |
| `NONE` | 不覆写 `getWeaponTypeRestriction()`，基类返回 null → 不限 | `OLD/src/main/java/com/xlxyvergil/tcc/items/BaseCurioItem.java:387-390`；唯一实例 `KikakuIchijin`（无覆写，实测） |

### 0.4 与「已裁决事项」相关的事实（必须知情，不是推翻裁决）

1. **裁决 1 的 57/63 成立，但依赖 §0.1 的取舍**：C14 的 6 个成员必须拆成 4 件（`lethal_crit`、`critical_delay` 单飞 + `thunder_barrel*` + `pistol_mastery*`），否则得 58/64。
2. **裁决 2 与实现机制天然吻合**：合并后 21 对组内互斥由基类「同一 Item 全域判重」自动提供（`LIB/src/main/java/com/xlxyvergil/tcclib/items/BaseCurioItem.java:129-148`，跨全部栏位比较 `worn.getItem() == stack.getItem()`）。旧实现只在**同一 slot** 内按注册名扫描（`OLD/items/BaseCurioItem.java:124-162`）。所以显式规则只剩「跨物品」的 2 条，正好就是用户要的那 2 条。
3. **裁决 3 与事实一致**：`heaven_fire_judgment` / `heaven_fire_apocalypse` **不在** `tcc_slot` 标签里（实测：80 饰品清单逐项比对，仅这两项 missing），只在 `curios:tcc_tdk`（`OLD/data/curios/tags/items/tcc_tdk.json`，37 项）。所以它们本来就不进 57 口径，维持不合并 ✓。同族的 `heaven_fire_apocalypse_endless` 同样不在 `tcc_slot`（它在 `tcc_tdk.json:7`），是 §0.1 那 6 个非 `tcc_slot` 注册项之一 —— 它**不是**饰品宿主，而是独立注册的神之键侧物品，不进 57。
4. **裁决 4 有硬证据支撑**：47 个分成员里，**只有 `critical_delay` 的限制与同组其他成员不同**（它是 `ALL7`，而 `lethal_crit` 是 FIVE、`thunder_barrel*` 是 SHOTGUN、`pistol_mastery*` 是 PISTOL，见 §1.3 全表）。同一物品跨变体限制不同 ⇒ **不存在「一个物品一个限制」的实现路径**，必须按变体分派（§3）。`riven_type` 侧另有 8 份池子数据可作轴心：`OLD/data/tcc/riven_pools/{general,rifle,sniper,smg,mg,pistol,shotgun,rpg}.json`（实测 8 个文件，`rifle.json` 内 `type_weights: 120` + 14 条 affix 定义）。
5. **裁决 5 可行**：tcclib 变体层是可变体扩展的，官方给的扩展点是 `VariantDefinition.fromJson` 的「先建基类再拷入子类」路径（`LIB/src/main/java/com/xlxyvergil/tcclib/variant/VariantDefinition.java:83-86`）+ `VariantDatapackSource.setDefinitionFactory`（`LIB/.../VariantDatapackSource.java:89-98`）。**注意 tcclib 自带的 `curio_variants` 数据目录是空的**（实测 LIB 资源里只有 lang 与 1 个 damage_type），80 份变体 JSON 必须由 tcc 自己提供在 `NEW/src/main/resources/data/tcc/curio_variants/`。
6. **「创造页按稀有度分段会失效」只对了一半**：分段本身仍成立，因为 prime 变体和 base 变体稀有度不同（COMMON vs EPIC），只要段内改为发**变体栈**即可。真正失效的是 `output.accept(item)` 这种「注册名即物品」的写法——它会产出**无 NBT 栈**，而合并后无 NBT 栈 = 无变体 = 红名 + 不可装备（`LIB/variant/CurioVariantItem.java:91-98`、`:160-170`）。
7. **lang 实测是 114 个键不是 111**：按 `OLD/assets/tcc/lang/zh_cn.json` 中第三段命中 47 个成员的键逐个数，得 114（含 `effect.tcc.gilded_argon_scope_kill`、`effect.tcc.gilded_hydraulic_crosshair_kill` 这 2 个效果名键和 1 个 `.effect_kill`）。用户口径 111 可能按 `en_us.json` 或已排除效果命名空间；处置方案不依赖这个差额（§6 全部保留、零改名）。

### 0.5 工具限制（复现说明）

`glob` 对含空格路径（`TaczCurios 1.20.1\TaczCurios`）返回 `No files found`，本方案的文件枚举全部用 PowerShell 只读命令完成；内容判断一律以 `read` 工具输出为准（PowerShell `Get-Content` 读 UTF-8 中文会乱码，已验证）。

---

## 1. 57 个新物品的完整映射

### 1.1 宿主物品总表（57 行）

列说明：`变体` 列中每项写成 `变体id(稀有度/限制)`；`旧` 列是它吞掉的旧物品 id 数。

| # | 新物品 id | 宿主类（沿用旧类名，改为继承 tcc 变体基类） | 变体（=旧 id） | 旧 id 数 |
|---|---|---|---|---|
| 1 | `alloy_drill` | `AlloyDrill` | `alloy_drill`(RARE/ALL7) | 1 |
| 2 | `argon_scope` | `ArgonScope` | `argon_scope`(RARE/FIVE), `gilded_argon_scope`(EPIC/FIVE) | 2 |
| 3 | `blaze_storm` | `BlazeStorm` | `blaze_storm`(RARE/ALL7), `blaze_storm_prime`(EPIC/ALL7) | 2 |
| 4 | `bullet_spread` | `BulletSpread` | `bullet_spread`(RARE/PISTOL), `gilded_bullet_spread`(EPIC/PISTOL) | 2 |
| 5 | `burst_reload` | `BurstReload` | `burst_reload`(COMMON/FIVE), `burst_reload_prime`(EPIC/FIVE) | 2 |
| 6 | `careful_heart` | `CarefulHeart` | `careful_heart`(EPIC/RPG+MG) | 1 |
| 7 | `chamber` | `Chamber` | `chamber`(RARE/SNIPER), `chamber_prime`(EPIC/SNIPER) | 2 |
| 8 | `close_range_shot` | `CloseRangeShot` | `close_range_shot`(UNCOMMON/SHOTGUN), `close_combat_prime`(EPIC/SHOTGUN) | 2 |
| 9 | `condition_overload` | `ConditionOverload` | `condition_overload`(RARE/MELEE) | 1 |
| 10 | `corrupt_magazine` | `CorruptMagazine` | `corrupt_magazine`(RARE/FIVE) | 1 |
| 11 | `critical_delay` | `CriticalDelay` | `critical_delay`(RARE/ALL7) | 1 |
| 12 | `deadly_surge` | `DeadlySurge` | `deadly_surge`(RARE/PISTOL) | 1 |
| 13 | `depleted_reload` | `DepletedReload` | `depleted_reload`(RARE/SNIPER) | 1 |
| 14 | `despicable_acceleration` | `DespicableAcceleration` | `despicable_acceleration`(RARE/FIVE) | 1 |
| 15 | `destruction` | `Destruction` | `destruction`(RARE/SHOTGUN), `destruction_prime`(EPIC/SHOTGUN) | 2 |
| 16 | `dismemberment` | `Dismemberment` | `dismemberment`(COMMON/MELEE) | 1 |
| 17 | `evil_accuracy` | `EvilAccuracy` | `evil_accuracy`(RARE/ALL7) | 1 |
| 18 | `ferocious_extension` | `FerociousExtension` | `ferocious_extension`(UNCOMMON/ALL7) | 1 |
| 19 | `fragment_shot` | `FragmentShot` | `fragment_shot`(COMMON/SHOTGUN) | 1 |
| 20 | `gilded_marksman` | `GildedMarksman` | `gilded_marksman`(EPIC/PISTOL) | 1 |
| 21 | `gilded_rifle_aptitude` | `GildedRifleAptitude` | `gilded_rifle_aptitude`(EPIC/FIVE) | 1 |
| 22 | `gilded_shotgun_savvy` | `GildedShotgunSavvy` | `gilded_shotgun_savvy`(EPIC/SHOTGUN) | 1 |
| 23 | `heavy_caliber_tag` | `HeavyCaliberTag` | `heavy_caliber_tag`(RARE/FIVE) | 1 |
| 24 | `heavy_firepower` | `HeavyFirepower` | `heavy_firepower`(RARE/PISTOL) | 1 |
| 25 | `hollow_point` | `HollowPoint` | `hollow_point`(RARE/PISTOL) | 1 |
| 26 | `hydraulic_crosshair` | `HydraulicCrosshair` | `hydraulic_crosshair`(COMMON/PISTOL), `gilded_hydraulic_crosshair`(EPIC/PISTOL) | 2 |
| 27 | `infected_magazine` | `InfectedMagazine` | `infected_magazine`(RARE/PISTOL) | 1 |
| 28 | `infernal_chamber` | `InfernalChamber` | `infernal_chamber`(RARE/SHOTGUN), `gilded_infernal_chamber`(EPIC/SHOTGUN) | 2 |
| 29 | `kikaku_ichijin` | `KikakuIchijin` | `kikaku_ichijin`(RIFT_LEGACY/NONE) | 1 |
| 30 | `laser_scope` | `LaserScope` | `laser_scope`(UNCOMMON/SHOTGUN) | 1 |
| 31 | `lethal_crit` | `LethalCrit` | `lethal_crit`(COMMON/FIVE) | 1 |
| 32 | `limit_speed` | `LimitSpeed` | `limit_speed`(UNCOMMON/ALL7) | 1 |
| 33 | `magazine_boost` | `MagazineBoost` | `magazine_boost`(COMMON/FIVE), `magazine_boost_prime`(EPIC/FIVE) | 2 |
| 34 | `malignant_spread` | `MalignantSpread` | `malignant_spread`(RARE/SHOTGUN) | 1 |
| 35 | `oppression_point` | `OppressionPoint` | `oppression_point`(COMMON/MELEE), `oppression_point_prime`(EPIC/MELEE) | 2 |
| 36 | `overloaded_magazine` | `OverloadedMagazine` | `overloaded_magazine`(RARE/SHOTGUN) | 1 |
| 37 | `pistol_mastery` | `PistolMastery` | `pistol_mastery`(COMMON/PISTOL), `pistol_mastery_prime`(EPIC/PISTOL) | 2 |
| 38 | `prophecy_pact` | `ProphecyPact` | `prophecy_pact`(COMMON/PISTOL) | 1 |
| 39 | `red_movement_tag` | `RedMovementTag` | `red_movement_tag`(UNCOMMON/ALL7) | 1 |
| 40 | `rifling` | `Rifling` | `rifling`(UNCOMMON/FIVE), `merged_rifling`(EPIC/FIVE) | 2 |
| 41 | `ripping_prime` | `RippingPrime` | `ripping_prime`(EPIC/FIVE) | 1 |
| 42 | `sacrifice_oppression` | `SacrificeOppression` | `sacrifice_oppression`(EPIC/MELEE) | 1 |
| 43 | `sharp_ammo` | `SharpAmmo` | `sharp_ammo`(UNCOMMON/PISTOL) | 1 |
| 44 | `sharp_bullet` | `SharpBullet` | `sharp_bullet`(UNCOMMON/FIVE) | 1 |
| 45 | `shotgun_expansion` | `ShotgunExpansion` | `shotgun_expansion`(COMMON/SHOTGUN), `shotgun_expansion_prime`(EPIC/SHOTGUN) | 2 |
| 46 | `soldier_basic_tag` | `SoldierBasicTag` | `soldier_basic_tag`(UNCOMMON/ALL7), `soldier_specific_tag`(EPIC/ALL7) | 2 |
| 47 | `split_chamber` | `SplitChamber` | `split_chamber`(RARE/FIVE), `gilded_split_chamber`(EPIC/FIVE) | 2 |
| 48 | `steel_slash` | `SteelSlash` | `steel_slash`(COMMON/MELEE), `sacrifice_steel`(EPIC/MELEE), `gilded_steel_slash`(EPIC/MELEE) | 3 |
| 49 | `sustained_fire` | `SustainedFire` | `sustained_fire`(COMMON/PISTOL) | 1 |
| 50 | `sword_wind` | `SwordWind` | `sword_wind`(COMMON/MELEE), `sword_wind_prime`(EPIC/MELEE) | 2 |
| 51 | `tactical_reload` | `TacticalReload` | `tactical_reload`(UNCOMMON/SHOTGUN), `tactical_reload_prime`(EPIC/SHOTGUN) | 2 |
| 52 | `tandem_magazine` | `TandemMagazine` | `tandem_magazine`(COMMON/PISTOL), `tandem_magazine_prime`(EPIC/PISTOL) | 2 |
| 53 | `thunder_barrel` | `ThunderBarrel` | `thunder_barrel`(COMMON/SHOTGUN), `thunder_barrel_prime`(EPIC/SHOTGUN) | 2 |
| 54 | `ural_wolf_tag` | `UralWolfTag` | `ural_wolf_tag`(UNCOMMON/ALL7) | 1 |
| 55 | `wasp_stinger` | `WaspStinger` | `wasp_stinger`(UNCOMMON/PISTOL) | 1 |
| 56 | `weakness_mastery` | `WeaknessMastery` | `weakness_mastery`(UNCOMMON/PISTOL), `weakness_mastery_prime`(EPIC/PISTOL) | 2 |
| 57 | `weakness_sense` | `WeaknessSense` | `weakness_sense`(RARE/FIVE) | 1 |

变体数合计：21×2 + 1×3 + 2×1 + 33×1 = 80 ✓（57 个新 id 覆盖旧 80 个 id）。
宿主类合计 57 个（旧 80 个类里 23 个被删：`SoldierSpecificTag`、`TacticalReloadPrime`、`BurstReloadPrime`、`TandemMagazinePrime`、`ShotgunExpansionPrime`、`MagazineBoostPrime`、`MergedRifling`、`SwordWindPrime`、`BlazeStormPrime`、`OppressionPointPrime`、`ChamberPrime`、`CloseCombatPrime`、`GildedArgonScope`、`DestructionPrime`、`WeaknessMasteryPrime`、`GildedHydraulicCrosshair`、`GildedSplitChamber`、`GildedInfernalChamber`、`GildedBulletSpread`、`ThunderBarrelPrime`、`PistolMasteryPrime`、`SacrificeSteel`、`GildedSteelSlash`）。

### 1.2 旧 80 id → 新 (物品, 变体) 逐条映射 + 三处数据对账

列说明：
- `限制` 取自各类的 `getWeaponTypeRestriction()`（行号见 §1.3 全表）
- `loot` = `OLD/data/tcc/loot_tables/rift_silver_curios.json` 的权重（`-` = 不在表内）
- `shop` = `OLD/src/main/java/com/xlxyvergil/tcc/shop/TccShopCatalog.java` 的 tier（`-` = 不在）
- `tab` = `OLD/src/main/java/com/xlxyvergil/tcc/creativetab/TccCreativeTab.java` 的分段（行号）
- 稀有度来源：`OLD/src/main/java/com/xlxyvergil/tcc/registries/TccItems.java` 各声明的 `.rarity(...)`

| 旧 id | 稀有度 | 限制 | 新归属（物品#变体） | loot | shop | tab |
|---|---|---|---|---|---|---|
| `soldier_basic_tag` | UNCOMMON | ALL7 | `soldier_basic_tag#soldier_basic_tag` | - | t12 | UNCOMMON :52 |
| `soldier_specific_tag` | EPIC | ALL7 | `soldier_basic_tag#soldier_specific_tag` | 198 | - | EPIC :91 |
| `tactical_reload` | UNCOMMON | SHOTGUN | `tactical_reload#tactical_reload` | - | t12 | UNCOMMON :60 |
| `tactical_reload_prime` | EPIC | SHOTGUN | `tactical_reload#tactical_reload_prime` | 198 | - | EPIC :101 |
| `burst_reload` | COMMON | FIVE | `burst_reload#burst_reload` | - | t2 | COMMON :36 |
| `burst_reload_prime` | EPIC | FIVE | `burst_reload#burst_reload_prime` | 198 | - | EPIC :100 |
| `tandem_magazine` | COMMON | PISTOL | `tandem_magazine#tandem_magazine` | - | t2 | COMMON :42 |
| `tandem_magazine_prime` | EPIC | PISTOL | `tandem_magazine#tandem_magazine_prime` | 198 | - | EPIC :104 |
| `shotgun_expansion` | COMMON | SHOTGUN | `shotgun_expansion#shotgun_expansion` | - | t2 | COMMON :40 |
| `shotgun_expansion_prime` | EPIC | SHOTGUN | `shotgun_expansion#shotgun_expansion_prime` | 198 | - | EPIC :102 |
| `magazine_boost` | COMMON | FIVE | `magazine_boost#magazine_boost` | - | t2 | COMMON :41 |
| `magazine_boost_prime` | EPIC | FIVE | `magazine_boost#magazine_boost_prime` | 198 | - | EPIC :103 |
| `rifling` | UNCOMMON | FIVE | `rifling#rifling` | - | t12 | UNCOMMON :57 |
| `merged_rifling` | EPIC | FIVE | `rifling#merged_rifling` | 198 | - | EPIC :92 |
| `sword_wind` | COMMON | MELEE | `sword_wind#sword_wind` | - | t2 | COMMON :39 |
| `sword_wind_prime` | EPIC | MELEE | `sword_wind#sword_wind_prime` | 198 | - | EPIC :99 |
| `blaze_storm` | RARE | ALL7 | `blaze_storm#blaze_storm` | 2025 | - | RARE :70 |
| `blaze_storm_prime` | EPIC | ALL7 | `blaze_storm#blaze_storm_prime` | 198 | - | EPIC :94 |
| `oppression_point` | COMMON | MELEE | `oppression_point#oppression_point` | - | t2 | COMMON :38 |
| `oppression_point_prime` | EPIC | MELEE | `oppression_point#oppression_point_prime` | 198 | - | EPIC :98 |
| `chamber` | RARE | SNIPER | `chamber#chamber` | 2025 | t48 | RARE :74 |
| `chamber_prime` | EPIC | SNIPER | `chamber#chamber_prime` | 198 | - | EPIC :97 |
| `close_range_shot` | UNCOMMON | SHOTGUN | `close_range_shot#close_range_shot` | - | t12 | UNCOMMON :58 |
| `close_combat_prime` | EPIC | SHOTGUN | `close_range_shot#close_combat_prime` | 198 | - | EPIC :96 |
| `argon_scope` | RARE | FIVE | `argon_scope#argon_scope` | 2025 | - | RARE :87 |
| `gilded_argon_scope` | EPIC | FIVE | `argon_scope#gilded_argon_scope` | 110 | - | 镀层 :113 |
| `destruction` | RARE | SHOTGUN | `destruction#destruction` | 2025 | t48 | RARE :85 |
| `destruction_prime` | EPIC | SHOTGUN | `destruction#destruction_prime` | 198 | - | EPIC :105 |
| `weakness_mastery` | UNCOMMON | PISTOL | `weakness_mastery#weakness_mastery` | - | t12 | UNCOMMON :61 |
| `weakness_mastery_prime` | EPIC | PISTOL | `weakness_mastery#weakness_mastery_prime` | 198 | - | EPIC :107 |
| `hydraulic_crosshair` | COMMON | PISTOL | `hydraulic_crosshair#hydraulic_crosshair` | - | t6 | COMMON :49 |
| `gilded_hydraulic_crosshair` | EPIC | PISTOL | `hydraulic_crosshair#gilded_hydraulic_crosshair` | 110 | - | 镀层 :116 |
| `split_chamber` | RARE | FIVE | `split_chamber#split_chamber` | 2025 | t48 | RARE :76 |
| `gilded_split_chamber` | EPIC | FIVE | `split_chamber#gilded_split_chamber` | 110 | - | 镀层 :114 |
| `infernal_chamber` | RARE | SHOTGUN | `infernal_chamber#infernal_chamber` | 2025 | - | RARE :78 |
| `gilded_infernal_chamber` | EPIC | SHOTGUN | `infernal_chamber#gilded_infernal_chamber` | 110 | - | 镀层 :115 |
| `bullet_spread` | RARE | PISTOL | `bullet_spread#bullet_spread` | 2025 | t48 | RARE :81 |
| `gilded_bullet_spread` | EPIC | PISTOL | `bullet_spread#gilded_bullet_spread` | 110 | - | 镀层 :117 |
| `thunder_barrel` | COMMON | SHOTGUN | `thunder_barrel#thunder_barrel` | - | t6 | COMMON :44 |
| `thunder_barrel_prime` | EPIC | SHOTGUN | `thunder_barrel#thunder_barrel_prime` | 198 | - | EPIC :106 |
| `pistol_mastery` | COMMON | PISTOL | `pistol_mastery#pistol_mastery` | - | t6 | COMMON :45 |
| `pistol_mastery_prime` | EPIC | PISTOL | `pistol_mastery#pistol_mastery_prime` | 198 | - | EPIC :108 |
| `steel_slash` | COMMON | MELEE | `steel_slash#steel_slash` | - | t6 | COMMON :46 |
| `sacrifice_steel` | EPIC | MELEE | `steel_slash#sacrifice_steel` | 198 | - | EPIC :110 |
| `gilded_steel_slash` | EPIC | MELEE | `steel_slash#gilded_steel_slash` | 110 | - | 镀层 :118 |
| `lethal_crit` | COMMON | FIVE | `lethal_crit#lethal_crit` | - | t6 | COMMON :43 |
| `critical_delay` | RARE | ALL7 | `critical_delay#critical_delay` | 2025 | - | RARE :83 |
| `heavy_caliber_tag` | RARE | FIVE | `heavy_caliber_tag#heavy_caliber_tag` | 2025 | - | RARE :67 |
| `red_movement_tag` | UNCOMMON | ALL7 | `red_movement_tag#red_movement_tag` | - | t12 | UNCOMMON :53 |
| `ural_wolf_tag` | UNCOMMON | ALL7 | `ural_wolf_tag#ural_wolf_tag` | - | t12 | UNCOMMON :54 |
| `alloy_drill` | RARE | ALL7 | `alloy_drill#alloy_drill` | 2025 | t48 | RARE :69 |
| `careful_heart` | EPIC | RPG+MG | `careful_heart#careful_heart` | 198 | - | EPIC :93 |
| `despicable_acceleration` | RARE | FIVE | `despicable_acceleration#despicable_acceleration` | 2025 | - | RARE :68 |
| `ripping_prime` | EPIC | FIVE | `ripping_prime#ripping_prime` | 198 | - | EPIC :95 |
| `evil_accuracy` | RARE | ALL7 | `evil_accuracy#evil_accuracy` | 2025 | t48 | RARE :71 |
| `limit_speed` | UNCOMMON | ALL7 | `limit_speed#limit_speed` | - | t12 | UNCOMMON :55 |
| `ferocious_extension` | UNCOMMON | ALL7 | `ferocious_extension#ferocious_extension` | - | t12 | UNCOMMON :56 |
| `heavy_firepower` | RARE | PISTOL | `heavy_firepower#heavy_firepower` | 2025 | - | RARE :72 |
| `wasp_stinger` | UNCOMMON | PISTOL | `wasp_stinger#wasp_stinger` | - | t12 | UNCOMMON :59 |
| `prophecy_pact` | COMMON | PISTOL | `prophecy_pact#prophecy_pact` | - | t2 | COMMON :35 |
| `malignant_spread` | RARE | SHOTGUN | `malignant_spread#malignant_spread` | 2025 | - | RARE :73 |
| `corrupt_magazine` | RARE | FIVE | `corrupt_magazine#corrupt_magazine` | 2025 | - | RARE :75 |
| `overloaded_magazine` | RARE | SHOTGUN | `overloaded_magazine#overloaded_magazine` | 2025 | - | RARE :77 |
| `sustained_fire` | COMMON | PISTOL | `sustained_fire#sustained_fire` | - | t2 | COMMON :37 |
| `infected_magazine` | RARE | PISTOL | `infected_magazine#infected_magazine` | 2025 | - | RARE :79 |
| `deadly_surge` | RARE | PISTOL | `deadly_surge#deadly_surge` | 2025 | - | RARE :80 |
| `depleted_reload` | RARE | SNIPER | `depleted_reload#depleted_reload` | 2025 | - | RARE :82 |
| `kikaku_ichijin` | RIFT_LEGACY | NONE | `kikaku_ichijin#kikaku_ichijin` | - | - | 裂罅段 :126 |
| `weakness_sense` | RARE | FIVE | `weakness_sense#weakness_sense` | 2025 | t48 | RARE :84 |
| `hollow_point` | RARE | PISTOL | `hollow_point#hollow_point` | 2025 | - | RARE :86 |
| `dismemberment` | COMMON | MELEE | `dismemberment#dismemberment` | - | t6 | COMMON :47 |
| `sacrifice_oppression` | EPIC | MELEE | `sacrifice_oppression#sacrifice_oppression` | 198 | - | EPIC :109 |
| `sharp_bullet` | UNCOMMON | FIVE | `sharp_bullet#sharp_bullet` | - | t24 | UNCOMMON :62 |
| `laser_scope` | UNCOMMON | SHOTGUN | `laser_scope#laser_scope` | - | t24 | UNCOMMON :63 |
| `fragment_shot` | COMMON | SHOTGUN | `fragment_shot#fragment_shot` | - | t6 | COMMON :48 |
| `sharp_ammo` | UNCOMMON | PISTOL | `sharp_ammo#sharp_ammo` | - | t24 | UNCOMMON :64 |
| `gilded_rifle_aptitude` | EPIC | FIVE | `gilded_rifle_aptitude#gilded_rifle_aptitude` | 110 | - | 镀层 :119 |
| `gilded_shotgun_savvy` | EPIC | SHOTGUN | `gilded_shotgun_savvy#gilded_shotgun_savvy` | 110 | - | 镀层 :120 |
| `gilded_marksman` | EPIC | PISTOL | `gilded_marksman#gilded_marksman` | 110 | - | 镀层 :121 |
| `condition_overload` | RARE | MELEE | `condition_overload#condition_overload` | 2025 | - | RARE :88 |

计数核对（实测）：loot 22（2025）+ 20（198）+ 9（110）= 51 条，其中命中 47 成员 **31** 条；shop 条目 35（t2:8、t6:7、t12:9、t24:4、t48:7），其中命中成员 **20**；tab 分段命中成员 **49** = COMMON 15 中 11 + UNCOMMON 13 中 6 + RARE 22 中 8 + EPIC 20 中 17 + 镀层 9 中 6 + 裂罅 4 中 1。

### 1.3 枪型限制全表（80 个类的 `getWeaponTypeRestriction()` 覆写行号）

| 类 | 行 | 返回 | 类 | 行 | 返回 |
|---|---|---|---|---|---|
| AlloyDrill | 48 | ALL7 | ArgonScope | 34 | FIVE |
| BlazeStorm | 58 | ALL7 | BlazeStormPrime | 58 | ALL7 |
| BulletSpread | 45 | PISTOL | BurstReload | 46 | FIVE |
| BurstReloadPrime | 46 | FIVE | CarefulHeart | 64 | RPG+MG |
| Chamber | 67 | SNIPER | ChamberPrime | 65 | SNIPER |
| CloseCombatPrime | 58 | SHOTGUN | CloseRangeShot | 59 | SHOTGUN |
| ConditionOverload | 45 | MELEE | CorruptMagazine | 50 | FIVE |
| CriticalDelay | 51 | **ALL7** | DeadlySurge | 48 | PISTOL |
| DepletedReload | 49 | SNIPER | DespicableAcceleration | 86 | FIVE |
| Destruction | 45 | SHOTGUN | DestructionPrime | 45 | SHOTGUN |
| Dismemberment | 45 | MELEE | EvilAccuracy | 49 | ALL7 |
| FerociousExtension | 43 | ALL7 | FragmentShot | 34 | SHOTGUN |
| GildedArgonScope | 36 | FIVE | GildedBulletSpread | 45 | PISTOL |
| GildedHydraulicCrosshair | 36 | PISTOL | GildedInfernalChamber | 45 | SHOTGUN |
| GildedMarksman | 32 | PISTOL | GildedRifleAptitude | 32 | FIVE |
| GildedShotgunSavvy | 44 | SHOTGUN | GildedSplitChamber | 45 | FIVE |
| GildedSteelSlash | 45 | MELEE | HeavyCaliberTag | 75 | FIVE |
| HeavyFirepower | 52 | PISTOL | HollowPoint | 51 | PISTOL |
| HydraulicCrosshair | 34 | PISTOL | InfectedMagazine | 52 | PISTOL |
| InfernalChamber | 44 | SHOTGUN | KikakuIchijin | — | NONE（无覆写） |
| LaserScope | 47 | SHOTGUN | LethalCrit | 45 | FIVE |
| LimitSpeed | 44 | ALL7 | MagazineBoost | 43 | FIVE |
| MagazineBoostPrime | 45 | FIVE | MalignantSpread | 53 | SHOTGUN |
| MergedRifling | 73 | FIVE | OppressionPoint | 58 | MELEE |
| OppressionPointPrime | 60 | MELEE | OverloadedMagazine | 50 | SHOTGUN |
| PistolMastery | 45 | PISTOL | PistolMasteryPrime | 45 | PISTOL |
| ProphecyPact | 48 | PISTOL | RedMovementTag | 42 | ALL7 |
| Rifling | 64 | FIVE | RippingPrime | 48 | FIVE |
| SacrificeOppression | 92 | MELEE | SacrificeSteel | 73 | MELEE |
| SharpAmmo | 34 | PISTOL | SharpBullet | 34 | FIVE |
| ShotgunExpansion | 44 | SHOTGUN | ShotgunExpansionPrime | 42 | SHOTGUN |
| SoldierBasicTag | 46 | ALL7 | SoldierSpecificTag | 44 | ALL7 |
| SplitChamber | 45 | FIVE | SteelSlash | 45 | MELEE |
| SustainedFire | 45 | PISTOL | SwordWind | 62 | MELEE |
| SwordWindPrime | 60 | MELEE | TacticalReload | 45 | SHOTGUN |
| TacticalReloadPrime | 42 | SHOTGUN | TandemMagazine | 44 | PISTOL |
| TandemMagazinePrime | 42 | PISTOL | ThunderBarrel | 45 | SHOTGUN |
| ThunderBarrelPrime | 45 | SHOTGUN | UralWolfTag | 42 | ALL7 |
| WaspStinger | 43 | PISTOL | WeaknessMastery | 45 | PISTOL |
| WeaknessMasteryPrime | 45 | PISTOL | WeaknessSense | 45 | FIVE |

（路径前缀统一为 `OLD/src/main/java/com/xlxyvergil/tcc/items/curios/tcc/`。）
**结论**：只有 `CriticalDelay`（ALL7）与它的两个「原组友」不同；其余 21 对 + 三成员组组内完全一致。这就是「限制必须按变体分派」的唯一硬需求，也是 §3 的动因。

### 1.4 战利品表改造（`OLD/data/tcc/loot_tables/rift_silver_curios.json`，51 条）

现状：单 pool、51 个 entry，形如 `{"type":"minecraft:item","weight":N,"name":"tcc:<id>"}`，**无 functions**（实测）。

改造：31 条命中成员的 entry → `name` 换成宿主 id，并加一个函数把变体写进 NBT：

```json
{
  "type": "minecraft:item",
  "weight": 198,
  "name": "tcc:chamber",
  "functions": [
    { "function": "tcc:set_variant", "variant": "tcc:chamber_prime" }
  ]
}
```

`tcc:set_variant` 不是原版函数，必须像旧工程已有的自定义函数那样注册：照抄 `OLD/src/main/java/com/xlxyvergil/tcc/loot/SetFusionCountFunction.java`（`extends LootItemConditionalFunction`，`run` 里改栈，`getType()` 返回注册类型，`Serializer` 写/读字段）与 `OLD/src/main/java/com/xlxyvergil/tcc/loot/LootTableEventHandler.java:38-46` 的注册方式（`Registry.register(BuiltInRegistries.LOOT_FUNCTION_TYPE, new ResourceLocation("tcc","set_variant"), new LootItemFunctionType(serializer))`——1.20.1 是单参构造 + 该注册表，实测自旧代码）。

**为什么必须在表内完成**：`RiftSilver.java:41-58` 用 `getRandomItems` 拿到栈后直接 `player.getInventory().placeItemBackInInventory(selectedStack)`，只按 `getItem().getDescriptionId().contains("tcc")` 过滤（`:56`），**没有任何补写 NBT 的机会**。

### 1.5 商店改造（`OLD/src/main/java/com/xlxyvergil/tcc/shop/`）

- `TccShopEntry.java:18-20` 的 `stack()` 返回 `new ItemStack(this.item)` —— 合并后这是「无变体栈」，必须改为 `VariantStacks.of(item, variantId)`（`LIB/src/main/java/com/xlxyvergil/tcclib/variant/VariantStacks.java:59-70`）。
- 建议把 record 改成 `TccShopEntry(Item item, String variantId, int cost)`（或存 `ResourceLocation variant`），`stack()` 走 `VariantStacks.of`；`of()` 的签名同步改，`TccShopCatalog.buildEntries()`（`:23-73`）里 20 条受影响条目补变体参数（§1.2 表已给每个 id 的变体）。
- 15 条非成员条目（`prophecy_pact`、`sustained_fire`、`dismemberment`、`fragment_shot`、`wasp_stinger`、`ural_wolf_tag`、`red_movement_tag`、`limit_speed`、`ferocious_extension`、`sharp_bullet`、`laser_scope`、`sharp_ammo`、`alloy_drill`、`evil_accuracy`、`weakness_sense`）**也必须**改成带变体（它们的变体 id 等于自身 id），否则同样无 NBT。
- 购买链路其余部分（`network/ShopPurchaseHandler.java`、`network/ShopBuyC2SPacket.java`、`menu/TccShopMenu.java`、`shop/TccShopMenuProvider.java`）如只消费 `entry.stack()` 则无需改动；`Stack()` 之外若还有别处 `new ItemStack(item)` 构造，S6 片要统一 grep 一遍。

### 1.6 创造页改造（`OLD/src/main/java/com/xlxyvergil/tcc/creativetab/TccCreativeTab.java`）

9 段结构（`:24-26` 方块、`:29-32` 材料、`:35-49` COMMON、`:52-64` UNCOMMON、`:67-88` RARE、`:91-110` EPIC、`:113-121` 镀层、`:124-127` 裂罅、`:131-216` 神之键）。

改造规则：**段结构与行序不变，把每行的 `output.accept(TccItems.X)` 换成 `output.accept(VariantStacks.of(TccItems.<宿主>, "<变体 id>"))`**。因为变体稀有度决定了它出现在哪一段（base 变体在原段、prime 变体在 EPIC 段、gilded 在镀层段），所以 47 个成员行全部变成「发变体栈」，33 个单件行也变成「发自身的变体栈」。代价：前 8 段共 **89 处** `accept` 全改（2 方块 + 4 材料 + 15 + 13 + 22 + 20 + 9 + 4；神之键段 `:131-216` 不动）。

替代/补充手段：tcclib 提供 `VariantTabExpander.registerStacks(tabKey, supplier)`（`LIB/src/main/java/com/xlxyvergil/tcclib/variant/VariantTabExpander.java:54-60`）与 `register(tab, item, series)`（`:40-46`，内部 `VariantStacks.build(item, series)`），可在 tab 重建时按 series 自动填充。但 `build` 会塞进一个 series 的全部变体（含不同稀有度），**会打乱「按稀有度分段」的既有排布**，所以本方案建议：手工 `accept` 变体栈（保排布），只在新增 series 时用 `VariantTabExpander`。

图标：`TccCreativeTab.java:22` `.icon(() -> new ItemStack(TccItems.SOLDIER_BASIC_TAG))` → 也要改成变体栈，否则 tab 图标是个无变体物品（黑名/红名风险，见 §8）。

### 1.7 其它按 id 的数据文件（必须同步，实测 347 个资源 JSON）

| 文件 | 现状 | 改法 |
|---|---|---|
| `OLD/data/curios/tags/items/tcc_slot.json` | 81 值（80 饰品 + riven） | 改成 57 值 + `tcc:riven`；**顺序无关**（tag 是集合） |
| `OLD/data/revelationfix/tags/items/no_stealing.json` | 47 行命中成员 | 改成对应 57 个宿主 id（同一 id 只写一次） |
| `OLD/data/tcc/tags/items/epic_curios.json` | 23 行命中 | 同上，按变体稀有度重新归类（注意：合并后同一 id 可能同时属于 epic 与 common 两个 tag → **tag 语义退化**，需要决定「按宿主 id 归类」并写注释说明，因为 tag 无法表达变体） |
| `OLD/data/tcc/tags/items/common/uncommon/rare_curios.json` | 11/5/8 行 | 同上 |
| `OLD/data/tcc/tags/items/rift_curios.json` | kikaku_ichijin 等 | 不变（无成员） |
| `OLD/data/tcc/loot_tables/rift_silver_curios.json` | 51 条 | §1.4 |
| `OLD/data/tcc/advancements/*.json`（75 个） | 实测：23 个消失 id **一个都没被引用** | 不改 |
| `OLD/data/tcc/recipes/*.json`（8 个根 + `kuva_conversion` 3 个） | 实测：23 个消失 id **零引用** | 不改（但 S6 需确认配方是否引用物品 id，如 `fusion_upgrade.json` 用 FUSION_VESSEL） |
| `OLD/data/tcc/affixes/tcc_slot/attribute/*.json`（36 个） | 引用 `apotheosis:attribute` 类型 + 四个槽标签（例 `critical_chance.json:37-42`），**不按物品 id** | 不改 |
| `OLD/data/tcc/riven_pools/*.json`（8 个） | 按枪型池 + affix 定义（`rifle.json:2-18`），**不按物品 id** | 不改 |
| `OLD/data/tcc/curios/entities/tcc_{slot,3rd,tdk,kb}.json` | 槽位定义 | 不改 |

> 实测证据：对 23 个将消失的 id 在 `OLD/src/main/resources` 全量 `*.json/*.mcmeta`（347 个文件）里按 `"tcc:<id>"` 精确匹配，**每个 id 恰好命中 4 个文件**：`epic_curios.json`、`no_stealing.json`、`rift_silver_curios.json`、`tcc_slot.json`。没有出现在 recipe / advancement / affix / riven_pool 里。这大幅缩小了 §7 S5 的数据改造面。

### 1.8 变体模型与贴图命名（数据层硬规则）

**模型文件名 = `<变体id>_v`。** 57 个宿主 id 与同组「基础变体」id 相同（§0.2），若变体模型再叫 `assets/tcc/models/item/<变体id>.json`，就会和宿主自己的根模型同名互撞（同一路径只能有一份）。所以变体模型统一加 `_v` 后缀：

- 根模型：`assets/tcc/models/item/<宿主id>.json`（57 个）——只有 `overrides`，`layer0` 指向一个**故意不存在**的贴图 `tcc:item/invalid_variant`（仓库里不放这个 png，于是无变体栈稳定渲染成紫黑缺图格）。
- 变体模型：`assets/tcc/models/item/<变体id>_v.json`（80 个）——`layer0` 直接指向旧贴图 `tcc:item/<变体id>`（贴图文件名 = 旧 id，**零改名**，80 个模型复用旧 169 张里的对应 80 张）。
- 每条 `overrides` 形如 `{"predicate":{"tcclib:variant":<值>},"model":"tcc:item/<变体id>_v"}`。

这条与 `xlvb` 同源同规则：`D:\Mods Engineering\TccMods\1.20.1\xlvergilbaubles\src\main\resources\assets\xlvergilbaubles\models\item\aponia.json:6-12` 的 override 指向 `item/aponia_v`，而 `aponia_v.json:1-6` 的 `layer0` 仍是 `item/aponia`；根模型 `layer0` 指向不存在的 `item/invalid_variant`（`aponia.json:4`，该 png 在资源目录里查无此文件）。

**谓词值口径（硬规则，S5 生成脚本必须断言 `modelPredicateValue >= 1.0`）**：`0.0` 只表示「无效变体」，**第一档从 `1.0` 起递增** —— 两档族 `1.0/2.0`，三档族 `1.0/2.0/3.0`。理由链：

1. 库侧规定无效变体的谓词恒返 `0.0F`：`LIB/src/main/java/com/xlxyvergil/tcclib/client/VariantModelProperties.java:26-30`（无变体 NBT / NBT 非法 / 数据包查不到定义 → `VariantPredicateRegistry.DEFAULT_VALUE`），常量值见 `LIB/src/main/java/com/xlxyvergil/tcclib/variant/VariantPredicateRegistry.java:40`（`DEFAULT_VALUE = 0.0F`）。
2. 宿主的 `layer0` 指向不存在的贴图 ⇒ 谓词落 `0.0` 且没有 override 命中时，渲染成缺图格，与「无 NBT = 无效物品」的语义一致。
3. **若第一档也用 `0.0` 并给了贴图**，裸 `give` 出来的无 NBT 物品就和真一档长得一模一样——「无 NBT 不回退」在视觉上作废，只剩 `CurioVariantItem` 的红名与 `canEquip=false` 兜底（`LIB/variant/CurioVariantItem.java:91-98`、`:160-170`），玩家在创造页/背包里分辨不出。
4. 库**不会**替你拦这个错：`VariantDefinition.requireFloat` 只校验「字段存在 / 是数字 / 有限」（`LIB/src/main/java/com/xlxyvergil/tcclib/variant/VariantDefinition.java:285-297`），写 `0.0` 会被静默接受。所以这条只能靠 tcc 侧生成脚本断言，不能指望加载期报错。

---

## 2. `curio_conflicts` 的新形态

### 2.1 结论

- 只保留 **2 条规则**：`critical_delay ↔ thunder_barrel`、`critical_delay ↔ pistol_mastery`。
- 规则粒度是**物品**（自动覆盖该物品全部变体），因此两条规则等价于旧配置的三行 `TaczCuriosConfig.java:2338/2339/2340` 的交集，只砍掉 `lethal_crit` 那一行（`critical_delay` 已单飞，裁决 3 的同类处理）。
- 组内 21 对互斥**不再需要配置**：由「同一 Item 全域判重」隐式提供（§0.4-2）。

> 名称歧义提示：中文「致命一击」字面更像 `lethal_crit`，但旧配置里真正与 `thunder_barrel`、`pistol_mastery` 冲突的是 `critical_delay`（`TaczCuriosConfig.java:2339-2340`）。本方案按配置事实取 `critical_delay`；若用户本意是 `lethal_crit`，只需把规则主体 id 换掉，机制不变。

### 2.2 数据放哪

**tcclib 承载不了**：`LIB` 全源 `grep -i conflict` **0 命中**，`LIB/src/main/java/com/xlxyvergil/tcclib/items/BaseCurioItem.java:35-36` 的 javadoc 明确写「本类不做组表互斥」。所以必须放 tcc 侧。

推荐（与旧实现一致、可热重载）：**tcc 自己的 ForgeConfigSpec**，新段 `curio_conflicts`：

```toml
[curio_conflicts]
	# 格式 "a=b"，两侧为物品注册名（不含命名空间也可，统一按 tcc: 前缀解析）。
	# 规则按物品生效，自动包含该物品的全部变体。
	conflictRules = ["critical_delay=thunder_barrel", "critical_delay=pistol_mastery"]
```

- 类型 `ConfigValue<List<? extends String>>`，默认两条，`Config.Locale` 不涉及。
- 旧先例：`OLD/src/main/java/com/xlxyvergil/tcc/items/BaseCurioItem.java:40-60`（`buildConflictsFromConfig()` 从 `TaczCuriosConfig.COMMON.curioConflicts` 建表）+ `:77-82`（`reloadConflicts()`）。
- 读取：`TccConflictTable`（tcc 侧，静态单例）在 `TaczCurios.java` 的 `ModConfigEvent.Loading/Reloading` 回调里重建（旧写法 `TaczCurios.java:119-120`）；查询键为 `ResourceLocation`（物品 id），不再用注册名字符串。

不推荐但可行：数据包 `data/tcc/variant_conflicts.json` + `AddReloadListenerEvent`。缺点是多一个 reload 监听器，且用户改不了；旧代码本来就走配置，保持一致更省事。

### 2.3 代码怎么读（`canEquip` 覆写）

tcclib 的 `canEquip`（`LIB/items/BaseCurioItem.java:76-83`）只做「槽位允许 + 同 Item 全域判重」。tcc 变体基类再加一层：

```
canEquip(slotContext, stack):
    if (!super.canEquip(slotContext, stack)) return false;      // 槽位 + 同 Item 判重（含变体互斥）
    for (each curio stack worn in 同一 slotId, except self):
        if (TccConflictTable.conflicts(this.getItem(), wornStack.getItem())) return false;
    return true;
```

要点：
1. 只扫**同一 slotId**（与旧行为一致，`OLD/items/BaseCurioItem.java:133-159`），跨槽位不判（旧实现也不判）。
2. 表里查的是**物品 id**，所以 `thunder_barrel#thunder_barrel` 与 `thunder_barrel#thunder_barrel_prime` 会一起被禁，符合旧三行规则（旧配置里 `critical_delay` 同时与两个 thunder 变体冲突）。
3. `thunder_barrel` 与 `pistol_mastery` 内部两个变体之间的互斥由同 Item 判重覆盖，不需要规则。

---

## 3. 枪型限制按变体分派

### 3.1 三条既有路径及其取栈能力

| 路径 | 旧实现 | 能否拿到「当前变体」 |
|---|---|---|
| 实体判定 `matchesRestriction(LivingEntity)` | `OLD/src/main/java/com/xlxyvergil/tcc/items/BaseCurioItem.java:342-356`：读**无参** `getWeaponTypeRestriction()`（`:387-390`） | ❌ 只有 entity |
| 双手判定 `matchesRestrictionEitherHand(LivingEntity)` | `OLD/.../BaseCurioItem.java:363-377` | ❌ |
| 带栈重载 `getWeaponTypeRestriction(ItemStack)` | `OLD/.../BaseCurioItem.java:396-399`（默认转调无参） | ✅（但旧代码里只有 `RivenItem.java:41` 覆写过它） |
| tooltip | `OLD/src/main/java/com/xlxyvergil/tcc/client/CurioFusionTooltipHandler.java:76` 调 `curioItem.getWeaponTypeRestriction(stack)` | ✅ |
| 45 个类内守卫 | 各类 `declareModifiers` 顶部 `if (matchesRestriction(livingEntity))`（实测 45 处，行号见 §3.3） | ❌ |
| 事件处理器 | `OLD/event/CurioCombatEventHandler.java:38` `return curio.matchesRestriction(entity);` | ❌ |

**口径（钉死）**：tooltip 只读 `getWeaponTypeRestriction(ItemStack)`；无参 `getWeaponTypeRestriction()` 只服务实体判定路径（`matchesRestriction` / `matchesRestrictionEitherHand` 内部），不再承载任何提示文案。

**根因**：变体信息只存在于 NBT，而 80% 的调用点只有 `entity`。

### 3.2 新基类的取栈策略（口径已钉死）

`TccVariantCurioItem extends CurioVariantItem` —— **完整类名 `com.xlxyvergil.tcclib.variant.CurioVariantItem`**（不是 `...tcclib.api.items.`：`api/items` 下只有 `IFluidWalk` / `IDamageMitigation` / `IBindable` 三个接口；变体类在 `LIB/src/main/java/com/xlxyvergil/tcclib/variant/CurioVariantItem.java:1`、`:49-51`，可直接 `new`）。本类只做三件事，**不引入第三个方法名**（原方案设想的 `matchesVariantRestriction(entity, stack)` 间接层作废）：

1. **`public List<String> getWeaponTypeRestriction(ItemStack stack)` —— 唯一的按变体分派点**：`definitionOf(stack)` → 变体定义里的枪型列表；无定义返回 `null`。tcclib 父类已有该重载、默认转调无参版本（`LIB/src/main/java/com/xlxyvergil/tcclib/items/BaseCurioItem.java:332-339`），所以在变体基类覆写这一处，**57 个宿主类都不用再各自实现限制**。
2. **限制提示（tooltip）只走带栈版本**：`OLD/src/main/java/com/xlxyvergil/tcc/client/CurioFusionTooltipHandler.java:76` 调的就是 `getWeaponTypeRestriction(stack)`，因此 tooltip 自动跟随变体、零改动；tcclib 自己的限制行同样读带栈版本（`LIB/src/main/java/com/xlxyvergil/tcclib/client/LibClientTooltip.java:159`）。
3. **`public boolean matchesRestriction(LivingEntity)` 与 `protected boolean matchesRestrictionEitherHand(LivingEntity)` 必须整段覆写**（不是「转调父类再补一层」）：在 `entity` 的 curios 里找 `getItem() == this` 的已装备栈，取到则用带栈版本按变体判定；取不到栈则回落到无参版本（无参版本只服务这条实体判定路径，**不覆写、不置 null**）。
   - 为什么必须整段覆写：父类两个方法的内部实现固定读无参 `getWeaponTypeRestriction()`（`LIB/items/BaseCurioItem.java:284-298`、`:305-319`），根本拿不到栈；只改无参的返回值会把一件物品的所有变体压成同一个答案。
   - 取不到栈时**从宽（返回 true）并打一次 DEBUG 日志**：无栈场景只出现在非装备上下文的调用点（`OLD/event/CurioCombatEventHandler.java:38` 一类），从宽不会让配错枪的属性生效（属性声明与事件主路径都走带栈版本），从严反而会让某些事件触发器假失败。
   - 遍历 entity curios 的具体 API 名以 S3 片读 tcclib/Curios 实际签名为准（旧写法见 `OLD/items/BaseCurioItem.java:208-227`）；**本方案未逐字核实该 API 调用，标为待实测**（附录 B-1）。

### 3.3 改动点清单（文件:行）

| # | 文件:行 | 现状 | 改法 |
|---|---|---|---|
| 1 | `NEW/.../items/variant/TccVariantCurioItem.java`（新建） | — | 上述 3 件事 + 守卫集中 |
| 2 | `OLD/items/BaseCurioItem.java:342-356` | 无参限制判定 | 被 tcclib `BaseCurioItem.java:284-298` 取代；tcc 基类**整段覆写**（§3.2-3） |
| 3 | `OLD/items/BaseCurioItem.java:363-377` | 双手判定 | tcc 基类**整段覆写**（tcclib 版在 `:305-319`，protected 可覆写；§3.2-3） |
| 4 | `OLD/items/BaseCurioItem.java:396-399` | 带栈默认转调 | tcc 基类实现（§3.2-1）：唯一的变体分派点，tooltip 只读它 |
| 5 | `OLD/client/CurioFusionTooltipHandler.java:76` | `getWeaponTypeRestriction(stack)` | **不用改**，自动跟随变体；但 `:102-110` 的稀有度名分派要改（§4.4） |
| 6 | 57 个宿主类（原 45 个内容类）的 `declareModifiers` 顶部守卫 | `if (matchesRestriction(livingEntity))` | **删掉**，改由 tcc 基类统一在 `declareVariantModifiers` 入口用**带栈**版本判定（`LIB/variant/CurioVariantItem.java:181-188` → `:196-197` 扩展点），内容类只保留「额外条件」 |
| 7 | `Chamber.java:36` / `ChamberPrime.java:34` | `matchesRestriction(...) && GunTypeChecker.isHoldingGunWithFullMagazine(...)` | 保留后半段，前半段删（基类已判） |
| 8 | `OLD/event/CurioCombatEventHandler.java:38` | `curio.matchesRestriction(entity)` | 争取改带栈调用（需读该方法上下文 20-45 行确认能否拿到栈）；不能则依赖 §3.2-3 的从宽回退，并在 S3 记录 |
| 9 | 神之键 30+ 类的同款守卫（`OLD/items/curios/bound/*.java`，行号见 §3.4） | `matchesRestriction(livingEntity)` | **不动**：神之键不合并，继续继承 tcclib `BaseCurioItem`（非变体类），其无参 `getWeaponTypeRestriction()` 覆写照旧生效 |

> 为什么神之键不继承新基类：`CurioVariantItem` 对「无变体」的栈会返回红名 + `tooltip.tcclib.invalid_variant`，且 `canEquip` 直接 false（`LIB/variant/CurioVariantItem.java:91-98`、`:160-170`）。神之键没有变体 NBT，必须留在纯 `BaseCurioItem` 上。**因此 tcc 会同时存在两个基类**：变体侧 **57 个宿主全部**用 `TccVariantCurioItem`——其中 **22 个是多变体宿主**（21 个两成员组 + `steel_slash` 三成员组），另 **35 个是单变体宿主**（含 `lethal_crit`、`critical_delay` 两个原 C14 单飞），这 35 个同样必须用变体基类：它们的裸物品没有变体 NBT 就 `canEquip=false`、且只能靠变体定义拿到名字/稀有度/限制；神之键/其它 30+ 个用 tcclib `BaseCurioItem`。

### 3.4 神之键侧调用点（仅备案，不改）

`matchesRestriction(livingEntity)`：AoMie:59、DuchenZhiYu:63、Fanxing:46、Fusheng:59、HeavenFireApocalypse:64、HeavenFireJudgment:52、Hua:63、HuajieZhiyan:59、JudgementKey:42、Kosma:76、LimingZhiShao:81、Mebius:88、QianjieYicheng:31、QishiZhijian:45、Salvation:66/75、SevenThunders:30、SevenThundersThunderSeen:40、ShijieZhiShe:88、ShijieFanyan:46、Tianhui:53、TingzhiZhijian:36、WanwuXiumian:34、Wuxian:88、Xuguang:80、XukongWancang:45、XukongWancangYZTH:49、YinguoZhuanlun:48、YongjieZhijian:34、ZhenWo:96；`matchesRestrictionEitherHand(...)`：IslandBoomRaven:47/78、Raven:46/77、Xiora:45/71。

---

## 4. 稀有度

### 4.1 旧做法为什么不成立

- 稀有度写死在注册处：`OLD/src/main/java/com/xlxyvergil/tcc/registries/TccItems.java` 的 `new XItem(new Item.Properties().rarity(Rarity.X))`（例 `:492-494` `CRITICAL_DELAY` RARE、`:497-499` `LETHAL_CRIT` COMMON）。80 个饰品**没有一处**覆写 `getRarity(ItemStack)`（A1 已核 + 本方案抽查一致）。
- 合并后同一个 `Item` 要跨 COMMON（`thunder_barrel`）与 EPIC（`thunder_barrel_prime`），`Properties().rarity` 只能给一个值 ⇒ 必须改成**按栈覆写**。

### 4.2 1.20.1 的 `getRarity` 行为（字节码实测，非记忆）

在 `forge-1.20.1-47.4.0_mapped_official_1.20.1.jar` 上用 javap 反汇编：

- `ItemStack.getRarity()`：`return getItem().getRarity(this);`（一条 `invokevirtual`，无额外逻辑）。
- `Item.getRarity(ItemStack)`：**先判 `stack.isEnchanted()`**；未附魔 → 直接返回 `private final Rarity rarity` 字段（即 `Properties().rarity(...)` 存进去的值，缺省 COMMON）；已附魔 → 走 `switch` 按 ordinal 升档（tableswitch 1..4）。

结论与风险：自写覆写会**丢掉 Forge 的「附魔升一档」行为**。tcc 基类覆写时必须自己补这段（或明确接受丢失，写进 §8 R4）。

### 4.3 新做法

- 变体 JSON 的 `rarity` 字段承载稀有度：`VariantDefinition.fromJson` 把 `rarity` 解析成 `ResourceLocation`（`LIB/variant/VariantDefinition.java:98-166`，缺整条 JSON 即无效），`CurioVariantItem.getRarity(stack)` 用 `LibRarities.get(definition.rarityId())` 取（`LIB/variant/CurioVariantItem.java:107-119`）。
- 数值映射（tcc 侧 80 份 JSON 统一）：

| 旧 Rarity | 变体 JSON `rarity` |
|---|---|
| `Rarity.COMMON` | `minecraft:common` |
| `Rarity.UNCOMMON` | `minecraft:uncommon` |
| `Rarity.RARE` | `minecraft:rare` |
| `Rarity.EPIC` | `minecraft:epic` |
| `TccItems.RIFT`（自定义） | `tcclib:rift`（LIGHT_PURPLE，`LIB/registry/LibRarities.java:58/64`） |
| `TccItems.RIFT_LEGACY` | `tcclib:rift_legacy`（`LIB/.../LibRarities.java:61/67`） |

- 新物品的 `Properties()` **不要再写 `.rarity(...)`**（写了也会被覆写盖掉，且会造成两处真相）。
- 顺带收益：`FusionData.from(stack)` 用 `stack.getItem().getRarity(stack)`（`OLD/src/main/java/com/xlxyvergil/tcc/util/FusionData.java:14-20`），`fusedValue(base, stack)`（`OLD/items/TccCurioItem.java:12-14`）因此**自动按变体稀有度缩放数值与等级上限**（`FusionData.maxLevel()` `:23-26`）。这是这次合并带来的正确化，不是回归。

### 4.4 `CurioFusionTooltipHandler` 的稀有度名分派

`OLD/client/CurioFusionTooltipHandler.java:102-110` 用 `TccItems.RIFT_LEGACY`/`TccItems.RIFT` 对象比较，并从 lang 取 `tcc.tooltip.rarity.*`。拆分后 `TccItems` 不再持有这些 Rarity 对象 ⇒ 改为 `LibRarities.get(...)` / 的 id 比较（`common/uncommon/rare/epic` → `tcc.tooltip.rarity.*`；`tcclib:rift_legacy` → `tcc.tooltip.rarity.starlight`；其余 → `tcc.tooltip.rarity.rift`）。**lang 键不变。**

---

## 5. 配置切分（`OLD/config/TaczCuriosConfig.java`，2379 行）

### 5.1 实测结构

- 373 个 `.define*` 调用，174 个 `.push(...)` 段。
- `tcc_curios` 下直接子段 **100 个**（段名 = snake_case 物品 id），其中 **80 个是 tcc_slot 物品段**，20 个是其它（`curio_removable_by_tier`、`fish_food_items`、`fish_food_tags`、`endless`、`heaven_fire_*`、`raven`/`xiora`/`island_boom_raven`、`sacrifice_set` 等）。
- 80 个物品段的键总数 **116**：47 个分成员段 66 键 + 33 个单件段 50 键。
- 其中 base 变体段 28 键、非 base 变体段（prime/gilded/specific/steel 两件）38 键。

### 5.2 落位规则（不删键、只挪位）

1. **base 变体**（宿主同名变体）：键**原样保留在 `tcc_curios.<宿主>` 下**，键名不变 → 用户既有配置对这些档位零迁移。
2. **非 base 变体**：整体下沉一层，段名用**它自己的旧 id**：`tcc_curios.<宿主>.<旧id>.<原键名>`。
   - 例：`tcc_curios.chamber.sniperDamageBoost`（不变）；`tcc_curios.chamber_prime.sniperDamageBoost` → `tcc_curios.chamber.chamber_prime.sniperDamageBoost`。
   - 例：`tcc_curios.steel_slash.critChance`（不变）；`sacrifice_steel.critChance` → `tcc_curios.steel_slash.sacrifice_steel.critChance`；`gilded_steel_slash.critChance` → `tcc_curios.steel_slash.gilded_steel_slash.critChance`。
3. **跨档共用**：无。因为 `fusedValue` 已按融合等级缩放（§4.3），两档数值本来就不同；即便数值巧合相同也照拆（配置冗余但语义清晰）。
4. **删除**：**0 个键**。所有旧键都有新家。
5. **代码读取**：内容类内 `TaczCuriosConfig.COMMON.<field>` 的字段名保持（字段名本来就唯一），只改其在 spec 里的 `push` 位置；值仍走 `fusedValue(base, stack)`。

### 5.3 统计

| 项 | 旧 | 新 |
|---|---|---|
| tcc_slot 物品配置段 | 80 | 57 顶层 + 23 子段 |
| 键总数 | 116 | 116（28 平铺 + 38 下沉 + 50 单件平铺） |
| 删除键 | — | 0 |
| 需要迁移用户配置的键 | — | 38 个（下沉的键；其余 78 个位置不变） |

注意 28 + 50 = 78 个键完全不动，只有 38 个 prime/gilded/specific/steel 键换路径 —— 这与「模板里 `mod_version` 从 1.5.7fix 起跳到 0.1.0」的破坏性版本号语义一致（新 mod，不承诺配置向后兼容）。

### 5.4 附带结论

`curio_conflicts` 段从 24 条组行缩到 2 条规则（§2）；`fish_food_*`、`endless`、`heaven_fire_*`、`raven`/`xiora`/`island_boom_raven`、`sacrifice_set`、`curio_removable_by_tier` 全部原样保留。

---

## 6. lang（`OLD/assets/tcc/lang/{zh_cn,en_us}.json`）

### 6.1 实测

- 47 个成员相关键：zh_cn 实测 **114 个**（每成员 2~4 个），en_us 119 行/117 行命中（按 47 个 id 正则扫描）。
- 键形态（实测样例）：
  - `item.tcc.<id>`（物品名，必有）
  - `item.tcc.<id>.effect`（必有）
  - `item.tcc.<id>.note`、`item.tcc.<id>.effect_base`、`item.tcc.<id>.effect_kill`、`item.tcc.<id>.set_bonus`（部分有）
  - `effect.tcc.<id>`、`effect.tcc.<id>_kill`（效果名，部分有；例 `effect.tcc.gilded_argon_scope`、`effect.tcc.gilded_argon_scope_kill`）
- 逐成员键数：`argon_scope` 3、`blaze_storm` 3、`blaze_storm_prime` 3、`chamber` 3、`chamber_prime` 3、`gilded_argon_scope` 4(+1 kill)、`gilded_bullet_spread` 4、`gilded_hydraulic_crosshair` 4(+1 kill)、`gilded_infernal_chamber` 4、`gilded_split_chamber` 4、`gilded_steel_slash` 4、`merged_rifling` 3、`rifling` 3、`sacrifice_steel` 3、`steel_slash` 2、`hydraulic_crosshair` 3，其余成员 2。

### 6.2 处置

| 处置 | 数量 | 说明 |
|---|---|---|
| 保留、零改名 | **114**（zh_cn 实测；用户口径 111，差额见 §0.4-7） | 关键机制：**变体 JSON 的 `translationKey` 直接写旧键 `item.tcc.<旧 id>`**，`CurioVariantItem.getName`（`LIB/variant/CurioVariantItem.java:91-98`）用 `Component.translatable(definition.translationKey())`，于是同一个宿主物品在两个变体下自动显示旧名，lang 一行都不用改 |
| 改键名 | **0** | — |
| 删除 | **0** | 旧名键仍被变体引用；旧 `.effect` 等键仍被 effect/属性逻辑引用（见下） |
| 新增 | **0**（tcclib 已提供 `tooltip.tcclib.invalid_variant`） | 无变体栈的兜底提示 |

### 6.3 tooltip 按变体显示不同名字/数值（不靠 lang）

1. **名字**：靠 `translationKey`（§6.2）。
2. **属性行**：旧各类 `appendHoverText` 用 `formatModifierTooltip(值, 格式, AttributeHelper.X.getDescriptionId())`（实测 60+ 处，例 `Chamber.java:79`、`HeavyCaliberTag.java:87-92`）。合并后统一搬到 `TccVariantCurioItem.appendVariantTooltip`（tcclib 扩展点 `LIB/variant/CurioVariantItem.java:145-147`），按变体分支输出；数值用 `fusedValue(base, stack)` 保证按稀有度缩放。
3. **枪型限制行**：仍在 `CurioFusionTooltipHandler`（`OLD/client/CurioFusionTooltipHandler.java:76-81`），自动跟随变体；lang 键 `tcc.tooltip.restricted_*` 不变。
4. **effect 名**：`effect.tcc.<id>` 键由效果系统 `getDescriptionId()` 路径使用（实测 `grep getDescriptionId` 全部指向 attribute/effect，**没有一处**用物品 id 拼名字键），因此不需要随合并改名。

---

## 7. 切片顺序

依赖图：`S0 → S1 → (S2 ∥ S5 ∥ S6a) → S3 → S4 → S7 → S8`。`S6b`（大块内容）可与 S2/S3 并行。

| 片 | 内容 | 文件清单 | 依赖 | 验收标准 | 并行 |
|---|---|---|---|---|---|
| **S0** 构建与主类 | 接线、主类、元数据 | `NEW/build.gradle`（补 mixin 插件/refmap、curios 5.14.1、tacz 9454481、taa 8996993、`com.xlxyvergil:tcclib-1.20.1:0.1.0`、fusedcrit 1.0.3 + jarJar、`flatDir libs`、run `--port 25566`/`--nogui`）、`NEW/gradle.properties`（mod_version、依赖区间）、`NEW/src/main/resources/META-INF/mods.toml`（addModListener 依赖段：curios/tacz/taa/tcclib 必需；`displayTest` 与旧一致 `IGNORE_ALL_VERSION` 或 `MATCH_VERSION`，以旧文件为准）、`NEW/.../Tcc.java`（注册 4 个槽、`VariantDatapackSource.setDefinitionFactory`、`VariantDatapackSource.onAddReloadListener` 挂 game bus、`ModConfigEvent` 回调、`LootTableEventHandler`）、`NEW/.../registries/TccItems.java`（饰品注册项 80 → 57；加 6 个非 `tcc_slot` 项，共 **63** 项骨架） | — | `mc_gradle build` 通过；`runServer` 起服无异常；槽 `tcc_slot/3rd/tdk/kb` 出现在 Curios | 否 |
| **S1** 变体基础设施 | 定义/工厂/注册分发 | `NEW/.../items/variant/TccVariantDefinition.java`、`TccVariantCurioItem.java`（骨架：守卫+限制+名字/稀有度已由父类）、`variant/TccVariantRegistry.java`（把 57 物品 + 80 变体 JSON 关联）、`client/TccVariantClient.java`（`VariantModelProperties`/`VariantSubtypeInterpreter` 注册，参照 `LIB/client/`） | S0 | 单测式冒烟：用 `/give tcc:chamber{"tcc_variant":"tcc:chamber_prime"}` 得到 EPIC + 只认狙击；无 NBT 栈显示红名且不可装备 | 否 |
| **S2** 22 个多变体宿主类（+2 个原 C14 单飞） | 47 个成员类合并为 **24 个变体宿主类**：22 个多变体宿主（21 个两成员组 + `steel_slash` 三成员组）\+ 2 个单变体宿主（`lethal_crit`、`critical_delay`）；删 23 个类。**注意 24 只是「由 47 个成员类派生」的宿主数，不是多变体宿主数**（多变体宿主 = 22）；24 + 33 个无旧成员类的借用宿主 = 57 个宿主，全部继承变体基类 | `OLD/items/curios/tcc/*.java`（47 个）→ `NEW/.../items/curios/tcc/*.java`（24 个：22 多变体 + 2 单变体）；每个宿主类实现 `declareVariantModifiers` 的变体分支、删顶部守卫（§3.3-6/7） | S1 | 编译通过；22 个多变体宿主逐个对照 §1.1 的变体数与限制；全部 57 个宿主统一继承 `TccVariantCurioItem`（含 35 个单变体宿主，裸物品不可装备）；无残留 `matchesRestriction(livingEntity)` | 可与 S5/S6a 并行 |
| **S3** 三路径与 tooltip | §3 改动点 1-9 | `TccVariantCurioItem.matchesRestriction/matchesRestrictionEitherHand/getWeaponTypeRestriction(ItemStack)`、`client/CurioFusionTooltipHandler.java`（`:76` 不动、`:102-110` 改 LibRarities）、`event/CurioCombatEventHandler.java:38` | S2 | 手持手枪/狙击/步枪三组实测：`critical_delay` 全枪生效、`thunder_barrel` 仅霰弹、`pistol_mastery` 仅手枪；tooltip 限制行随变体变化 | 否 |
| **S4** 冲突规则 | §2 | `TccConflictTable.java`、`TaczCuriosConfig.java`（新 `curio_conflicts` 段，删 24 行组默认值——即 `:2325-2348`）、`TccVariantCurioItem.canEquip`、`TaczCurios.java:119-120` 重载回调 | S1 | 同一个槽：`critical_delay` 与 `thunder_barrel`/`pistol_mastery`（任一变体）不可共存；`lethal_crit` 与 `critical_delay` 可共存（裁决后果，§8-R3） | 可与 S5 并行 |
| **S5** 数据资源 | 80 份变体 JSON、模型、tags、loot、lang | `NEW/src/main/resources/data/tcc/curio_variants/*.json`（80）、`assets/tcc/models/item/<宿主id>.json`（57 个根模型）+ `<变体id>_v.json`（80 个变体模型，命名与谓词口径见 §1.8）、贴图沿用旧 169 张中对应的 80 张（文件名 = 旧 id，不改）、`data/curios/tags/items/tcc_slot.json`（57+riven）、`data/revelationfix/tags/items/no_stealing.json`、`data/tcc/tags/items/{common,uncommon,rare,epic}_curios.json`、`data/tcc/loot_tables/rift_silver_curios.json`（51 条 + `tcc:set_variant`）、`loot/SetVariantFunction.java`、`assets/tcc/lang/*.json`（原样搬） | S0（json 可在 S1 前写） | `runData`/手写校验：51 条 loot 全部能产出带 NBT 的栈；tag 里 57 个 id 全部可解析；`/reload` 后变体无 rejected（`VariantDatapackSource` 会 warn） | 是 |
| **S6a** 商店/背包/工作台/菜单 | 非饰品内容（不依赖变体） | `OLD/shop/*`、`OLD/network/{ShopBuyC2SPacket,ShopPurchaseHandler,ShopResultS2CPacket}.java`、`OLD/menu/*`、`OLD/client/shop/*`、`OLD/client/menu/*`、`OLD/blocks/*`、`OLD/registries/{TccMenus,TeshinWorkbenchBlock}.java`、`OLD/recipes/*`（8+3）、`OLD/advancements/*`（75） | S0 | 商店能买到带变体的物品（`TccShopEntry.stack()` 改造后）；工作台 GUI 打开无异常 | 与 S2 并行 |
| **S6b** 其它内容 | 神之键/效果/进化/网络/属性/JEI/riven | `OLD/items/curios/bound/*`、`OLD/items/curios/riven/*`、`OLD/effect/*`（20）、`OLD/evolution/*`（14）、`OLD/network/*`（其余 17）、`OLD/attribute/*`、`OLD/capabilities/*`、`OLD/compat/*`、`OLD/jei/*`、`OLD/datapack/*`、`OLD/registries/*` 其余、`data/tcc/{affixes,riven_pools,damage_type}` | S0、S5（loot 函数） | 神之键类仍继承纯 `BaseCurioItem`（§3.3-9）；`runClient` 无 mixin 崩溃 | 与 S3 可部分并行 |
| **S7** 配置迁移 | §5 | `TaczCuriosConfig.java`（100 段重排：57 顶层 + 23 子段）；内容类字段读取路径同步 | S2 | 生成的 `config/tcc-common.toml` 有 57 顶层段 + 23 子段；改 prime 的键只影响 prime 变体 | 否 |
| **S8** 冒烟 | 全链路 | 无新文件 | S1-S7 | 见下方冒烟清单 | 否 |

### 7.1 S8 冒烟清单（每条都要过）

1. `/give tcc:chamber{"tcc_variant":"tcc:chamber_prime"}` → EPIC 名、属性按 EPIC 档、仅狙击生效。
2. 无 NBT 的 `tcc:chamber` → 红名 + 不可装备（tcclib 兜底）。
3. 战利品：`rift_silver` 右键 20 次 → 抽到的每件都带变体且可用。
4. 商店：tier2/6/12/24/48 各买 1 件 → 带变体、名字正确。
5. 冲突：`critical_delay` 与 `thunder_barrel` 同槽互斥；`thunder_barrel` 与 `thunder_barrel_prime` 互斥（同 Item）；`lethal_crit` 与 `critical_delay` 可共存。
6. 创造页 9 段：每段里的物品稀有度色与段名一致，无无变体栈。
7. 融合：`/give` 带 `fusion_level` 的变体 → tooltip 数值按等级缩放且与稀有度一致。
8. 客户端模型：两个变体的贴图不同（`tcclib:variant` 谓词生效），JEI/创造页图标正确。

---

## 8. 风险清单

| # | 风险 | 依据 | 缓解 |
|---|---|---|---|
| R1 | **旧存档/已发放物品的 id 失效**：23 个 id 不再是注册名，已有 `ItemStack` 反序列化会变成空气（Forge 会在日志报 `Item id tcc:chamber_prime is missing`） | `TccItems.java:938-1099` 注册项 | 发布说明写清「1.5.7fix → 0.1.0 不兼容存档物品」；如需救援，写一个一次性 `DataFixer`/启动扫描把旧 id 物品替换为「宿主 + 变体 NBT」（**未查到**旧工程有任何数据修复器，需新写） |
| R2 | **战利品/商店必须带 NBT**：任何 `new ItemStack(item)` 或裸 id 发放 → 无变体 → 红名 + `canEquip=false` + 稀有度 COMMON | `LIB/variant/CurioVariantItem.java:91-98`, `:160-170`；`OLD/shop/TccShopEntry.java:18-20`；`RiftSilver.java:56` | §1.4 自定义 loot function + §1.5 record 改造；S6 全量 grep `new ItemStack(` |
| R3 | **裁决后果：`lethal_crit` 与 `critical_delay` 现在可以同时装备**（旧配置 `TaczCuriosConfig.java:2338` 禁止） | §2.1 | 已由用户裁决；若不愿放开，只需加第 3 条规则 `lethal_crit=critical_delay`（机制已支持，1 行配置） |
| R4 | **稀有度覆写丢失 Forge 的「附魔升档」**：`Item#getRarity` 原生逻辑先判 `isEnchanted()` 再升档（字节码实测） | §4.2 | 在 `TccVariantCurioItem.getRarity` 里复刻，或在变体 JSON 不变的前提下接受（写进 README） |
| R5 | **创造页按稀有度分段**：段结构可用，但 `accept(item)` 会发无变体栈；`TccCreativeTab.java:22` 的 tab 图标同样是坑 | `TccCreativeTab.java:22`、`:35-121` | §1.6 全量改 `VariantStacks.of`，图标也改 |
| R6 | **互斥作用域变化**：同宿主变体互斥从「同 slot」扩到「全部栏位」（tcclib 判重跨栏位） | `LIB/items/BaseCurioItem.java:129-148` vs `OLD/items/BaseCurioItem.java:124-162` | 这几件只能在 `tcc_slot` 出现（tag 实测），实际无玩家可见影响；写进变更说明 |
| R7 | **稀有度 tag 语义退化**：`common/rare/epic_curios.json` 是「按物品 id」的标签，合并后同一 id 跨稀有度，无法再用 tag 表达 | §1.7 | 决定「按宿主 id 归类」并在文件里注释；下游若按 tag 做掉落概率会失真 |
| R8 | **配置键漂移**：38 个键换了路径，旧 `tcc-common.toml` 里的段落名不再匹配 → 用户以为「我的数值没生效」 | §5.2 | 启动时检测旧段名并 warn（或 Release note 列出 38 个键） |
| R9 | **融合数值随稀有度变化**：`FusionData.from` 用 `getRarity(stack)`，变体稀有度会影响 `maxLevel` 与实际值 | `OLD/util/FusionData.java:14-26` | 属于预期修正；冒烟第 7 条覆盖 |
| R10 | **数据包/第三方按旧 id 引用**（KubeJS、FTB Quests、任务书、别的模组 softdep）：23 个 id 消失 | 实测：旧资源内 0 处（advancement/recipe 干净），但**外部**不可控 | Release note 给「旧 id → 新 (物品,变体)」表（§1.2 直接可贴） |
| R11 | **tcclib 版本耦合**：依赖 `setDefinitionFactory` 与 `VariantStacks.of` 的现有签名；tcclib 若改签名，tcc 全挂 | `LIB/variant/VariantDatapackSource.java:89-98`、`VariantStacks.java:59-70` | `gradle.properties` 固定 `tcclib-1.20.1:0.1.0`；mods.toml 声明 `mandatory`+版本区间 |
| R12 | **模型谓词冲突**：一个宿主 2~3 个变体，`tcclib:variant` 谓词值必须唯一且与 JSON 的 `modelPredicateValue` 一致，否则贴图串台 | `LIB/variant/VariantPredicateRegistry.java:86-96`、`VariantDefinition.java:98-166`（必填 `modelPredicateValue`） | S5 用脚本生成「**第一档 1.0 起**递增：两档 1.0/2.0、三档 1.0/2.0/3.0」并校验同一宿主内唯一；`0.0` 只留给无效变体（§1.8） |
| R13 | **RIFT 稀有度对象迁移**：`TccItems.RIFT/RIFT_LEGACY` 消失，任何 `==` 比较会静默失配 | `CurioFusionTooltipHandler.java:102-110` | §4.4 改 id 比较；全量 grep `RIFT_LEGACY`/`RIFT` 的对象用法 |

---

## 附录 A：本方案的实测/核对清单（便于复现）

1. `tcc_slot.json` 81 值、`tcc_tdk.json` 37 值、`rift_silver_curios.json` 51 条（22×2025 / 20×198 / 9×110）。
2. `TaczCuriosConfig.java:2325-2348` 24 条组；全库 `matchesRestriction(livingEntity)` 105 处命中（45 个内容类 + 30+ 神之键 + 4 处 eitherHand + 2 处基类定义）。
3. `TccItems.java` 162 个注册项；80 个饰品的 `.rarity(...)` 逐个抽取（与 §1.2 表一致）。
4. 23 个消失 id 在 347 个资源 JSON 中每个恰好命中 4 个文件（§1.7）。
5. Forge 47.4.0 mapped jar 字节码：`ItemStack.getRarity()` → `Item.getRarity(ItemStack)`，后者先判 `isEnchanted()`。
6. tcclib：`grep -i conflict` 0 命中；`curio_variants` 数据目录为空；`VariantStacks.create` 只写 `tcc_variant`/`tcc_series` 两个 NBT 键（`VariantNbt.java:30-31`）。
7. `TccCreativeTab.java` 9 段行号、`TccShopCatalog.java` 5 档 35 条、`TccShopEntry.stack()` 的 `new ItemStack(item)`。
8. `heaven_fire_apocalypse_endless`：`OLD/src/main/java/com/xlxyvergil/tcc/registries/TccItems.java:233` 独立字段、`:949` `registry.register(id("heaven_fire_apocalypse_endless"), ...)`；不在 `tcc_slot`（`data/curios/tags/items/tcc_slot.json`），在 `tcc_tdk.json:7`。
9. `xlvb` 变体模型命名与谓词口径：`D:\Mods Engineering\TccMods\1.20.1\xlvergilbaubles\src\main\resources\assets\xlvergilbaubles\models\item\aponia.json`（根模型 `layer0: item/invalid_variant`，override 值从 1 起）与 `aponia_v.json`（变体模型，`layer0: item/aponia`）；`invalid_variant` 无对应 png。

## 附录 B：未查到 / 待实测

1. **`CuriosApi` 取「实体身上该物品栈」的具体签名**（§3.2-3 的实体扫描实现）——未在本次核对，S3 片读 Curios 5.14.1 源码后确定。
2. ~~**85 的精确构成**~~ **已订正，不再是未核实项**：旧注册项 = 80 饰品 + 6 个非 `tcc_slot` 项 = **86**（漏算的是 `heaven_fire_apocalypse_endless`：`TccItems.java:233` 独立字段、`:949` 独立注册）；新注册项 = 57 + 6 = **63**。见 §0.1 与「订正记录」第 1 条。
3. **`en_us.json` 的对应键数**（只实测 zh_cn 114；用户口径 111 的来源未定）。
4. **`TccShopCatalog` 之外是否还有 `new ItemStack(item)` 发放点**（S6 grep 确认）。
5. **`evolution/*.json` 与 `AchievementDefinitions`（`OLD/evolution/AchievementDefinitions.java:404` 用 `type.getDescriptionId()`）是否引用物品 id**——实测 75 个 advancement 与 8 个 recipe 无引用，但 evolution 数据目录本次未枚举。

---

## 订正记录（Lead 审计）

> 本节记录被实测证伪的原文数字/事实，按 Lead 给出的实证改写；其余章节未改。路径前缀沿用文首约定（`OLD` / `NEW` / `LIB`）。改完后全文以本节为准，正文里若有残留旧数字，一律按本表读。

| # | 位置 | 原文 | 实测值 | 证据（`文件:行`） |
|---|---|---|---|---|
| 1 | 标题、§0.1（表 + 订正说明）、§0.2 取舍段、§0.4-1、S0、附录 A-8、附录 B-2 | 注册项 `85 → 62`；非 `tcc_slot` 注册项 5 个（`riven`、`riven_unidentified`、`kongbai_zhijian`、`heaven_fire_judgment`、`heaven_fire_apocalypse`） | **86 → 63**：86 = 80 饰品 + 6 个非 `tcc_slot` 项（多 `heaven_fire_apocalypse_endless`）；63 = 57 + 6。**偏差来源是漏算 `heaven_fire_apocalypse_endless`** | `OLD/src/main/java/com/xlxyvergil/tcc/registries/TccItems.java:233`（`HEAVEN_FIRE_APOCALYPSE_ENDLESS` 独立字段）、`:949`（`registry.register(id("heaven_fire_apocalypse_endless"), …)` 独立注册）；`OLD/src/main/resources/data/curios/tags/items/tcc_slot.json:4-84`（80 饰品 + `tcc:riven`）；`OLD/.../tags/items/tcc_tdk.json:7` |
| 2 | §3.2 开头 | `com.xlxyvergil.tcclib.api.items.CurioVariantItem`（注：本 md 原文只写类名、未写全限定名，检索 `tcclib\.api\.items` 在本文件 0 命中；此处按 Lead 指出的错写方式记为「原文」，并把**正确 FQN 明确写进 §3.2 开头**） | **`com.xlxyvergil.tcclib.variant.CurioVariantItem`**；`tcclib.api.items` 下只有 `IFluidWalk`、`IDamageMitigation`、`IBindable` 三个接口，没有 `CurioVariantItem` | `LIB/src/main/java/com/xlxyvergil/tcclib/variant/CurioVariantItem.java:1`（`package com.xlxyvergil.tcclib.variant;`）、`:49`（`public class CurioVariantItem extends BaseCurioItem`）；`LIB/src/main/java/com/xlxyvergil/tcclib/api/items/`（3 个文件） |
| 3 | §3.3 的表第 6 行、§3.3 注、S2 | 「24 个宿主用变体基类」（把 24 当成多变体宿主数） | **22 个多变体宿主** = 21 个两成员组 + `steel_slash` 三成员组；**35 个单变体宿主**（22 + 35 = 57）。**57 个宿主统一继承变体基类**——35 个单变体宿主同样要变体 NBT 才合法（裸物品 `canEquip=false`）。旧的 24 是「47 个成员类派生出的宿主数」= 22 多变体 + 2 个原 C14 单飞，**不是**多变体宿主数 | §1.1 全表 57 行逐行核对（21 行 2 变体 + `steel_slash` 3 变体 + 35 行 1 变体）；`LIB/src/main/java/com/xlxyvergil/tcclib/variant/CurioVariantItem.java:160-170`（无变体 `canEquip` 返回 false） |
| 4 | §1.8（新增小节）、S5 | 只写「`<宿主>.json` 加 overrides」，未定变体模型文件名 | 变体模型统一 **`assets/tcc/models/item/<变体id>_v.json`**；根模型 `layer0` 指向不存在的 `tcc:item/invalid_variant`；变体模型 `layer0` 复用旧贴图 `tcc:item/<变体id>` | `D:\Mods Engineering\TccMods\1.20.1\xlvergilbaubles\src\main\resources\assets\xlvergilbaubles\models\item\aponia_v.json:1-6`（变体模型 `_v`，`layer0: item/aponia`）与 `aponia.json:4`、`:6-12`（根模型 `layer0: item/invalid_variant`，override 指向 `item/aponia_v`）；`invalid_variant.png` 在资源目录中不存在 |
| 5 | §1.8（新增硬规则）、R12 | 「按 series 递增 0/1/2」 | **`0.0` 只能表示「无效变体」，第一档从 `1.0` 起**：两档族 `1.0/2.0`，三档族 `1.0/2.0/3.0` | `LIB/src/main/java/com/xlxyvergil/tcclib/client/VariantModelProperties.java:26-30`（无 NBT/非法/查无定义一律返 `DEFAULT_VALUE` = `0.0F`，`layer0` 指向不存在贴图）；`LIB/src/main/java/com/xlxyvergil/tcclib/variant/VariantPredicateRegistry.java:40`（`DEFAULT_VALUE = 0.0F`）；`LIB/src/main/java/com/xlxyvergil/tcclib/variant/VariantDefinition.java:285-297`（`requireFloat` 不校验正数，写 0.0 静默通过） |
| 6 | §3.1 表下的口径句、§3.2 全节、§3.3 行 1-4/8 | 「新增 `matchesVariantRestriction(entity, stack)` 间接层」「无参 `getWeaponTypeRestriction()` 覆写为 `return null`（不再被任何路径使用）」 | 限制提示**只走** `getWeaponTypeRestriction(ItemStack)`（变体基类覆写这一处即可，内容类不再各写限制）；无参版本**只服务实体判定路径**（不覆写、不置 null）；`matchesRestriction` / `matchesRestrictionEitherHand` **整段覆写**（取栈后按变体判定，取不到栈才回落无参版本并从宽） | `LIB/src/main/java/com/xlxyvergil/tcclib/items/BaseCurioItem.java:332-339`（javadoc：「Tooltip 走这个重载，无参版本仍服务于 matchesRestriction 等实体判定路径」）、`:284-298`、`:305-319`（两个实体判定方法固定读无参）；`OLD/src/main/java/com/xlxyvergil/tcc/client/CurioFusionTooltipHandler.java:76`（tooltip 调带栈版本）；`LIB/src/main/java/com/xlxyvergil/tcclib/client/LibClientTooltip.java:159` |

### 未核实（本次未处置，不进正文数字）

1. **22 个多变体宿主里各变体的谓词值分配表**（哪个变体拿 1.0、哪个拿 2.0）尚未逐条列出 —— §1.8 只钉了口径，具体映射留 S5 生成脚本产出后回填。
2. **`heaven_fire_apocalypse_endless` 是否有自己的 `.effect`/`.set_bonus` 专属 lang 键**：本次只核到它不在 `tcc_slot`、在 `tcc_tdk.json:7`，未逐个比对 lang 键（不影响 §6 的「零改名」结论，因为 §6 只处理 47 个成员；但若它也走 `translationKey` 机制需另核）。
3. **旧 169 张贴图与 80 个变体 id 的一一对应**：§1.8 按「贴图文件名 = 旧 id」写，未逐个 `ls` 验证 80 张 png 都存在（缺图会在 S5 冒烟第 8 条暴露）。
