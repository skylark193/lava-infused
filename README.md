# Lava Infused

[![Main Pipeline](https://github.com/skylark193/lava-infused/actions/workflows/main.yml/badge.svg?branch=main)](https://github.com/skylark193/lava-infused/actions/workflows/main.yml)
[![Latest release](https://img.shields.io/github/v/release/skylark193/lava-infused)](https://github.com/skylark193/lava-infused/releases/latest)
[![License: MIT](https://img.shields.io/badge/license-MIT-green.svg)](LICENSE)
[![Documentation](https://img.shields.io/badge/docs-skylark193.github.io%2Flava--infused-blue)](https://skylark193.github.io/lava-infused/)

A NeoForge mod for Minecraft that adds lava-infused upgraded variants of things.

> **Status:** fresh-start baseline (2026-12-19). No gameplay content has been
> added yet — see the [Content Catalog](https://skylark193.github.io/lava-infused/content/)
> for the living catalog, which is updated as content lands.

**Documentation site:** <https://skylark193.github.io/lava-infused/>

## Supported versions

| Component | Version |
|-----------|---------|
| Minecraft | 26.1.2 |
| NeoForge | 26.1.2.130 |
| Java | 25 |
| Gradle | 9.x wrapper (exact version in `gradle/wrapper/gradle-wrapper.properties`) |
| ModDevGradle | 2.0.149 |

- **Mod ID:** `lavainfused`
- **Author:** skylark193
- **License:** MIT (see [LICENSE](LICENSE))
- **Latest mod version:** see [Releases](https://github.com/skylark193/lava-infused/releases/latest)

## Content

None yet. Gameplay content (blocks, items, entities, recipes, ...) is
catalogued in the [Content Catalog](https://skylark193.github.io/lava-infused/content/)
as it lands.

## Texture generation

A reusable Python tool adds slow-flowing, seamless animated lava veins to block
or item textures and writes Minecraft animated strip PNGs with `.png.mcmeta`
sidecars. Block outputs tile seamlessly across adjacent copies; item outputs
only draw veins inside the occupied silhouette and preserve transparent pixels
and alpha exactly.

```sh
python -m pip install -r requirements-textures.txt
python tools/generate_textures.py block base_stone.png out/stone_lava.png
python tools/generate_textures.py item base_pickaxe.png out/pickaxe_lava.png
python tools/generate_textures.py batch --kind block --input-dir art/blocks --output-dir out/blocks --variants 3
```

See the [Texture Generator documentation](https://skylark193.github.io/lava-infused/texture-generation/)
for options, output/`.mcmeta` format, seeding, manifests, and headless
verification notes.

## Requirements

- Minecraft 26.1.2 with NeoForge 26.1.2.130
- Java 25
- Works on the client or a dedicated server
- Python 3.14 with the pinned requirements for docs/theme or texture tooling

## Installation

1. Download the latest `lavainfused-<version>.jar` from
   [GitHub Releases](https://github.com/skylark193/lava-infused/releases).
   Release jars are built and attached automatically by the Main Pipeline.
2. Place it in the `mods/` folder of a NeoForge 26.1.2 game profile or server.

## Building from source

The build requires JDK 25. On the development machine the default `JAVA_HOME`
is JDK 11 and the `java` on `PATH` is JDK 16, which break Gradle 9.x — point
both at JDK 25 first:

```sh
# Git Bash
export JAVA_HOME="C:/Program Files/Microsoft/jdk-25.0.5.103-hotspot"
export PATH="$JAVA_HOME/bin:$PATH"
./gradlew --console=plain build
```

```powershell
# PowerShell
$env:JAVA_HOME = 'C:\Program Files\Microsoft\jdk-25.0.5.103-hotspot'
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
.\gradlew.bat --console=plain build
```

The mod jar is written to `build/libs/lavainfused-<version>.jar`.

## Testing

All automated testing for this project is **headless** — never launch the
graphical client for verification:

| Command | What it checks |
|---------|----------------|
| `./gradlew --console=plain build` | Compile, mod metadata expansion, jar packaging |
| `./gradlew --console=plain runGameTestServer` | Headless GameTests (`--tests lavainfused:*`, report in `run/gametest-report.xml`) |
| `./gradlew --console=plain runData` | Headless data generation into `src/generated/resources` |
| `./gradlew --console=plain runServer` | Dedicated server (`--nogui`; requires accepting the EULA in `run/eula.txt`) |
| `python tools/run_texture_tests.py` | Texture generator tests (seed variation, tiling, loops, item masking, `.mcmeta`, manifests, CLI; fails if zero tests run) |
| `NO_MKDOCS_2_WARNING=1 python -m mkdocs build --strict` | Documentation site builds without warnings |

Generated texture pixels and `.png.mcmeta` files are checked by automated
tests, but in-game rendering/animation is **not** verified headlessly.

See [docs/testing.md](docs/testing.md) for the full headless testing policy,
HeadlessMc usage, and the CI workflows.

## Automation

The repository is fully automated from branch push to release and docs deploy:

- **Branches → PRs → `main`:** pushing any branch except `main` runs the
  `Branch Pipeline` (`build`, `gametest`, `docs`, `textures`). When all gates
  pass it creates or updates a pull request titled from the newest
  [Conventional Commit](https://www.conventionalcommits.org/), squash-merges it,
  deletes the branch, and dispatches the `Main Pipeline`.
- **Main Pipeline:** builds and tests `main`, runs the texture generator tests,
  computes the next SemVer release from Conventional Commits (`feat` → minor,
  `fix`/`perf`/`revert` → patch, `!`/`BREAKING CHANGE` → major), updates
  `gradle.properties` and `CHANGELOG.md` through an auto-merged
  `release/vX.Y.Z` pull request, tags `vX.Y.Z`, and publishes a **GitHub
  Release with the mod jar attached**.
- **Documentation:** the MkDocs Material site in `mkdocs.yml` / `docs/` is built
  strictly on every branch and deployed automatically to GitHub Pages from
  `main`: <https://skylark193.github.io/lava-infused/>.
- **Repository features:** `main` is protected by the `protect-main` ruleset
  (pull request + required checks `build`, `gametest`, `docs`; the `textures`
  job also gates publish/release in the pipelines); Dependabot
  (Actions, Gradle, Python), CodeQL default setup, secret scanning with push
  protection, Dependabot alerts and security updates, issue templates,
  CODEOWNERS, and a private security policy are enabled.

See [CONTRIBUTING.md](CONTRIBUTING.md) for the day-to-day workflow and
[docs/development.md](docs/development.md) for the release pipeline details.

## Documentation

Published site: <https://skylark193.github.io/lava-infused/>

| Document | Contents |
|----------|----------|
| [docs/index.md](docs/index.md) | Documentation site landing page |
| [docs/getting-started.md](docs/getting-started.md) | Installation and verification guide for clients and servers |
| [docs/README.md](docs/README.md) | Documentation index and the mandatory update policy |
| [docs/architecture.md](docs/architecture.md) | Project structure, toolchain, registration pipeline, texture tooling, GitHub automation |
| [docs/content.md](docs/content.md) | Living catalog of all gameplay content (currently empty) |
| [docs/texture-generation.md](docs/texture-generation.md) | Animated lava-vein texture generator: usage, options, output format, seeding, verification |
| [docs/testing.md](docs/testing.md) | Headless-only testing policy, commands, and CI |
| [docs/development.md](docs/development.md) | Setup, conventions, adding-content checklists, release pipeline |
| [docs/changelog.md](docs/changelog.md) | Published changelog (includes `CHANGELOG.md`) |
| [docs/license.md](docs/license.md) | Published license (includes `LICENSE`) |
| [docs/ai_disclosure.md](docs/ai_disclosure.md) | Published AI disclosure (includes `AI_DISCLOSURE.md`) |
| [CONTRIBUTING.md](CONTRIBUTING.md) | Contributor workflow and automation rules |
| [SECURITY.md](SECURITY.md) | Private vulnerability reporting |
| [CODE_OF_CONDUCT.md](CODE_OF_CONDUCT.md) | Contributor Covenant 2.1 |
| [SUPPORT.md](SUPPORT.md) | Where to get help |
| [CLAUDE.md](CLAUDE.md) | Agent/developer instructions and mandatory rules |
| [CHANGELOG.md](CHANGELOG.md) | Notable changes |
| [AI_DISCLOSURE.md](AI_DISCLOSURE.md) | AI-assistance disclosure |

## AI disclosure

Lava Infused is developed with the assistance of AI coding tools (primarily
Anthropic's Claude / Claude Code), under human review by the maintainer. See
[AI_DISCLOSURE.md](AI_DISCLOSURE.md) for details.

## License

This project is licensed under the MIT License — see [LICENSE](LICENSE).
Copyright (c) 2026 skylark193.

The NeoForged MDK template files this project was scaffolded from remain under
their own MIT notice — see [TEMPLATE_LICENSE.txt](TEMPLATE_LICENSE.txt)
(Copyright (c) 2023 NeoForged project).

Minecraft 26.x uses the official Mojang mappings through NeoForge. Minecraft and
Mojang assets remain subject to their own terms.

## Acknowledgements

- [NeoForge](https://neoforged.net/) and the NeoForge MDK template
- [NeoForge documentation](https://docs.neoforged.net/)
- [NeoForged Discord](https://discord.neoforged.net/)
- [Material for MkDocs](https://squidfunk.github.io/mkdocs-material/)
