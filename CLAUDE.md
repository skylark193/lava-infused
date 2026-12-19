# CLAUDE.md

Guidance for Claude Code (and other contributors) working in this repository.

## Project Overview

**Lava Infused** — a NeoForge mod for Minecraft that adds lava-infused upgraded variants of things.

- **Status:** fresh-start baseline (reset 2026-12-19). No gameplay content yet; see `docs/content.md`. Reusable developer tooling for animated lava-vein textures lives under `tools/lava_textures/` (not gameplay content; see `docs/texture-generation.md`).
- **Repository:** <https://github.com/skylark193/lava-infused> (public, local git repo, default branch `main`, protected by ruleset `protect-main`)
- **Documentation site:** <https://skylark193.github.io/lava-infused/> (MkDocs Material, auto-deployed to GitHub Pages from `main`)
- **Mod ID:** `lavainfused` · **Package:** `com.skylark193.lavainfused` · **Author:** skylark193 · **License:** MIT
- **Target:** Minecraft 26.1.2 · NeoForge 26.1.2.130 · Java 25 · Gradle 9.x wrapper (exact version in `gradle/wrapper/gradle-wrapper.properties`) · ModDevGradle 2.0.149
- **Version:** `mod_version` in `gradle.properties` (SemVer) — updated automatically by the release pipeline; latest release is tagged `vX.Y.Z`

## Mandatory Development Rules

1. **Headless testing only.** Never launch the graphical Minecraft client as part of testing or automation:
   - **Never run** `./gradlew runClient`, the IDE-generated `Client` launch configuration, or `headlessmc launch` without `--headless`.
   - Use headless paths only: `./gradlew build`, `./gradlew runGameTestServer`, `./gradlew runData`,
     `./gradlew runServer` (`--nogui`, EULA required), `headlessmc ... launch --headless`, and the CI workflows.
   - Never claim rendering, textures, models, GUI layout, or visual results were verified by a headless run.
     Record "not verified headlessly" for visual work and add the non-visual checks that do apply.
2. **Keep CLAUDE.md updated throughout development.** In the same change, update this file whenever structure,
   packages, entry points, commands, dependencies, versions, conventions, testing setup, automation, rules, or gotchas
   change. Prune stale lines; keep commands copy-pasteable. Put detail in `docs/` and link it here rather than duplicating.
3. **Keep documentation updated throughout development.** Documentation ships in the same change as the code:
   - New/modified content (blocks, items, entities, recipes, loot, tags, worldgen, ...) → update `docs/content.md`
     (entry, counts, remove "None yet" on first entry). `CHANGELOG.md` is generated automatically from commits.
   - Structure/packages/entry points/registries/automation → `docs/architecture.md` (and this file).
   - Build/test/CI/JDK/version/tooling changes → `docs/development.md`, `docs/testing.md`, `README.md` (and this file).
   - New `docs/` page → add it to `nav:` in `mkdocs.yml`. Edit root `CHANGELOG.md`, `LICENSE`, `AI_DISCLOSURE.md`
     (not their `docs/` snippet wrappers). Never link `docs/README.md` from site pages; use its GitHub URL.
   - Read the change-to-doc matrix in `docs/README.md` before finishing a task.
   - Do **not** hand-edit `CHANGELOG.md` version sections or `mod_version`; the release pipeline owns them.
4. **Verify before claiming done.** Run `./gradlew --console=plain build` and `./gradlew --console=plain runGameTestServer`;
   when texture tooling (`tools/lava_textures/`, `tools/generate_textures.py`, `requirements-textures.txt`) changes also run
   `python tools/run_texture_tests.py`; when documentation or `mkdocs.yml` changes also run
   `NO_MKDOCS_2_WARNING=1 python -m mkdocs build --strict` from the repo root. Report actual results.
   Never leave TODOs, skipped tests, or stale docs as "done". Python tooling changes replace the GameTest requirement with
   the texture unit/CLI tests (Gradle build/GameTests still apply); never claim a headless run verified in-game rendering,
   animation playback, or visual quality of generated textures.
5. **Work with the GitHub automation, not against it.** Never push directly to `main` (the `protect-main` ruleset
   rejects it). Make changes on a branch with Conventional Commit subjects and push; the Branch Pipeline runs the
   checks (required `build`, `gametest`, `docs`, plus the `textures` pipeline gate), opens/updates a PR, waits for
   checks, squash-merges, and dispatches the Main Pipeline. Never bump `mod_version`, edit dated `CHANGELOG.md`
   sections, create tags/releases, or open/merge PRs manually during normal work. See `docs/development.md` and
   `docs/testing.md` for pipeline details.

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
| `python -m pip install -r requirements-docs.txt` | Install pinned MkDocs Material dependencies |
| `NO_MKDOCS_2_WARNING=1 python -m mkdocs build --strict` | Build docs site into `site/`; warnings fail (run from repo root; matches CI `docs` job) |
| `python -m mkdocs serve` | Local docs preview at `http://127.0.0.1:8000` (docs only, not the Minecraft client) |
| `python -m pip install -r requirements-textures.txt` | Install pinned texture generator dependencies (Python 3.14; `numpy`, `Pillow`) |
| `python tools/run_texture_tests.py` | Run texture generator tests with zero-test guard (38 tests; matches CI `textures` job) |
| `python tools/generate_textures.py --help` | Show texture generator CLI (`block`, `item`, `batch`); see `docs/texture-generation.md` |
| `python .github/scripts/release.py plan --notes-file OUT.md --plan-file OUT.json` | Dry-run release calculation from git tags/commits |
| `git push -u origin <branch>` | Trigger the Branch Pipeline: checks → auto PR → auto squash-merge → Main Pipeline |
| `gh run list --limit 5` / `gh run watch <id> --exit-status` | Inspect or watch workflow runs |
| `gh release view v<version>` | Inspect a published release and its jar asset |

Off-limits: `runClient` (GUI — forbidden for testing); Gradle `--args` on run tasks (it replaces ModDevGradle's
`@argfile`; add `programArgument` in `build.gradle` instead); direct pushes to `main`. Never treat generated texture
previews or pixel tests as proof of in-game rendering/animation — record visual results as "not verified headlessly".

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
requirements-textures.txt  Pinned texture generator deps (numpy 2.5.5, Pillow 13.0.0)
tools/generate_textures.py Texture generator CLI launcher (block, item, batch)
tools/run_texture_tests.py Texture unittest runner with zero-test guard (used by CI)
tools/lava_textures/       Reusable animated lava-vein generator package
  noise.py                 Periodic 3D gradient noise/fBm, smoothstep, color ramp
  veins.py                 Toroidal Voronoi vein renderer, item candidate selection, seeds
  pipeline.py              Single/batch PNG + .png.mcmeta + manifest IO
  cli.py                   argparse CLI
  tests/                   helpers.py + test_noise/veins/pipeline/cli.py (38 tests)
docs/                      Living documentation + MkDocs site pages (see docs/README.md)
docs/assets/               Static docs images (texture-generation-preview.png)
mkdocs.yml                 MkDocs Material config (nav, theme, strict validation)
requirements-docs.txt      Pinned docs dependencies (mkdocs 1.6.1, mkdocs-material 9.8.2, ...)
.github/workflows/         branch.yml (checks + auto PR/merge + dispatch), main.yml (checks + release + Pages), runtime-test.yml
.github/scripts/           release.py (SemVer/changelog plan/apply), pr_metadata.py (PR title/body from commits)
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
- **Texture generator tooling:** `tools/lava_textures/` is standalone Python tooling (not gameplay content and not
  wired into Gradle/datagen). CLI `python tools/generate_textures.py block|item|batch ...` reads base PNGs, renders
  toroidally tileable periodic lava-vein loops over blocks, masks veins to alpha>0 for items while preserving
  transparent pixels and alpha exactly, derives 64-bit layout seeds from master seed + input key + variant, scores
  item candidate layouts, and writes vertical strip PNGs (`width × height × frames`) plus `<name>.png.mcmeta` with
  nested `"animation"` (`frames`, explicit frame `width`/`height`, `frametime`, `interpolate`) and schema-1 manifests.
  Full usage/output format/algorithm/caveats: `docs/texture-generation.md`.
- `docs/architecture.md` is the detailed source of truth for structure and GitHub automation.

## GitHub automation (summary; detail in `docs/development.md`)

- **Branch Pipeline** (`.github/workflows/branch.yml`): on `push` to non-`main` branches and `workflow_dispatch`;
  jobs `build`, `gametest`, `docs` (required check names), `textures` (pipeline gate; installs `requirements-textures.txt`
  and runs `python tools/run_texture_tests.py`), and `publish`. `publish` (push only, skipped for `release/*`)
  needs all four checks; it generates PR title/body with `.github/scripts/pr_metadata.py`, creates/updates PR (label
  `automated`), waits for `mergeStateStatus`, squash-merges via `gh pr merge --squash`, deletes the merged remote branch
  via the Git refs API, fetches merge SHA, then `gh workflow run main.yml --ref main -f sha=<merge SHA>`.
- **Main Pipeline** (`.github/workflows/main.yml`): on `push` to `main` and `workflow_dispatch` with optional `sha`;
  jobs `build`, `gametest`, `docs`, `textures`, `release`, `deploy-docs`. `release` needs all four check jobs; it plans with
  `.github/scripts/release.py plan` (no tag → bootstrap release of current `mod_version`; else `feat` → minor,
  `fix`/`perf`/`revert` → patch, `!`/`BREAKING CHANGE` → major), applies bump on a `release/vX.Y.Z` branch
  (`mod_version` + dated `CHANGELOG.md` section, resetting `[Unreleased]`),
  opens `chore(release): vX.Y.Z` PR, dispatches `branch.yml` on it (so `textures` also runs), waits with `gh run watch`,
  posts the required `build`/`gametest`/`docs` commit statuses on the release head SHA (statuses: write;
  workflow_dispatch check runs are not counted in the PR required-check rollup; `textures` is not a ruleset-required
  context so it is not posted), squash-merges, deletes the merged remote release branch, builds
  `build/libs/lavainfused-X.Y.Z.jar` from merged `main`, and
  `gh release create vX.Y.Z <jar> --target <sha> --notes-file ... --latest` (idempotent). `deploy-docs` rebuilds
  MkDocs strictly and deploys to Pages from `main` after `docs` succeeds (not gated by `textures`).
- **Runtime Test** (`.github/workflows/runtime-test.yml`): non-required headless client smoke test on `push` /
  `workflow_dispatch`.
- Only `GITHUB_TOKEN` is used (no PAT/App secrets). GITHUB_TOKEN-caused pushes/merges/tags don't trigger `push`
  workflows, so stages dispatch each other explicitly; job permissions are elevated per job. Do not add
  `pull_request` triggers to branch/main pipelines or use `--admin`/auto-merge.
- **Ruleset `protect-main`**: no deletion/non-fast-forward, linear history, PR required with squash-only merge, 0
  approvals, `require_extra_approval_for_unattributed_changes: false` (GitHub defaults it true and blocks bot-authored
  release PRs), required checks `build`, `gametest`, `docs` (no `integration_id` pin so the release job can post
  verified commit statuses after watching the dispatched run), empty bypass list (GITHUB_TOKEN cannot bypass).
  `textures` is intentionally a pipeline gate only (via `needs`), not a ruleset required context; promoting it would
  require updating the release status loop and the ruleset together or release PRs deadlock.
- **Pages**: `build_type: workflow`, `github-pages` environment restricted to `main`, URL
  `https://skylark193.github.io/lava-infused/`.
- **Repo features**: squash-only merges, auto-merge, delete branch on merge, discussions on, wiki off, topics,
  Dependabot (github-actions, gradle, pip; grouped), Dependabot alerts/security updates, secret scanning + push
  protection, CodeQL default setup (Java/Kotlin), private vulnerability reporting, issue templates, PR template,
  CODEOWNERS (`* @skylark193`), labels `automated`, `release`, `dependencies`, `ci`, `chore`, `needs-triage`.

## Key Files

- `src/main/java/com/skylark193/lavainfused/LavaInfused.java` — mod entry point
- `src/main/java/com/skylark193/lavainfused/gametest/ModGameTests.java` — GameTest function bodies
- `src/main/templates/META-INF/neoforge.mods.toml` — mod metadata template (license, credits, mixins, deps)
- `gradle.properties` — versions + mod identity (`mod_license=MIT` must stay in sync with `LICENSE`; `mod_version` is pipeline-managed)
- `build.gradle` — ModDevGradle runs (incl. `gameTestServer` test filter/report), metadata expansion
- `src/main/resources/data/lavainfused/test_instance/mod_loads.json` — baseline smoke GameTest
- `src/main/resources/lavainfused.mixins.json` — mixin config
- `requirements-textures.txt` — pinned texture generator deps (`numpy==2.5.5`, `Pillow==13.0.0`)
- `tools/generate_textures.py`, `tools/run_texture_tests.py` — texture generator CLI launcher and zero-test-guarded test runner
- `tools/lava_textures/` — reusable generator package (`noise.py`, `veins.py`, `pipeline.py`, `cli.py`) and `tests/`
- `docs/texture-generation.md` — generator usage, options, `.png.mcmeta`/manifest format, algorithm, seeding, caveats
- `docs/assets/texture-generation-preview.png` — generator output preview used by the docs page (not headless gameplay verification)
- `mkdocs.yml`, `requirements-docs.txt` — MkDocs Material site config and pinned deps
- `docs/index.md` — docs landing page; `docs/getting-started.md` — installation guide; `docs/changelog.md`, `docs/license.md`, `docs/ai_disclosure.md` — snippet wrappers
- `docs/README.md` — documentation index and update matrix (excluded from published site)
- `.github/workflows/branch.yml` — branch checks + automated PR/merge + dispatch
- `.github/workflows/main.yml` — main checks + release (SemVer, changelog PR, jar release) + Pages deploy
- `.github/workflows/runtime-test.yml` — headless client world-load smoke test (MC-Runtime-Test)
- `.github/scripts/release.py`, `.github/scripts/pr_metadata.py` — release/PR automation (stdlib Python)
- `.github/dependabot.yml`, `.github/CODEOWNERS`, `.github/ISSUE_TEMPLATE/`, `.github/pull_request_template.md`
- `README.md`, `CONTRIBUTING.md`, `SECURITY.md`, `SUPPORT.md`, `CODE_OF_CONDUCT.md`, `CHANGELOG.md`, `AI_DISCLOSURE.md`, `LICENSE`, `TEMPLATE_LICENSE.txt`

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
- `mod_loads` is the baseline smoke test. Every new gameplay behavior/feature needs at least one GameTest; pure Python
  tooling changes under `tools/` are covered by the texture generator tests (plus the Gradle build/GameTest checks).
- `test_instance`/`test_environment` JSON are datapack registries loaded on every world join — invalid JSON breaks
  normal world loading, not just tests.
- Texture generator tests (headless Python): install `requirements-textures.txt`, run `python tools/run_texture_tests.py`
  (38 tests, zero-test guard; matches CI `textures` job). They verify deterministic pixels/seeds, periodic noise, block
  tile seam continuity, loop continuity, item alpha/transparent-pixel preservation and silhouette masking, item
  candidate selection, non-square frames, `.png.mcmeta` schema, batch mirroring/reproducibility, manifests, and CLI
  errors. They do not verify in-game atlas/GPU rendering or animation playback — record visual results as "not verified
  headlessly". Full detail: `docs/texture-generation.md`.
- Other headless layers: build, datagen, dedicated server (`runServer`), docs strict build, MC-Runtime-Test CI, local
  HeadlessMc (`headlessmc -Dhmc.jline.enabled=false launch --headless <profile>` — see `docs/testing.md`; `--offline`
  is CI-only).
- CI: `branch.yml`/`main.yml` run `build`, `gametest`, `docs` (required checks) and `textures` (pipeline gate), and
  deploy docs from `main`; `runtime-test.yml` runs the non-blocking headless client smoke test.
- See `docs/testing.md` for commands, HeadlessMc setup, CI details, and what headless testing cannot verify.

## Code Style

- Java 25 (records, pattern matching, switch expressions welcome), UTF-8, package root `com.skylark193.lavainfused`.
- Python tooling under `tools/lava_textures/` targets Python 3.14 and uses only stdlib + exact-pinned `requirements-textures.txt` deps; keep outputs deterministic, no Minecraft/JDK imports, and tests under `tools/lava_textures/tests/`.
- Use `DeferredRegister` wired to the mod event bus; keep client-only imports in `Dist.CLIENT` classes.
- IDs lowercase `snake_case` under namespace `lavainfused`; translation keys `block.lavainfused.<id>`,
  `item.lavainfused.<id>`, `entity.lavainfused.<id>`, `itemGroup.lavainfused.<id>`.
- Prefer datagen providers over hand-edited JSON. No MDK example code or placeholder identifiers.
- Keep mixins minimal and documented; `overwrites.requireAnnotations` is enabled.
- Commit subjects follow Conventional Commits (`feat:`, `fix:`, `docs:`, `chore:`, `ci:`, ...); scopes welcome;
  `!` or `BREAKING CHANGE:` for breaking changes. Newest conventional subject becomes the PR title.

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
- **Do not push to `main`:** ruleset `protect-main` requires a PR and green `build`, `gametest`, `docs` checks;
  `GITHUB_TOKEN` cannot bypass rulesets. Push a feature branch instead; the Branch Pipeline merges it.
- **GITHUB_TOKEN triggers:** pushes/merges/tags/releases made with `GITHUB_TOKEN` do not trigger `push`/`release`
  workflows; pipelines chain via `workflow_dispatch` (`gh workflow run`). PRs created by `GITHUB_TOKEN` would create
  `action_required` runs on `pull_request` events — that's why branch/main workflows have no `pull_request` trigger.
- **Action pinning:** every `uses:` in `.github/workflows/*.yml` is pinned to a full 40-char commit SHA with a
  trailing `# vX.Y.Z` comment (including `gradle/actions/setup-gradle` and `headlesshq/mc-runtime-test`); never use
  floating tags (`@v6`, `@main`). Dependabot updates the pins. Verify new pins against upstream with
  `git ls-remote https://github.com/<owner>/<repo>.git 'refs/tags/<tag>^{}'`.
- **Release PR checks:** `workflow_dispatch` check runs do not appear in a PR's required-check rollup (push-triggered
  runs do), so the release job posts `build`/`gametest`/`docs` commit statuses on the release head SHA only after the
  dispatched Branch Pipeline run succeeds. The ruleset's required checks must stay unpinned (no `integration_id`).
  Keep `require_extra_approval_for_unattributed_changes` false, or GITHUB_TOKEN-authored release PRs block forever.
- **Release automation:** `mod_version` and `CHANGELOG.md` dated sections are updated only by `release.py` on `main`;
  never edit them by hand. Release planning excludes commits reachable from the latest `v*` tag and ignores
  `chore(release)` commits. Release creation skips if the tag's release already exists.
- **MkDocs:** always run from repo root (snippets `base_path: ["."]`, relative paths for wrappers); `docs/README.md`
  is excluded from the site (`exclude_docs`), so don't link to it from site pages — use the GitHub URL. Warnings fail
  `--strict`; `NO_MKDOCS_2_WARNING=1` silences the Material v2 support-window banner. `site/` is gitignored.
- **Texture generator deps/tests:** install with `python -m pip install -r requirements-textures.txt` (Python 3.14;
  `numpy==2.5.5`, `Pillow==13.0.0`). Use `python tools/run_texture_tests.py` (38 tests + zero-test guard); plain
  `python -m unittest discover` exits 0 when it finds zero tests. CI runs the runner in the `textures` job of both
  pipelines with pinned `requirements-textures.txt` and Python 3.14. Dependabot's pip group `python` covers both
  `requirements-docs.txt` and `requirements-textures.txt`; keep them separate and exactly pinned.
- **Animated texture format (MC 26.1.2):** sidecar must be `<name>.png.mcmeta` (not `.mcmeta`) with a nested
  `"animation"` object: `frames` (valid cell indices), frame `width`/`height` (one frame, not the strip; emit both,
  required for non-square), `frametime` (ticks, >=1), `interpolate` (bool). The strip PNG is `width × height×frames`,
  frames top to bottom. `.mcmeta` has no seed/phase/mask/UV fields: all instances of one sprite share one loop and phase,
  tiling must be baked into frames. `frametime: 1` makes interpolation invisible; non-power-of-two block frames drop
  mip levels; animated items use the shared loader (no vanilla item examples) and GUI item stacks re-render dynamically.
  Source-verified against `AnimationMetadataSection`/`SpriteContents`; in-game visual results are "not verified
  headlessly".
- **Texture generator semantics:** block base art must already tile — the tool makes only the vein layer toroidally
  tileable (periodic noise, toroidal Voronoi/warp, integer pulse wave vectors, periodic time). Items use only pixels with
  base alpha > 0; alpha is unchanged and alpha==0 pixels are restored byte-for-byte; fully transparent inputs are
  rejected. Seeds derive from master seed + key + variant (batch key = relative POSIX path; single key = input path
  string); items pick the best of `item_seed_attempts` candidate seeds and record `seed`/`seed_attempt`/`probe` in the
  manifest. `--variants N` emits `_v1.._vN`; batch mirrors relative directories, requires input/output dirs to differ,
  skips a nested output dir, and writes `lava_textures_manifest.json` by default.
- **`textures` CI gate:** `textures` is not a ruleset-required context; ruleset checks remain `build`, `gametest`,
  `docs`. The release job posts only those three statuses after watching the dispatched Branch Pipeline run (which
  includes `textures`). Don't add `textures` to the ruleset without also extending the release status loop; do not gate
  `deploy-docs` on `textures` (docs deploy stays based on `docs` success).
- `.gradle/`, `build/`, `run/`, `bin/`, `.eclipse/`, `.vscode/`, `site/`, `__pycache__/`, `.venv/`, `src/generated/**/.cache/`
  are gitignored/generated. `gradlew clean` leaves `bin/` and `.eclipse/` behind; delete them manually if stale.

## Workflow

- Before work: read `docs/README.md`, `docs/architecture.md`, and the relevant page (`docs/content.md`,
  `docs/texture-generation.md`, `docs/testing.md`, `docs/development.md`); follow the adding-content checklist in
  `docs/development.md`.
- Implement in small changes on a branch. In the same change: update `docs/` (per matrix), `mkdocs.yml` nav for new
  pages, and `CLAUDE.md` if any rule/command/structure/gotcha changed. `CHANGELOG.md` is auto-generated from commits.
- Verify headlessly (`./gradlew --console=plain build` and `runGameTestServer`, plus
  `python tools/run_texture_tests.py` for texture tooling changes and
  `NO_MKDOCS_2_WARNING=1 python -m mkdocs build --strict` for docs); record real results.
- Commit with a Conventional Commit (`feat:`/`fix:`/`docs:`/...) and push the branch; watch the Branch Pipeline and
  Main Pipeline with `gh run list`/`gh run watch`. Do not open/merge PRs or push `main` directly.
- Release: automatic on merge to `main` — the Main Pipeline bumps `mod_version`, updates `CHANGELOG.md` via a release
  PR, tags `vX.Y.Z`, attaches the built jar to a GitHub Release, and deploys the docs site.

## License & AI Disclosure

- Project code/assets/docs: MIT (`LICENSE`, Copyright (c) 2026 skylark193); `mod_license=MIT` in `gradle.properties`.
- Keep `TEMPLATE_LICENSE.txt` unchanged (NeoForged MDK MIT notice) and keep it referenced from README/docs.
  `LICENSE`, `TEMPLATE_LICENSE.txt`, and `AI_DISCLOSURE.md` are bundled at the root of the mod jar.
- AI-assisted development is disclosed in `AI_DISCLOSURE.md` (Claude Code/Anthropic assistance, human review,
  MIT terms, no warranty); mods.toml `credits` points to it. Update its date if tooling/process materially changes.
