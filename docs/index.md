# Lava-Infused

[![CI](https://github.com/skylark193/lava-infused/actions/workflows/ci.yml/badge.svg)](https://github.com/skylark193/lava-infused/actions/workflows/ci.yml)
[![Release](https://github.com/skylark193/lava-infused/actions/workflows/release.yml/badge.svg)](https://github.com/skylark193/lava-infused/actions/workflows/release.yml)
[![Docs](https://github.com/skylark193/lava-infused/actions/workflows/docs.yml/badge.svg)](https://github.com/skylark193/lava-infused/actions/workflows/docs.yml)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](https://github.com/skylark193/lava-infused/blob/main/LICENSE)

**Lava-Infused** is a NeoForge mod for **Minecraft 26.1.2**, built on **Java 25**
with the NeoForge ModDevGradle toolchain.

It adds four glowing stone-type blocks — Lava-Infused Stone, Cobblestone,
Deepslate, and Cobbled Deepslate — that emit light level 4, generate in the
Overworld, and can be added to existing worlds through an optional, off-by-default
retroactive generation pass. Four glowing ores (coal, redstone, lapis lazuli,
diamond) take over a quarter of the matching vanilla ore veins, and their smelted
materials condense into storage blocks.

Built from those blocks are four tiered **Lava-Infused Furnaces** (base, iron,
gold, and diamond) that smelt faster than a vanilla furnace, and four matching
**Lava-Infused Crushers** that crush raw ores into raw-ore dusts and Lava-Infused
ores into three of their material. Both have live info panels in their GUIs, a
bonus output slot, and a Lava-Infused Coal fuel that burns longer, runs faster,
and sometimes duplicates the output; the furnaces also gain optional JEI fuel
categories and an optional Jade overlay. Separately, Lava-Infused detects every
raw ore with a matching ingot and guarantees a dust item plus a dust-to-ingot
smelting recipe for each one, reusing another mod's dust when it already exists.

- [Blocks and Items](gameplay/blocks.md) — block properties, drops, smelting,
  creative tab, and animated textures.
- [Ores and Lava-Infused Coal](gameplay/ores.md) — the four ores, their material
  items and storage blocks, smelting and condensing recipes, and the Lava-Infused
  Coal fuel bonus.
- [Lava-Infused Furnaces](gameplay/furnaces.md) — the four furnace tiers,
  crafting recipes, speed and fuel configuration, GUI info panel, and JEI/Jade
  integration.
- [Lava-Infused Crushers](gameplay/crushers.md) — the four crusher tiers,
  crafting recipes, crushing mechanics, speed and fuel configuration, and GUI
  info panel.
- [Raw-Ore Dusts](gameplay/dusts.md) — automatic raw-ore detection, dynamic dust
  items, virtual packs, and injected smelting recipes.
- [World Generation](gameplay/world-generation.md) — chunk-generation features,
  ore vein replacement, biome modifiers, and retroactive generation
  configuration.

## Requirements

| Component | Version |
| --- | --- |
| Minecraft | 26.1.2 |
| NeoForge | 26.1.2.130 or newer compatible |
| Java | 25 |
| Gradle | 9.2.1 (via wrapper) |

JEI (`jei`, 29.0.0 or newer) and Jade (`jade`, 26.0.0 or newer) are optional.
Lava-Infused adds furnace fuel and status read-outs to both when they are
installed and runs normally without them. The mod also works alongside any other
ore mod: raw ores added by other mods are detected and given dusts and smelting
recipes automatically. Its own ore veins only replace part of the vanilla ones,
so packs that expect vanilla coal, redstone, lapis, and diamond still get plenty.

## Quick start

### Play

Download the latest `lavainfused-<version>.jar` from
[GitHub Releases](https://github.com/skylark193/lava-infused/releases/latest)
and place it in your Minecraft `mods/` directory. See
[Installation](getting-started/installation.md) for prerequisites and
verification steps.

### Develop

```bash
git clone https://github.com/skylark193/lava-infused.git
cd lava-infused
./gradlew build          # compile, test, and package the mod
./gradlew runClient      # launch a development client
./gradlew runData        # regenerate src/generated/resources
```

See [Development Setup](getting-started/development.md) for the full toolchain
and [Architecture](project/architecture.md) for a map of the codebase.

## What is automated

Lava-Infused follows **trunk-based development** with Conventional Commits.
The repository is designed to operate with minimal manual intervention:

- **CI** validates every pull request: build, JUnit tests, docs build, commit
  and PR title linting, dependency review, and CodeQL.
- **Auto-merge** merges clean, trusted pull requests (including Dependabot
  updates) as squash commits once required checks pass.
- **Releases** are cut automatically by semantic-release: version bump in
  `gradle.properties`, generated `CHANGELOG.md`, tag, GitHub Release with
  release notes, plus the mod JAR, sources JAR, and `SHA256SUMS.txt`.
- **Documentation** is rebuilt and deployed to GitHub Pages on every push to
  `main`.
- **Security** is covered by CodeQL, OpenSSF Scorecard, Dependabot, dependency
  review, and private vulnerability reporting.

Read more in [Repository Automation](project/automation.md) and
[Releasing](project/releasing.md).

## Project layout

```text
.
├── .claude/agents/        # Claude Code subagent definitions
├── .githooks/             # Local commit and pre-commit guardrails
├── .github/workflows/     # CI, release, docs, security automation
├── docs/                  # MkDocs Material documentation site
├── scripts/               # Versioning, build, upload, and lint helpers
├── tools/                 # Standalone texture generator and base textures
├── vendor/                # No-op stub for the unused @semantic-release/npm plugin
├── src/main/java/         # Mod sources (com.skylark193.lavainfused)
├── src/main/resources/    # Mod assets, textures, and mixin configuration
├── src/main/templates/    # Metadata templates expanded at build time
├── src/generated/resources/  # DataGen output, committed and on the resource path
├── src/test/java/         # JUnit 5 tests
├── build.gradle           # Gradle + NeoForge ModDevGradle build
├── gradle.properties      # Versions and mod metadata
├── .releaserc.json        # semantic-release configuration
└── mkdocs.yml             # Documentation site configuration
```

## License and AI disclosure

Lava-Infused is licensed under the [MIT License](license.md). Third-party
notices, including NeoForge MDK attribution, are in
[NOTICE](https://github.com/skylark193/lava-infused/blob/main/NOTICE) and
[TEMPLATE_LICENSE.txt](https://github.com/skylark193/lava-infused/blob/main/TEMPLATE_LICENSE.txt).

The project is developed with substantial AI assistance. See the
[AI Disclosure](ai-disclosure.md) for details.
