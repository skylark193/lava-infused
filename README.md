# Lava-Infused

[![CI](https://github.com/skylark193/lava-infused/actions/workflows/ci.yml/badge.svg)](https://github.com/skylark193/lava-infused/actions/workflows/ci.yml)
[![Release](https://github.com/skylark193/lava-infused/actions/workflows/release.yml/badge.svg)](https://github.com/skylark193/lava-infused/actions/workflows/release.yml)
[![Docs](https://github.com/skylark193/lava-infused/actions/workflows/docs.yml/badge.svg)](https://github.com/skylark193/lava-infused/actions/workflows/docs.yml)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)
[![Minecraft 26.1.2](https://img.shields.io/badge/Minecraft-26.1.2-green.svg)](https://www.minecraft.net/)
[![NeoForge 26.1.2.130](https://img.shields.io/badge/NeoForge-26.1.2.130-orange.svg)](https://neoforged.net/)

A NeoForge mod for **Minecraft 26.1.2**, built on **Java 25** with the NeoForge
ModDevGradle toolchain.

Lava-Infused adds four glowing stone-type blocks — Lava-Infused Stone,
Lava-Infused Cobblestone, Lava-Infused Deepslate, and Lava-Infused Cobbled
Deepslate. Each emits light level 4, needs only a stone pickaxe or better,
generates in the Overworld, and can be added to existing worlds through an
optional, off-by-default retroactive generation pass. Their animated lava-vein
textures are produced by a bundled Python generator.

Four glowing **ores** — coal, redstone, lapis lazuli, and diamond — generate by
replacing a quarter of the matching vanilla ore veins, keeping vanilla vein shapes
and total ore amounts. Each ore drops its own material item, which smelts from the
ore and condenses nine-to-a-block into a storage block.

Crafted from the cobbled blocks are four tiered **Lava-Infused Furnaces** — base,
iron, gold, and diamond — that smelt faster than a vanilla furnace (150%, 175%,
200%, and 225% by default, all configurable). Speeds and fuel burn time are read
live, every furnace shows a live info panel in its GUI, and optional JEI and Jade
integrations surface fuel and status details.

Crafted from the smooth blocks are four matching tiered **Lava-Infused
Crushers** with the same tier step and their own configuration options. They turn
raw ores into two raw-ore dusts per ore and Lava-Infused ores into three of their
material item. Lava-Infused also detects every raw ore with a matching ingot —
including raw ores added by other mods — reuses an existing mod's dust when one
exists, and otherwise generates a tinted dust item with `c:dusts` tags plus a
dust-to-ingot smelting recipe, so crushed ores are always worth smelting.

Both machines gained a bonus output slot and a special **Lava-Infused Coal**
fuel: 2400 burn ticks in a vanilla furnace (12 smelts), 3200 in a Lava-Infused
machine (16 items), and while that charge burns the machine runs 25 percentage
points faster with a 10% chance per finished item of a bonus copy.

## Quick links

- **Documentation:** <https://skylark193.github.io/lava-infused/>
- **Blocks and items:** <https://skylark193.github.io/lava-infused/gameplay/blocks/>
- **Ores and Lava-Infused Coal:** <https://skylark193.github.io/lava-infused/gameplay/ores/>
- **Lava-Infused furnaces:** <https://skylark193.github.io/lava-infused/gameplay/furnaces/>
- **Lava-Infused crushers:** <https://skylark193.github.io/lava-infused/gameplay/crushers/>
- **Raw-ore dusts:** <https://skylark193.github.io/lava-infused/gameplay/dusts/>
- **World generation:** <https://skylark193.github.io/lava-infused/gameplay/world-generation/>
- **Releases (download the mod JAR):** <https://github.com/skylark193/lava-infused/releases/latest>
- **Issue tracker:** <https://github.com/skylark193/lava-infused/issues>
- **Contributing:** [CONTRIBUTING.md](CONTRIBUTING.md)
- **AI disclosure:** [AI_DISCLOSURE.md](AI_DISCLOSURE.md)

## Requirements

| Component | Version |
| --- | --- |
| Minecraft | 26.1.2 |
| NeoForge | 26.1.2.130 or newer compatible |
| Java | 25 |
| Gradle | 9.2.1 (via wrapper) |

### Optional compatibility mods

Both are optional; the mod installs and runs normally without them. JEI works
entirely on the client. Jade's overlay is client-side, while its live furnace
read-outs use Jade's server data channel, so a dedicated server needs Jade
installed to send those stats to players.

| Mod | Mod id | Version range | Side | Adds |
| --- | --- | --- | --- | --- |
| JEI | `jei` | 29.0.0 or newer | Client | Smelting catalysts plus per-tier furnace fuel categories with live burn duration, smelt counts, and Lava-Infused Coal bonus notes |
| Jade | `jade` | 26.0.0 or newer | Client | Live furnace status, speed, fuel adjustment, progress, fuel, and Lava-Infused Coal bonus read-outs |

Both integrations cover the furnaces; the crushers need neither.

## Installation

1. Install Minecraft 26.1.2 with NeoForge 26.1.2.130 (or a compatible newer
   build).
2. Download the latest `lavainfused-<version>.jar` from the
   [Releases](https://github.com/skylark193/lava-infused/releases/latest) page.
3. Place the JAR in your Minecraft `mods/` directory and start the game.

Release JARs are built by CI from tagged commits; SHA-256 checksums are
published alongside each JAR.

## Development

```bash
git clone https://github.com/skylark193/lava-infused.git
cd lava-infused
./gradlew build          # compile, run tests, and build the mod JAR
./gradlew runClient      # launch a development client
./gradlew runServer      # launch a development server
./gradlew runData        # regenerate src/generated/resources
./gradlew runGameTestServer
```

Build outputs land in `build/libs/`:

- `lavainfused-<version>.jar` — installable mod JAR
- `lavainfused-<version>-sources.jar` — sources for modders

`./gradlew runData` writes blockstates, models, tags, loot tables, recipes, the
furnace-fuel data map, worldgen JSON, and translations into
`src/generated/resources/`, which is on the main resource path and committed.
Never hand-edit those files. Raw-ore dust items, their item definitions and tags,
and their smelting recipes are generated at runtime instead and never appear
there.

### Textures

`tools/lava_vein_textures.py` (Python standard library only) generates 63
textures from the base textures in `tools/textures/base/`: five Lava-Infused
block textures, 16 furnace textures, 16 crusher textures (four tiers x front,
lit front, side, and top), 8 ore and storage block textures, the 4 Lava-Infused
material item textures, and the grayscale generic dust icon.

```bash
python3 tools/lava_vein_textures.py --help      # subcommand reference
python3 tools/lava_vein_textures.py build       # regenerate every committed texture
python3 tools/lava_vein_textures.py self-test   # tiling, loop, and coverage checks
```

See the documentation site's
[Development Setup](https://skylark193.github.io/lava-infused/getting-started/development/)
for the full generator reference.

### Documentation preview

```bash
python3 -m venv .venv
. .venv/bin/activate
pip install -r requirements-docs.txt
mkdocs serve
```

Open <http://127.0.0.1:8000/> to preview the site locally.

## Repository automation

This repository uses **trunk-based development** and is designed to run with
minimal manual intervention:

- **Trunk:** `main` is protected; changes land through short-lived branches
  and pull requests using Conventional Commits with descriptive bodies.
- **Continuous integration:** every pull request is validated for build,
  tests, docs build, commit format, PR title, dependency review, and CodeQL.
- **Automated merging:** clean, trusted PRs enable auto-merge and merge as
  squash commits once required checks pass.
- **Releases:** [semantic-release](https://semantic-release.gitbook.io/) derives
  the next SemVer version from commit messages, updates `gradle.properties`
  and `CHANGELOG.md`, creates the tag, publishes a GitHub Release with
  release notes, and attaches the built mod JAR, sources JAR, and checksums.
- **Dependencies:** Dependabot keeps GitHub Actions, Gradle, pip, and npm
  dependencies current; its PRs merge automatically after checks pass.
- **Documentation:** MkDocs Material (dark mode by default) is built and
  deployed to GitHub Pages from `main` automatically.
- **Security:** CodeQL, OpenSSF Scorecard, dependency review, and private
  vulnerability reporting are enabled.

Development agents (Claude Code) follow the mandatory routing and workflow
rules in [CLAUDE.md](CLAUDE.md).

## Project layout

```text
.
├── .claude/agents/        # Claude Code subagent definitions
├── .github/workflows/     # CI, release, docs, security automation
├── docs/                  # MkDocs documentation site
├── scripts/               # Repo setup, release, and versioning helper scripts
├── tools/                 # Animated texture generator and its base textures
├── vendor/                # Local no-op stub replacing the unused @semantic-release/npm plugin
├── src/main/java/         # Mod sources (com.skylark193.lavainfused)
├── src/main/resources/    # Mod assets, textures, and mixin configuration
├── src/main/templates/    # Metadata templates expanded at build time
├── src/generated/resources/  # DataGen output (committed, on the resource path)
├── src/test/java/         # JUnit 5 tests
├── build.gradle           # Gradle + NeoForge ModDevGradle build
├── gradle.properties      # Versions and mod metadata
└── mkdocs.yml             # Documentation site configuration
```

## License

Licensed under the [MIT License](LICENSE). Third-party notices, including
NeoForge MDK attribution, are in [NOTICE](NOTICE) and
[TEMPLATE_LICENSE.txt](TEMPLATE_LICENSE.txt).

## AI disclosure

This project is developed with substantial AI assistance. See
[AI_DISCLOSURE.md](AI_DISCLOSURE.md) for details on how AI is used, human
oversight, and licensing of AI-assisted contributions.
