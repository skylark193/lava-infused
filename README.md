# Lava-Infused

[![CI](https://github.com/skylark193/lava-infused/actions/workflows/ci.yml/badge.svg)](https://github.com/skylark193/lava-infused/actions/workflows/ci.yml)
[![Docs](https://github.com/skylark193/lava-infused/actions/workflows/docs.yml/badge.svg)](https://skylark193.github.io/lava-infused/)
[![Release](https://img.shields.io/github/v/release/skylark193/lava-infused?include_prereleases)](https://github.com/skylark193/lava-infused/releases)
[![License: MIT](https://img.shields.io/badge/license-MIT-blue.svg)](LICENSE)

Lava-Infused is a NeoForge mod for Minecraft **26.1.2** that adds glowing, animated lava-infused stone blocks and world generation.

## Features

- **Four new blocks** with animated, tileable lava-vein textures and light level 4:
  - Lava-Infused Stone (`lava_infused_stone`)
  - Lava-Infused Cobblestone (`lava_infused_cobblestone`)
  - Lava-Infused Deepslate (`lava_infused_deepslate`)
  - Lava-Infused Cobbled Deepslate (`lava_infused_cobbled_deepslate`)
- **Mining & drops:** all four require at least a stone pickaxe. Stone and Deepslate drop their cobbled variants unless mined with Silk Touch; cobbled variants always drop themselves.
- **Smelting recipes:** Lava-Infused Cobblestone smelts into Lava-Infused Stone, and Lava-Infused Cobbled Deepslate smelts into Lava-Infused Deepslate.
- **Creative tab:** all mod blocks and items are available in the dedicated **Lava-Infused** creative tab.
- **World generation:** Lava-Infused Stone generates in stone and Lava-Infused Deepslate generates in deepslate during chunk generation in the Overworld.
- **One-time retroactive generation:** existing chunks can receive veins once via disabled-by-default config toggles (`retroactiveGeneration`, `retroactiveStoneGeneration`, `retroactiveDeepslateGeneration`). Stone and Deepslate generation each run only when both the master toggle and the matching specific toggle are enabled.
- **Reusable texture generator:** `tools/lava_texture_generator.py` and `tools/verify_lava_textures.py` generate and validate the animated vein textures with block connectivity, item silhouette masking, and configurable presets. See [tools/README.md](tools/README.md).

## Compatibility

| Component  | Version        |
|------------|----------------|
| Minecraft  | 26.1.2         |
| NeoForge   | 26.1.2.130     |
| Java       | 25             |
| Mod ID     | `lavainfused`  |
| Package    | `com.skylark193.lavainfused` |

## Installation

1. Install NeoForge 26.1.2.130 (or newer) for Minecraft 26.1.2.
2. Download the latest mod JAR from the [Releases page](https://github.com/skylark193/lava-infused/releases).
3. Place the JAR in your Minecraft `mods` folder.
4. Launch Minecraft with the NeoForge profile.

The mod is required on both the client and the server.

## Config

Retroactive generation options live in `config/lavainfused-common.toml` and are also available from the in-game config screen. All three options are disabled by default:

| Option | Default | Purpose |
|--------|---------|---------|
| `retroactiveGeneration` | `false` | Master switch for retroactive generation |
| `retroactiveStoneGeneration` | `false` | Allow retroactive Lava-Infused Stone in existing chunks |
| `retroactiveDeepslateGeneration` | `false` | Allow retroactive Lava-Infused Deepslate in existing chunks |

## Building from source

Requirements: JDK 25 and Git.

```bash
git clone https://github.com/skylark193/lava-infused.git
cd lava-infused
./gradlew build --no-daemon
```

The built mod JAR is written to `build/libs/lavainfused-<version>.jar`.

Other useful headless tasks:

```bash
./gradlew compileJava --no-daemon   # Compile only
./gradlew runData --no-daemon       # Run data generation
./gradlew runGameTestServer        # Run game tests
```

Regenerate the animated lava textures and verify them:

```bash
pip install -r requirements-textures.txt
python3 tools/lava_texture_generator.py --all
python3 tools/verify_lava_textures.py
```

## Documentation

Full documentation is published at **<https://skylark193.github.io/lava-infused/>**.

- [Blocks & World Generation](docs/blocks-and-worldgen.md)
- [Development guide](docs/development.md)
- [Contributing guide](docs/contributing.md)
- [Changelog](CHANGELOG.md)
- [AI Disclosure](AI_DISCLOSURE.md)

## Versioning and releases

Versions follow [Semantic Versioning](https://semver.org/) and are derived automatically from [Conventional Commits](https://www.conventionalcommits.org/) on `main`. Pushes to `main` that pass CI are tagged, released with a downloadable JAR, and reflected in `CHANGELOG.md` by GitHub Actions. See the [contributing guide](docs/contributing.md) for details.

## License

This project is licensed under the [MIT License](LICENSE). Build scaffolding is based on the [NeoForged MDK](https://github.com/NeoForged/MDK); see [TEMPLATE_LICENSE.txt](TEMPLATE_LICENSE.txt) for its license notice.

## AI disclosure

Development is assisted by AI tools. See [AI_DISCLOSURE.md](AI_DISCLOSURE.md) for details.

---

_Not an official Minecraft product. Not approved by or associated with Mojang Studios or Microsoft._
