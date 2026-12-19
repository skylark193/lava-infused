# Development Guide

Last updated: 2026-12-19

## Prerequisites and setup

- **JDK 25** — required by the Minecraft 26.1.2 / NeoForge 26.1.2.130 toolchain.
  On this machine JDK 25 is at `C:/Program Files/Microsoft/jdk-25.0.5.103-hotspot`.
  The system `JAVA_HOME` is JDK 11 and `java` on `PATH` is JDK 16; both break
  Gradle 9.2.1, so set JDK 25 for every command:

  ```sh
  # Git Bash
  export JAVA_HOME="C:/Program Files/Microsoft/jdk-25.0.5.103-hotspot"
  export PATH="$JAVA_HOME/bin:$PATH"
  ```

  ```powershell
  # PowerShell
  $env:JAVA_HOME = 'C:\Program Files\Microsoft\jdk-25.0.5.103-hotspot'
  $env:Path = "$env:JAVA_HOME\bin;$env:Path"
  ```

- Git Bash or PowerShell. No IDE is required (VS Code settings exist under
  `.vscode/`, which is gitignored).
- Optional: HeadlessMc 3.0.0-RC9 is installed on `PATH` as `headlessmc` for
  local headless client smoke tests (see [testing.md](testing.md)).
- This directory is **not a git repository** yet. Do not run `git init` or
  commit unless asked.

## Common commands

All run tasks are headless (see [testing.md](testing.md)); `runClient` is
off-limits for verification.

| Command | Purpose |
|---------|---------|
| `./gradlew --console=plain build` | Compile, expand metadata, package `build/libs/lavainfused-<mod_version>.jar` |
| `./gradlew --console=plain compileJava` | Compile main sources only |
| `./gradlew --console=plain runGameTestServer` | Headless GameTests (`--tests lavainfused:*`; report `run/gametest-report.xml`; log `run/logs/latest.log`) |
| `./gradlew --console=plain runGameTestServer -PgametestTests=lavainfused:<id>` | Run one GameTest |
| `./gradlew --console=plain runData` | Headless datagen → `src/generated/resources` |
| `./gradlew --console=plain runServer` | Dedicated server `--nogui` (needs `run/eula.txt` with EULA consent) |
| `./gradlew --console=plain clean` | Delete `build/` |
| `./gradlew --console=plain --refresh-dependencies build` | Refresh the dependency cache, then build |
| `./gradlew --stop` | Stop Gradle daemons |
| `./gradlew --console=plain test` | JUnit tests (none configured yet) |

Never pass Gradle `--args` to ModDevGradle run tasks — it replaces
ModDevGradle's `@programArgsFile` argument. Edit `programArgument` in
`build.gradle` instead.

## Repository layout

```
build.gradle          ModDevGradle plugin, run configs, metadata expansion, Java 25 toolchain
gradle.properties     Versions and mod identity (single source of toolchain versions)
settings.gradle       Plugin management + foojay toolchain resolver
gradlew(.bat)         Gradle 9.2.1 wrapper
src/main/java/com/skylark193/lavainfused/   Java sources
src/main/resources/   assets/, data/, lavainfused.mixins.json
src/main/templates/   META-INF/neoforge.mods.toml (placeholder template)
src/generated/resources/   Datagen output (gitignored cache inside)
docs/                 Living documentation (see docs/README.md)
.github/workflows/    build.yml (build + gametest), runtime-test.yml (headless client smoke)
```

Ignored/generated (do not edit by hand): `.gradle/`, `build/`, `run/`, `bin/`,
`.eclipse/`, `.vscode/`, `src/generated/**/.cache/`. Note `gradlew clean` does
not remove `bin/` or `.eclipse/`; delete them manually if stale.

## Mod metadata and versioning

- `gradle.properties` is the single source of truth for:
  - `minecraft_version=26.1.2`, `minecraft_version_range=[26.1.2]`,
    `neo_version=26.1.2.130`
  - `mod_id=lavainfused` (must match `LavaInfused.MODID`, the
    `assets/lavainfused` and `data/lavainfused` namespaces, and
    `lavainfused.mixins.json` naming)
  - `mod_name=Lava Infused`
  - `mod_license=MIT` (must stay in sync with `LICENSE`)
  - `mod_version=1.0.0` (SemVer)
  - `mod_group_id=com.skylark193.lavainfused` (package root)
- `src/main/templates/META-INF/neoforge.mods.toml` holds the mod metadata.
  `generateModMetadata` expands `${mod_id}`, `${mod_name}`, `${mod_license}`,
  `${mod_version}`, `${minecraft_version}`, `${minecraft_version_range}`,
  `${neo_version}`. It also has literal `authors="skylark193"`, `description`,
  and `credits` (AI disclosure pointer).
  - Never edit `build/generated/sources/modMetadata/...` or `bin/` copies.
  - Only the placeholders listed in `build.gradle` `replaceProperties` are
    valid; stray `$` characters fail Groovy expansion.
  - Add `issueTrackerURL`, `displayURL`, `updateJSONURL`, `logoFile` only when
    real values exist.

## Coding conventions

- Java 25 (records, pattern matching, switch expressions welcome); UTF-8
  encoding (`options.encoding = 'UTF-8'`). Package root
  `com.skylark193.lavainfused`.
- Logging: `LavaInfused.LOGGER` (SLF4J via `LogUtils.getLogger()`). Do not spam
  logs on startup.
- Registration: use `DeferredRegister` wired to the mod event bus in the
  `LavaInfused` constructor; keep registry holders grouped by type (`registry/`).
- Client-only code goes in separate `Dist.CLIENT` classes; never import client
  classes from common code.
- IDs are lowercase `snake_case` under namespace `lavainfused`. Translation
  keys: `block.lavainfused.<id>`, `item.lavainfused.<id>`,
  `entity.lavainfused.<id>`, `itemGroup.lavainfused.<id>`.
- Prefer datagen providers over hand-edited JSON.
- In Minecraft 26.1.2 use `net.minecraft.resources.Identifier` — `ResourceLocation`
  no longer exists.
- Swallow no errors silently; keep mixins minimal and documented.
- No MDK example code, placeholder IDs, or stale "example" wording.
- Mixin config: `lavainfused.mixins.json`, package
  `com.skylark193.lavainfused.mixin`, `compatibilityLevel: JAVA_25`,
  `overwrites.requireAnnotations: true`.

## Adding-content checklist

Generic steps for any new content:

1. Pick a unique `snake_case` ID under namespace `lavainfused`.
2. Add/register the `DeferredHolder` in the appropriate `registry/` class and
   wire any new `DeferredRegister` to the mod event bus in `LavaInfused`.
3. Add lang entries to `src/main/resources/assets/lavainfused/lang/en_us.json`.
4. Add assets/data (prefer datagen providers under `datagen/`; hand-written
   JSON under `assets/lavainfused/` / `data/lavainfused/` where needed).
5. Add creative-tab placement if applicable.
6. Add recipes, loot tables, tags, advancements as applicable.
7. Write at least one GameTest (`data/lavainfused/test_instance/<id>.json` +
   `TEST_FUNCTION` body) with a stable `lavainfused:<id>`.
8. Run `./gradlew --console=plain build`, `runGameTestServer`, and `runData`
   (if datagen changed) — verify headlessly.
9. Update `docs/content.md` (entry + counts + status), `CHANGELOG.md`
   `[Unreleased]`, and `docs/architecture.md` / `CLAUDE.md` if structure or
   conventions changed.

### Per-type sub-checklists

- **Block:** block + `BlockItem`, blockstate/model/texture, item model +
  `items/` definition, loot table, mineable tag, lang, GameTest.
- **Item:** model/texture + `items/` definition, recipe, creative tab,
  data components, lang, GameTest.
- **Food / tool / armor:** appropriate components (`CONSUMABLE`, `EQUIPPABLE`,
  etc.), attributes/tiers, lang, GameTest.
- **Entity:** `EntityType`, attributes, client-only renderer (separate
  `Dist.CLIENT` class), spawn egg, spawn placement, loot table, lang, GameTest.
- **Recipe:** datagen provider, unlock advancement (if needed), GameTest
  validating recipe registration/crafting.
- **Fluid:** fluid type, bucket item, fluid block, physics, lang, GameTest.
- **Mixin:** add the class under `com.skylark193.lavainfused.mixin` and list it
  in `lavainfused.mixins.json`; keep client mixins separate; verify with build +
  GameTest.
- **Access transformer:** create `src/main/resources/META-INF/accesstransformer.cfg`
  (auto-detected; set `neoForge.accessTransformers` in `build.gradle` only for a
  non-standard path — that line is commented out by default).

## Datagen workflow

1. Create providers under `com.skylark193.lavainfused.datagen` and register
   them to the datagen event on the mod event bus.
2. Run `./gradlew --console=plain runData` (headless; uses the `data` run
   config with `--mod lavainfused --all --output src/generated/resources
   --existing src/main/resources`).
3. Review changes under `src/generated/resources`; `.gitattributes` pins
   generated JSON to LF. Commit generated output with the provider change.

## Dependencies

Declare additional repositories in the `repositories { }` block of
`build.gradle` and dependencies in `dependencies { }`. Use `localRuntime` (not
`runtimeOnly`) for optional runtime-only test dependencies — the template's
`configurations` block extends `localRuntime` onto `runtimeClasspath`. Document
new dependencies in `CLAUDE.md` and `docs/architecture.md` and record versions
in `gradle.properties`.

## Release checklist

1. Update `CHANGELOG.md`: move `[Unreleased]` entries under a new
   `[x.y.z] - YYYY-MM-DD` heading.
2. Bump `mod_version` in `gradle.properties` (SemVer).
3. Re-check `README.md` (supported versions, content status, links) and
   `docs/` (refresh "Last updated" / "Last reviewed").
4. Run `./gradlew --console=plain build` and `./gradlew --console=plain runGameTestServer`
   headlessly and record results.
5. Verify `build/generated/sources/modMetadata/META-INF/neoforge.mods.toml`
   has `license="MIT"` and the expected version/credits.
6. Tag the release once a git repository/remote exists.
7. Note: `docs/README.md` and `CLAUDE.md` must already reflect the release
   content.

## Documentation maintenance (mandatory)

- Same-change rule: docs ship with the code they describe.
- Use the change-to-doc matrix in [docs/README.md](README.md).
- Update `CLAUDE.md` whenever structure, commands, conventions, testing, or
  gotchas change.
- Never leave "None yet" placeholders once content exists; never leave stale
  or contradictory docs.
- Update `AI_DISCLOSURE.md` (and its "Last updated" date) if the AI tooling or
  development process materially changes.

## Troubleshooting

- **Gradle fails with "requires JVM 17 or later ... JVM 11"** → set
  `JAVA_HOME` and `PATH` to JDK 25.
- **`runGameTestServer` fails with a non-zero exit / "found no tests"** →
  `--tests` filter matched no tests (JVM `System.exit(-1)`, observed as 255 on
  POSIX/Linux); check the test instance ID/namespace.
- **`runServer` asks for EULA** → create `run/eula.txt` only with the user's
  consent to the Minecraft EULA.
- **Strange incremental/IDE behaviour** → `./gradlew --stop` then
  `./gradlew --console=plain clean build` (and delete stale `bin/`/`.eclipse/`
  if present).
- **Out of memory** → raise `org.gradle.jvmargs` in `gradle.properties`.
- **Spaces in the project path** → quote all paths.
- **`mods.toml` expansion error** → a `$` or unknown `${...}` placeholder is in
  the template; use only keys from `replaceProperties`.

## License and AI notes

- Project code, assets, and docs: MIT — `LICENSE` (Copyright (c) 2026
  skylark193); `mod_license=MIT` in `gradle.properties`.
- `TEMPLATE_LICENSE.txt` must remain unchanged (NeoForged MDK MIT notice for
  template-derived files: `build.gradle`, `settings.gradle`, `gradle.properties`,
  `.gitignore`, wrapper files, `.gitattributes`, `.github/workflows/build.yml`,
  and the `mods.toml` skeleton).
- AI-assisted development is disclosed in `AI_DISCLOSURE.md`; commits may
  include `Co-Authored-By: Claude ...` trailers. `LICENSE`,
  `TEMPLATE_LICENSE.txt`, and `AI_DISCLOSURE.md` are bundled at the root of the
  mod jar.
