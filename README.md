# Lava-Infused

[![CI](https://github.com/skylark193/lava-infused/actions/workflows/ci.yml/badge.svg)](https://github.com/skylark193/lava-infused/actions/workflows/ci.yml)
[![Release](https://github.com/skylark193/lava-infused/actions/workflows/release.yml/badge.svg)](https://github.com/skylark193/lava-infused/actions/workflows/release.yml)
[![Docs](https://github.com/skylark193/lava-infused/actions/workflows/docs.yml/badge.svg)](https://github.com/skylark193/lava-infused/actions/workflows/docs.yml)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)
[![Minecraft 26.1.2](https://img.shields.io/badge/Minecraft-26.1.2-green.svg)](https://www.minecraft.net/)
[![NeoForge 26.1.2.130](https://img.shields.io/badge/NeoForge-26.1.2.130-orange.svg)](https://neoforged.net/)

A NeoForge mod for **Minecraft 26.1.2**, built on **Java 25** with the NeoForge
ModDevGradle toolchain.

> **Project status:** clean initial template. The repository contains the mod
> skeleton, automated delivery pipeline, and documentation site; gameplay
> content has not been added yet.

## Quick links

- **Documentation:** <https://skylark193.github.io/lava-infused/>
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
./gradlew runData        # run NeoForge data generation
./gradlew runGameTestServer
```

Build outputs land in `build/libs/`:

- `lavainfused-<version>.jar` — installable mod JAR
- `lavainfused-<version>-sources.jar` — sources for modders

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
├── vendor/                # Local no-op stub replacing the unused @semantic-release/npm plugin
├── src/main/java/         # Mod sources (com.skylark193.lavainfused)
├── src/main/resources/    # Mod resources and mixin configuration
├── src/main/templates/    # Metadata templates expanded at build time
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
