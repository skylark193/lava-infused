# Development Guide

Last updated: 2026-12-19

## Prerequisites and setup

- **JDK 25** — required by the Minecraft 26.1.2 / NeoForge 26.1.2.130 toolchain.
  On this machine JDK 25 is at `C:/Program Files/Microsoft/jdk-25.0.5.103-hotspot`.
  The system `JAVA_HOME` is JDK 11 and `java` on `PATH` is JDK 16; both break
  Gradle 9.x, so set JDK 25 for every command:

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
- **Python 3.14** for the MkDocs documentation site and the texture generator:
  - docs: `python -m pip install -r requirements-docs.txt`
  - texture generator: `python -m pip install -r requirements-textures.txt`
- Optional: HeadlessMc 3.0.0-RC9 is installed on `PATH` as `headlessmc` for
  local headless client smoke tests (see [testing.md](testing.md)).
- Optional: GitHub CLI (`gh`, authenticated as `skylark193`) for inspecting
  workflow runs and releases.
- This directory is a **git repository** with remote
  `origin https://github.com/skylark193/lava-infused.git` (public) and default
  branch `main`. `main` is protected by the `protect-main` ruleset: all changes
  land through the automated Branch Pipeline (branch push → PR → squash-merge),
  never by pushing directly to `main`. See
  [CONTRIBUTING.md](https://github.com/skylark193/lava-infused/blob/main/CONTRIBUTING.md)
  for the full workflow.

## Common commands

All Gradle run tasks are headless (see [testing.md](testing.md)); `runClient`
is off-limits for verification.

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
| `python -m pip install -r requirements-docs.txt` | Install pinned MkDocs Material dependencies |
| `NO_MKDOCS_2_WARNING=1 python -m mkdocs build --strict` | Build the docs site into `site/`; any warning fails (run from repo root) |
| `python -m mkdocs serve` | Preview the docs site locally at `http://127.0.0.1:8000` (docs only, not the Minecraft client) |
| `python -m pip install -r requirements-textures.txt` | Install pinned texture generator dependencies (`numpy`, `Pillow`) |
| `python tools/run_texture_tests.py` | Run texture generator tests with a zero-test guard (headless; no Minecraft client) |
| `python tools/generate_textures.py --help` | Show texture generator CLI help (see [texture-generation.md](texture-generation.md)) |

Never pass Gradle `--args` to ModDevGradle run tasks — it replaces
ModDevGradle's `@programArgsFile` argument. Edit `programArgument` in
`build.gradle` instead.

## Repository layout

```
build.gradle          ModDevGradle plugin, run configs, metadata expansion, Java 25 toolchain
gradle.properties     Versions and mod identity (single source of toolchain versions; mod_version managed by releases)
settings.gradle       Plugin management + foojay toolchain resolver
gradlew(.bat)         Gradle 9.x wrapper (exact version in gradle/wrapper/gradle-wrapper.properties)
mkdocs.yml            MkDocs Material site configuration (nav, theme, strict validation)
requirements-docs.txt Pinned Python dependencies for the docs build
requirements-textures.txt Pinned Python dependencies for the texture generator
tools/generate_textures.py  Texture generator CLI launcher
tools/lava_textures/  Reusable animated lava-vein generator package + tests
src/main/java/com/skylark193/lavainfused/   Java sources
src/main/resources/   assets/, data/, lavainfused.mixins.json
src/main/templates/   META-INF/neoforge.mods.toml (placeholder template)
src/generated/resources/   Datagen output (gitignored cache inside)
docs/                 Living documentation + published site pages (see docs/README.md)
docs/assets/          Static documentation images (e.g., texture generator preview)
.github/workflows/    branch.yml (checks + auto PR/merge), main.yml (checks + release + Pages), runtime-test.yml
.github/scripts/      release.py (SemVer/changelog plan/apply), pr_metadata.py (PR title/body from commits)
.github/ISSUE_TEMPLATE/, pull_request_template.md, CODEOWNERS, dependabot.yml
site/                 Gitignored MkDocs build output (deployed by main.yml)
README.md, CONTRIBUTING.md, SECURITY.md, SUPPORT.md, CODE_OF_CONDUCT.md, CHANGELOG.md, AI_DISCLOSURE.md, LICENSE, TEMPLATE_LICENSE.txt
```

Ignored/generated (do not edit by hand): `.gradle/`, `build/`, `run/`, `bin/`,
`.eclipse/`, `.vscode/`, `site/`, `__pycache__/`, `.venv/`,
`src/generated/**/.cache/`. Note `gradlew clean` does not remove `bin/` or
`.eclipse/`; delete them manually if stale.

## Mod metadata and versioning

- `gradle.properties` is the single source of truth for:
  - `minecraft_version=26.1.2`, `minecraft_version_range=[26.1.2]`,
    `neo_version=26.1.2.130`
  - `mod_id=lavainfused` (must match `LavaInfused.MODID`, the
    `assets/lavainfused` and `data/lavainfused` namespaces, and
    `lavainfused.mixins.json` naming)
  - `mod_name=Lava Infused`
  - `mod_license=MIT` (must stay in sync with `LICENSE`)
  - `mod_version=<x.y.z>` (SemVer; **written by the release pipeline**)
  - `mod_group_id=com.skylark193.lavainfused` (package root)
- `mod_version` is bumped automatically on `main` by `.github/scripts/release.py`
  through an auto-merged `release/vX.Y.Z` pull request. Releases come from
  Conventional Commits since the latest `v*` tag (`feat` → minor,
  `fix`/`perf`/`revert` → patch, `!`/`BREAKING CHANGE` → major). Do not bump
  `mod_version`, edit `CHANGELOG.md` sections, or create tags/releases by hand.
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

## Version control and commits

- Work on a branch, never directly on `main` (the `protect-main` ruleset
  rejects direct pushes). Suggested prefixes: `feat/`, `fix/`, `docs/`,
  `chore/`, `ci/`, `refactor/`, `test/`, `perf/`, `build/`.
- Use Conventional Commits (`feat: ...`, `fix(block): ...`, `docs: ...`,
  `chore: ...`). Commit types drive the automated SemVer release and appear
  in the release notes; `!` or a `BREAKING CHANGE:` footer triggers a major
  bump.
- Pushing a branch triggers `.github/workflows/branch.yml`, which runs the
  required checks, creates/updates a pull request titled from the newest
  conventional subject, waits for the checks, squash-merges into `main`,
  deletes the branch, and dispatches `.github/workflows/main.yml` for the
  merge commit. Do not open or merge PRs manually during normal work.
- `release/*` branches are reserved for the release pipeline; the Branch
  Pipeline only runs checks for them (no auto-publish).
- Never commit generated/IDE output (`build/`, `run/`, `bin/`, `.eclipse/`,
  `.vscode/`, `site/`). `.gitattributes` normalizes text to LF in the
  repository and keeps Windows scripts CRLF.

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
9. Update `docs/content.md` (entry + counts + status), `docs/architecture.md` /
   `CLAUDE.md` if structure or conventions changed, and add new site pages to
   `mkdocs.yml` nav. Run `NO_MKDOCS_2_WARNING=1 python -m mkdocs build --strict`.
10. Commit with a Conventional Commit subject (`feat:`, `fix:`, ...). The
    release pipeline writes `CHANGELOG.md` and bumps `mod_version`; do not edit
    those by hand.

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

## Texture generation

`tools/lava_textures/` is a reusable Python package (CLI:
`tools/generate_textures.py`) that adds slow-flowing, seamless animated lava
veins to block and item base PNGs and writes animated vertical-strip PNGs plus
`.png.mcmeta` sidecars. Block distributions are toroidally tileable, item
outputs respect the occupied alpha silhouette (transparent pixels and alpha
are preserved exactly), layouts vary deterministically by master seed + input
key + variant, and batch runs mirror directories and write a manifest. The tool
is separate from Minecraft datagen; see [texture-generation.md](texture-generation.md)
for usage, options, output format, algorithm, and headless verification
caveats.

Before using the tool, install its pinned dependencies with
`python -m pip install -r requirements-textures.txt`. Run its tests with
`python tools/run_texture_tests.py` (a wrapper around
`python -m unittest discover -s tools/lava_textures/tests -v` that fails if
zero tests are discovered); CI runs the same command in the `textures` job and
reports 38 tests.

## Dependencies

Declare additional repositories in the `repositories { }` block of
`build.gradle` and dependencies in `dependencies { }`. Use `localRuntime` (not
`runtimeOnly`) for optional runtime-only test dependencies — the template's
`configurations` block extends `localRuntime` onto `runtimeClasspath`. Document
new dependencies in `CLAUDE.md` and `docs/architecture.md` and record versions
in `gradle.properties`.

Dependabot (`.github/dependabot.yml`) checks GitHub Actions, Gradle, and pip
(`requirements-docs.txt` and `requirements-textures.txt`) weekly and groups
updates. Its branches go through the same Branch Pipeline and merge
automatically when checks pass. Every `uses:` in the workflows is pinned to a
full 40-character commit SHA with a trailing `# vX.Y.Z` comment (e.g.
`gradle/actions/setup-gradle@e8fca55a... # v6.5.0`); Dependabot updates these
pins. Never use floating action tags (`@v6`, `@main`) — resolve the release tag
commit with
`git ls-remote https://github.com/<owner>/<repo>.git 'refs/tags/<tag>^{}'`
and add the pin. Python pins live in `requirements-docs.txt` and
`requirements-textures.txt`; do not install unpinned versions in CI.

## GitHub automation and the release pipeline

### Workflows

| Workflow | Triggers | Jobs |
|----------|----------|------|
| `.github/workflows/branch.yml` (`Branch Pipeline`) | `push` to any branch except `main`; `workflow_dispatch` | `build`, `gametest`, `docs` (required check names), `textures` (pipeline gate), `publish` (push only, skipped for `release/*`; needs all four checks) |
| `.github/workflows/main.yml` (`Main Pipeline`) | `push` to `main`; `workflow_dispatch` with optional `sha` | `build`, `gametest`, `docs` (required check names), `textures` (pipeline gate), `release` (needs all four checks), `deploy-docs` |
| `.github/workflows/runtime-test.yml` (`Runtime Test (Headless Client)`) | `push`; `workflow_dispatch` | `runtime-test` (non-blocking MC-Runtime-Test smoke test) |

Because GitHub does not let `GITHUB_TOKEN`-created pushes/merges/tags trigger
other `push` workflows, automation chains runs with `workflow_dispatch`
(`gh workflow run`) instead of relying on PATs or GitHub App secrets. The only
token used is `GITHUB_TOKEN` with job-level permissions.

### Main branch protection

GitHub ruleset `protect-main` targets the default branch:

- blocks deletions and non-fast-forward pushes;
- requires linear history;
- requires a pull request with squash merges only (0 approving reviews — the
  automated pipeline is the sole approver; `require_extra_approval_for_unattributed_changes`
  is disabled so bot-authored release PRs are not blocked);
- requires status checks `build`, `gametest`, and `docs` (contexts without an
  `integration_id` pin). Push-triggered Branch Pipeline runs satisfy them via
  their Actions check runs. The `textures` job is not a ruleset required
  context, but it runs in both pipelines and gates `publish`/`release` through
  `needs`. For the release PR (which is pushed with `GITHUB_TOKEN` and checked
  by a `workflow_dispatch` run) GitHub does not include `workflow_dispatch`
  check runs in the PR's required-check rollup, so the release job posts
  `build`, `gametest`, and `docs` commit statuses on the release head SHA only
  after `gh run watch` confirms the dispatched run (including `textures`) succeeded.

`GITHUB_TOKEN` cannot bypass rulesets, which is why the pipeline satisfies
required checks and merges with `gh pr merge --squash` rather than pushing to
`main` or using admin overrides.

### Release pipeline (`main.yml` → `release` job)

1. **Plan** — `.github/scripts/release.py plan` reads `v*` git tags and
   Conventional Commits since the latest tag and writes release notes and a JSON
   plan:
   - `!` or `BREAKING CHANGE:` → major
   - `feat` → minor
   - `fix`, `perf`, `revert` → patch
   - other types → no release
   - no tag yet → bootstrap release of the current `mod_version`
   - bullet lines in squash/merge commit bodies are parsed so multi-commit PRs
     are fully accounted for; entries are deduplicated.
2. **Release PR** (non-bootstrap releases) — `release.py apply` sets
   `mod_version` in `gradle.properties` and inserts a dated
   `## [X.Y.Z] - YYYY-MM-DD` section into `CHANGELOG.md` (resetting
   `[Unreleased]` to `_No changes yet._`). The job pushes `release/vX.Y.Z`
   from `main`, opens `chore(release): vX.Y.Z` (label `release`), dispatches
   `branch.yml` on that branch (the `release` job itself needs `build`,
   `gametest`, `docs`, and `textures`), waits for the run to succeed with
   `gh run watch`, posts the required `build`/`gametest`/`docs` commit statuses
   on the release head SHA (with `statuses: write`), waits for the PR to become
   mergeable, squash-merges it, and deletes the remote release branch via the
   Git refs API.
3. **Build jar** — checks out the merged `main` and builds
   `build/libs/lavainfused-X.Y.Z.jar` (fails if the exact file is missing).
4. **Publish release** — `gh release create vX.Y.Z <jar> --target <merge-sha>
   --title "Lava Infused vX.Y.Z" --notes-file ... --latest`. If the release
   already exists it is skipped (idempotent).

### Docs deployment (`main.yml` → `deploy-docs` job)

- Runs after `docs` on `main` (also if `release` failed, as long as `docs`
  passed), with `pages: write` and `id-token: write`.
- Checks out the latest `main`, builds the site with
  `python -m mkdocs build --strict`, and deploys via
  `actions/configure-pages@v6`, `actions/upload-pages-artifact@v5`, and
  `actions/deploy-pages@v5` to the `github-pages` environment
  (`https://skylark193.github.io/lava-infused/`).
- Repository Pages is configured with `build_type: workflow`; the
  `github-pages` environment only allows deployments from `main`.

### Recovery notes

- A failed Branch Pipeline run can be re-run from the Actions tab, or by pushing
  another commit to the branch.
- To retry a failed release: fix the cause on a branch (or, once the fix is on
  `main`, dispatch the Main Pipeline for the current `main` SHA with
  `gh workflow run main.yml --ref main -f sha=<main-sha>`). Planning is based on
  tags, so an incomplete release is retried as-is (the release branch is
  force-pushed and the open release PR is updated) until the tag/release is
  created. If the release PR is already merged and only the tag/release is
  missing, run the Main Pipeline's remaining steps against that merge commit or
  create the tag/release from it manually as a recovery action.
- If a `release/vX.Y.Z` branch is stale, delete it; the pipeline force-pushes a
  fresh branch with the same name. Merged branch heads are deleted explicitly
  via `DELETE /repos/{owner}/{repo}/git/refs/heads/{branch}` after each
  automated merge (the pipeline does not rely on the repository's
  delete-branch-on-merge setting, which did not remove branches merged with
  `GITHUB_TOKEN`).
- Manual API/branch-rule edits are not part of regular development; prefer
  changing workflow files in a branch so the automation self-tests the change.

## Documentation maintenance (mandatory)

- Same-change rule: docs ship with the code they describe.
- Use the change-to-doc matrix in
  [docs/README.md](https://github.com/skylark193/lava-infused/blob/main/docs/README.md)
  (the in-repo `docs/README.md` is excluded from the published site).
- Update `CLAUDE.md` whenever structure, commands, conventions, testing, or
  gotchas change.
- Never leave "None yet" placeholders once content exists; never leave stale
  or contradictory docs.
- Update `AI_DISCLOSURE.md` (and its "Last updated" date) if the AI tooling or
  development process materially changes.
- **Docs site:** `mkdocs.yml` defines the site and `nav:` (MkDocs Material).
  New pages under `docs/` must be added to `nav:` or strict validation fails.
  `docs/changelog.md`, `docs/ai_disclosure.md`, and `docs/license.md` are
  snippet wrappers around the root `CHANGELOG.md`, `AI_DISCLOSURE.md`, and
  `LICENSE`; edit the root files. `docs/README.md` is excluded from the site.
  Run `NO_MKDOCS_2_WARNING=1 python -m mkdocs build --strict` from the repo
  root before finishing (the snippets extension resolves `base_path` from the
  current directory).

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
- **`git push` to `main` rejected** → main is protected by `protect-main`; push
  a feature branch and let the Branch Pipeline open/merge the PR.
- **Workflow push/PR didn't trigger on a merge** → expected: GitHub suppresses
  `push` workflows for `GITHUB_TOKEN` actions. The pipelines dispatch the next
  stage explicitly with `gh workflow run`.
- **MkDocs strict failure: link to `README.md` not found** →
  `docs/README.md` is excluded from the site; link to it with its GitHub URL
  (or a code span) instead.
- **MkDocs snippet not found** → run MkDocs from the repository root; snippets
  use `base_path: ["."]`.
- **Git reports LF→CRLF warnings** → `.gitattributes` normalizes text; verify
  with `git add --renormalize .` and commit only if content changed.
- **Texture generator fails with `ModuleNotFoundError` for `numpy` or `PIL`** →
  run `python -m pip install -r requirements-textures.txt` with Python 3.14.
- **Generated texture appears static or squashed in a client** → verify the
  sidecar is named `<texture>.png.mcmeta` and sits next to the strip PNG; the
  strip height must be `frame_height × frames`. The generator emits explicit
  `width`/`height` and a nested `animation` object. Remember automated tests
  check files/pixels only — in-game rendering is not verified headlessly.
- **Batch mode processes unexpected files** → only `.png` files under
  `--input-dir` are read; `--input-dir` and `--output-dir` must differ, and a
  nested output directory is skipped during discovery.

## License and AI notes

- Project code, assets, and docs: MIT — `LICENSE` (Copyright (c) 2026
  skylark193); `mod_license=MIT` in `gradle.properties`.
- `TEMPLATE_LICENSE.txt` must remain unchanged (NeoForged MDK MIT notice for
  template-derived files: `build.gradle`, `settings.gradle`, `gradle.properties`,
  `.gitignore`, wrapper files, `.gitattributes`, the `mods.toml` skeleton, and
  the workflow skeleton derived from the template).
- AI-assisted development is disclosed in `AI_DISCLOSURE.md`; commits may
  include `Co-Authored-By: Claude ...` trailers. `LICENSE`,
  `TEMPLATE_LICENSE.txt`, and `AI_DISCLOSURE.md` are bundled at the root of the
  mod jar.
