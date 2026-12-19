# Architecture

Last updated: 2026-12-19 (fresh-start baseline)

This page is the living technical overview of how Lava Infused is structured.
Update it whenever packages, entry points, registries, metadata flow, datagen,
or mixin setup changes.

## Mod identity

| Field | Value |
|-------|-------|
| Display name | Lava Infused |
| Mod ID | `lavainfused` |
| Java package root | `com.skylark193.lavainfused` |
| Version | `1.0.0` (`mod_version` in `gradle.properties`) |
| Author | skylark193 |
| License | MIT (`LICENSE`; `mod_license=MIT` in `gradle.properties`) |
| Description | A simple mod to add lava-infused upgraded variants of things |

## Platform and toolchain

| Component | Version / configuration |
|-----------|-------------------------|
| Minecraft | 26.1.2 (`minecraft_version`, `minecraft_version_range=[26.1.2]`) |
| NeoForge | 26.1.2.130 (`neo_version`; dependency range `[26.1.2.130,)`) |
| Java | 25 toolchain (`java.toolchain.languageVersion = 25`) |
| Gradle | 9.2.1 wrapper (`gradle/wrapper/gradle-wrapper.properties`, BIN) |
| ModDevGradle | 2.0.149 (`net.neoforged.moddev`) |
| Build style | Single-module Gradle build; `archivesName = lavainfused`, group `com.skylark193.lavainfused` |

Minecraft 26.x uses official Mojang mappings (`net.minecraft.*`) with no
remap step. In 26.1.2, resource locations are `net.minecraft.resources.Identifier`
(not `ResourceLocation`).

## Source-set layout

```
build.gradle                 ModDevGradle runs, metadata expansion, Java 25 toolchain
gradle.properties            Versions + mod identity (single source of versions)
settings.gradle              Plugin management + foojay toolchain resolver
gradlew / gradlew.bat / gradle/wrapper/   Gradle 9.2.1 wrapper

src/main/java/com/skylark193/lavainfused/
  LavaInfused.java           @Mod entry point
  gametest/ModGameTests.java TEST_FUNCTION DeferredRegister (GameTest bodies)

src/main/resources/
  lavainfused.mixins.json    Mixin config (currently empty)
  assets/lavainfused/lang/en_us.json              Translation keys (currently {})
  data/lavainfused/test_instance/mod_loads.json   Data-driven GameTest

src/main/templates/META-INF/neoforge.mods.toml    Mod metadata template
src/generated/resources/   Datagen output (created on first runData; also a main-resource srcDir)
docs/                      Living documentation (see docs/README.md)

Generated / ignored (not source): build/, run/, bin/, .eclipse/, .vscode/, .gradle/
```

## Current code baseline (post-cleanup)

- `LavaInfused` — `@Mod(LavaInfused.MODID)` with `MODID = "lavainfused"` and a
  shared SLF4J `LOGGER` (`LogUtils.getLogger()`). It has exactly one public
  constructor, currently `LavaInfused(IEventBus modEventBus)`, which registers
  `ModGameTests.TEST_FUNCTIONS` on the mod event bus and logs that the mod
  loaded.
- `ModGameTests` — registers the `lavainfused:mod_loads` GameTest function in
  `Registries.TEST_FUNCTION`; paired with
  `data/lavainfused/test_instance/mod_loads.json`. This is test infrastructure,
  not gameplay content.
- No blocks, items, entities, creative tabs, config, or mixins exist yet. All
  MDK example code has been removed.
- There is no client-only class yet; add a separate `Dist.CLIENT` class when the
  first client feature (renderer, screen, key bind, etc.) is added.

## Entry points and lifecycle

- FML requires the `@Mod` class to have exactly one public constructor. Allowed
  parameter types are `IEventBus`, `ModContainer`, `FMLModContainer`, and `Dist`.
  Currently the constructor takes `IEventBus` for `DeferredRegister`s; add
  `ModContainer` when config registration is needed.
- Register all `DeferredRegister`s on the mod event bus in the constructor.
- Gameplay/server events: `NeoForge.EVENT_BUS.register(...)` or
  `@EventBusSubscriber`.
- Client-only code is isolated in classes annotated with
  `@Mod(value = LavaInfused.MODID, dist = Dist.CLIENT)` /
  `@EventBusSubscriber(modid = LavaInfused.MODID, value = Dist.CLIENT)` and
  must never be imported from common code.

## Registration plan

Update the table below as registries are added (and mirror content in `content.md`).

| Registry / area | Holder class (planned package) | Current registrations |
|-----------------|-------------------------------|-----------------------|
| Blocks | `registry.ModBlocks` (`registry/`) | None yet |
| Items | `registry.ModItems` (`registry/`) | None yet |
| Block entities | `registry.ModBlockEntities` (`registry/`) | None yet |
| Entities | `registry.ModEntities` (`registry/`) | None yet |
| Creative tabs | `registry.ModCreativeTabs` (`registry/`) | None yet |
| Data components | `registry.ModDataComponents` (`registry/`) | None yet |
| GameTest functions | `gametest.ModGameTests` | `lavainfused:mod_loads` (`Registries.TEST_FUNCTION`) |

Planned packages as content lands: `registry/`, `block/`, `item/`, `entity/`,
`world/`, `event/`, `config/`, `client/`, `datagen/`, `mixin/` (`gametest/`
already exists).

## Resource and datagen pipeline

- Assets live under `src/main/resources/assets/lavainfused/`
  (`lang/en_us.json`, and later `textures/`, `models/`, `blockstates/`,
  `sounds/`, `particles/`, `items/` item-definition JSONs).
- Data lives under `src/main/resources/data/lavainfused/`
  (`recipe/`, `loot_table/`, `tags/`, `advancement/`, `worldgen/`,
  `test_instance/`, `test_environment/`, `structure/`, ...). Note singular
  directory names: `structure` (`.nbt`), `recipe`, `loot_table`.
- Datagen providers go in `datagen/` and write to `src/generated/resources`
  via `./gradlew runData` (the directory is created on the first run).
  `src/generated/resources` is added as a main resource `srcDir`; `**/*.bbmodel`
  files and `**/.cache/**` entries are excluded from packaged resources.
  `.gitattributes` pins generated JSON to LF.
- For 26.x, item models need both `models/item/<id>.json` and an item
  definition under `items/<id>.json`; check the target version's vanilla data
  when authoring JSON.

## Build and metadata pipeline

1. `gradle.properties` supplies `minecraft_version`, `minecraft_version_range`,
   `neo_version`, `mod_id`, `mod_name`, `mod_license`, `mod_version`.
2. `generateModMetadata` (`ProcessResources`, wired via
   `neoForge.ideSyncTask`) expands `${...}` placeholders in
   `src/main/templates/META-INF/neoforge.mods.toml` into
   `build/generated/sources/modMetadata/META-INF/neoforge.mods.toml`, which is
   added as a resource `srcDir`.
3. `authors` and `description` are literal text in the template; `credits`
   points to `AI_DISCLOSURE.md`. Only the placeholders in `replaceProperties`
   are valid, and stray `$` characters fail Groovy `expand`.
4. `build.gradle` defines four run configurations: `client`, `server`
   (`--nogui`), `gameTestServer` (headless; `--tests <filter> --report
   gametest-report.xml`, filter defaults to `lavainfused:*` and can be
   overridden with `-PgametestTests=...`), and `data` (`clientData()`, running
   datagen).
5. `./gradlew build` produces `build/libs/lavainfused-<mod_version>.jar`;
   `processResources` also bundles `LICENSE`, `TEMPLATE_LICENSE.txt`, and
   `AI_DISCLOSURE.md` at the jar root.
6. Optional access transformers are auto-detected at
   `src/main/resources/META-INF/accesstransformer.cfg` (config line is currently
   commented out in `build.gradle`).

## Mixins

- Config: `src/main/resources/lavainfused.mixins.json`, declared in
  `neoforge.mods.toml` via `[[mixins]] config="${mod_id}.mixins.json"`.
- Package `com.skylark193.lavainfused.mixin`, compatibility level `JAVA_25`,
  `mixins: []`, `injectors.defaultRequire = 1`,
  `overwrites.requireAnnotations = true`.
- The mixin package directory does not exist until the first mixin class is
  added. Split client mixins into a separate config (`client` array or a second
  config file) if client-only mixins are introduced.

## GameTests (data-driven)

Minecraft 26.1.2 GameTests are data-driven; there are no `@GameTest`-style
annotations. A test is a JSON file in
`data/lavainfused/test_instance/<id>.json` referencing a function registered in
`Registries.TEST_FUNCTION` (see `ModGameTests`), or registered programmatically
via a mod-bus `RegisterGameTestsEvent` listener. Details and commands are in
[testing.md](testing.md).

## Configuration

None yet (the MDK demo `Config` was removed). When config options are needed,
use a `ModConfigSpec` (e.g. under `config/`) and register it with
`ModContainer.registerConfig(ModConfig.Type.COMMON, Config.SPEC)`. An optional
client config screen can be added via `IConfigScreenFactory` /
`ConfigurationScreen` in client code.

## Feature data-flow template

Fill this in with the first feature:

1. Content ID under namespace `lavainfused` → `DeferredRegister` holder.
2. Creative tab placement.
3. Assets (translations, models, textures, item definitions) and/or datagen.
4. Data files (recipe, loot table, tags, ...).
5. GameTest(s) with stable `lavainfused:<id>` IDs.
6. Docs: `docs/content.md` entry + counts, `CHANGELOG.md` `[Unreleased]`.
7. `docs/architecture.md` registration table + `CLAUDE.md` if structure changed.

## Architectural decisions log

- **2026-12-19** — Reset from the NeoForge MDK template to a fresh mod: removed
  all example content, adopted MIT license, AI disclosure, CLAUDE.md, and
  living docs.
- **2026-12-19** — Adopted headless-only testing: `runGameTestServer` (with
  `--tests lavainfused:*` and report output) as the GameTest gate, headless
  datagen, and headless client smoke testing via MC-Runtime-Test in CI;
  `runClient` is off-limits for verification.
- **2026-12-19** — Adopted data-driven GameTests (`test_instance` JSON +
  `TEST_FUNCTION` registry) with a baseline `mod_loads` smoke test.
- **2026-12-19** — Removed the unused Maven publishing block and `repo/` output
  path from the template.

## Maintenance note

Update this file whenever packages, entry points, registries, metadata flow,
datagen, or mixin setup changes, and bump the "Last updated" date.
