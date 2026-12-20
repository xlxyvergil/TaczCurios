# TACZ Weapon Mods（TCC）

Weapon mod attachments for **TACZ (Timeless and Classics Zero)**: 87 weapon-mod variants on 57 host items
(0..7 normal slots, slot 8 special, slot 9 arcane), the Riven (裂罅) system, a workbench that converts weapon mods
into Kuva, plus Teshin's modding workbench. Runs on both client and server. Version 2.0.0 targets NeoForge 1.21.1.

## Requirements

| | Version |
|---|---|
| Minecraft | 1.21.1 |
| Mod loader | NeoForge 21.1.x |
| Java | 21 |
| Required mods | **TCC Lib 0.2.0+**, TACZ (Timeless and Classics Zero), TAA 1.4.9+ (TACZ Attribute Add); Curios only because TCC Lib's legacy Curio API still requires it |
| Client-only prerequisites of TCC Lib | Photon 2.2.12+, LDLib2 2.2.49+ |
| Optional | JEI |

## Install

1. Install the loader for 1.21.1.
2. Drop `tcc-2.0.0-1.21.1.jar`, TCC Lib 0.2.0 and the required mods above into your `mods/` folder.
3. Launch the game once and check `config/tcc-common.toml`.

The same jar works on a dedicated server; nothing is client-only.

## Versions

| Minecraft | Branch | Loader | Artifact |
|---|---|---|---|
| 1.20.1 | `main` | Forge 47.x | `tcc-<version>.jar` |
| 1.21.1 | `1.21.1` | NeoForge 21.1.x | `tcc-<version>.jar` |

## Build from source

```sh
gradlew.bat build     # Windows
./gradlew build       # Linux / macOS
```

Output: `build/libs/tcc-1.6.0.jar`. In an IDE, `gradlew runClient` / `runServer` / `runData`.

## Release

Pushing a tag `v<mod_version>-<minecraft_version>` triggers `.github/workflows/build.yml`: build, GitHub release,
CurseForge upload. Release notes come from [CHANGELOG.md](CHANGELOG.md).

## License

GPL-3.0. See [LICENSE.md](LICENSE.md).

---

TACZ Curios 是枪械配件与饰品线，需与 TCC Lib 一起安装。
