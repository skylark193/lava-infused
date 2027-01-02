# Changelog

All notable changes to this project are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).
Entries are generated automatically from [Conventional Commits](https://www.conventionalcommits.org/) by the release workflow.

## [Unreleased]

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
