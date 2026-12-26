# Architecture

This page describes the current code structure of Lava-Infused. Update it
whenever the mod gains new entry points, registries, packages, or integration
layers.

## Identity and versions

| Property | Value | Source |
| --- | --- | --- |
| Mod ID | `lavainfused` | `gradle.properties` (`mod_id`), `LavaInfused.MODID` |
| Display name | Lava-Infused | `gradle.properties` (`mod_name`) |
| Group / base package | `com.skylark193.lavainfused` | `gradle.properties` (`mod_group_id`) |
| Minecraft | 26.1.2 | `gradle.properties` (`minecraft_version`) |
| NeoForge | 26.1.2.130 | `gradle.properties` (`neo_version`) |
| Java | 25 | `build.gradle` toolchain |
| Gradle | 9.2.1 | `gradle/wrapper/gradle-wrapper.properties` |
| ModDevGradle | 2.0.151 | `build.gradle` plugins |
| License | MIT | `LICENSE`, `gradle.properties` (`mod_license`) |

## Entry points

| Class | Side | Role |
| --- | --- | --- |
| `com.skylark193.lavainfused.LavaInfused` | Both | `@Mod` common entry point; holds `MODID`, `NAME`, and the shared SLF4J logger |
| `com.skylark193.lavainfused.LavaInfusedClient` | Client only | `@Mod(dist = Dist.CLIENT)` client entry point for renderers, key mappings, and screens |

The common constructor is deliberately thin: it registers the block, item,
block entity, menu, and creative tab deferred registers on the mod event bus,
registers the common config spec, wires the `GatherDataEvent` listeners,
subscribes the retroactive generation handlers to `NeoForge.EVENT_BUS`, and logs
initialization.

## Package layout

| Package | Responsibility |
| --- | --- |
| `block` | `ModBlocks` — block registrations and light-level properties; `LavaFurnaceBlock` — the tiered furnace block |
| `block.entity` | `ModBlockEntities` — furnace block entity type; `LavaFurnaceBlockEntity` — units-based cooking loop |
| `item` | `ModItems` — `BlockItem` registrations |
| `inventory` | `ModMenus` — menu type registration; `LavaFurnaceMenu` — furnace menu and live container data |
| `creative` | `ModCreativeTabs` — the Lava-Infused creative tab |
| `config` | `LavaInfusedConfig` — common config spec, retroactive-generation toggles, furnace speeds and fuel adjustment |
| `furnace` | `LavaFurnaceTier` — the four tiers and their ids/defaults; `LavaFurnaceMath` — pure progress and fuel arithmetic |
| `world` | `ModWorldgen`, `LavaVeinPlacer`, `RetroactiveGeneration`, `RetroactiveGenerationData` |
| `data` | Server-side DataGen providers and the `DataGenerators` wiring |
| `client.data` | Client-only DataGen wiring and the block/item model provider |
| `client.event` | `ClientScreenEvents` — client-only menu screen registration |
| `client.screen` | `LavaFurnaceScreen` — furnace GUI with the live info fly-out panel |
| `client.compat.jei` | Optional JEI plugin: per-tier fuel categories, clickable GUI areas, extra GUI areas |
| `compat.jade` | Optional Jade plugin: server data provider and client tooltip component for furnaces |

Both compat packages are loaded only through their annotations
(`@JeiPlugin`, `@WailaPlugin`) and are optional at runtime, so Lava-Infused
loads with neither mod installed.

## Source layout

```text
src/
├── main/
│   ├── java/com/skylark193/lavainfused/
│   │   ├── LavaInfused.java              # common @Mod entry point
│   │   ├── LavaInfusedClient.java        # client-only @Mod entry point
│   │   ├── block/
│   │   │   ├── ModBlocks.java            # block registrations + light levels
│   │   │   └── LavaFurnaceBlock.java     # tiered furnace block (AbstractFurnaceBlock)
│   │   ├── block/entity/
│   │   │   ├── ModBlockEntities.java     # furnace BlockEntityType registration
│   │   │   └── LavaFurnaceBlockEntity.java # units-based cooking loop + NBT
│   │   ├── item/ModItems.java
│   │   ├── inventory/
│   │   │   ├── ModMenus.java             # furnace MenuType registration
│   │   │   └── LavaFurnaceMenu.java      # furnace menu + live container data
│   │   ├── creative/ModCreativeTabs.java
│   │   ├── config/LavaInfusedConfig.java
│   │   ├── furnace/
│   │   │   ├── LavaFurnaceTier.java      # tier ids, defaults, codec (no MC registries)
│   │   │   └── LavaFurnaceMath.java      # pure progress/fuel arithmetic
│   │   ├── world/
│   │   │   ├── ModWorldgen.java          # configured/placed features + biome modifier
│   │   │   ├── LavaVeinPlacer.java       # deterministic retroactive vein planner
│   │   │   ├── RetroactiveGeneration.java # chunk load / server tick handlers
│   │   │   └── RetroactiveGenerationData.java # SavedData per chunk and type
│   │   ├── data/
│   │   │   ├── DataGenerators.java       # GatherDataEvent wiring
│   │   │   ├── ModBlockTagsProvider.java
│   │   │   ├── ModBlockLootProvider.java
│   │   │   ├── ModRecipeProvider.java
│   │   │   └── ModLanguageProvider.java
│   │   ├── compat/jade/                  # optional Jade integration (@WailaPlugin)
│   │   │   ├── LavaFurnaceJadePlugin.java
│   │   │   ├── LavaFurnaceJadeServerData.java
│   │   │   └── LavaFurnaceJadeClientProvider.java
│   │   └── client/
│   │       ├── data/
│   │       │   ├── ClientDataGenerators.java # @EventBusSubscriber(dist = CLIENT)
│   │       │   └── ModModelProvider.java     # blockstates + block/item models
│   │       ├── event/ClientScreenEvents.java  # menu screen registration
│   │       ├── screen/LavaFurnaceScreen.java  # furnace GUI + info fly-out
│   │       └── compat/jei/                 # optional JEI integration (@JeiPlugin)
│   │           ├── LavaInfusedJeiPlugin.java
│   │           ├── LavaFurnaceFuelCategory.java
│   │           ├── LavaFurnaceFuelRecipe.java
│   │           └── LavaFurnaceFuelTypes.java
│   ├── resources/
│   │   ├── lavainfused.mixins.json       # mixin configuration (currently empty)
│   │   └── assets/lavainfused/textures/block/  # animated vein + furnace textures + .mcmeta
│   └── templates/META-INF/
│       └── neoforge.mods.toml            # metadata template expanded at build time
├── generated/resources/                  # DataGen output (committed)
└── test/java/com/skylark193/lavainfused/
    ├── ModInfoTest.java
    ├── config/LavaInfusedConfigTest.java
    ├── furnace/
    │   ├── LavaFurnaceMathTest.java
    │   └── LavaFurnaceTierTest.java
    └── world/
        ├── LavaVeinPlacerTest.java
        └── RetroactiveGenerationDataTest.java
```

`furnace/LavaFurnaceTier` and `furnace/LavaFurnaceMath` deliberately avoid
Minecraft registry and game-bootstrap classes so they can be unit-tested on the
plain test classpath.

`build.gradle` adds `src/generated/resources` as an additional main resource
directory and excludes `src/generated/**/.cache`, so generated blockstates,
models, tags, loot tables, recipes, advancements, worldgen JSON, and
translations ship in the mod JAR. Language files are generated into
`src/generated/resources/assets/lavainfused/lang/en_us.json` by
`ModLanguageProvider`; do not hand-edit them.

## Metadata expansion

`src/main/templates/META-INF/neoforge.mods.toml` is not copied verbatim. The
`generateModMetadata` Gradle task expands Groovy template placeholders using
properties from `gradle.properties` and writes the result to
`build/generated/sources/modMetadata`, which is added to the main resource
set. This keeps the version and loader constraints in one place.

```text
gradle.properties ──► generateModMetadata ──► build/generated/sources/modMetadata/META-INF/neoforge.mods.toml ──► mod JAR
```

Placeholders used in the template: `mod_license`, `mod_id`, `mod_name`,
`mod_version`, `neo_version`, `minecraft_version_range`.

Beyond the required NeoForge and Minecraft entries, the template declares two
optional dependencies, both client-side:

| Mod id | Type | Version range | Side |
| --- | --- | --- | --- |
| `jei` | optional | `[29.0.0,)` | CLIENT |
| `jade` | optional | `[26.0.0,)` | CLIENT |

!!! note "Template syntax"
    Avoid literal `${...}` sequences in comments inside the template; Groovy
    template expansion treats them as expressions. Describe placeholders in
    prose instead.

## Build pipeline

`./gradlew build` runs:

1. `compileJava` (Java 25 toolchain)
2. `processResources` — includes `generateModMetadata`
3. `compileTestJava` / `test` (JUnit 5)
4. `jar` and `sourcesJar` — reproducible archives (`preserveFileTimestamps = false`,
   `reproducibleFileOrder = true`)
5. `build` aggregates the above

NeoForge runtime dependencies and run configurations are provided by
ModDevGradle (`client`, `server`, `gameTestServer`, `data`).

### Optional compatibility dependencies

`build.gradle` adds two repositories with restricted `content` filters —
BlameJared (`mezz.jei`, and `net.mezzdev.config` which JEI's POM pulls from the
same repository) and Modrinth (`maven.modrinth`, for Jade) — and declares each
compat mod twice:

```groovy
compileOnly  'mezz.jei:jei-26.1.2-neoforge:29.54.0.123'
localRuntime 'mezz.jei:jei-26.1.2-neoforge:29.54.0.123'
compileOnly  'maven.modrinth:nvQzSEkH:26.1.12+neoforge'   // Jade
localRuntime 'maven.modrinth:nvQzSEkH:26.1.12+neoforge'
```

`compileOnly` compiles the integration classes; `localRuntime` (extended into
`runtimeClasspath`) makes them loadable in the development runs. Neither becomes
a transitive dependency of the published mod, matching the optional declarations
in `neoforge.mods.toml`. Use `localRuntime`, not `implementation`, when adding a
further optional compat mod.

## Version flow

`mod_version` in `gradle.properties` is the single source of truth for the
mod version.

```text
Conventional Commit on main
        │
        ▼
semantic-release derives next SemVer
        │
        ├─► scripts/set-version.mjs updates mod_version in gradle.properties
        ├─► @semantic-release/changelog updates CHANGELOG.md
        ├─► scripts/build-release.sh builds the JARs + SHA256SUMS.txt
        ├─► @semantic-release/git commits CHANGELOG.md + gradle.properties
        └─► @semantic-release/github creates tag vX.Y.Z and GitHub Release
                                      └─► scripts/upload-release-assets.sh attaches artifacts
```

Never edit `mod_version` or `CHANGELOG.md` by hand in feature work.

## Resource and registration conventions

The existing packages establish the conventions to follow:

- **Registries:** one `DeferredRegister` per registry in a content package
  (`block`, `block.entity`, `item`, `inventory`, `creative`); register all of
  them on the mod event bus from the common constructor and keep entry-point
  classes thin.
- **Events:** subscribe on the mod bus for registration-adjacent work
  (`GatherDataEvent`) and on `NeoForge.EVENT_BUS` for game-time work
  (chunk load, server tick). Class-level subscriptions use
  `@EventBusSubscriber(modid = LavaInfused.MODID, ...)` when the subscriber is
  side-restricted.
- **Configuration:** declare options in `LavaInfusedConfig.SPEC`, register the
  spec from the `ModContainer` as `ModConfig.Type.COMMON`, and give each option
  a translation key under `lavainfused.configuration.`. Read values live where
  behaviour must react to edits (the furnace speed is re-read every tick) rather
  than caching them at registration.
- **Client code:** keep client-only classes under `client` (for example
  `client.data`, `client.screen`, `client.compat.jei`) and never reference them
  from common code on a dedicated server.
- **Optional compat:** put each integration in its own package (`client.compat.jei`,
  `compat.jade`), declare the mod as optional in `neoforge.mods.toml`, and keep it
  `compileOnly` + `localRuntime` in `build.gradle` so it never ships as a required
  dependency.
- **Mixins:** put mixins in `com.skylark193.lavainfused.mixin` and list them in
  `src/main/resources/lavainfused.mixins.json`. Prefer NeoForge events,
  capabilities, or data attachments over mixins where possible — the config is
  currently empty.
- **Data generation:** server-safe providers live in `data` and are registered
  by `DataGenerators`; client-only providers (models) live in `client.data` and
  are wired by `ClientDataGenerators`. Output goes to
  `src/generated/resources/`.
- **Assets:** use namespace `lavainfused` under
  `src/main/resources/assets/lavainfused/`; every user-visible string gets a
  translation key emitted by `ModLanguageProvider`.
- **Textures:** PNG textures are inspected with the `texture-inspector`
  subagent before commit (seams, contrast, palette, tiling, transparency).

## Data generation

`./gradlew runData` runs the `data` run configuration with
`--all --output src/generated/resources --existing src/main/resources`. It
produces:

| Provider | Output |
| --- | --- |
| `ModWorldgen.DATAPACK_REGISTRIES` via `event.createDatapackRegistryObjects` | configured features, placed features, biome modifier |
| `ModBlockTagsProvider` | `minecraft:mineable/pickaxe`, `minecraft:needs_stone_tool` (all eight blocks) |
| `ModBlockLootProvider` (via `LootTableProvider`) | block loot tables, including self-dropping furnaces |
| `ModRecipeProvider.Runner` | smelting recipes, the four shaped furnace crafting recipes, and their unlocking advancements |
| `ModLanguageProvider` | `assets/lavainfused/lang/en_us.json`, including GUI, JEI, and Jade furnace strings |
| `ModModelProvider` (client only) | blockstates, block models, item model definitions — furnaces via `createFurnace(...)` with `TexturedModel.ORIENTABLE_ONLY_TOP` |

Regenerate after any registry, tag, recipe, or translation change and commit the
result; generated JSON must never be hand-edited.

## Testing

- **Unit tests:** JUnit 5 (`org.junit.jupiter`, BOM `6.1.3`) under
  `src/test/java`, executed by `./gradlew test`. Coverage includes the furnace
  mechanics (`furnace/LavaFurnaceMathTest`, `furnace/LavaFurnaceTierTest`),
  the config spec, the vein planner, retroactive `SavedData`, and mod metadata.
- **Classpath:** `build.gradle` deliberately does not use ModDevGradle's
  `unitTest` support. The test source set reuses the main source set's
  Minecraft/NeoForge compile and runtime classpath, and tests run on that plain
  classpath with no FML bootstrap. This matters because ModDevGradle's
  `unitTest` boots NeoForge inside the test JVM, and on NeoForge 26.1
  (`noLegacyClasspath`) FML's `ModuleClassLoader` cannot see
  `build/classes/java/test`, so test classes fail with `ClassNotFoundException`.
  Do not add `neoForge { unitTest { ... } }` to the build.
  Put Minecraft-free mechanics in a plain class (like `LavaFurnaceMath`) so they
  stay testable this way.
- **Game tests:** use NeoForge's GameTest framework and run them with
  `./gradlew runGameTestServer` once game tests exist. (The task is configured
  in the build; it is expected to fail until at least one game test is
  registered.)
- **Manual checks:** `./gradlew runClient` and `./gradlew runServer` for
  runtime smoke testing.

## Claude Code agent routing

Project-specific Claude Code subagents live in `.claude/agents/` and are
bound to the local model gateway aliases `cc-vision`, `cc-subagent`,
`cc-architect`, and `cc-workhorse`. The mandatory routing rules are in
[`CLAUDE.md`](https://github.com/skylark193/lava-infused/blob/main/CLAUDE.md).
