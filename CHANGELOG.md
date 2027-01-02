# Changelog

All notable changes to this project are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).
Entries are generated automatically from [Conventional Commits](https://www.conventionalcommits.org/) by the release workflow.

## [Unreleased]

## [0.7.0] - 2027-01-02

### Added

- add Lava-Infused Smooth Stone and Lava-Infusers (#11) ([885e2c6](https://github.com/skylark193/lava-infused/commit/885e2c63367976bf542d135716336f7138245f05))

### Added

- Lava-Infused Smooth Stone block (smelted from Lava-Infused Stone) with animated lava-vein textures and creative tab entry.
- Four Lava-Infuser machine tiers (Base 100%, Iron 125%, Gold 150%, Diamond 175%) with smooth-stone + furnace-front textures and iron/gold/diamond tints, crafted from Lava-Infused Smooth Stone, Redstone, and tier storage blocks.
- Dedicated `lavainfused:infusing` recipe type and recipes converting vanilla items/blocks into Lava-Infused variants (800 ticks per recipe; 2 items per coal vs 8 in a standard furnace at base speed), with furnace-style fuel handling, Lava-Infused Coal burn/speed/double-output bonuses, and bonus output slot.

## [0.6.0] - 2027-01-02

### Added

- add Lava-Infused iron/gold ores and tool sets (#10) ([4cb6f63](https://github.com/skylark193/lava-infused/commit/4cb6f634dc537edf200d012d827e967e7333a9a6))

### Added

- Lava-Infused Iron and Gold ores, ingots, and storage blocks with animated textures, vanilla-matching pickaxe tiers, Silk Touch/Fortune loot, 25% vanilla-vein-replacement worldgen, condensing/crushing/smelting recipes, and creative tab entries.
- Full Lava-Infused tool sets (pickaxe, shovel, axe, sword, hoe) for Stone, Iron, Gold, and Diamond tiers: vanilla crafting patterns using Lava-Infused materials, same mining tiers and attack stats as vanilla counterparts, +50% durability, +25% mining speed, gold-level enchantability (22), animated item textures, and vanilla tool/item tags for enchanting.

## [0.5.0] - 2027-01-02

### Added

- add Lava-Infused ores, fuel bonuses, and bonus output slot (#9) ([08839f5](https://github.com/skylark193/lava-infused/commit/08839f528810d15911414c74f5ba34a44bb3faa9))

### Added

- Lava-Infused Coal, Redstone, Lapis Lazuli, and Diamond ores, items, and storage blocks with animated lava-vein block/item textures, creative tab entries, vanilla-matching pickaxe tiers, and Silk Touch/Fortune loot drops.
- 25% worldgen vein replacement for all four vanilla ore types (stone and deepslate veins), condensing storage-block recipes, 3x crusher recipes, and 1x smelting recipes for the new ores.
- Lava-Infused Coal fuel support: 12-item burn in standard furnaces via the `neoforge:furnace_fuels` data map, 16-item burn in Lava-Infused Furnaces and Crushers, +25% speed while burning, and a 10% double-output chance.
- Second bonus output slot on Lava-Infused Furnaces and Crushers with dual-slot room checks, hopper extraction, and GUI background; JEI fuel view reflects machine-specific Lava-Infused Coal burn time and speed bonus.

## [0.4.0] - 2027-01-02

### Added

- add tiered crushers and automatic raw-ore dust system (#8) ([e450790](https://github.com/skylark193/lava-infused/commit/e450790db2a7216401a82b126931ac5527ecd5b4))

### Added

- Automatic raw-ore dust system that scans vanilla and modded raw ores at startup, reuses existing cross-mod dust items when found, or generates `lavainfused:<material>_dust` items with a shared generic dust icon tinted per material, standard `c:dusts/<material>` tags, runtime item model definitions, and runtime-injected crushing and dust-to-ingot smelting recipes.
- Four tiered Lava-Infused Crushers (base/iron/gold/diamond) with animated blender-style top textures and lava-vein side/bottom textures, a custom crushing recipe type accepting only raw ores and outputting 2x dust, furnace-like fuel/speed mechanics sharing the furnace tier speed config, and shaped crafting recipes (lava-stone/deepslate base ring and iron/gold/diamond upgrade rings).
- Dust-to-ingot smelting recipes for generated dusts and any detected cross-mod dust lacking an existing dust-to-ingot smelting recipe.

## [0.3.0] - 2027-01-02

### Added

- add tiered lava-infused furnaces with JEI and Jade support (#7) ([7a2459e](https://github.com/skylark193/lava-infused/commit/7a2459e2eb196f12423b449983318b9fafc57ce4))

### Added

- Tiered Lava-Infused Furnaces: Lava-Infused Furnace (150% default), Iron (175%), Gold (200%), and Diamond (225%) with animated lava-vein textures (normal and lit fronts), stone-pickaxe mining requirements, self-drops, and creative tab entries.
- Shaped crafting recipes: base furnace from a ring of Lava-Infused Cobblestone / Lava-Infused Cobbled Deepslate (any combination) and upgrade rings (iron, gold, diamond blocks around the previous tier furnace).
- Per-tier furnace speed config options (100%–400%) and a fuel burn time adjustment toggle with live behavior across smelting, GUI, JEI, and Jade.
- Furnace fuel efficiency behavior: fuel burn time scales with speed when adjustment is enabled, fuel is paused when not actively smelting, and items-left-to-burn/fuel stats are tracked and synced.
- Custom furnace GUI info button and right-side fly-out panel showing live speed, items left to burn, fuel remaining/total, progress, fuel-adjustment state, and idle/active status, registered as a JEI exclusion area while open.
- JEI integration: all four furnaces as smelting catalysts, clickable progress arrow for smelting recipes, clickable flame icon for tier-specific fuel recipes with dynamically adjusted burn times, recipe transfer handlers, and dynamic config-reflecting fuel recipes.
- Jade integration: live tooltip on all four furnaces showing speed, items left to burn, fuel remaining, progress, fuel-adjustment state, and active/idle status from server-synced data.

## [0.2.0] - 2027-01-02

### Added

- add lava-infused blocks, textures, worldgen, and retroactive generation (#6) ([d0dedd5](https://github.com/skylark193/lava-infused/commit/d0dedd57ff3e64e54b4915813987e70dcd7e256f))

### Documentation

- update toolchain versions in CLAUDE.md ([4829533](https://github.com/skylark193/lava-infused/commit/482953344f33b9dd6fc3aeec0e066671888097e7))
- document merged branch cleanup in automation reference ([7273820](https://github.com/skylark193/lava-infused/commit/7273820bf2dcba9473094a8a4afb5b2227e0878e))
- add automation reference guide (#5) ([00cb1a5](https://github.com/skylark193/lava-infused/commit/00cb1a5218741095440efc1131b87ae481303a39))
- clarify branch protection and release gating (#4) ([a7c1467](https://github.com/skylark193/lava-infused/commit/a7c1467b6a46602ec5e1f9e8ffbfd07d7771867b))

### Continuous Integration

- delete merged head branches after auto-merge ([717b141](https://github.com/skylark193/lava-infused/commit/717b1417c7b250557a65f84741b284c0e665a55e))
- pass repository to workflow dispatch commands ([3e31146](https://github.com/skylark193/lava-infused/commit/3e31146414ac772a94007d44c59aae86c6b781fd))

### Added

- Lava-Infused Stone, Lava-Infused Cobblestone, Lava-Infused Deepslate, and Lava-Infused Cobbled Deepslate blocks with animated lava-vein textures, light level 4, stone-pickaxe mining requirements, correct Silk Touch/normal loot drops, and a dedicated creative tab.
- Smelting recipes turning Lava-Infused Cobblestone into Lava-Infused Stone and Lava-Infused Cobbled Deepslate into Lava-Infused Deepslate.
- Overworld world generation for Lava-Infused Stone (replacing stone) and Lava-Infused Deepslate (replacing deepslate) during chunk generation.
- Configurable one-time retroactive generation for existing chunks with disabled-by-default master (`retroactiveGeneration`) and per-type (`retroactiveStoneGeneration`, `retroactiveDeepslateGeneration`) config toggles.
- Reusable animated lava-vein texture generator and verification tooling in `tools/` with tileable block connectivity, item silhouette masking, and configurable presets.
- DataGen providers for blockstates, models, item models, recipes, loot tables, tags, lang, and world generation data.

## [0.1.0] - 2027-01-01

### Added

- initialize clean Lava-Infused NeoForge mod template ([66ac04d](https://github.com/skylark193/lava-infused/commit/66ac04dc0fec8efdbe0411b163345ef971f05c87))

### Documentation

- add CLAUDE.md project guide ([5926a7e](https://github.com/skylark193/lava-infused/commit/5926a7ec3a3fe5e2c5c3bf4a68af1d9d7fe6960a))
- add README, AI disclosure, changelog, and MkDocs site ([f342695](https://github.com/skylark193/lava-infused/commit/f34269583fa3e2c8ae9b38f09db3ed5d13401510))

### Build

- **deps:** Bump gradle-wrapper from 9.2.1 to 9.9.4 (#2) ([0b9c508](https://github.com/skylark193/lava-infused/commit/0b9c508d0991411bd77a2bd7a0736f3ec84eb75c))
- **deps:** Bump net.neoforged.moddev from 2.0.151 to 2.0.152 (#1) ([2b0278c](https://github.com/skylark193/lava-infused/commit/2b0278ceafbbe7edb32d6e0a1a29296eb5d0e867))

### Continuous Integration

- merge auto-merge PRs via the GitHub API ([a2c5fc3](https://github.com/skylark193/lava-infused/commit/a2c5fc3b0f713b6de636ce6a21194270b805ab6e))
- harden release automation and auto-merge flow (#3) ([50d5a2b](https://github.com/skylark193/lava-infused/commit/50d5a2ba3860ab5f3af84d22847026f7d8d78248))
- add automated build, release, and docs workflows ([ed6d3be](https://github.com/skylark193/lava-infused/commit/ed6d3be2b2dc49298be3e663eb0217c3fe73857a))
