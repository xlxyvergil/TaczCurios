# MoonsTeams 属性提升方式调研（新系列设计灵感）

> 来源：`ck\MoonsTeams-1.20.1`（moonstone）源码调研，共梳理 **30+ 个实现**。
>
> 目的：为 6 个新系列（戒律/黄金/旭光/无限/浮生/空梦）的"属性提升方式"提供可借鉴的模式库。
>
> 注意：MoonsTeams 大量实现是 `onEquip` 一次性挂载修饰符（NBT 变化后需重穿生效）。我们自己的架构里，**凡基于 NBT 计数的成长型加成，应像 `germ`/`parasite`/`nightmareeye` 一样在 `curioTick` 每 tick 实时刷新**，或用事件内实时读取的方式，避免"重穿才生效"的缺陷。

---

## 0. 四大技术手段

| 手段 | 说明 | MoonsTeams 代表 |
|---|---|---|
| **瞬态 AttributeModifier** | `curioTick`/`onEquip` 里 `addTransientAttributeModifiers`，固定 UUID，条件变化时重算 | killer、germ、parasite、the_prison_of_sin |
| **事件直接改数值** | `LivingHurtEvent.setAmount()` 减伤/增伤、`LivingHealEvent`、`CriticalHitEvent` | rage_lock、virus、soulbattery |
| **自定义属性** | 注册 `heal`/`cit`/`break_speed` 属性，事件内统一读取乘算 | AttReg + NewEvent |
| **MobEffect / setHealth / dryOut** | 施加自定义效果、`setHealth` 强扣、`dryOut` 类型造成无视护甲真实伤害 | dead 效果、immortal、nightmare_head |

---

## 1. 收集 / 进度型（NBT 计数 → 动态修饰符）

### 1.1 按实体类型收集 + 全属性加成（the_prison_of_sin）
- **机制**：[the_prison_of_sin.java](file:///d:/TaczAttributeAdd/TaczCurios%201.20.1/TaczCurios/ck/MoonsTeams-1.20.1/src/main/java/com/moonstone/moonstonemod/item/blood/the_prison_of_sin.java)
- 击杀后 `getEncodeId()` 作为 NBT key（同类型去重，语义=实体类型集合），`getAllKeys().size()` 计算已收集种类数，遍历 `BuiltInRegistries.ATTRIBUTE` 全属性加 `MULTIPLY_BASE`，值 `(110 + size×0.99^size)/100 - 1` 带**边际递减**。
- **灵感**：与"无限"系列的"击杀实体类型累计全属性"完全同构。我们的版本：收集集合 + 每类固定加成（1%/1.5%/2%），天然无上限（实体种类数=上限）。

### 1.2 按实体类型计数 + 事件时按目标读取（virus）
- **机制**：[AllEvent.java](file:///d:/TaczAttributeAdd/TaczCurios%201.20.1/TaczCurios/ck/MoonsTeams-1.20.1/src/main/java/com/moonstone/moonstonemod/event/AllEvent.java)（`virus` 方法 L1444/L1474）
- `putInt(entityId, +1)` 按类型计数（cap 400），造成伤害时读**目标实体类型**的计数，`amount × (1 + count/400)` 对该类生物专属增伤。
- **灵感**：可选变体——"无限"若想偏战斗向，可按目标类型计数给同类增伤，而非纯全属性。

### 1.3 阈值分段等级（germ / parasite）
- **机制**：[germ.java](file:///d:/TaczAttributeAdd/TaczCurios%201.20.1/TaczCurios/ck/MoonsTeams-1.20.1/src/main/java/com/moonstone/moonstonemod/item/plague/mobitem/germ.java)、[parasite.java](file:///d:/TaczAttributeAdd/TaczCurios%201.20.1/TaczCurios/ck/MoonsTeams-1.20.1/src/main/java/com/moonstone/moonstonemod/item/plague/mobitem/parasite.java)
- 进度 NBT + 阈值 → 等级 `lvl`（250/500/750 → 1/2/3），`getAttributeModifiers` 按等级分档给不同数值；`curioTick` **每 tick 实时刷新**（germ 是实时刷新典范）。
- **灵感**：适合"旭光"的攻速/攻伤成长——击杀数分档，每档一段加成，实时生效。

### 1.4 阈值布尔解锁整套属性（plague）
- **机制**：[plague.java](file:///d:/TaczAttributeAdd/TaczCurios%201.20.1/TaczCurios/ck/MoonsTeams-1.20.1/src/main/java/com/moonstone/moonstonemod/item/maxitem/uncommon/plague.java)
- 时间/研究进度累计到阈值置 `boolean`，解锁 7 维属性大礼包；含"反研究"抵消机制。
- **灵感**：适合做"研究型"成长——达成某条件后一次性解锁强属性（对应我们的 2→3 阶跳跃）。

### 1.5 修炼 + 时间衰减（million / twistedamout）
- **机制**：[million.java](file:///d:/TaczAttributeAdd/TaczCurios%201.20.1/TaczCurios/ck/MoonsTeams-1.20.1/src/main/java/com/moonstone/moonstonemod/item/nanodoom/million.java)、[twistedamout.java](file:///d:/TaczAttributeAdd/TaczCurios%201.20.1/TaczCurios/ck/MoonsTeams-1.20.1/src/main/java/com/moonstone/moonstonemod/item/amout/twistedamout.java)
- 攻击积累修炼值，倒计时清零（不攻击就掉），层数上限 + 满层爆发（×4）。
- **灵感**：适合做"持续作战"型机制——近战连击层数，随时间衰减，层数越高加成越大。

### 1.6 双向增减进度（bloodgene）
- **机制**：[bloodgene.java](file:///d:/TaczAttributeAdd/TaczCurios%201.20.1/TaczCurios/ck/MoonsTeams-1.20.1/src/main/java/com/moonstone/moonstonemod/item/BloodVirus/bloodgene.java)
- 受击 +5 / 治疗 -1，`cap 150`，攻伤/攻速从 -50% 线性升到 +100%。
- **灵感**：适合"浮生"——受击积累（挨打成长）或"戒律"的负面成长曲线。

---

## 2. 条件 / 事件型（实时条件 → 属性/效果）

### 2.1 血量阈值驱动
- **killer**（[killer.java](file:///d:/TaczAttributeAdd/TaczCurios%201.20.1/TaczCurios/ck/MoonsTeams-1.20.1/src/main/java/com/moonstone/moonstonemod/item/blood/killer.java)）：失血比例 → 5 维属性 `MULTIPLY_BASE`（血越低越强），`curioTick` 实时刷新。
- **rage_lock**（[rage_lock.java](file:///d:/TaczAttributeAdd/TaczCurios%201.20.1/TaczCurios/ck/MoonsTeams-1.20.1/src/main/java/com/moonstone/moonstonemod/item/maxitem/rage/rage_lock.java)）：满血时受伤 ×0.75、击杀回血、治疗 ×0.25。
- **nightmareeye**（[nightmareeye.java](file:///d:/TaczAttributeAdd/TaczCurios%201.20.1/TaczCurios/ck/MoonsTeams-1.20.1/src/main/java/com/moonstone/moonstonemod/item/nightmare/nightmareeye.java)）：低血（≤1/3）时惩罚符号取反——负面变正面。
- **灵感**：适合"浮生"（满血减伤/低血加防）和"黄金"（光环类可以绑血量）。

### 2.2 伤害类型分流（减伤 / 免疫）
- **necora**（[AllEvent.java](file:///d:/TaczAttributeAdd/TaczCurios%201.20.1/TaczCurios/ck/MoonsTeams-1.20.1/src/main/java/com/moonstone/moonstonemod/event/AllEvent.java) L757）：魔法伤害 -70%、对亡灵特攻。
- **nightmare_head**（[nightmare_head.java](file:///d:/TaczAttributeAdd/TaczCurios%201.20.1/TaczCurios/ck/MoonsTeams-1.20.1/src/main/java/com/moonstone/moonstonemod/item/nightmare/nightmare_head.java)）：非近战/非投射物伤害归零，反弹 50%。
- **EntityMixin**：`isInvulnerableTo` 按伤害类型直接免疫（mhead 全免疫、redemption_degenerate 免疫魔法/摔落/火）。
- **灵感**：适合"黄金·伊甸之星"的瞬移失效思路（拦截类能力），以及给"旭光"削甲之外的免伤维度。

### 2.3 概率触发 / 闪避 / 反弹
- **immortal**（[immortal.java](file:///d:/TaczAttributeAdd/TaczCurios%201.20.1/TaczCurios/ck/MoonsTeams-1.20.1/src/main/java/com/moonstone/moonstonemod/item/maxitem/immortal.java)）：80% 概率闪避归零 + 反弹（按攻击者血量 50%/150%），破无敌帧 `invulnerableTime = 0`，死亡时对攻击者造成当前生命 20% 穿透伤害。
- **灵感**：我们已有 `invulnerableTime = 0` 先例（applyImaginaryDamage）。概率触发模式可给"羽渡尘"（停止 AI）和"往世的蛇影"（移除 buff）参考——我们用的就是"概率 = 虚数抗性"，事件内实时判定。

### 2.4 暴击 / 治疗 / 挖掘 自定义属性（AttReg）
- **机制**：[AttReg.java](file:///d:/TaczAttributeAdd/TaczCurios%201.20.1/TaczCurios/ck/MoonsTeams-1.20.1/src/main/java/com/moonstone/moonstonemod/init/AttReg.java) + [NewEvent.java](file:///d:/TaczAttributeAdd/TaczCurios%201.20.1/TaczCurios/ck/MoonsTeams-1.20.1/src/main/java/com/moonstone/moonstonemod/event/NewEvent.java)
- 注册 `heal`/`cit`/`break_speed` 三个自定义属性（玩家基础值 1.0），各饰品用瞬态修饰符叠加，事件内统一读取乘算（soulbattery 暴击 +25% 等）。
- **灵感**：可类比我们的 `IMAGINARY_DAMAGE_RESISTANCE`——多个饰品用同一个自定义属性做乘区，事件统一结算。**新系列全部"概率 = 虚数抗性"正应走这条统一属性路线。**

### 2.5 击杀充能 / 一次性消耗
- **the_pain_stone**（[the_pain_stone.java](file:///d:/TaczAttributeAdd/TaczCurios%201.20.1/TaczCurios/ck/MoonsTeams-1.20.1/src/main/java/com/moonstone/moonstonemod/item/pain/the_pain_stone.java)）：击杀存入目标 `maxHealth/2`，下次攻击消耗（一次性），溢出转治疗。
- **max_eye**（[max_eye.java](file:///d:/TaczAttributeAdd/TaczCurios%201.20.1/TaczCurios/ck/MoonsTeams-1.20.1/src/main/java/com/moonstone/moonstonemod/item/blood/max_eye.java)）：血池资源——击杀积累、受伤消耗免伤 90%、每 tick 衰减。
- **灵感**：适合"空梦"的击杀战利品/双倍伤害前置条件（击杀充能 → 概率双倍），以及"地藏御魂"的削甲资源化。

### 2.6 环境驱动（周围实体数量）
- **malice_die**（[malice_die.java](file:///d:/TaczAttributeAdd/TaczCurios%201.20.1/TaczCurios/ck/MoonsTeams-1.20.1/src/main/java/com/moonstone/moonstonemod/item/maxitem/malice_die.java)）：24 格内以玩家为目标的敌对数量 → 多属性差异化系数，cap 18。
- **fungus**（[fungus.java](file:///d:/TaczAttributeAdd/TaczCurios%201.20.1/TaczCurios/ck/MoonsTeams-1.20.1/src/main/java/com/moonstone/moonstonemod/item/plague/mobitem/fungus.java)）：10 格内蘑菇/友方数量 → 治疗加成，cap 1.5。
- **灵感**：适合"黄金"人物线的 36 格友方光环——按范围内友方数量动态提升 buff 等级或概率；也适合"伊甸之星"的瞬移失效范围判定。

---

## 3. 独特系统（值得借鉴的完整设计）

| 系统 | 机制 | 文件 |
|---|---|---|
| **噩梦套件联动** | 眼/头/斧/心互相依赖：无眼则头不生效、低血反转、死亡计数减惩罚 | nightmareeye / nightmare_head |
| **super_nightmare 解锁** | 击杀村民/掠夺者各 100 → 阈值发放新物品（进度驱动的解锁而非属性） | super_nightmare 系列 + AdvancementEvt |
| **死亡次数驱动** | 玩家死得越多，负面惩罚越小（100 次归零） | nightmareeye + nightmare_head |
| **免疫 Mixin** | `isInvulnerableTo` 按条件直接免疫 | EntityMixin |

---

## 4. 与新系列设计的映射建议

| 新系列 | 机制定位 | 推荐借鉴的模式 |
|---|---|---|
| **戒律**（霰弹枪/debuff） | 随机 debuff | twistedamout 层数叠加、immortal 概率触发 |
| **黄金**（手枪/光环） | 36 格友方 buff、瞬移失效 | fungus 环境驱动（友方数→等级）、malice_die 范围判定 |
| **旭光**（近战/攻速削甲） | 攻速攻伤成长、必定削甲 | germ 阈值分档成长（实时刷新）、bloodgene 双向进度 |
| **无限**（轻机枪/击杀收集） | 全属性加成、移除 buff | the_prison_of_sin（收集+边际递减）、virus（按类型计数） |
| **浮生**（近战/防御） | 百分比护甲韧性、停止 AI | rage_lock 满血减伤、killer 血量驱动、nightmareeye 条件反转 |
| **空梦**（霰弹/战利品） | 双倍伤害、战利品翻倍 | the_pain_stone 击杀充能、max_eye 资源型、ragegene 攻击积累 |

---

## 5. 落点注意（我们架构下的实现约束）

1. **实时刷新优先**：凡 NBT 计数成长型加成，用 `curioTick` 每 tick `addTransientAttributeModifiers`（固定 UUID + 先 remove 再 add），或事件内实时读取——不要 `onEquip` 一次性挂载。
2. **统一属性乘区**：所有"概率 = 虚数抗性"的触发走统一读取 `getAttributeValue(IMAGINARY_DAMAGE_RESISTANCE) ÷ 100`，对应 MoonsTeams 的 AttReg 统一属性模式。
3. **真伤穿透**：MoonsTeams 用 `dryOut` 伤害类型绕过护甲；我们的虚数伤害已走 `applyImaginaryDamage` setHealth 直伤，等效且无需新伤害类型。
4. **破无敌帧**：`invulnerableTime = 0` 已有先例，反弹/穿透类效果直接复用。
5. **成就驱动成长**：新系列 1/2/3 阶属性随饰品本体写死（`BaseCurioItem` 修饰符），成长由成就链发放更高阶物品实现，与 MoonsTeams 的"NBT 单物品成长"不同——我们的模式更接近 super_nightmare 的"阈值解锁新物品"。
