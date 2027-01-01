# Lava-Infused

[![CI](https://github.com/skylark193/lava-infused/actions/workflows/ci.yml/badge.svg)](https://github.com/skylark193/lava-infused/actions/workflows/ci.yml)
[![Docs](https://github.com/skylark193/lava-infused/actions/workflows/docs.yml/badge.svg)](https://skylark193.github.io/lava-infused/)
[![Release](https://img.shields.io/github/v/release/skylark193/lava-infused?include_prereleases)](https://github.com/skylark193/lava-infused/releases)
[![License: MIT](https://img.shields.io/badge/license-MIT-blue.svg)](LICENSE)

Lava-Infused is a NeoForge mod for Minecraft **26.1.2**. The project currently contains the clean initial mod template with no gameplay content yet; features will be added in upcoming releases.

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
./gradlew runData                  # Run data generation
./gradlew runGameTestServer        # Run game tests
```

## Documentation

Full documentation is published at **<https://skylark193.github.io/lava-infused/>**.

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
