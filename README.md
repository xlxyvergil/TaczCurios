# TACZ Weapon Mods (TCC)

Installable weapon mods for **TACZ (Timeless and Classics Zero)**: 88 weapon-mod variants on 58 host items that
install into a weapon's own 8 mod slots, the Riven (裂罅) system, a Riven workbench, a Teshin workbench with
Buy / Sell / Upgrade / Modify tabs, and an accessory shop. Runs on both client and server.

> Version 2.0.0 replaces the old trinket / Curios model completely. It is **not compatible with old saves or old
> datapacks** and provides no migration. Stay on 1.6.x if you need the old content.

## Requirements

| | Version |
|---|---|
| Minecraft | 1.20.1 |
| Mod loader | Forge 47.x |
| Java | 17 |
| Required mods | **TCC Lib 0.2.0+**, TACZ (Timeless and Classics Zero), TAA (TACZ Attribute Add) |
| Optional | JEI |

TCC itself no longer compiles against or depends on Curios. TCC Lib 0.2.0 still declares Curios as a mandatory
dependency for its unchanged legacy trinket API, so keep Curios installed alongside TCC Lib until TCC Lib drops it.

## Usage

- Open the Teshin workbench and switch to the **Modify** tab: place a TACZ gun or a melee weapon in the weapon
  slot, then put weapon mods into the 2×4 mod slots on the right.
- Weapon category / gun-type restrictions and the "one mod per item type, at most one Riven per weapon" rules are
  checked on the server when a mod is installed.
- Attribute mods apply only while the weapon is held in the main hand. Effect mods trigger only from the weapon
  carrying them (headshots, kills, hits, deaths and firing snapshots).
- Installed mods live in the weapon's `tcc_mods` NBT; closing the workbench returns the weapon together with all
  installed mods.

## Install

1. Install the loader for 1.20.1.
2. Drop `tcc-2.0.0-1.20.1.jar`, TCC Lib 0.2.0+ and the required mods above into your `mods/` folder.
3. Launch the game once and check `config/tcc-common.toml`.

The same jar works on a dedicated server; nothing is client-only.

## Versions

| Minecraft | Branch | Loader | Artifact |
|---|---|---|---|
| 1.20.1 | `main` | Forge 47.x | `tcc-<version>-1.20.1.jar` |
| 1.21.1 | `1.21.1` | NeoForge 21.1.x | `tcc-<version>.jar` |

## Build from source

```sh
gradlew.bat build     # Windows
./gradlew build       # Linux / macOS
```

Output: `build/libs/tcc-2.0.0-1.20.1.jar`. Local development resolves TCC Lib 0.2.0 from `mavenLocal()` first;
publish it with `publishToMavenLocal` in the TCC Lib project before building. In an IDE, `gradlew runClient` /
`runServer` / `runData`.

## Release

Pushing a tag `v<mod_version>-<minecraft_version>` triggers `.github/workflows/build.yml`: build, GitHub release,
CurseForge upload. Release notes come from [CHANGELOG.md](CHANGELOG.md).

## License

GPL-3.0. See [LICENSE.md](LICENSE.md).

---

TACZ Weapon Mods（TCC）是 TACZ 的武器改装件线：改装件是普通物品，只能安装到武器自身的 8 个改装位，不再使用饰品栏。
2.0.0 不兼容旧存档与旧数据包、不提供迁移；需与 TCC Lib 0.2.0+ 一起安装。
