# 更新日志

发布到 Modrinth / CurseForge 时优先使用本文件中的版本小节，匹配顺序：

1. tag 全名，例如 `## v1.5.6-1.20.1`
2. 去掉前导 `v` 的 tag，例如 `## 1.5.6-1.20.1`
3. gradle.properties 里的 `mod_version`，例如 `## 1.5.6`

小节内容只用于 Modrinth / CurseForge 的更新说明；GitHub Release 的说明始终由提交历史自动生成。
没有匹配的小节时，站点更新说明回退为按 git 提交生成的分组日志。

发布产物文件名固定为 `tcc-<mod_version>-<minecraft_version>.jar`（例如 `tcc-1.5.6-1.20.1.jar`），
GitHub Release 附件、Modrinth 版本名称与 CurseForge 文件名统一使用这个名称；分隔符是 `-`，不要用 `+`。
对应的 tag 同样写成 `v<mod_version>-<minecraft_version>`。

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
