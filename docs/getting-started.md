# Getting Started

Last updated: 2026-12-19

This guide walks you through installing Lava Infused and verifying your setup.

!!! note "Project status"
    Lava Infused is at a fresh-start baseline and has no gameplay content yet.
    Releases still install cleanly; the [Content Catalog](content.md) lists
    everything as it is added.

## Requirements

| Component | Version |
|-----------|---------|
| Minecraft | 26.1.2 |
| NeoForge | 26.1.2.130 or a newer 26.1.2-compatible build |
| Java | 25 |

Lava Infused is a NeoForge mod for Minecraft Java Edition. It works on the
client and on dedicated servers.

## Install on the client

1. Install [NeoForge](https://neoforged.net/) 26.1.2.130 for Minecraft 26.1.2
   and run the game once to create your profile.
2. Download the latest `lavainfused-<version>.jar` from
   [GitHub Releases](https://github.com/skylark193/lava-infused/releases/latest).
3. Place the jar in the `mods/` folder of your NeoForge profile:
   - Windows: `%APPDATA%\.minecraft\mods\`
   - macOS: `~/Library/Application Support/minecraft/mods/`
   - Linux: `~/.minecraft/mods/`
4. Start Minecraft with the NeoForge profile.

## Install on a dedicated server

1. Install a NeoForge 26.1.2.130 server for Minecraft 26.1.2.
2. Accept the Minecraft EULA in `eula.txt` if you agree to it.
3. Place `lavainfused-<version>.jar` in the server's `mods/` folder.
4. Install the same version of Lava Infused on every client that connects.
5. Start the server.

## Verify the installation

- The log should show the mod loading and the message `Lava Infused loaded`.
- The mod version in the log should match the release jar you downloaded.
- The current baseline adds no blocks or items, so there is no creative tab or
  recipe to look for yet. Check the [Content Catalog](content.md) for what
  each release adds.

## Release versions

Lava Infused follows [Semantic Versioning](https://semver.org/). Each release
is tagged `vMAJOR.MINOR.PATCH` on GitHub with the matching
`lavainfused-<version>.jar` attached to the
[release](https://github.com/skylark193/lava-infused/releases) and recorded in
the [Changelog](changelog.md):

- **MAJOR** — breaking changes to the mod or its content.
- **MINOR** — new content and features (`feat:` changes).
- **PATCH** — bug fixes and other fixes (`fix:`, `perf:`, `revert:` changes).

Releases are produced automatically from
[Conventional Commits](https://www.conventionalcommits.org/). The version shown
in the game log matches the release tag you downloaded; documentation-only
changes update the [documentation site](index.md) without creating a new mod
release.

## Where to go next

- [Changelog](changelog.md) — what changed in each release.
- [Content Catalog](content.md) — every block, item, entity, and recipe.
- [Architecture](architecture.md) — how the mod is built (for developers).
- [Troubleshooting](#troubleshooting) below.

## Troubleshooting

### The game crashes on startup with a NeoForge version error

Make sure you are running Minecraft 26.1.2 with NeoForge 26.1.2.130 or a newer
26.1.2-compatible build, and Java 25.

### The mod does not appear to load

Confirm the jar is in the correct `mods/` directory for the profile you
launched, and that its filename is still `lavainfused-<version>.jar`.

### "Missing or unsupported mod" when joining a server

Install the same Lava Infused version on both the client and the server.

Still stuck? See
[Support](https://github.com/skylark193/lava-infused/blob/main/SUPPORT.md) or
open an [issue](https://github.com/skylark193/lava-infused/issues).
