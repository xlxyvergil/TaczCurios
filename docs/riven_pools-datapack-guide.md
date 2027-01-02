# 裂罅词条池数据包指南

> 适用：**XLCC（modid `xlcc`）0.1.0**，Minecraft 1.20.1 / Forge 47.4.0。
>
> 本文不是旧英文指南的翻译，而是按本工程当前实现重写的版本。文中的字段名、默认值、合法取值、错误行为都以
> `RivenPoolManager`、`RivenAffixDef`、`RivenType`、`RivenData`、`RivenGenerator`、`RivenLayout` 的代码为准；
> 旧指南（1.5.7）里已经不成立的说法统一列在[第十二章](#十二与旧指南的差异清单)。
>
> 不需要写代码：改 JSON 就能改裂罅的词条、数值区间和出现频率。

## 一、文件放在哪里

```text
data/<命名空间>/riven_pools/<类型>.json
```

XLCC 自带的池子在：

```text
data/xlcc/riven_pools/
├── general.json    通用（GENERAL）
├── pistol.json     手枪（PISTOL）
├── rifle.json      步枪（RIFLE）
├── shotgun.json    霰弹枪（SHOTGUN）
├── sniper.json     狙击枪（SNIPER）
├── smg.json        冲锋枪（SMG）
├── mg.json         机枪（MG）
└── rpg.json        发射器（RPG）
```

当前 8 个文件的实际权重与词条数：

| 文件 | 类型 id | `type_weights` | 词条数 |
| --- | --- | ---: | ---: |
| `general.json` | `general` | 60 | 19 |
| `pistol.json` | `pistol` | 110 | 14 |
| `rifle.json` | `rifle` | 120 | 14 |
| `shotgun.json` | `shotgun` | 100 | 14 |
| `sniper.json` | `sniper` | 90 | 14 |
| `smg.json` | `smg` | 100 | 14 |
| `mg.json` | `mg` | 90 | 14 |
| `rpg.json` | `rpg` | 60 | 14 |

几条硬规则：

- **文件名就是类型**，而且必须是 `RivenType` 里存在的 id（`general`、`pistol`、`rifle`、`shotgun`、
  `sniper`、`smg`、`mg`、`rpg`）。写错名字（或放进子目录）会让**整个池子被丢弃**，不是「换个池子」。
- 文件名只能用小写字母、数字、`_`、`-`、`.`（`ResourceLocation` 的合法字符）。大写文件名通常会在资源扫描阶段
  就被跳过，不会进入 XLCC 的解析，所以也不会有 XLCC 的警告。
- **同路径覆盖**：在你自己的数据包里放 `data/xlcc/riven_pools/rifle.json`，就会覆盖内置的步枪池。
- **不同命名空间是新增**，不是替换：`data/mypack/riven_pools/rifle.json` 会作为一个**额外的池**加载。
  但同一类型只会命中加载顺序里的第一个池（见第三章），所以两个池子同时支持一个类型时结果不可控，
  不建议这么做。
- 加载器是 `SimpleJsonResourceReloadListener`：世界加载和 `/reload` 都会重新读取全部池文件，
  不需要重启游戏。语言文件仍然属于资源包，改名字要动资源包。

## 二、池文件的结构

一个池文件只用两个顶层字段：

```json
{
  "type_weights": 120,
  "affixes": [
    { "id": "gun_damage",  "attr": "taa:bullet_gundamage",      "compute": "multiply_base", "sign": "positive", "buff": [0.042, 0.17], "debuff": [-0.042, -0.17], "chance": 0.45 },
    { "id": "crit_chance", "attr": "fusedcritical:crit_chance", "compute": "multiply_base", "sign": "positive", "buff": [0.042, 0.17], "debuff": [-0.042, -0.17], "chance": 0.35 },
    { "id": "recoil",      "attr": "taa:recoil",                "compute": "multiply_base", "sign": "negative", "buff": [-0.01, -0.04], "debuff": [0.01, 0.04], "chance": 0.30 }
  ]
}
```

- `type_weights`：可选，缺省 `1.0`。含义见第三章。
- `affixes`：**必填**，必须是数组，且不能为空。缺这个键、类型不是数组、或数组为空，整个池子都会被丢弃。
- 不认识的字段会被静默忽略（旧格式残留的 `range`、`weight`、`bias` 都属于这一类），不会报错。
- JSON 里不要写注释；游戏用的解析器不接受注释。

> 上面只放了 3 条词条是为了让例子短。真实文件是 14 条（`general.json` 是 19 条）。
> **一个池子至少要有 3 条有效词条才会被用于生成新裂罅**，原因见第三章。

## 三、`type_weights`：这个类型有多常见

`type_weights` 是**一个正数**，越大越常见：

```json
"type_weights": 120
```

它只描述**这个文件自己的类型**——加载器把 `weights.put(文件类型, type_weights)`，所以一个池文件不能给别的类型加权。
所有「可用池子」的权重加在一起做加权随机：

- 内置 8 个池子的权重合计 `730`（60+110+120+100+90+100+90+60）。
  步枪约 `120/730 ≈ 16.4%`，手枪约 `15.1%`，通用约 `8.2%`。
- 写 `120` 还是 `1.2` 没有区别，只要所有池子按同一比例缩放。
- **`type_weights` 缺省是 `1.0`**；写 `0` 或负数不会报错，但等于把该类型从抽取列表里静默移除。
- **权重只在池子「可用」时才参与**：一个池子必须同时满足
  1. `type_weights > 0`；
  2. 该类型的**有效词条数 ≥ 3**（`RivenPool.supports` 的硬性条件）。

  少于 3 条词条的池子照样能加载，但永远抽不到；如果你只留 1~2 条词条，这个类型就等于被停用了。
- `GENERAL` 不是兜底类型，它和其他类型一样按权重参与抽取（内置权重 60）。它只对「枪型限制」特殊：
  通用裂罅不限制武器（见第十一章）。
- 「一个类型一个池」**没有被代码强制**：`RivenPoolManager.poolFor(type)` 按加载顺序返回第一个
  `supports(type)` 的池子。不同命名空间新增的同类型池会让结果依赖加载顺序，不要依赖这种行为。

## 四、`affixes`：词条列表

- `affixes` 是数组，每个元素是一条词条定义。**所有词条都属于这个池子的类型**，词条里没有「适用枪型」字段，
  也不存在按类型过滤词条的逻辑（`RivenAffixDef.supports` 只检查 `attr` 非空）。
- 每条裂罅生成时抽 **2~4 条**词条，概率分别是 **45% / 35% / 20%**（`RivenLayout.COUNT_WEIGHTS`）。
  池子里的有效词条不够 4 条时，条数会被池子大小截断（例如 3 条词条的池子最多只出 3 条）。
- 一条裂罅**至多一条红条**。每个槽位都会独立判定一次「是否负面」，默认每次 30%
  （配置项 `riven_roll.negativeChance`，默认 `0.30`），命中就停止，所以越靠前的槽位越容易成为红条。
  一条红条都没有也是正常结果。
- 绿条取该词条的 `buff` 区间，红条取 `debuff` 区间；两者用的是同一条词条定义，所以**每条词条都可能变绿也可能变红**，
  没有「只绿」或「只红」的词条。
- `id` 在池内重复**不会被加载器拒绝**（没有唯一性校验）。但生成时按 `id` 去重，重复 id 会浪费候选，
  可能让最终抽到的词条少于预期条数。请保证池内 `id` 唯一。
- 改池子**只影响以后生成的裂罅**；已生成裂罅的数值存在物品 NBT 里，不会自动变化。
  但**刷新（reroll）会按当前池子重掷未锁定槽位**，这一点和旧指南不同，详见第八章。

## 五、词条字段详解

一条词条的完整形式：

```json
{
  "id": "reload",
  "attr": "taa:reload_time",
  "compute": "multiply_base",
  "sign": "negative",
  "buff": [-0.01, -0.04],
  "debuff": [0.01, 0.04],
  "chance": 0.35
}
```

### `id`：词条名

- **必填，字符串**。它决定 tooltip 的翻译键：`riven.affix.<id>`。
- 新词条必须在语言文件里补 `"riven.affix.<id>": "显示名"`；语言文件属于**资源包**，不是数据包。
  缺翻译时游戏会直接显示原始 key。
- **缺 `id` 的后果比其它字段严重**：`id` 是在单条词条的 `try/catch` 之外读取的，
  缺它会让整个池子加载失败（日志里是 `Skipping invalid riven pool ...` + `Required element 'id' is missing`），
  不是只跳过这一条。
- 池内重复 id 不会被拒绝，但会干扰抽取（见第四章），请保持唯一。

### `attr`：改哪个属性

- **必填，非空字符串**。缺 `attr` 或写成空串只跳过**这一条词条**（记录警告），池子本身保留。
- 解析顺序（`RivenAttributes.resolve`）：
  1. 先按原样查属性注册表；
  2. 以 `neoforge:` 开头的 id 会换成 `forge:` 再查；
  3. 以 `minecraft:` 开头的裸名会依次尝试 `minecraft:generic.<path>`、`minecraft:player.<path>`。

  所以旧写法 `minecraft:max_health`、`minecraft:movement_speed` 仍然可用，实际命中的是
  `minecraft:generic.max_health`、`minecraft:generic.movement_speed`。
- 常用写法（与内置池一致）：

  ```text
  minecraft:max_health / minecraft:movement_speed / minecraft:armor
  taa:bullet_gundamage / taa:magazine_capacity / taa:recoil / taa:reload_time
  taa:pierce / taa:headshot_multiplier / taa:effective_range / taa:bullet_count
  fusedcritical:crit_chance / fusedcritical:crit_damage
  ```

- **属性不存在不会崩游戏，也不会让池子加载失败**：词条照常生成、照常显示、照常占一个槽位，
  只是属性修饰符查不到而不会施加——等于白占一条。拼错 `attr` 是最难发现的数据包错误之一。

### `compute`：数值怎么施加

可选，缺省 `multiply_base`。取值只有三个（先 `trim` 再转小写）：

| 值 | 对应原版操作 | 含义 | tooltip |
| --- | --- | --- | --- |
| `multiply_base`（默认） | `MULTIPLY_BASE` | 按基础值乘算：`0.10` = 基础 × 1.10 | `+10.0%` |
| `multiply` | `MULTIPLY_TOTAL` | 在其它加成之后乘算，词条之间会互相放大 | `+10.0%` |
| `add` | `ADDITION` | 直接加绝对值：`2.0` 就是 +2 | `+2.0` |

- 写错（例如 `multiply-base`、`MultiplyBase`）会**跳过这一条词条**并记录
  `has an unknown compute, skipping`，不会回退成默认值。
- 比率、秒数、倍率类属性（后坐力、换弹时间、暴击伤害）通常用 `multiply_base`；
  计数类属性（穿透数、弹丸数、弹匣容量）用 `add` 更直观。
- 用错 `compute` 不会报错，只是结果和预期不同。例如弹匣容量用 `multiply_base` 配 `[0.5, 2.0]`，
  不是「多 0.5~2 发」，而是把 30 发弹匣变成 45~90 发。

### `sign`：数值大好还是小好

可选，缺省 `positive`。只回答一个问题：**数值越大越好，还是越小越好**。

| 值 | 含义 |
| --- | --- |
| `positive`（默认） | 越大越好 |
| `negative` | 越小越好 |

- 它**不改变数值大小**，只决定哪个方向算「有益」：`negative` 时 `buff` 写负数（更小 = 更好），
  `debuff` 写正数（更大 = 更差）。例如后坐力：

  ```json
  "sign": "negative",
  "buff": [-0.01, -0.04],
  "debuff": [0.01, 0.04]
  ```

  绿条显示 `-1.0%` 到 `-4.0%`（后坐力更低），红条显示 `+1.0%` 到 `+4.0%`（后坐力更高）。
- 写错（例如 `-1`、`down`、`neg`）会跳过这一条词条并记录 `has an unknown sign, skipping`。
  `positive` / `negative` 本身不区分大小写（会先转小写）。

### `buff`：有益（绿）区间

**必填**。它是一个至少包含两个数字的数组，词条变绿时从这一段里取值：

```json
"buff": [0.042, 0.17]
```

规则（`RivenAffixDef.orderBuff` / `orderDebuff`，内部走 `orderBand`）：

1. 只读前两个数，多余元素忽略；必须是有限数字（`NaN`、`Infinity` 不接受）。
2. 两个端点都不能是 `0`，也不能相等。
3. 按 `sign` 归一化后，两端都必须落在**有益侧**：
   - `sign: positive`：两个数都必须 `> 0`；
   - `sign: negative`：两个数都必须 `< 0`。
4. 满足条件后加载器会自动排成「弱端 → 强端」，JSON 里谁在前谁在后不影响结果。

任一条不满足，**只跳过这一条词条**，日志是
`has no valid buff band` 或 `has a zero end or the wrong side for its sign in buff`。

内置池的绿/红区间大体是 1:4（弱端 ≈ 强端 × 0.25），例如 `[0.042, 0.17]`、`[0.02, 0.08]`；
个别文件四舍五入后是 0.247~0.257，不必强求完全相等。

### `debuff`：有害（红）区间

**必填**，规则与 `buff` 对称，只是两端必须落在**有害侧**：

```json
"debuff": [-0.042, -0.17]
```

- `sign: positive`：两个数都必须 `< 0`；
- `sign: negative`：两个数都必须 `> 0`；
- 同样不能有 `0` 端点、不能两端相等；
- 加载器会排成「轻端 → 重端」。

**`debuff` 是必填的**：缺它、写成单个数字、或端点非法，这一条词条会被跳过并记录
`has no valid debuff band`，永远不会被抽到。

### `chance`：出现频率

**实际上必填**（缺省按 `0.0` 读取，然后被判为非法）：

- 必须 `> 0`；写 `0` 或负数会**跳过这一条词条**，日志是
  `has a missing or non-positive chance, skipping`。
- 只在**同一个池子内**比较，是「按权重、不放回」抽样的权重：
  `0.4` 大约相当于 `1.0` 的四成机会。抽走一条后，剩下词条的概率会按剩余权重重新归一化，
  所以「40%」不是固定频率。
- 它**完全不影响数值大小**，只影响被抽中的概率。

### 数值到底落在区间的哪里

区间端点不是平均值，也不是均匀分布。生成时先算一个质量 `t`，再取
`value = 区间起点 + 区间跨度 × t`：

```text
a = 0.1 + 0.1 × rand(0..9) + P(条数)        P = 0.45 / 0.35 / 0.20
b = 0.2（这条裂罅有红条） / 0.1（没有红条）
c = 0.445 ~ 0.645，20 档均匀
D = clamp(a × b + e × 0.1 − f × 0.1 + c, 0.11, 1.0)
t = (D − 0.11) / 0.89
```

- `e` 是这条裂罅红条的有害程度（0.1~0.5）：**红条越狠，绿条越好**。
- `f` 是刷新时已锁定绿条的平均质量：**锁定的绿条越好，新掷出的词条越差**。
- 当 `D` 低于该组合的理论下限 + 余量（无红条约 0.50~0.52，有红条约 0.55~0.61，随条数略变）时，
  有一半概率被推到 `t = 0`；当 `D ≥ 0.91` 时，有一半概率被推到 `t = 1`；其余情况保留原值。
  因此大多数落点集中在中段偏上；
  红条越狠、条数越多，越容易顶到强端。`t = 1` 永远表示「更强的效果」，对 `sign: negative` 就是更小的数。
- `a` 里还加了条数权重 `P`：4 条裂罅的单词条整体略好于 2 条裂罅。

调区间时按这个直觉即可：**想提高上限就抬强端，想降低下限就抬弱端；两端一起抬是整体加强。**

## 六、常见改法

**只调强弱**：改 `buff` / `debuff` 的端点。抬 `buff` 强端 = 提高上限；把 `debuff` 往 0 挪 = 减轻代价。
两端必须始终满足第五章的方向与「非 0、不相等」规则。

**让词条更常见 / 更稀有**：改 `chance`。只改频率，不改数值；想让某条彻底不出现就删掉它，
不要写 `0`（写 0 只会被跳过，效果一样但日志更吵）。

**删词条**：从 `affixes` 里删掉。删完记得确认**有效词条仍有 3 条以上**，否则整个类型会停止掉落裂罅。

**加一条只属于某个枪型的词条**：放进那个类型自己的池文件。词条没有「适用类型」字段，
放到 `rifle.json` 就只会在步枪池里出现。

**加一条全新词条**：在目标池的 `affixes` 里加一项，再到资源包补 `riven.affix.<id>` 的显示名。

**改类型出现率**：改对应文件的 `type_weights`，例如把 `sniper.json` 的 `90` 改成 `200`。
不需要手动归一化，也不影响其它文件。

**停用一个类型**：把该文件的 `type_weights` 设为 `0`（或删掉文件）。设为 `0` 时新裂罅不再抽到该类型，
但池子仍在注册表里，已有裂罅按 `xlvlib_riven_pool` 刷新仍然可用；**删除文件**时才会连刷新也失败
（刷新返回 `false`、物品不变）。

**整池替换**：在数据包里放同路径、同名的文件即可覆盖内置池。想追加而不是覆盖，不要用同名文件；
但注意同类型多池的选取顺序问题（第三章）。

## 七、写错时会发生什么

池子加载失败不会崩游戏，只会让相关类型不再产出新裂罅。所有日志的 logger 名都是 `xlcc-riven-pools`，
在 `logs/latest.log` 里搜这个名字即可。

### 整池被丢弃

| 原因 | 日志/异常 |
| --- | --- |
| 文件名不是 `RivenType` 的 id（或文件在子目录里） | `pool <id> file name does not match any riven type` |
| 缺 `affixes`，或它不是数组 | `Required element 'affixes' is missing` / 类型异常 |
| `affixes` 是空数组 | `pool <id> has no affixes` |
| 某条词条缺 `id` | `Required element 'id' is missing`（**整池失败**，不是跳过一条） |
| `type_weights` 不是数字 | 解析异常（整池失败） |
| 文件不是合法 JSON | 解析异常（整池失败） |

整池失败时日志先出现 `Skipping invalid riven pool <id>`，后面跟异常堆栈。

### 只丢一条词条

| 原因 | 日志 |
| --- | --- |
| `attr` 缺失或为空 | `has no attr, skipping` |
| `compute` 不是三个合法值之一 | `has an unknown compute, skipping` |
| `sign` 不是 `positive` / `negative` | `has an unknown sign, skipping` |
| `buff` 缺失、不是数组、少于两个数、含非有限数 | `has no valid buff band, skipping` |
| `buff` 有 0 端点、两端相等、或方向与 `sign` 不符 | `has a zero end or the wrong side for its sign in buff, skipping` |
| `debuff` 同上 | `has no valid debuff band` / `... in debuff, skipping` |
| `chance` 缺失、`≤ 0` | `has a missing or non-positive chance, skipping` |

一条词条都没剩下时，池子也会因为 `has no affixes` 被整池丢弃。

### 加载成功但行为不对

| 现象 | 原因 |
| --- | --- |
| 池子存在，但新裂罅永远抽不到这个类型 | 有效词条 < 3，或 `type_weights ≤ 0` |
| 词条出现在 tooltip 上，但属性不生效 | `attr` 拼错/属性不存在（占了槽位但没有修饰符） |
| tooltip 显示原始 key | 资源包缺 `riven.affix.<id>` |
| 两个同类型池子的表现不稳定 | `poolFor` 只取加载顺序里的第一个，后加载的同类型池可能永远不生效 |
| 旧裂罅显示红名、不能装备 | 缺 `xlvlib_variant`（旧存档或裸 `/give`），见第八章 |

## 八、必须知道的几件事

**只影响新生成的裂罅，但刷新会读当前池。**
已生成裂罅的每条词条、数值、红绿标记都存在物品 NBT 里，改 JSON 不会改已存的值。
但刷新（reroll）时会用 `xlvlib_riven_pool` 记录的池 id 重新取池子（取不到就回退到该类型的第一个可用池），
对**未锁定**槽位按当前词条定义重掷，并保留锁定槽位。因此：

- 调大 `buff` 不会让旧裂罅当场变强；
- 但旧裂罅刷新后的未锁槽位会用新池的新数值、新词条；
- 刷新也可能改变条数（例如只锁了第 1 槽的 4 条裂罅，刷新后可能只剩 2 条），锁定槽位始终保留。

**旧存档不迁移。**
1.5.x 及更早的裂罅没有 `xlvlib_variant`，`RivenData.from` 直接返回 `null`：物品不可装备、没有词条数据、
名字退回变体译名（通常表现为无效/红名），不是「全部读成红条」那么简单。没有转换器。
即使有 `xlvlib_variant`，旧词条缺 `ben` 标记时仍默认按红条读取（`RivenAffix.load` 的布尔缺省值是 `false`）。

**裂罅 NBT 由两套键组成。**

```text
xlvlib_variant       类型 + 系列（xlcc:riven_pistol … xlcc:riven_general，series = riven）
xlvlib_riven_pool    生成时用的池 id
xlvlib_riven_layout  布局 id（2_0/3_0/4_0/2_1/3_1/4_1）
xlvlib_riven_neg     红条下标，-1 表示无
xlvlib_riven_affixes 词条列表（每条含 id/attr/value/ben/compute_mode）
xlvlib_riven_rolls   已刷新次数
xlvlib_riven_lock    锁定掩码
xlvlib_riven_seed    预留（当前不写入）
```

类型**只由 `xlvlib_variant` 表达**，不在池文件里，也不在 `xlcc_riven_*` 里。手改 NBT 换类型时要同时改
`xlvlib_variant` 的 path；只改词条不会改类型，反过来只改变体则可能让旧词条按新类型的枪型门禁失效。

**多个数据包。**
同路径由高优先级数据包覆盖；不同命名空间是「新增池」。新增池的文件名仍然必须是类型 id，
并且同类型只命中一个池（加载顺序），所以不要用「新增一个同类型池」的方式做局部覆盖。

**服务端与客户端。**
池子、数值、刷新都在服务端算；客户端只负责显示。语言键在资源包。只给客户端装数据包不会改变服务器上的掷点。

**删池子的后果。**
新裂罅不再抽到该类型；已有裂罅仍可装备和使用，但刷新时若找不到池子会失败（返回 `false`，物品不变）。

**改词条 id 的后果。**
旧裂罅保留旧 id，若语言文件里删了旧键就显示原始 key；刷新时未锁槽位会换成新池里的 id。
池里删掉某条 id 不会清理旧裂罅上的该条词条。

## 九、完整示例

下面是一个覆盖 `data/xlcc/riven_pools/rifle.json` 的完整池子（4 条词条，含两条 `sign: negative`）：

```json
{
  "type_weights": 120,
  "affixes": [
    { "id": "gun_damage",  "attr": "taa:bullet_gundamage",      "compute": "multiply_base", "sign": "positive", "buff": [0.042, 0.17], "debuff": [-0.042, -0.17], "chance": 0.45 },
    { "id": "crit_damage", "attr": "fusedcritical:crit_damage", "compute": "multiply_base", "sign": "positive", "buff": [0.042, 0.17], "debuff": [-0.042, -0.17], "chance": 0.40 },
    { "id": "recoil",      "attr": "taa:recoil",                "compute": "multiply_base", "sign": "negative", "buff": [-0.01, -0.04], "debuff": [0.01, 0.04], "chance": 0.30 },
    { "id": "reload",      "attr": "taa:reload_time",           "compute": "multiply_base", "sign": "negative", "buff": [-0.01, -0.04], "debuff": [0.01, 0.04], "chance": 0.35 }
  ]
}
```

- 4 条词条 → 条数可以在 2~4 之间抽，不会被截断。
- `gun_damage` / `crit_damage` 是 `positive`：绿条为正、红条为负。
- `recoil` / `reload` 是 `negative`：绿条为负（更低的后坐力/换弹时间）、红条为正。
- 所有区间都满足「非 0、不相等、方向正确」；`chance` 都为正。
- 这只是示例，内置 `rifle.json` 还有 `crit_chance`、`fire_rate`、`magazine`、`pierce` 等 10 条。

## 十、速查表

### 池级

| 字段 | 必填 | 默认 | 合法值 | 写错的后果 |
| --- | --- | --- | --- | --- |
| `type_weights` | 否 | `1.0` | 任意数字 | 非数字 → 整池丢弃；`≤ 0` → 静默停用 |
| `affixes` | 是 | — | 非空数组，且有效词条 ≥ 3 才有用 | 缺失/空 → 整池丢弃 |

### 词条级

| 字段 | 必填 | 默认 | 合法值 | 写错的后果 |
| --- | --- | --- | --- | --- |
| `id` | 是 | — | 字符串 | 缺失 → **整池**丢弃；重复 → 浪费候选 |
| `attr` | 是 | — | 属性 id，非空 | 空 → 丢该条；拼错 → 白占槽位 |
| `compute` | 否 | `multiply_base` | `multiply_base` / `multiply` / `add` | 丢该条 |
| `sign` | 否 | `positive` | `positive` / `negative` | 丢该条 |
| `buff` | 是 | — | 2 个有限、非 0、不相等、在有益侧的数 | 丢该条 |
| `debuff` | 是 | — | 2 个有限、非 0、不相等、在有害侧的数 | 丢该条 |
| `chance` | 是 | `0.0`（等于没有） | `> 0` | 丢该条 |

### 类型 id 对照

| 类型 | 池文件 | 变体 id | 名称键 |
| --- | --- | --- | --- |
| `pistol` | `pistol.json` | `xlcc:riven_pistol` | `item.xlcc.riven.pistol` |
| `rifle` | `rifle.json` | `xlcc:riven_rifle` | `item.xlcc.riven.rifle` |
| `shotgun` | `shotgun.json` | `xlcc:riven_shotgun` | `item.xlcc.riven.shotgun` |
| `sniper` | `sniper.json` | `xlcc:riven_sniper` | `item.xlcc.riven.sniper` |
| `smg` | `smg.json` | `xlcc:riven_smg` | `item.xlcc.riven.smg` |
| `mg` | `mg.json` | `xlcc:riven_mg` | `item.xlcc.riven.mg` |
| `rpg` | `rpg.json` | `xlcc:riven_rpg` | `item.xlcc.riven.rpg` |
| `general` | `general.json` | `xlcc:riven_general` | `item.xlcc.riven.general` |

## 十一、怎么新增一个裂罅类型

新增类型（例如 `carbine`）**不是只加一个池文件**。裂罅已经并入变体体系：一个类型 = 一个枚举项 +
一个变体定义 + 一个池文件 + 语言键 + 模型谓词，外加一处容易漏掉的宿主白名单。下面按 5 个必改点 + 1 个
易漏点逐条说明。

> 前置约束：`RivenType.id()` 会直接当作 TACZ 的枪型字符串用（`GunTypeChecker` / `RivenData.matches`）。
> 新 type id 必须是 TACZ 真实存在的枪型；否则该类型的裂罅永远匹配不到武器、无法装备
> （`GENERAL` 除外，它走「不限制」分支）。纯粹自定义一个 TACZ 不认识的类型，只有改 TACZ 或改判定逻辑才可用。

### ① 在 `RivenType` 里加一项

文件：`src/main/java/com/xlxyvergil/xlcc/items/curios/riven/RivenType.java`

```java
public enum RivenType {
    PISTOL("pistol"),
    RIFLE("rifle"),
    SHOTGUN("shotgun"),
    SNIPER("sniper"),
    SMG("smg"),
    MG("mg"),
    RPG("rpg"),
    CARBINE("carbine"),
    GENERAL("general");

    public String id() {
        return this.id;
    }

    public String translationKey() {
        return "riven.type." + this.id;
    }

    public static List<RivenType> gunTypes() {
        return List.of(PISTOL, RIFLE, SHOTGUN, SNIPER, SMG, MG, RPG, CARBINE);
    }
}
```

要点：

- `id` 同时用于：池文件名、变体 id 后缀（`riven_<id>`）、`riven.type.<id>` 与 `item.xlcc.riven.<id>` 语言键、
  TACZ 枪型匹配。一旦发布就不要再改。
- **`GENERAL` 是特例**：它不限制武器（`RivenItem.getWeaponTypeRestriction` 对 `GENERAL` 返回空表，
  `RivenData.matches` 对 `GENERAL` 恒为真），并且 `gunTypes()` **不包含**它。
- `gunTypes()` 表示「真实枪型」集合，不含 `GENERAL`。它在当前 xlcc 1.20.1 里没有调用点，但仍要保持语义正确：
  新增真实枪型就加进去，像 `GENERAL` 这种伪类型不要加。
- 新项建议加在 `GENERAL` 之前，保持「`GENERAL` 永远最后」的阅读习惯。

### ② 加变体定义

文件：`src/main/resources/data/xlcc/curio_variants/riven_carbine.json`

```json
{
  "series": "riven",
  "slot": "xlvlib_slot",
  "translationKey": "item.xlcc.riven.carbine",
  "rarity": "xlvlib:rift",
  "icon": "xlcc:item/border_rift",
  "modelPredicateValue": 9.0
}
```

字段全部**必填**（变体定义解析时：缺任何一个或类型不对，整条定义返回 `null`）：

| 字段 | 本类型应写 | 说明 |
| --- | --- | --- |
| `series` | `riven` | 必须与生成端 `RivenData.SERIES_ID` 一致 |
| `slot` | `xlvlib_slot` | XLCC 的 Curios 槽位 id |
| `translationKey` | `item.xlcc.riven.<type>` | 变体的显示名键 |
| `rarity` | `xlvlib:rift` | 裂罅稀有度；本类型固定 `xlvlib:rift` |
| `icon` | `xlcc:item/border_rift` | 图标贴图（变体定义用），不是物品模型 |
| `modelPredicateValue` | 本宿主下一个未用的值 | `0.0` 保留给「无效变体」，真实变体从 `1.0` 起；现有 8 个是 1.0~8.0，新类型用 `9.0` |

变体 id 由文件名决定：`riven_<type>.json` → 变体 id `xlcc:riven_<type>`。类型解析只看这个前缀，
所以文件名/变体 id 必须严格是 `riven_<type>`。

### ③ 加词条池

文件：`src/main/resources/data/xlcc/riven_pools/carbine.json`（文件名必须等于 type id）

```json
{
  "type_weights": 60,
  "affixes": [
    { "id": "gun_damage",  "attr": "taa:bullet_gundamage",      "compute": "multiply_base", "sign": "positive", "buff": [0.042, 0.17], "debuff": [-0.042, -0.17], "chance": 0.45 },
    { "id": "crit_damage", "attr": "fusedcritical:crit_damage", "compute": "multiply_base", "sign": "positive", "buff": [0.042, 0.17], "debuff": [-0.042, -0.17], "chance": 0.40 },
    { "id": "recoil",      "attr": "taa:recoil",                "compute": "multiply_base", "sign": "negative", "buff": [-0.01, -0.04], "debuff": [0.01, 0.04], "chance": 0.30 }
  ]
}
```

- 至少 3 条有效词条，否则该类型永远不会被抽到（第三章）。
- `type_weights` 是新类型在全体类型里的相对权重。刚加时建议先给一个保守值（例如 60），
  观察后再调；所有池子的权重会一起归一化。
- 词条 id 可以复用其它池的（`riven.affix.<id>` 是全局共享的）；也可以新增专属词条，记得补语言键。

### ④ 补语言键（中英两份）

文件：`src/main/resources/assets/xlcc/lang/zh_cn.json`

```json
"item.xlcc.riven.carbine": "§d裂罅（卡宾枪）",
"riven.type.carbine": "卡宾枪",
```

文件：`src/main/resources/assets/xlcc/lang/en_us.json`

```json
"item.xlcc.riven.carbine": "§dRiven (Carbine)",
"riven.type.carbine": "Carbine",
```

- `item.xlcc.riven.<type>`：变体名（物品在无词条数据时的名字）。
- `riven.type.<type>`：裂罅物品显示名 `item.xlcc.riven.name`（`%s Riven` / `%s裂罅`）里的 `%s`。
- 缺 `item.xlcc.riven.<type>` 会显示原始 key；缺 `riven.type.<type>` 会让带类型名的物品名里出现原始 key。

### ⑤ 加模型 overrides

文件：`src/main/resources/assets/xlcc/models/item/riven.json`

在 `overrides` 数组末尾追加（谓词值必须与 ② 的 `modelPredicateValue` 完全一致）：

```json
{
  "predicate": {
    "xlvlib:variant": 9.0
  },
  "model": "xlcc:item/riven_carbine"
}
```

同时新增 `src/main/resources/assets/xlcc/models/item/riven_carbine.json`：

```json
{
  "parent": "item/generated",
  "textures": {
    "layer0": "xlcc:item/carbine",
    "layer1": "xlcc:item/border_rift"
  }
}
```

- 谓词名固定是 `xlvlib:variant`，由 `VariantModelProperties.registerAll(XlccItems.allItems())` 注册；
  值来自变体定义的 `modelPredicateValue`（`0.0` 只用于无效变体）。
- `layer0` 是你的枪型图标贴图，需要自己提供 PNG；`layer1` 用裂罅边框保持统一。
- 漏建模型文件不会崩，会显示紫黑缺失贴图；谓词值写错会串到别的类型贴图。

### ⑥ 别漏：把变体 id 加进宿主白名单

文件：`src/main/java/com/xlxyvergil/xlcc/items/curios/riven/RivenItem.java`

```java
private static final String[] RIVEN_VARIANTS = {
        "riven_pistol",
        "riven_rifle",
        "riven_shotgun",
        "riven_sniper",
        "riven_smg",
        "riven_mg",
        "riven_rpg",
        "riven_general",
        "riven_carbine"
};
```

`XlccVariantCurioItem` 在构造器里把这份名单固化成 `Set<String> variantIds`，`profileFor` 只认名单内的变体。
**漏加这一处的表现是：池子能加载、变体 JSON 也合法，但物品被当成「无效变体」——红名、不可装备、
不声明属性。** 顺序与 `RivenType` 声明顺序保持一致（`Set.of` 本身不关心顺序，但注释和可读性要求对齐）。

### 改完之后

- `RivenPoolManager`、`RivenGenerator`、`RivenData` **不需要改**：类型枚举会自动进入 `rollType` 的遍历，
  变体 id 由 `RivenData.variantIdFor(type)` 自动拼成 `xlcc:riven_<type>`，池子按文件名自动匹配。
- 这是代码改动，必须重新编译/重启；`/reload` 只能刷新数据包，不会重新加载枚举。
- 新类型不会追溯已有裂罅；只影响之后生成的裂罅。
- 自检顺序：日志无 `xlcc-riven-pools` 警告 → 用工作台揭示若干裂罅或触发几次裂罅掉落，
  确认能抽出新类型、名字正确、模型正确、词条属性生效。

## 十二、与旧指南的差异清单

旧指南指 `riven_pools-datapack-guide.en.md`（XLCC 1.5.7 版）。以下按「旧说法 → 本工程实际」列出，
每一条都能在对应类里找到依据。

| # | 旧指南的说法 | 本工程的实际行为 |
| --- | --- | --- |
| 1 | 适用于 XLCC 1.5.7+，Forge 1.20.1 与 NeoForge 1.21.1 完全相同 | 本工程是 `xlcc` 0.1.0，只维护 Forge 1.20.1；1.21.1 不在本仓库范围内 |
| 2 | 文件名写错「只是换了个池子」 | 文件名必须是 8 个 `RivenType` id 之一，否则整池丢弃（`file name does not match any riven type`）。旧指南另一处「否则加载失败」才是对的，两处自相矛盾 |
| 3 | `affixes` 至少 1 条；「保留至少 2 条」即可 | 加载器接受 ≥1 条，但 `RivenPool.supports` 要求**该类型有效词条 ≥ 3**；少于 3 条的池子永远抽不到，条数也会被池子大小截断 |
| 4 | 类型权重在「全部 8 个类型」之间比较 | 只在**有可用池**的类型之间比较：权重 `≤ 0` 或有效词条 < 3 的类型不参与，权重会被静默排除 |
| 5 | 缺 `id` 只是「这一条不合格，跳过」 | `id` 在逐条校验之前读取，任何异常都会冒泡到整池的 `try/catch`，结果整个池子加载失败 |
| 6 | 旧字段 `range`/`weight`/`bias` 被忽略；`buff`/`debuff` 缺失只会跳过该词条 | 旧字段确实被忽略；但如果因此所有词条都被跳过，池子会因 `has no affixes` 整池丢弃 |
| 7 | `attr` 直接写属性 id，例如 `minecraft:max_health` | 多了一层解析：`neoforge:` → `forge:`；`minecraft:` 裸名会先试 `minecraft:generic.<path>`、再试 `minecraft:player.<path>`。旧写法仍可用，但建议写完整 id |
| 8 | 属性不存在「只是词条空转、浪费槽位」 | 仍然不报错、不崩；但词条会照常显示、照常占位，属性不生效。数据包加载阶段不校验属性是否存在 |
| 9 | `chance 0.4` 表示出现频率约为 `1.0` 的 40% | 是「按权重、不放回」抽样的权重；抽走一条后其余词条按剩余权重重新归一化，不是固定频率 |
| 10 | 「只影响新生成的裂罅，改文件不会影响已有裂罅」 | 前半句对（已存数值不变）；但**刷新会读当前池**，未锁定槽位会按新池重掷，条数也可能变化 |
| 11 | 旧存档不兼容是因为缺 `ben`，所有词条被读成红条 | 真正的第一道门槛是 `xlvlib_variant`：旧裂罅没有变体 → `RivenData.from` 返回 `null`，整件物品无效（不可装备、无词条），不只是「全红」。有变体但缺 `ben` 时仍默认红 |
| 12 | 不同命名空间「新增一个池」，可以用来扩展 | 机制上确实新增，但同一类型只命中加载顺序中的第一个池（`poolFor` 遍历），同类型多池结果不可控；新增池的文件名仍必须是类型 id |
| 13 | 类型只由文件名表达，池文件里不写类型 | 类型由 `xlvlib_variant` 的变体 id（`riven_<type>`）表达，池文件仍以文件名定类型；两者必须一致，否则类型解析与池选取会错位 |
| 14 | `type_weights` 缺省按 1 处理 | 仍然是 `1.0`，没有变化 |
| 15 | 8 个池、每个 14 条词条（general 19 条）；general 是通用兜底 | 数量与权重（60/110/120/100/90/100/90/60）对得上；但 `GENERAL` 不是兜底，它按权重 60 正常参与抽取，只是不限制武器 |
| 16 | 8 个池的绿/红弱端都等于强端 × 0.25 | 大体是 1:4，个别文件四舍五入后为 0.247~0.257（如 `[0.018, 0.07]`、`[0.028, 0.11]`），不必强求精确相等 |
| 17 | 改 `id` 后旧裂罅会显示原始 key | 仍然成立；另外旧 id 若已从池里删除，刷新时未锁槽位会换成新池里的 id |
| 18 | 错误日志搜 `xlcc-riven-pools` | 仍然成立（logger 名未变） |
| 19 | 语言文件属于资源包，不属于数据包 | 仍然成立 |
| 20 | 池文件「只有两个字段」 | 池级仍然只有 `type_weights` 和 `affixes`；但词条级有 7 个字段，且未知字段会被忽略而不是报错 |
