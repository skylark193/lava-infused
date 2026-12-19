# CLAUDE.md

Guidance for Claude Code (and other contributors) working in this repository.

## Project Overview

**Lava Infused** — a NeoForge mod for Minecraft that adds lava-infused upgraded variants of things.

- **Status:** fresh-start baseline (reset 2026-12-19). No gameplay content yet; see `docs/content.md`.
- **Mod ID:** `lavainfused` · **Package:** `com.skylark193.lavainfused` · **Author:** skylark193 · **License:** MIT
- **Target:** Minecraft 26.1.2 · NeoForge 26.1.2.130 · Java 25 · Gradle 9.2.1 · ModDevGradle 2.0.149

## Mandatory Development Rules

1. **Headless testing only.** Never launch the graphical Minecraft client as part of testing or automation:
   - **Never run** `./gradlew runClient`, the IDE-generated `Client` launch configuration, or `headlessmc launch` without `--headless`.
   - Use headless paths only: `./gradlew build`, `./gradlew runGameTestServer`, `./gradlew runData`,
     `./gradlew runServer` (`--nogui`, EULA required), `headlessmc ... launch --headless`, and the CI workflows.
   - Never claim rendering, textures, models, GUI layout, or visual results were verified by a headless run.
     Record "not verified headlessly" for visual work and add the non-visual checks that do apply.
2. **Keep CLAUDE.md updated throughout development.** In the same change, update this file whenever structure,
   packages, entry points, commands, dependencies, versions, conventions, testing setup, rules, or gotchas change.
   Prune stale lines; keep commands copy-pasteable. Put detail in `docs/` and link it here rather than duplicating.
3. **Keep documentation updated throughout development.** Documentation ships in the same change as the code:
   - New/modified content (blocks, items, entities, recipes, loot, tags, worldgen, ...) → update `docs/content.md`
     (entry, counts, remove "None yet" on first entry) and `CHANGELOG.md` (`[Unreleased]`).
   - Structure/packages/entry points/registries → `docs/architecture.md` (and this file).
   - Build/test/CI/JDK/version changes → `docs/development.md`, `docs/testing.md` (and this file).
   - Read the change-to-doc matrix in `docs/README.md` before finishing a task.
4. **Verify before claiming done.** Run `./gradlew --console=plain build` and `./gradlew --console=plain runGameTestServer`;
   report actual results. Never leave TODOs, skipped tests, or stale docs as "done".

## Commands

System `JAVA_HOME` is JDK 11 and `java` on `PATH` is JDK 16 — both break Gradle. Always set JDK 25 first:

```sh
# Git Bash (every shell)
export JAVA_HOME="C:/Program Files/Microsoft/jdk-25.0.5.103-hotspot"
export PATH="$JAVA_HOME/bin:$PATH"
```
```powershell
# PowerShell
$env:JAVA_HOME = 'C:\Program Files\Microsoft\jdk-25.0.5.103-hotspot'; $env:Path = "$env:JAVA_HOME\bin;$env:Path"
```

| Command | Purpose |
|---------|---------|
| `./gradlew --console=plain build` | Compile, expand mod metadata, package `build/libs/lavainfused-<version>.jar` (matches CI) |
| `./gradlew --console=plain runGameTestServer` | Headless GameTests matching `lavainfused:*`; report `run/gametest-report.xml`, log `run/logs/latest.log`; Gradle exits 0/1 (JVM exits with failed-test count; non-zero on failure) |
| `./gradlew --console=plain runGameTestServer -PgametestTests=lavainfused:<id>` | Run one GameTest |
| `./gradlew --console=plain runData` | Headless datagen → `src/generated/resources` (review output) |
| `./gradlew --console=plain runServer` | Dedicated server `--nogui` (needs `run/eula.txt` with the user's EULA consent; blocks) |
| `./gradlew --console=plain clean` | Delete `build/` (does not clean IDE output dirs like `bin/`) |
| `./gradlew --console=plain test` | JUnit tests (none configured currently) |

Off-limits: `runClient` (GUI — forbidden for testing); Gradle `--args` on run tasks (it replaces ModDevGradle's
`@argfile`; add `programArgument` in `build.gradle` instead).

## Architecture

Single-module Gradle build (`archivesName=lavainfused`, group `com.skylark193.lavainfused`).

```
src/main/java/com/skylark193/lavainfused/
  LavaInfused.java          @Mod entry point: MODID, LOGGER, registers mod event bus listeners
  gametest/ModGameTests.java TEST_FUNCTION DeferredRegister (headless GameTest bodies)
src/main/resources/
  lavainfused.mixins.json   Mixin config (empty; package com.skylark193.lavainfused.mixin, JAVA_25)
  assets/lavainfused/lang/en_us.json              Translation keys (currently {})
  data/lavainfused/test_instance/mod_loads.json   Data-driven GameTest definition
src/main/templates/META-INF/neoforge.mods.toml    Mod metadata template (placeholders expanded by Gradle)
src/generated/resources/   Datagen output, also a resource srcDir
docs/                      Living documentation (see docs/README.md)
```

- Entry point: exactly one public constructor. Currently `LavaInfused(IEventBus modEventBus)`; may accept
  `IEventBus`, `ModContainer`, `FMLModContainer`, or `Dist` when needed.
- Register `DeferredRegister`s for blocks/items/etc. on the mod event bus in the constructor. Gameplay/server events
  use `NeoForge.EVENT_BUS` or `@EventBusSubscriber`; client-only code goes in separate `Dist.CLIENT` classes.
- Planned packages as content lands: `registry/`, `block/`, `item/`, `entity/`, `world/`, `event/`, `config/`,
  `client/`, `datagen/`, `mixin/` (`gametest/` already exists).
- Metadata: `gradle.properties` + `src/main/templates/META-INF/neoforge.mods.toml` → `generateModMetadata` →
  `build/generated/sources/modMetadata/META-INF/neoforge.mods.toml`. Never edit generated or `bin/` copies.
- Mixins: add classes under `com.skylark193.lavainfused.mixin` and list them in `lavainfused.mixins.json`.
- Config: none yet. When added, use `ModConfigSpec` and `ModContainer.registerConfig(...)`.
- `docs/architecture.md` is the detailed source of truth for structure.

## Key Files

- `src/main/java/com/skylark193/lavainfused/LavaInfused.java` — mod entry point
- `src/main/java/com/skylark193/lavainfused/gametest/ModGameTests.java` — GameTest function bodies
- `src/main/templates/META-INF/neoforge.mods.toml` — mod metadata template (license, credits, mixins, deps)
- `gradle.properties` — versions + mod identity (`mod_license=MIT` must stay in sync with `LICENSE`)
- `build.gradle` — ModDevGradle runs (incl. `gameTestServer` test filter/report), metadata expansion
- `src/main/resources/data/lavainfused/test_instance/mod_loads.json` — baseline smoke GameTest
- `src/main/resources/lavainfused.mixins.json` — mixin config
- `.github/workflows/build.yml` — CI: `build` + headless `gametest` jobs
- `.github/workflows/runtime-test.yml` — CI: headless client world-load smoke test (MC-Runtime-Test)
- `docs/README.md` — documentation index and update matrix
- `README.md`, `LICENSE`, `TEMPLATE_LICENSE.txt`, `AI_DISCLOSURE.md`, `CHANGELOG.md`

## Testing (headless only)

GameTests in Minecraft 26.1.2 are **data-driven** — there are no `@GameTest`/`@GameTestHolder` annotations.

- A test is a JSON file at `src/main/resources/data/lavainfused/test_instance/<id>.json`
  (`type: minecraft:function`, `environment: minecraft:default`, `function: lavainfused:<fn>`,
  `structure: minecraft:empty`, `max_ticks`, `setup_ticks`, `required`).
- Its body is registered in `Registries.TEST_FUNCTION` via
  `DeferredRegister.create(Registries.TEST_FUNCTION, MODID)` (see `ModGameTests`) or a mod-bus
  `RegisterGameTestsEvent` listener.
- `build.gradle` passes `--tests lavainfused:*` (override with `-PgametestTests=...`): zero tests exit 0 in 26.1.2,
  so the `--tests` filter is the zero-test guard (a selector matching nothing fails with a non-zero exit / JVM `-1`).
- `mod_loads` is the baseline smoke test. Every new behavior/feature needs at least one GameTest.
- `test_instance`/`test_environment` JSON are datapack registries loaded on every world join — invalid JSON breaks
  normal world loading, not just tests.
- Other headless layers: build, datagen, dedicated server (`runServer`), MC-Runtime-Test CI, local HeadlessMc
  (`headlessmc -Dhmc.jline.enabled=false launch --headless <profile>` — see `docs/testing.md`; `--offline` is CI-only).
- See `docs/testing.md` for commands, HeadlessMc setup, CI details, and what headless testing cannot verify.

## Code Style

- Java 25 (records, pattern matching, switch expressions welcome), UTF-8, package root `com.skylark193.lavainfused`.
- Use `DeferredRegister` wired to the mod event bus; keep client-only imports in `Dist.CLIENT` classes.
- IDs lowercase `snake_case` under namespace `lavainfused`; translation keys `block.lavainfused.<id>`,
  `item.lavainfused.<id>`, `entity.lavainfused.<id>`, `itemGroup.lavainfused.<id>`.
- Prefer datagen providers over hand-edited JSON. No MDK example code or placeholder identifiers.
- Keep mixins minimal and documented; `overwrites.requireAnnotations` is enabled.

## Gotchas

- **JDK trap:** `JAVA_HOME` is JDK 11 and `PATH` `java` is JDK 16. Set `JAVA_HOME` + `PATH` to JDK 25 before Gradle.
- **Minecraft 26.1.2 uses `net.minecraft.resources.Identifier`** — `ResourceLocation` no longer exists.
- Project path contains spaces — quote paths.
- `mods.toml` is a Groovy-expanded template: only the placeholders in `build.gradle` `replaceProperties` are valid,
  and stray `$` characters fail expansion. Authors/description are literal text in the template.
- `neoforge.enabledGameTestNamespaces` is a no-op in NeoForge 26.1.2 (removed from run configs); GameTests are
  always enabled in dev runs. `neoforge.enableGameTest=true` is only read in non-production environments.
- Never pass Gradle `--args` to ModDevGradle run tasks (replaces the `@argfile`); edit `programArgument` instead.
- `runGameTestServer` with no `--tests` filter runs all registered tests and exits 0 even on zero tests.
- `runServer` needs `run/eula.txt`; only accept the Minecraft EULA with the user's consent.
- This directory is **not a git repository**; do not `git init` or commit unless asked.
- `.gradle/`, `build/`, `run/`, `bin/`, `.eclipse/`, `.vscode/` are gitignored/generated. `gradlew clean` leaves
  `bin/` and `.eclipse/` behind; delete them manually if stale.

## Workflow

- Before work: read `docs/README.md`, `docs/architecture.md`, and the relevant page (`docs/content.md`,
  `docs/testing.md`, `docs/development.md`); follow the adding-content checklist in `docs/development.md`.
- Implement in small changes. In the same change: update `docs/` (per matrix), `CHANGELOG.md` `[Unreleased]`,
  and `CLAUDE.md` if any rule/command/structure/gotcha changed.
- Verify headlessly (`./gradlew --console=plain build` and `runGameTestServer`); record real results.
- Release: move `[Unreleased]` to a dated version, bump `mod_version` in `gradle.properties`, re-check docs/README.

## License & AI Disclosure

- Project code/assets/docs: MIT (`LICENSE`, Copyright (c) 2026 skylark193); `mod_license=MIT` in `gradle.properties`.
- Keep `TEMPLATE_LICENSE.txt` unchanged (NeoForged MDK MIT notice) and keep it referenced from README/docs.
  `LICENSE`, `TEMPLATE_LICENSE.txt`, and `AI_DISCLOSURE.md` are bundled at the root of the mod jar.
- AI-assisted development is disclosed in `AI_DISCLOSURE.md` (Claude Code/Anthropic assistance, human review,
  MIT terms, no warranty); mods.toml `credits` points to it. Update its date if tooling/process materially changes.
