# Lava Infused

[![CI](https://github.com/skylark193/lava-infused/actions/workflows/build.yml/badge.svg)](https://github.com/skylark193/lava-infused/actions/workflows/build.yml)
[![Latest release](https://img.shields.io/github/v/release/skylark193/lava-infused?display_name=tag&sort=semver)](https://github.com/skylark193/lava-infused/releases/latest)
[![License: MIT](https://img.shields.io/github/license/skylark193/lava-infused)](LICENSE)

Lava Infused is a NeoForge mod project for Minecraft, built around planned lava-infused upgrades.

> **Early development:** The current mod registers a **Lava Infused** creative tab with a lava-bucket icon. The tab is empty; upgraded items, blocks, recipes, and other gameplay features have not been implemented yet.

## Download

Download `lavainfused-<version>.jar` from the [latest GitHub Release](https://github.com/skylark193/lava-infused/releases/latest). Each release also includes a SHA-256 checksum file for verifying the download.

## Requirements

| Component | Supported version |
| --- | --- |
| Minecraft Java Edition | 26.1.2 |
| Mod loader | NeoForge 26.1.2.130 or newer for Minecraft 26.1.2 |
| Java | 25 |

Install the mod on both the client and server when playing multiplayer. Fabric and Forge are not supported by this build.

## Installation

1. Install NeoForge for Minecraft 26.1.2.
2. Download the Lava Infused jar, or [build it from source](docs/development.md).
3. Place the jar in the Minecraft instance's `mods` folder. For a dedicated server, also place it in the server's `mods` folder.
4. Start the game and check the Mods screen for **Lava Infused**.

See the [installation guide](docs/installation.md) for checksum verification, updating, and uninstalling.

## Using the mod

In Creative mode, open the **Lava Infused** inventory tab. It currently serves as the home for future mod content and contains no items. There are no configuration options, commands, recipes, or gameplay changes yet.

See [current features and usage](docs/usage.md) for the complete current scope.

## Documentation and support

- [Documentation index](docs/README.md)
- [Installation](docs/installation.md)
- [Current features and usage](docs/usage.md)
- [Compatibility](docs/compatibility.md)
- [Troubleshooting](docs/troubleshooting.md)
- [Development and headless testing](docs/development.md)
- [Contributing, versioning, and releases](docs/contributing.md)
- [Changelog](CHANGELOG.md)

For help, see [SUPPORT.md](SUPPORT.md). Security reports should follow [SECURITY.md](SECURITY.md).

## Building from source

With JDK 25 selected, run `./gradlew build` on macOS/Linux or `.\gradlew.bat build` on Windows. The jar is written to `build/libs/`.

Releases use Conventional Commits and Release Please. Release PRs update the Semantic Version and changelog automatically; successful releases receive a downloadable jar and checksum through GitHub Actions.

## License and AI disclosure

Lava Infused is available under the [MIT License](LICENSE). The original NeoForge MDK license is retained in `TEMPLATE_LICENSE.txt`.

Portions of the project have been developed with AI assistance. The current mod does not use AI at runtime; see the [AI disclosure](AI_DISCLOSURE.md).
