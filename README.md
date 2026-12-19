# Lava Infused

A NeoForge mod for Minecraft that adds lava-infused upgraded variants of things.

> **Status:** fresh-start baseline (2026-12-19). No gameplay content has been
> added yet — see [docs/content.md](docs/content.md) for the living content
> catalog, which is updated as content lands.

## Supported versions

| Component | Version |
|-----------|---------|
| Minecraft | 26.1.2 |
| NeoForge | 26.1.2.130 |
| Java | 25 |
| Gradle | 9.2.1 (wrapper) |
| ModDevGradle | 2.0.149 |

- **Mod ID:** `lavainfused`
- **Version:** `1.0.0`
- **Author:** skylark193
- **License:** MIT (see [LICENSE](LICENSE))

## Content

None yet. Gameplay content (blocks, items, entities, recipes, ...) will be
catalogued in [docs/content.md](docs/content.md).

## Requirements

- Minecraft 26.1.2 with NeoForge 26.1.2.130
- Java 25
- Works on the client or a dedicated server

## Installation

1. Build the mod (see below) or obtain a release jar.
2. Place `lavainfused-<version>.jar` in the `mods/` folder of a NeoForge 26.1.2
   game profile or server.

## Building from source

The build requires JDK 25. On the development machine the default `JAVA_HOME`
is JDK 11 and the `java` on `PATH` is JDK 16, which break Gradle 9.2.1 — point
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

See [docs/testing.md](docs/testing.md) for the full headless testing policy,
HeadlessMc usage, and the CI workflows.

## Documentation

| Document | Contents |
|----------|----------|
| [docs/README.md](docs/README.md) | Documentation index and the mandatory update policy |
| [docs/architecture.md](docs/architecture.md) | Project structure, toolchain, and registration pipeline |
| [docs/content.md](docs/content.md) | Living catalog of all gameplay content (currently empty) |
| [docs/testing.md](docs/testing.md) | Headless-only testing policy, commands, and CI |
| [docs/development.md](docs/development.md) | Setup, conventions, and adding-content checklists |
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
