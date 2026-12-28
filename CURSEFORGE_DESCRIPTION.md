# Xlvergil’s Combat Customization (XLCC)

**Xlvergil’s Combat Customization** (XLCC) is a weapon-modification content mod for **TACZ (Timeless and Classics Zero)**. It adds Warframe-inspired weapon mod cards that are installed on weapons. Capacity and polarity, the Orokin Catalyst and Forma, the Teshin / Riven workbenches and the whole modding engine are provided by the companion library **XLVLib**.

> **2.0.x no longer uses the Curios accessory model.** There are no accessory slots and no Curios API dependency: cards are weapon mods, and their bonuses apply only while the modified weapon is held in the main hand.

## Requirements / Dependencies

* **XLVLib** 0.5.0 or later (use the 1.20.1 Forge or 1.21.1 NeoForge build matching your game version)
* **TaCZ (Timeless and Classics Zero)** 1.2.0 or later
* **Tacz Attribute Add** 1.4.10 or later
* Minecraft **1.20.1** (Forge 47.x, Java 17) or **1.21.1** (NeoForge 21.1.x, Java 21)
* Optional: **JEI** (recipe / workbench display)

Curios API is **not** required. All shared dependencies (including the modding engine and the FX/GUI runtime) come with XLVLib.

## Features

* **Weapon mod cards for guns** — 48 card host items with 73 variant definitions (normal, Prime and Gilded variants), covering normal and special weapon mod slots. Includes Warframe-inspired classics such as Argon Scope, Hydraulic Crosshair, Split Chamber, Chamber, Blaze Storm and Galvanized-style cards, plus original cards.
* **Special effects** — triggered buffs on headshots, kills or hits; attribute bonuses driven by datapack JSON; all numbers can be changed in data packs.
* **Riven cards** — 7 weapon-type Riven variants (rifle, sniper, shotgun, SMG, machine gun, pistol, heavy weapon) with 7 datapack-driven affix pools; reveal and reroll at the Riven workbench.
* **Modding systems** — capacity 30 / 60, Orokin Catalyst, Forma polarity changes, fusion upgrading with Endo, Kuva conversion, the Teshin shop and the Teshin / Riven workbenches. Polarizing a slot no longer requires the slot to be empty; if the build exceeds capacity afterwards, only the card in the slot whose polarity was changed is uninstalled to the player's inventory (or dropped next to the player if the inventory is full).
* **Rift Silver** — draw a random XLCC card from XLVLib's shared `xlvlib:rift_silver`.
* **Configuration** — global values in `xlcc-common.toml`; card stats/effects, Riven pools, shop and Rift Silver weights are datapack JSON files.

## Configuration Recommendation

For the best experience with damage-type bonuses, set the damage mode in the **Tacz Attribute Add** configuration file to either `ADDITIVE` or `MULTIPLICATIVE`. This lets generic damage and specific firearm damage types apply together.

The inspiration comes primarily from **Warframe**, with some elements inspired by **Honkai Impact 3rd**.

---

# Xlvergil’s Combat Customization（XLCC）

**Xlvergil’s Combat Customization**（XLCC，显示名 **xl的战斗改装**）是面向 **TACZ（Timeless and Classics Zero）** 的武器改装件内容模组。它为武器提供 Warframe 风格的改装卡牌；容量与极性、奥罗金催化剂与 Forma、泰辛／裂罅工作台以及整套改装引擎由配套库 **XLVLib** 提供。

> **2.0.x 起不再使用 Curios 饰品模型**：没有饰品栏、饰品槽，也不需要 Curios API。卡牌是安装到武器改装槽上的改装件，加成仅在主手持有该武器时生效。

## 前置依赖

* **XLVLib** 0.5.0 或更高（按游戏版本选择 1.20.1 Forge 或 1.21.1 NeoForge 构建）
* **TaCZ（Timeless and Classics Zero）** 1.2.0 或更高
* **Tacz Attribute Add** 1.4.10 或更高
* Minecraft **1.20.1**（Forge 47.x，Java 17）或 **1.21.1**（NeoForge 21.1.x，Java 21）
* 可选：**JEI**（配方／工作台展示）

不需要 Curios API；共享前置（改装引擎、FX／GUI 运行时等）随 XLVLib 提供。

## 功能

* **枪械改装卡**：48 个卡牌宿主 + 1 个裂罅宿主，共 73 个变体定义（普通、Prime、镀层），覆盖普通槽与特殊功能槽；包含氩晶瞄具、液压准心、分裂弹膛、弹匣室、烈焰风暴、镀层系列等 Warframe 风格卡牌与原创卡。
* **特殊效果**：爆头／击杀／命中触发的 Buff、由数据包 JSON 驱动的属性加成，数值均可在数据包中调整。
* **裂罅卡**：7 种枪型裂罅（步枪、狙击、霰弹、冲锋枪、机枪、手枪、重型武器）与 7 个数据包词条池，可在裂罅工作台揭示与重 roll。
* **改装系统**：30／60 容量、奥罗金催化剂、Forma 极性更换（不再要求槽位为空；改后容量不足时只自动卸下被改极性槽位的卡牌到背包，背包装不下则掉落在玩家身边）、内融核心融合升级、赤毒转换、泰辛商店、泰辛／裂罅工作台。
* **裂罅碎银**：使用 XLVLib 共享的 `xlvlib:rift_silver` 抽取随机卡牌；各卡权重可使用数据包扩展。
* **配置**：全局数值在 `xlcc-common.toml`；卡牌属性／效果、裂罅池、商店与碎银权重由数据包 JSON 定义。

## 配置建议

为了获得更好的伤害类型加成体验，建议把 **Tacz Attribute Add** 配置文件中的伤害模式改为 `ADDITIVE` 或 `MULTIPLICATIVE`，这样通用伤害与具体枪械伤害类型可以同时生效。

灵感主要来自 **Warframe**，部分元素受 **崩坏3（Honkai Impact 3rd）** 启发。
