# Changelog

All notable changes to Lava Infused are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/).
Versions match `mod_version` in `gradle.properties`.

## [Unreleased]

_No changes yet._

## [1.2.0] - 2026-12-19

### Added

- **tools:** add animated lava vein texture generator

## [1.1.2] - 2026-12-19

### Fixed

- **ci:** pin all GitHub Actions to commit SHAs

### Documentation

- document release versioning on getting started

## [1.1.1] - 2026-12-19

### Fixed

- **ci:** delete merged remote branches after auto-merge

## [1.1.0] - 2026-12-19

### Added

- **docs:** add getting started guide and refresh Gradle version docs

### Fixed

- **ci:** post verified statuses for release PR checks
- **ci:** find release branch run by commit SHA

## [1.0.0] - 2026-12-19

### Added
- Fresh-start project baseline targeting Minecraft 26.1.2, NeoForge 26.1.2.130, Java 25,
  Gradle 9.2.1, and ModDevGradle 2.0.149 (mod id `lavainfused`, package `com.skylark193.lavainfused`).
- MIT `LICENSE`, `AI_DISCLOSURE.md`, `CLAUDE.md`, `README.md`, `CHANGELOG.md`, and baseline `docs/`.
- The mod jar bundles `LICENSE`, `TEMPLATE_LICENSE.txt`, and `AI_DISCLOSURE.md` at its root.
- Headless testing setup: baseline `mod_loads` GameTest (data-driven `test_instance` JSON +
  `TEST_FUNCTION` registry), `--tests`-scoped `runGameTestServer` with report output, and CI workflows
  `.github/workflows/build.yml` (`build` + `gametest`) and `.github/workflows/runtime-test.yml`.
- Development rules: headless testing only; keep `CLAUDE.md` and `docs/` updated in the same change.

### Changed
- `mod_license` changed from `All Rights Reserved` to `MIT` in `gradle.properties`.
- Rewrote `src/main/templates/META-INF/neoforge.mods.toml` without MDK example comments/placeholders;
  added AI-disclosure credits.
- Cleaned `build.gradle`: removed example dependency and Maven publishing blocks, added GameTest
  `--tests`/`--report` program arguments, removed stale `neoforge.enabledGameTestNamespaces` properties.

### Removed
- All MDK example code: `example_block`, `example_block_item`, `example_item`, `example_tab`, demo
  `Config`, demo `LavaInfusedClient`, example translations, commented example dependencies, and
  example publishing config.
- Stale generated/IDE outputs (`bin/`, `.eclipse/`, `build/`, `run/`) cleared
  before regenerating them from the fresh skeleton (verification builds recreate
  `build/` and `run/`; IDE sync recreates `bin/` and `.eclipse/`).
