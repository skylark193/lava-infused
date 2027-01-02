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
- **Tiered Lava-Infused Furnaces:** Lava-Infused Furnace (150% default speed), Iron (175%), Gold (200%), and Diamond (225%) furnaces. Each tier's speed is configurable from 100%–400%, fuel burn time adjusts so all tiers smelt the same items per fuel (toggleable), fuel is not wasted while idle, and a GUI info fly-out shows live speed, items left to burn, fuel remaining, progress, and status.
- **JEI & Jade integration:** All four furnaces are JEI smelting catalysts; the progress arrow opens smelting recipes, the flame icon opens tier-specific fuel recipes with speed-adjusted burn times, the fly-out area is avoided by JEI, and Jade shows live furnace stats on look-at.
- **Tiered Lava-Infused Crushers:** Base, Iron, Gold, and Diamond crushers with animated blender-style tops, sharing the furnace tier speed config and bonuses. Crushers accept only raw-ore crushing recipes and output 2x dust per raw ore.
- **Automatic raw-ore dusts:** Detects raw ores from vanilla and other mods, reuses existing dust items when found (e.g. FTB Materials or other `*_dust`/`dust_*` items), or generates `lavainfused:<material>_dust` using one generic dust icon tinted per material and tagged under `c:dusts/<material>`. Every dust gets a dust-to-ingot smelting recipe if one does not already exist.
- **Lava-Infused ores, items & blocks:** Glowing versions of coal, redstone, lapis lazuli, diamond, iron, and gold ores and storage blocks plus their items/ingots. Each corresponding vanilla ore vein has a 25% chance to generate as a Lava-Infused vein instead. Ores support Silk Touch and Fortune, crush into 3x items in the Crusher, smelt into 1x items, and condense into storage blocks.
- **Lava-Infused tool sets:** Full pickaxe, shovel, axe, sword, and hoe sets for Stone, Iron, Gold, and Diamond tiers, crafted with Lava-Infused materials. Each tool matches its vanilla counterpart's mining tier and attack stats with +50% durability, +25% mining speed, and gold-level enchantability (22).
- **Lava-Infused Smooth Stone & Lava-Infusers:** Glowing Smooth Stone (smelted from Lava-Infused Stone) and four Lava-Infuser tiers (Base 100%, Iron 125%, Gold 150%, Diamond 175%) with tinted furnace-front textures. Infusers process only special 800-tick infusing recipes converting vanilla items/blocks into their Lava-Infused versions (so a coal processes only 2 items vs 8 in a standard furnace), share Lava-Infused Coal burn/speed/double-output bonuses and the bonus output slot, and are crafted from Lava-Infused Smooth Stone and Redstone around previous tiers.
- **Lava-Infused Coal fuel & bonus output slot:** Burns for 12 items in standard furnaces and 16 items in Lava-Infused Furnaces/Crushers, grants +25% speed while burning in mod machines, and gives a 10% double-output chance. Mod machines now include a second bonus output slot to hold bonus outputs without overflow; processing waits until both output slots have room.
- **Reusable texture generator:** `tools/lava_texture_generator.py` and `tools/verify_lava_textures.py` generate and validate the animated vein textures with block connectivity, item silhouette masking, composite furnace faces, and configurable presets. See [tools/README.md](tools/README.md).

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

Options live in `config/lavainfused-common.toml` and are also available from the in-game config screen.

**Retroactive generation** (all disabled by default):

| Option | Default | Purpose |
|--------|---------|---------|
| `retroactiveGeneration` | `false` | Master switch for retroactive generation |
| `retroactiveStoneGeneration` | `false` | Allow retroactive Lava-Infused Stone in existing chunks |
| `retroactiveDeepslateGeneration` | `false` | Allow retroactive Lava-Infused Deepslate in existing chunks |

**Furnaces:**

| Option | Default | Range | Purpose |
|--------|---------|-------|---------|
| `lavaFurnaceBaseSpeed` | `150` | 100–400 | Base furnace speed (% of vanilla) |
| `lavaFurnaceIronSpeed` | `175` | 100–400 | Iron furnace speed (% of vanilla) |
| `lavaFurnaceGoldSpeed` | `200` | 100–400 | Gold furnace speed (% of vanilla) |
| `lavaFurnaceDiamondSpeed` | `225` | 100–400 | Diamond furnace speed (% of vanilla) |
| `lavaFurnaceFuelAdjustment` | `true` | boolean | Scale fuel burn time with speed so all tiers smelt the same items per fuel |

See [docs/furnaces.md](docs/furnaces.md) for crafting, mechanics, GUI, and JEI/Jade details.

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
- [Lava-Infused Furnaces](docs/furnaces.md)
- [Crushers & Auto Dusts](docs/crushers-and-dusts.md)
- [Ores, Items, Blocks & Fuel](docs/ores-and-fuel.md)
- [Tools](docs/tools.md)
- [Lava-Infused Smooth Stone & Lava-Infusers](docs/infuser.md)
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
