# Lava-Infused

Lava-Infused is a NeoForge mod for Minecraft **26.1.2** that adds glowing stone blocks and tiered furnaces with slow-flowing animated lava veins, along with matching world generation.

## Features

- **Lava-Infused Stone**, **Lava-Infused Cobblestone**, **Lava-Infused Deepslate**, and **Lava-Infused Cobbled Deepslate** with animated, tileable lava-vein textures and light level 4.
- Stone-pickaxe mining requirement with vanilla-style Silk Touch and cobbled-variant drops.
- Smelting recipes for cobblestone → stone and cobbled deepslate → deepslate variants.
- **Tiered Lava-Infused Furnaces** (base, iron, gold, diamond) with configurable speed percentages, optional fuel-burn scaling, no fuel waste while idle, crafting recipes, animated textures, a GUI info fly-out, and JEI/Jade integration.
- **Tiered Lava-Infused Crushers** (base, iron, gold, diamond) with animated blender-style tops, matching furnace tier speeds, crushing raw ores into 2x dust, and automatic raw-ore dust generation (reusing existing cross-mod dusts when detected, or registering tinted generic-icon dusts and standard tags/recipes for modded raw ores).
- Dedicated **Lava-Infused** creative tab.
- Overworld chunk generation for Lava-Infused Stone (in stone) and Lava-Infused Deepslate (in deepslate).
- Disabled-by-default one-time retroactive generation for existing chunks with master and per-type config toggles.
- Reusable texture generator and verifier in `tools/`.

## Compatibility

| Component    | Version                         |
|--------------|---------------------------------|
| Minecraft    | 26.1.2                          |
| NeoForge     | 26.1.2.130 (or newer)           |
| Java         | 25                              |
| Mod ID       | `lavainfused`                   |
| Source package | `com.skylark193.lavainfused`  |

## Quick links

- [Installation](installation.md) — install a release into Minecraft.
- [Blocks & World Generation](blocks-and-worldgen.md) — blocks, drops, smelting, ore generation, and retroactive generation config.
- [Furnaces](furnaces.md) — furnace tiers, crafting, config, GUI fly-out, and JEI/Jade support.
- [Crushers & Dusts](crushers-and-dusts.md) — automatic raw-ore dust detection/generation, crusher tiers, crushing and dust-to-ingot smelting recipes.
- [Development](development.md) — build the mod locally, run DataGen, and regenerate textures.
- [Contributing](contributing.md) — branch naming, Conventional Commits, pull requests, and releases.
- [Automation Reference](automation.md) — CI, release, and docs automation details.
- [Changelog](changelog.md) — notable changes by version.
- [AI Disclosure](ai-disclosure.md) — how AI tools are used in this project.
- [License](license.md) — MIT License details.

## What is automated

This repository is set up so that development stays focused on the mod itself:

- **CI** builds and verifies every push and pull request.
- **Pull requests** are validated for Conventional Commit titles and standard branch names.
- **Releases** are versioned automatically from Conventional Commits, tagged as `vX.Y.Z`, and published with a downloadable mod JAR.
- **Documentation** (this site) is rebuilt and deployed to GitHub Pages whenever documentation sources change on `main`.

## Downloads

Released mod JARs are available on the [GitHub Releases page](https://github.com/skylark193/lava-infused/releases).
