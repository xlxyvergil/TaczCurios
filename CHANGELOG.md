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
