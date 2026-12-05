# TaczCurios（tcc）

TACZ（Timeless and Classics Zero）的 1.20.1 Forge 饰品子模组。提供枪械配件、饰品槽位、融合、裂罅、
工作台与商店等内容；物品与规则通过 `tcclib` 的变体/稀有度/融合框架统一承载。

- Minecraft 1.20.1 / Forge 47.4.0 / Java 17
- modid `tcc`，版本 `0.1.0`，协议 GPL-3.0
- 发布 jar 已内嵌依赖，玩家只需安装 `tcc`（以及 TACZ、TAA、Curios）

## 与上下游仓库的关系

| 仓库 | 角色 | 与 tcc 的关系 |
| --- | --- | --- |
| `tcc`（本仓库） | TACZ 饰品子模组，从 `xlvergilbaubles` 拆分出的 1.20.1 独立工程 | — |
| `xlvergilbaubles` | 拆分前的完整上游模组（同作者） | 不是依赖；与 tcc 内容重复，不建议同装 |
| `tcclib` | 公共库：变体体系、稀有度、融合、GUI 等 | 编译期依赖；`jarJar` 内嵌 `tcclib-1.20.1-prod` |
| `fusedcrit-core` | 暴击/伤害计算库 | 编译期依赖；`jarJar` 内嵌 `fusedcrit-core-1.20.1` |

依赖方向是单向的：`tcc → tcclib`、`tcc → fusedcrit-core`。`tcclib` 以 `mavenLocal()` 坐标
`com.xlxyvergil:tcclib-1.20.1:0.1.0` 参与编译，所以改 `tcclib` 后要先在那边发布到本地仓库，再构建 tcc。

## 构建

```sh
# Windows
gradlew.bat build

# Linux / macOS
./gradlew build
```

产物：

| 路径 | 说明 |
| --- | --- |
| `build/libs/tcc-0.1.0.jar` | **发布用**，`jarJar` 已内嵌 `tcclib-prod` 与 `fusedcrit-core`，并做过 reobf |
| `build/jar-plain/tcc-0.1.0.jar` | 未内嵌依赖的 plain jar，仅用于对照/调试，不要发给玩家 |

构建前确认：

- JDK 17 可用（`settings.gradle` 带 foojay 0.7.0，缺失时 Gradle 会自动下载 toolchain）。
- `tcclib` 已发布到本地 Maven：在 `tcclib` 目录执行 `gradlew.bat publishToMavenLocal`。
  解析不到 `com.xlxyvergil:tcclib-1.20.1:0.1.0` 时构建会直接失败，这是最常见的一次性配置问题。
- 首次构建需要联网拉 Forge/Mixin/Curios/TACZ/TAA 与 Modrinth、CurseMaven 的依赖，耗时较长。

## 开发环境

```sh
gradlew.bat runClient          # 开发客户端
gradlew.bat runServer          # 开发服务端
gradlew.bat runData            # 数据生成（--mod tcc --all）
gradlew.bat runGameTestServer  # GameTest
```

运行目录统一是仓库根下的 `run/`（见 `build.gradle` 的 `minecraft.runs`）。
`runClient`/`runServer` 使用 dev 映射，`jarJar` 依赖会以源码/类路径形式参与，不需要手动往 `run/mods` 放
`tcclib` 或 `fusedcrit-core`。

## 目录结构

```text
src/main/java/com/xlxyvergil/tcc/
├── Tcc.java                 @Mod 主类：注册、数据包同步、reload 监听
├── blocks/                  方块与方块实体
├── capabilities/            Capability（Curio 相关的附加数据）
├── client/                  客户端：JEI、菜单屏幕、渲染、模型谓词注册
├── config/                  TccConfig（含裂罅刷新/红条概率等）
├── datapack/                数据包工具（VariantSync 等）
├── event/                   事件处理（战利品、工具提示等）
├── items/                   物品
│   ├── curios/              饰品宿主（57 个）
│   │   ├── riven/           裂罅：池加载、生成、刷新、词条、类型枚举
│   │   └── tcc/             本模组自有饰品实现
│   ├── materials/           材料（裂罅碎片等）
│   └── variants/            变体宿主基类（TccVariantCurioItem）
├── loot/                    战利品函数
├── menu/                    容器菜单
├── mixin/                   Mixin
├── network/                 网络包
├── recipe/                  配方类型与序列化
├── registries/              注册表（TccItems 等）
├── shop/                    商店
└── util/                    工具类

src/main/resources/
├── META-INF/mods.toml       模组元数据与依赖声明
├── pack.mcmeta
├── assets/tcc/              blockstates / lang / models / textures
└── data/tcc/                数据包内容（见下表）
```

## 数据包目录一览

| 路径 | 内容 |
| --- | --- |
| `data/tcc/curio_variants/` | 88 个变体定义（含 8 个 `riven_*.json`） |
| `data/tcc/riven_pools/` | 8 个裂罅词条池（`general` / 7 种枪型） |
| `data/tcc/affixes/tcc_slot/attribute/` | 36 个饰品词条定义 |
| `data/tcc/recipes/`、`recipes/kuva_conversion/` | 合成与赤毒转换配方 |
| `data/tcc/loot_tables/blocks/` | 方块掉落 |
| `data/tcc/curios/entities/` | Curios 槽位绑定 |
| `data/tcc/tags/items/` | 物品标签 |

裂罅池的完整写法（字段、默认值、错误行为、如何新增类型）见
[docs/riven_pools-datapack-guide.md](docs/riven_pools-datapack-guide.md)。

## 常见坑

- **旧存档不迁移。** 1.5.x 的裂罅没有 `tcc_variant`，升级后会被判为无效物品（红名、不可装备、无词条），
  没有转换器；升级前备份存档。
- **裂罅 NBT 是两套键。** `tcc_variant` 决定类型与系列（`tcc:riven_pistol` …），
  `tcc_riven_pool` / `tcc_riven_layout` / `tcc_riven_affixes` / `tcc_riven_rolls` / `tcc_riven_lock` 等
  记录词条与刷新状态。`/give` 出来的裸 `tcc:riven` 没有变体，是无效物品，必须走工作台揭示或正常掉落。
- **新增裂罅类型不止加池文件。** 要同时改 6 处：`RivenType`、`curio_variants/riven_<type>.json`、
  `riven_pools/<type>.json`、中英 `lang`、`models/item/riven.json` 的 overrides，以及
  `RivenItem.RIVEN_VARIANTS` 白名单。漏掉最后一项会得到「红名、不可装备」的假裂罅。
  详见指南第十一章。
- **`/reload` 只重读数据包。** 改 JSON 会立即生效，改 Java 枚举/注册必须重启游戏。
- **属性 id 建议写全。** 池里的 `attr` 会先按原样查，再尝试 `neoforge:` → `forge:` 与
  `minecraft:generic.<path>` / `minecraft:player.<path>` 回退；拼错不会崩，但词条会白占槽位。
- **`tcclib` 必须先发布。** `mavenLocal` 里没有 `tcclib-1.20.1:0.1.0` 时，`gradlew build` 在依赖解析阶段
  就会失败，不是代码问题。
- **不要手动往 `build/libs` 放 plain jar。** 发布只认内嵌版；`build/jar-plain/` 下的同名 jar 不含
  `tcclib`/`fusedcrit-core`，单独安装会因缺依赖无法启动。

## 许可

GPL-3.0。见 `LICENSE`（若仓库未附带，以 `gradle.properties` 的 `license=GPL-3.0` 为准）。
