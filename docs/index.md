# Lava-Infused

Lava-Infused is a NeoForge mod for Minecraft **26.1.2**, currently starting from a clean, minimal template foundation.

!!! note "Project status"
    The repository is at the beginning of development. It contains a clean mod entry point, automated build and release pipelines, and documentation. Gameplay features will be added in upcoming releases.

## Compatibility

| Component    | Version                         |
|--------------|---------------------------------|
| Minecraft    | 26.1.2                          |
| NeoForge     | 26.1.2.130 (or newer)           |
| Java         | 25                              |
| Mod ID       | `lavainfused`                   |
| Source package | `com.skylark193.lavainfused`  |

## Quick links

- [Installation](installation.md) — install a release into Minecraft.
- [Development](development.md) — build the mod locally and understand the project layout.
- [Contributing](contributing.md) — branch naming, Conventional Commits, pull requests, and releases.
- [Changelog](changelog.md) — notable changes by version.
- [AI Disclosure](ai-disclosure.md) — how AI tools are used in this project.
- [License](license.md) — MIT License details.

## What is automated

This repository is set up so that development stays focused on the mod itself:

- **CI** builds and verifies every push and pull request.
- **Pull requests** are validated for Conventional Commit titles and standard branch names.
- **Releases** are versioned automatically from Conventional Commits, tagged as `vX.Y.Z`, and published with a downloadable mod JAR.
- **Documentation** (this site) is rebuilt and deployed to GitHub Pages whenever documentation sources change on `main`.

## Downloads

Released mod JARs are available on the [GitHub Releases page](https://github.com/skylark193/lava-infused/releases).
