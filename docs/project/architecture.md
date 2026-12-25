# Architecture

This page describes the repository as it exists at the initial clean-template
stage. Update it whenever the mod gains new entry points, registries, or
integration layers.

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

The current common constructor only logs initialization. Gameplay content is
not yet registered.

## Source layout

```text
src/
├── main/
│   ├── java/com/skylark193/lavainfused/
│   │   ├── LavaInfused.java        # common @Mod entry point
│   │   └── LavaInfusedClient.java  # client-only @Mod entry point
│   ├── resources/
│   │   ├── lavainfused.mixins.json # mixin configuration (currently empty)
│   │   └── assets/lavainfused/lang/en_us.json
│   └── templates/META-INF/
│       └── neoforge.mods.toml      # metadata template expanded at build time
└── test/java/com/skylark193/lavainfused/
    └── ModInfoTest.java            # JUnit 5 smoke test
```

Generated resources from data generation belong in
`src/generated/resources/` (configured as an additional resource directory
and excluded by `.gitignore` for caches only; generated resources are
committed intentionally when produced via `./gradlew runData`).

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

These conventions are intentionally light while the template is empty:

- **Registries:** place `DeferredRegister` declarations and registration
  helpers in a `registry` package; keep entry-point classes thin.
- **Events:** subscribe to mod-bus or game-bus events in an `event` package;
  use `@EventBusSubscriber(modid = LavaInfused.MODID, ...)` or explicit
  listeners.
- **Client code:** keep client-only classes in a `client` package and never
  reference them from common code on a dedicated server.
- **Mixins:** put mixins in `com.skylark193.lavainfused.mixin` and list them in
  `src/main/resources/lavainfused.mixins.json`. Prefer NeoForge events,
  capabilities, or data attachments over mixins where possible.
- **Data generation:** add providers and register them in a `DataGen` class
  invoked from the `data` run configuration; output goes to
  `src/generated/resources/`.
- **Assets:** use namespace `lavainfused` under
  `src/main/resources/assets/lavainfused/`; add translation keys to
  `lang/en_us.json`.
- **Textures:** PNG textures are inspected with the `texture-inspector`
  subagent before commit (seams, contrast, palette, tiling, transparency).

## Testing

- **Unit tests:** JUnit 5 (`org.junit.jupiter`) under `src/test/java`,
  executed by `./gradlew test`.
- **Game tests:** use NeoForge's GameTest framework and run them with
  `./gradlew runGameTestServer` once game tests exist. (The template documents
  this task; it is expected to fail until at least one game test is registered.)
- **Manual checks:** `./gradlew runClient` and `./gradlew runServer` for
  runtime smoke testing.

## Claude Code agent routing

Project-specific Claude Code subagents live in `.claude/agents/` and are
bound to the local model gateway aliases `cc-vision`, `cc-subagent`,
`cc-architect`, and `cc-workhorse`. The mandatory routing rules are in
[`CLAUDE.md`](https://github.com/skylark193/lava-infused/blob/main/CLAUDE.md).
