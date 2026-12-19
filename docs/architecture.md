# Architecture

Last updated: 2026-12-19

This page is the living technical overview of how Lava Infused is structured.
Update it whenever packages, entry points, registries, metadata flow, datagen,
or mixin setup changes.

## Mod identity

| Field | Value |
|-------|-------|
| Display name | Lava Infused |
| Mod ID | `lavainfused` |
| Java package root | `com.skylark193.lavainfused` |
| Version | `mod_version` in `gradle.properties` (SemVer, updated by the release pipeline; latest tag `vX.Y.Z`) |
| Author | skylark193 |
| License | MIT (`LICENSE`; `mod_license=MIT` in `gradle.properties`) |
| Description | A simple mod to add lava-infused upgraded variants of things |

## Platform and toolchain

| Component | Version / configuration |
|-----------|-------------------------|
| Minecraft | 26.1.2 (`minecraft_version`, `minecraft_version_range=[26.1.2]`) |
| NeoForge | 26.1.2.130 (`neo_version`; dependency range `[26.1.2.130,)`) |
| Java | 25 toolchain (`java.toolchain.languageVersion = 25`) |
| Gradle | 9.x wrapper (`gradle/wrapper/gradle-wrapper.properties`, BIN; exact version pinned there) |
| ModDevGradle | 2.0.149 (`net.neoforged.moddev`) |
| Python | 3.14 for the MkDocs Material docs and the texture generator (`requirements-docs.txt`, `requirements-textures.txt`) |
| Build style | Single-module Gradle build; `archivesName = lavainfused`, group `com.skylark193.lavainfused` |

Minecraft 26.x uses official Mojang mappings (`net.minecraft.*`) with no
remap step. In 26.1.2, resource locations are `net.minecraft.resources.Identifier`
(not `ResourceLocation`).

## Source-set layout

```
build.gradle                 ModDevGradle runs, metadata expansion, Java 25 toolchain
gradle.properties            Versions + mod identity (single source of versions)
settings.gradle              Plugin management + foojay toolchain resolver
gradlew / gradlew.bat / gradle/wrapper/   Gradle 9.x wrapper (version in wrapper properties)
mkdocs.yml                   MkDocs Material configuration (site, nav, strict validation)
requirements-docs.txt        Pinned Python dependencies for the docs build
requirements-textures.txt    Pinned Python dependencies for the texture generator (numpy, Pillow)
tools/generate_textures.py   Texture generator CLI launcher (block, item, batch)
tools/run_texture_tests.py   Texture test runner (unittest with zero-test guard; used by CI)
tools/lava_textures/         Generator package + tests
  noise.py                   Periodic 3D gradient noise/fBm, smoothstep, color ramp
  veins.py                   Toroidal Voronoi vein renderer, item candidate selection, seeds
  pipeline.py                PNG/sidecar/manifest IO, single + batch orchestration
  cli.py                     argparse CLI
  tests/                     helpers.py + test_noise/veins/pipeline/cli.py

src/main/java/com/skylark193/lavainfused/
  LavaInfused.java           @Mod entry point
  gametest/ModGameTests.java TEST_FUNCTION DeferredRegister (GameTest bodies)

src/main/resources/
  lavainfused.mixins.json    Mixin config (currently empty)
  assets/lavainfused/lang/en_us.json              Translation keys (currently {})
  data/lavainfused/test_instance/mod_loads.json   Data-driven GameTest

src/main/templates/META-INF/neoforge.mods.toml    Mod metadata template
src/generated/resources/   Datagen output (created on first runData; also a main-resource srcDir)
docs/                      Living documentation + published site pages (see docs/README.md)
  index.md                 Docs landing page (not in the maintainer docs index)
  texture-generation.md    Texture generator documentation
  assets/                  Static docs images (e.g., texture-generation-preview.png)
  changelog.md / license.md / ai_disclosure.md   Snippet wrappers for root CHANGELOG.md, LICENSE, AI_DISCLOSURE.md
.github/workflows/         branch.yml, main.yml, runtime-test.yml
.github/scripts/           release.py, pr_metadata.py
.github/ISSUE_TEMPLATE/, pull_request_template.md, CODEOWNERS, dependabot.yml
CONTRIBUTING.md, SECURITY.md, SUPPORT.md, CODE_OF_CONDUCT.md

Generated / ignored (not source): build/, run/, bin/, .eclipse/, .vscode/, .gradle/, site/, __pycache__/, .venv/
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
- `tools/lava_textures/` is reusable developer tooling (not gameplay content):
  it applies seamless animated lava veins to block/item textures and writes
  animated strip PNGs, `.png.mcmeta` sidecars, and manifests. It is separate
  from Gradle/datagen; see [texture-generation.md](texture-generation.md).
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
- Animated textures generated by `tools/lava_textures/` are copied (PNG plus
  `<name>.png.mcmeta` sidecar) under `assets/lavainfused/textures/block/` or
  `assets/lavainfused/textures/item/`. Base input art should stay outside
  `src/main/resources` so it is not shipped accidentally.

## Texture generation tooling

`tools/lava_textures/` is a standalone Python package (CLI:
`tools/generate_textures.py`, tests: `tools/run_texture_tests.py`) that turns
block or item PNG bases into Minecraft 26.1.2 animated textures:

- **Renderer (`veins.py`, `noise.py`):** supersampled evaluation of periodic
  toroidal warp/noise fields, a random toroidal Voronoi `F2 - F1` vein network
  with slowly orbiting junction points, traveling integer-wave-vector pulses,
  blackbody-style lava ramp, glow/halo/base-char compositing, and box-filtered
  downsampling. Every spatial field is periodic on the unit tile and every time
  term is periodic over one loop, so block frames tile across edges and the
  frame sequence loops seamlessly.
- **Item masking and selection:** vein layers are multiplied by the base alpha
  mask; transparent pixels are restored byte-for-byte and the alpha channel is
  preserved. Items evaluate `item_seed_attempts` deterministic candidate layout
  seeds and keep the best coverage/quadrant score, stored in `RenderResult`
  and the manifest.
- **Pipeline (`pipeline.py`):** loads PNGs (RGBA, square or rectangular),
  derives 64-bit layout seeds via SHA-256 from master seed + input key +
  variant, writes vertical strip PNGs (`width × height × frames`) and
  `<name>.png.mcmeta` with nested `"animation"` (`frames`, explicit frame
  `width`/`height`, `frametime`, `interpolate`), mirrors batch directory trees,
  and writes schema-1 manifests with seeds, settings, and SHA-256 hashes.
- **CLI (`cli.py`):** `block`, `item`, and `batch` subcommands with defaults
  `24` frames × `5` ticks (nominal 6-second loop), `--variants`, `--seed`,
  tuning flags, `--manifest`, and `--quiet`.
- **Headless verification:** `tools/lava_textures/tests/` (38 tests) checks
  deterministic pixels, seed/variant uniqueness, periodic noise, tile seam and
  loop continuity, item alpha/transparent preservation, selection, sidecar
  schema, batch manifests/reproducibility, CLI, and errors. In-game rendering
  and animation playback remain "not verified headlessly". Full usage and
  caveats: [texture-generation.md](texture-generation.md).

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

## GitHub automation and documentation site

The repository is public at <https://github.com/skylark193/lava-infused> and the
documentation site is published at <https://skylark193.github.io/lava-infused/>.

### Workflows and scripts

- `.github/workflows/branch.yml` (`Branch Pipeline`) — runs on `push` to any
  branch except `main` and on `workflow_dispatch`. Jobs: `build`, `gametest`,
  `docs` (the required status-check names), `textures` (pipeline gate), and
  `publish`. `textures` installs `requirements-textures.txt` and runs
  `python tools/run_texture_tests.py`. `publish` needs all four checks and
  derives a Conventional Commit PR title/body via
  `.github/scripts/pr_metadata.py`, creates or updates the PR (label
  `automated`), waits for required checks, squash-merges with `gh pr merge`,
  deletes the merged remote branch via the Git refs API, and dispatches
  `main.yml` for the merge SHA. Skipped for `release/*` branches.
- `.github/workflows/main.yml` (`Main Pipeline`) — runs on `push` to `main` and
  on `workflow_dispatch` (optional `sha`). Jobs: `build`, `gametest`, `docs`,
  `textures`, `release`, `deploy-docs` (each check job checks out
  `inputs.sha || github.sha`). The `release` job needs `build`, `gametest`,
  `docs`, and `textures`; it runs `.github/scripts/release.py plan`, prepares
  an auto-merged `release/vX.Y.Z` PR (updating `gradle.properties` `mod_version`
  and `CHANGELOG.md` via `release.py apply`), dispatches `branch.yml` on the
  release branch (including the texture tests), verifies the run and posts the
  required `build`/`gametest`/`docs` commit statuses on the release head SHA
  (workflow_dispatch check runs are not counted in the PR required-check
  rollup), squash-merges the PR, deletes the merged remote release branch,
  builds `build/libs/lavainfused-X.Y.Z.jar` from merged `main`, and publishes a
  GitHub Release with the jar attached. `deploy-docs` builds MkDocs strictly
  and deploys to GitHub Pages (not gated by `textures` when `docs` passes).
- `.github/workflows/runtime-test.yml` — non-required headless client smoke test
  via MC-Runtime-Test on `push` / `workflow_dispatch`.
- `.github/scripts/release.py` — Python stdlib release planner/applier
  (Conventional Commit parsing, SemVer bump, release notes, changelog update).
- `.github/scripts/pr_metadata.py` — stdlib PR title/body generator from branch
  commits (newest conventional subject as title; bullet list of all commits in
  the body so squash merges preserve commit types for release planning).

### Repository configuration

- **Branch ruleset `protect-main`** on `~DEFAULT_BRANCH`: no deletion,
  non-fast-forward pushes blocked, linear history required, pull request
  required with squash merges only, 0 approving reviews and
  `require_extra_approval_for_unattributed_changes: false` (otherwise
  GITHUB_TOKEN-authored release PRs are blocked), required status checks
  `build`, `gametest`, `docs` with no `integration_id` pin (push runs satisfy
  them with Actions check runs; the release job posts verified commit statuses
  after the dispatched run succeeds), no bypass actors. `textures` is not a
  ruleset required context: it gates `publish`/`release` through workflow
  `needs`, and the release job's status-posting loop intentionally stays
  `build`/`gametest`/`docs` (adding a required context would otherwise block
  GITHUB_TOKEN-authored release PRs).
- **Merge settings:** squash merge only (`PR_TITLE`/`PR_BODY`), auto-merge and
  delete-branch-on-merge enabled, update branch allowed.
- **Actions permissions:** workflow default token is read-only; jobs elevate
  per-job (`contents: write`, `pull-requests: write`, `actions: write`,
  `statuses: write` for publish/release; `pages: write`, `id-token: write` for
  docs deploy). Workflow PR approval is enabled so `GITHUB_TOKEN` can open PRs.
- **Action pinning and Python dependencies:** every `uses:` in `branch.yml`,
  `main.yml`, and `runtime-test.yml` (including `gradle/actions/setup-gradle`
  and `headlesshq/mc-runtime-test`) is pinned to a full 40-character commit SHA
  with a trailing `# vX.Y.Z` version comment; no floating tags are used.
  `dependabot.yml` keeps the pins updated and groups pip updates (group
  `python`) for both `requirements-docs.txt` and `requirements-textures.txt`.
  Both check jobs use Python 3.14 with pip caching keyed on their respective
  requirements file.
- **GitHub Pages:** source is GitHub Actions (`build_type: workflow`); the
  `github-pages` environment restricts deployments to the `main` branch.
- **Security:** Dependabot alerts + security updates, secret scanning with push
  protection, CodeQL default setup (Java/Kotlin) with default query suite,
  private vulnerability reporting (`SECURITY.md`).
- **Community:** issue templates (bug report, feature request, contact links),
  PR template, CODEOWNERS (`* @skylark193`), Discussions enabled, Wiki disabled,
  labels `automated`, `release`, `dependencies`, `ci`, `chore`, `needs-triage`.
- **MkDocs Material site:** `mkdocs.yml` sets `site_url`, Material theme with
  light/dark palettes, search, edit/view links, `exclude_docs: /README.md`,
  snippet inclusion from the repo root, and strict link/nav/anchor validation.
  `requirements-docs.txt` pins the MkDocs Material toolchain (exact versions are
  in that file). `NO_MKDOCS_2_WARNING=1` suppresses the Material v2 support-window
  banner.

Detailed command references, rules, and recovery notes live in
[development.md](development.md) and [testing.md](testing.md); the contributor
workflow is in `CONTRIBUTING.md`.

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

- **2026-12-19** — Initialized local git (`main`) and created the public GitHub
  repository `skylark193/lava-infused` with full branch/PR/release/docs
  automation using only `GITHUB_TOKEN` (`branch.yml` + `main.yml` +
  `.github/scripts/release.py` + `.github/scripts/pr_metadata.py`), a
  `protect-main` ruleset, and auto-deployed MkDocs Material Pages site.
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
- **2026-12-19** — Added reusable Python texture-generation tooling
  (`tools/lava_textures/`, `tools/generate_textures.py`) for animated
  lava-vein block/item textures: toroidal tiling and periodic loops, item alpha
  silhouette masking, deterministic seed/variant derivation with item candidate
  selection, animated strip + explicit `.png.mcmeta` schema, batch mirroring and
  schema-1 manifests. Added pinned `requirements-textures.txt`, 38 unittest
  tests (`tools/run_texture_tests.py` with zero-test guard), a `textures` CI job
  gating `publish`/`release` in both pipelines (ruleset required contexts stay
  `build`/`gametest`/`docs`), and the
  [Texture Generator](texture-generation.md) documentation page with preview.

## Maintenance note

Update this file whenever packages, entry points, registries, metadata flow,
datagen, or mixin setup changes, and bump the "Last updated" date.
