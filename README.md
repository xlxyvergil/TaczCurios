# Xlvergil’s Combat Customization (TCC)

Xlvergil’s Combat Customization (TCC, Chinese display **xl的战斗改装**) is a content mod for **TACZ (Timeless and Classics Zero)** running on **TCCLib 0.4.0**: weapon modification cards, typed Riven variants and affix pools, polarity and MOD capacity, the Teshin shop/modding workbench and the Riven workbench. All engine code lives in TCCLib; TCC ships item/block registration plus data packs, models, textures, language files and its own Modify-page panel module. Runs on integrated and dedicated servers. The technical id remains `tcc` for save and artifact compatibility. TCCLib 0.4.0 draws workbench VFX and UI with its own runtime; no third-party VFX/GUI library is required.

> Version 2.0.0 replaces the old trinket / Curios model completely. It is **not compatible with old saves or old datapacks** and provides no migration. Stay on 1.6.x if you need the old content.

## Requirements

| | Version |
|---|---|
| Minecraft | 1.20.1 |
| Mod loader | Forge 47.x |
| Java | 17 |
| Required mods | **TCC Lib 0.4.0**, TACZ (Timeless and Classics Zero), TAA (TACZ Attribute Add) |
| Optional | JEI |

TCC and TCCLib 0.3.0+ no longer use Curios. The old TCCLib 0.2.x notes about a mandatory Curios dependency no longer apply.

The 1.20.1 branch targets **TCCLib 0.4.0** (`versionRange="[0.4.0,)"`). 0.4.0 is not published to CurseForge or any public Maven yet; do not use the old 0.3.x CurseMaven file, which still declares third-party VFX dependencies. For local development build TCCLib 1.20.1 first (`build` and `devJar`), then build TCC against that official-mapped dev jar.

## Data packs

TCC has no Java slot registry or hardcoded variant-to-slot table. Its content is declared by data packs:

- `data/tcc/weapon_mods/*.json` — one definition per weapon-mod variant. Every entry declares `slotGroups`, e.g. `["tcclib:normal"]` for ordinary mods or `["tcc:special"]` for special-function mods. Riven variants must also declare `["tcclib:normal"]`.
  Every TCC variant also declares a top-level integer `maxLevel` (`>= 0`): the **only** source of its fusion level cap. A variant without `maxLevel` (including other mods' cards such as xlvb) has no level system: no level line is shown and it cannot be fused or upgraded. Fusion level caps are no longer controlled by rarity or by `tcc-common.toml`.
  On 1.20.1 every TCC variant also declares `tcc_modding`: `polarity` (`madurai`, `vazarin`, `naramon`, `zenurik`, `unairu` or `umbra`), `capacityCost` (capacity tier 1, shown as level 0) and `capacityPerLevel`.
- `data/tcc/weapon_mod_slots/*.json` — TCC's own slot definitions, with capacity, layout, colors, textures and name/description keys.
- `data/tcc/riven_pools/*.json` — the eight typed Riven affix pools.

Current TCC slot layout:

| Slot group | Count | Placement | Accepted TCC cards |
|---|---:|---|---|
| `tcclib:normal` | 8 (4 columns × 2 rows) | Main mod grid | Ordinary weapon mods and Rivens; built-in TCCLib slot definition |
| `tcc:special` | 1 | Right of the normal grid, lower row | Special-function mods: Ferocious Extension, Limit Speed, Kikaku Ichijin, Ural Wolf Tag, Careful Heart |
| `tcc:arcane` | 1 | Right of the normal grid, upper row | Arcane slot is displayed without polarity and consumes no MOD capacity; no arcane card is assigned yet |

A weapon modification item is only installable when its variant definition explicitly names a loaded slot group; there is no default-slot fallback. TCCLib loads definitions on the server and syncs them to clients on login and `/reload`. Reopen an already-open modify screen after reloading so its slots are rebuilt. Tooltips show the slot type (`普通改装槽 / 特殊功能槽 / 赋能槽`) through TCCLib's `WeaponModSlotTooltip`.

## Polarity and MOD capacity (1.20.1)

This is TCC-owned gameplay layered on TCCLib's generic item, fusion and workbench engine. The 1.21.1 branch has not received this feature yet.

### Capacity

- Every modifiable weapon has a fixed **30** capacity. There is no equipment level, weapon rank or capacity growth config.
- **Orokin Catalyst** (`tcc:orokin_catalyst`) permanently doubles one weapon instance to **60** capacity. The Modify-page button consumes exactly one catalyst from the player's main inventory; the flag lives in that weapon's NBT and a second activation is rejected without consuming anything.
- Both `tcc:orokin_catalyst` and `tcc:forma` can appear in the same loot chests as the fusion vessel: nether fortress, all four bastion chest tables and End City treasure. Each has its own independent configurable pool under `orokin_catalyst_loot` / `forma_loot` in `tcc-common.toml` (`netherChance`, `endChance`, `netherMin/Max`, `endMin/Max`). Defaults are 5% in both dimensions and one item per hit. Ancient City chests do not receive these two pools.
- Only ordinary (`tcclib:normal`) and special-function (`tcc:special`) slots have polarity and consume capacity. The arcane slot has no polarity, cannot be polarized, and is always outside MOD capacity accounting. Non-TCC cards without TCC metadata are exempt; malformed or missing TCC metadata fails closed for new installs.
- Capacity used is always derived from currently installed cards, their fusion levels and slot polarities. It is never cached in NBT.

| Card polarity vs. slot polarity | Actual drain |
|---|---|
| Same valid polarity | `ceil(base × 0.5)` |
| Different valid polarities | `ceil(base × 1.25)` |
| Card has polarity, slot is blank | `base` |
| Card has no polarity | `base` |

`base = capacityCost + (capacityRank - 1) × capacityPerLevel`, where `capacityRank = level + 1`. Capacity growth simply treats the card's current internal level `L` as tier `L + 1`. Each card's level cap comes exclusively from its own variant JSON `maxLevel`; `fusion_upgrade` in `tcc-common.toml` still configures EBC and the level-scale blacklist, but no longer controls any level cap. Unloading is always allowed. Replacing a card first excludes the target slot's old card. A pre-existing over-capacity loadout keeps working and may replace cards only if the resulting total fits; otherwise new installs are rejected.

Temporary TCC 1.20.1 card table (85 variants total, all with an explicit `maxLevel`): 84 upgradable variants (including all eight typed Rivens) have `capacityCost = 2` and `capacityPerLevel = 1`; `kikaku_ichijin` has `capacityCost = 14`, `capacityPerLevel = 0` and `maxLevel = 0` (no level system). The temporary per-card `maxLevel` values preserve the old behaviour until the second-stage per-card balance pass: 26 common/uncommon cards use `10`, 58 rare/epic/Rift cards (including the eight Rivens) use `12`, and `kikaku_ichijin` uses `0`. With these values a maxed common/uncommon card costs 12, a maxed rare/epic/Riven costs 14, and `kikaku_ichijin` always costs 14. This is TCC's own balance table, not a claim that every card matches its Warframe counterpart's base drain or rank cap.

### Slot polarity and Forma

- All slots of a fresh weapon are blank (no polarity). Cards always have polarities, including all eight typed TCC Rivens; there are no unpolarized TCC cards.
- Polarity icons are drawn by the TCC panel module above the eight ordinary slots and the special-function slot only. Clicking an icon opens a modal picker with Madurai, Vazarin, Naramon, Zenurik, Unairu and Umbra. The arcane slot has no polarity marker or picker, and the server rejects polarity-change packets targeting it.
- Changing a slot polarity consumes one **Forma** (`tcc:forma`). Only an empty slot may be polarized or re-polarized; if a card is installed the client is told to remove it first and nothing is consumed.
- Cancel, clicking outside and Escape close the picker without a request. Confirmation, material availability, menu identity, target slot emptiness, writable state and item consumption are revalidated on the server. Results are matched to the originating request id and menu container id.
- Server actions for catalysis and polarization use TCC's own `tcc:modding` channel (protocol `1`), independent of TCCLib's variant-slot sync protocol.

### TCC slot panel module

On 1.20.1 TCC registers `tcc:modding_panel` with unique `order = 1` implementing TCCLib's neutral `ClientWeaponModPanelModule`. It declares its own module `size` and supplies local coordinates relative to the box TCCLib allocates; the library stacks module boxes by order without overlap. It claims only `tcclib:normal`, `tcc:special` and `tcc:arcane`, owns their frames, polarity icons, capacity HUD, Catalyst button, count badges, tooltips and modal picker, and supplies the capacity installation check. Other mods' slot groups are never validated, positioned or drawn by TCC; unclaimed groups are filled through declared default trays or the owning mod's own module (xlvb registers its own module with `order = 2`). The 1.20.1 panel contract is strict: invalid size, layout or overflow throws instead of falling back to old absolute coordinates. No Mixin and no private TCC `MenuType` are used; native item transport stays in TCCLib's menu. See TCCLib's `README_PANEL_API.md` for the public contract.

## Usage

- Open the Teshin workbench and switch to the **Modify** tab: place a TACZ gun or a qualifying melee weapon in the weapon slot, then put mods into the matching slot groups.
- Weapon categories are **TACZ gun / bow and crossbow / qualifying melee**. Firearm restrictions and melee eligibility are checked by TCCLib on the server during installation; `kikaku_ichijin` is universally accepted by weapon type but still belongs in the special-function slot.
- Attribute mods apply only while the weapon is held in the main hand. Effect mods trigger only from the weapon carrying them.
- Installed mods persist in the weapon's NBT; closing the workbench returns the weapon together with its installed mods.

## Install

1. Install Forge 47.x for Minecraft 1.20.1.
2. Put `tcc-2.0.0-1.20.1.jar`, `tcclib-0.4.0-1.20.1.jar`, TACZ and TAA into `mods/`.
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

Output: `build/libs/tcc-2.0.0-1.20.1.jar`. TCCLib 0.4.0 is not on a public repository yet; the build consumes a locally built jar by default (`TCCLib/TCCLib 1.20.1/tcclib/build/devlibs/tcclib-0.4.0-1.20.1.jar`, sibling to this workspace) or an explicit `-PtccLocalTcclibJar=<absolute path>` (alias `-PlocalTcclibJar=...`). Neither `mavenLocal()` nor CurseMaven is used for TCCLib; the old `10504835` fileId is intentionally not referenced. IDE tasks: `gradlew runClient` / `runServer` / `runData`.

## Release

Pushing a tag `v<mod_version>-<minecraft_version>` triggers `.github/workflows/build.yml`: build, GitHub release and CurseForge upload. Release notes come from [CHANGELOG.md](CHANGELOG.md).

## License

GPL-3.0. See [LICENSE.md](LICENSE.md).

---

TCC 2.0.0 是 TCCLib 0.4.0 上的 TACZ 武器改装件内容模组，不依赖 Curios，也不需要任何第三方 VFX/GUI 前置。槽位定义（特殊功能槽、赋能槽）与所有改装件的槽位归属均由数据包声明；普通件必须在 `weapon_mods/*.json` 写 `slotGroups`，缺省不允许安装。引擎、安装校验、数据同步和 tooltip 显示由 TCCLib 提供。
