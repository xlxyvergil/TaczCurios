# TACZ Weapon Mods (TCC)

Content mod for **TACZ (Timeless and Classics Zero)** running on **TCCLib 0.3.0**: weapon modification cards, typed Riven variants and affix pools, the Teshin shop/modding workbench and the Riven workbench. All engine code lives in TCCLib; TCC ships item/block registration plus data packs, models, textures and language files. Runs on integrated and dedicated servers. Version 2.0.0 targets NeoForge 1.21.1.

> Version 2.0.0 replaces the old trinket / Curios model completely. It is **not compatible with old saves or old datapacks** and provides no migration.

## Requirements

| | Version |
|---|---|
| Minecraft | 1.21.1 |
| Mod loader | NeoForge 21.1.x |
| Java | 21 |
| Required mods | **TCC Lib 0.3.0**, TACZ (Timeless and Classics Zero), TAA (TACZ Attribute Add) |
| Client-only prerequisites of TCCLib | Photon 2.x, LDLib2 2.x |
| Optional | JEI |

TCC and TCCLib 0.3.0 no longer use Curios. The old TCCLib 0.2.x notes about a mandatory Curios dependency no longer apply.

## Data packs

TCC has no Java slot registry or hardcoded variant-to-slot table. Its content is declared by data packs:

- `data/tcc/weapon_mods/*.json` — one definition per weapon-mod variant. Every entry declares `slotGroups`, e.g. `["tcclib:normal"]` for ordinary mods or `["tcc:special"]` for special-function mods. Riven variants must also declare `["tcclib:normal"]`.
- `data/tcc/weapon_mod_slots/*.json` — TCC's own slot definitions, with capacity, layout, colors, textures and name/description keys.
- `data/tcc/riven_pools/*.json` — the eight typed Riven affix pools.

Current TCC slot layout:

| Slot group | Count | Placement | Accepted TCC cards |
|---|---:|---|---|
| `tcclib:normal` | 8 (4 columns × 2 rows) | Main mod grid | Ordinary weapon mods and Rivens; built-in TCCLib slot definition |
| `tcc:special` | 1 | Right of the normal grid, lower row | Special-function mods: Ferocious Extension, Limit Speed, Kikaku Ichijin |
| `tcc:arcane` | 1 | Right of the normal grid, upper row | Arcane slot is displayed; no arcane card is assigned yet |

A weapon modification item is only installable when its variant definition explicitly names a loaded slot group; there is no default-slot fallback. TCCLib loads definitions on the server and syncs them to clients on login and `/reload`. Reopen an already-open modify screen after reloading so its slots are rebuilt. Tooltips show the slot type (`普通改装槽 / 特殊功能槽 / 赋能槽`) through TCCLib's `WeaponModSlotTooltip`.

## Usage

- Open the Teshin workbench and switch to the **Modify** tab: place a TACZ gun or a qualifying melee weapon in the weapon slot, then put mods into the matching slot groups.
- Weapon categories are **TACZ gun / bow and crossbow / qualifying melee**. Firearm restrictions and melee eligibility are checked by TCCLib on the server during installation; `kikaku_ichijin` is universally accepted by weapon type but still belongs in the special-function slot.
- Attribute mods apply only while the weapon is held in the main hand. Effect mods trigger only from the weapon carrying them.
- Installed mods persist in the weapon's NBT; closing the workbench returns the weapon together with its installed mods.

## Install

1. Install NeoForge 21.1.x for Minecraft 1.21.1.
2. Put `tcc-2.0.0-1.21.1.jar`, `tcclib-0.3.0-1.21.1.jar`, TACZ and TAA into `mods/`.
3. Launch once and check `config/tcc-common.toml`.

## Versions

| Minecraft | Branch | Loader | Artifact |
|---|---|---|---|
| 1.20.1 | `1.20.1` | Forge 47.x | `tcc-2.0.0-1.20.1.jar` |
| 1.21.1 | `1.21.1` | NeoForge 21.1.x | `tcc-2.0.0-1.21.1.jar` |

## Build from source

```sh
gradlew.bat build     # Windows
./gradlew build       # Linux / macOS
```

Output: `build/libs/tcc-2.0.0-1.21.1.jar`. Local development resolves TCCLib 0.3.0 from `mavenLocal()` first; run `publishToMavenLocal` in the matching TCCLib branch before building. IDE tasks: `gradlew runClient` / `runServer` / `runData`.

## Release

Pushing a tag `v<mod_version>-<minecraft_version>` triggers `.github/workflows/build.yml`: build, GitHub release and CurseForge upload. Release notes come from [CHANGELOG.md](CHANGELOG.md).

## License

GPL-3.0. See [LICENSE.md](LICENSE.md).

---

TCC 2.0.0 是 TCCLib 0.3.0 上的 TACZ 武器改装件内容模组，不依赖 Curios。槽位定义（特殊功能槽、赋能槽）与所有改装件的槽位归属均由数据包声明；普通件必须在 `weapon_mods/*.json` 写 `slotGroups`，缺省不允许安装。引擎、安装校验、数据同步和 tooltip 显示由 TCCLib 提供。
