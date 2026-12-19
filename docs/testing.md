# Testing

Last updated: 2026-12-19

## Rule: headless testing only

All development and automated testing for Lava Infused must run **headlessly**:

- **Never** run `./gradlew runClient` (or the IDE-generated `Client` launch
  configuration) as a test or verification step.
- **Never** launch HeadlessMc in windowed mode (`headlessmc launch` without
  `--headless`).
- Use only the headless layers below: Gradle build, GameTestServer, headless
  datagen, the `--nogui` dedicated server, `headlessmc ... launch --headless`,
  and the CI workflows.
- Headless runs cannot verify rendering, textures, models, GUI layout, or any
  visual result. Never claim visual verification from a headless run — record
  "not verified headlessly" and add the non-visual checks that do apply (see
  [What headless testing cannot verify](#what-headless-testing-cannot-verify)).

## Environment

JDK 25 is required. On this machine the default `JAVA_HOME` is JDK 11 and the
`java` on `PATH` is JDK 16, which break Gradle 9.x. Set both before any
Gradle or HeadlessMc command:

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

The project path contains spaces — quote paths. The directory is a git
repository with remote `origin` (`https://github.com/skylark193/lava-infused.git`);
all changes reach `main` through the automated Branch Pipeline (see
[development.md](development.md)).

## Test layers

| Layer | Command | What it verifies | Notes |
|-------|---------|------------------|-------|
| 1. Build / compile | `./gradlew --console=plain build` | Compilation, metadata expansion, jar packaging | Matches CI `build` job; output `build/libs/lavainfused-<version>.jar` |
| 2. GameTests | `./gradlew --console=plain runGameTestServer` | In-game behavior on a headless dedicated GameTestServer | **Primary test gate**; `--tests lavainfused:*` scoped; report `run/gametest-report.xml`; log `run/logs/latest.log` |
| 3. Datagen | `./gradlew --console=plain runData` | Generates resources into `src/generated/resources` | Headless; review the output diff |
| 4. Dedicated server | `./gradlew --console=plain runServer` | Server boot / interactive commands (`/test run lavainfused:*`, `stop`) | `--nogui` already set; needs `run/eula.txt` (EULA consent only); blocks until stopped |
| 5. Headless client | `headlessmc -Dhmc.jline.enabled=false launch --headless <profile>` | Client-side boot / screen-tree smoke checks | Requires HeadlessMc setup below; no rendering; returns `Screen:` dumps, not pixels |
| 6. Unit tests | `./gradlew --console=plain test` | Pure JUnit tests | None configured yet (`src/test` absent) |
| 7. Texture generator tests | `python tools/run_texture_tests.py` | Animated lava-vein generator: seeds/variation, tile seams, loop continuity, item alpha masking, `.png.mcmeta`, batch manifests, CLI, errors (38 tests; zero-test guard) | Headless Python; install `requirements-textures.txt` first; does **not** verify in-game rendering/animation; see [texture-generation.md](texture-generation.md) |
| 8. Docs build | `NO_MKDOCS_2_WARNING=1 python -m mkdocs build --strict` | MkDocs Material site builds with zero warnings | Run from the repo root; required CI check `docs` |

CI runs layers 1, 2, 7, and 8 in `.github/workflows/branch.yml` (branches) and
`.github/workflows/main.yml` (`main`), and layer 5 in
`.github/workflows/runtime-test.yml`.

## GameTests (Minecraft 26.1.2)

GameTests in 26.1.2 are **data-driven**. There is no `@GameTest`,
`@GameTestHolder`, `@GameTestGenerator`, or `@PrefixGameTestTemplate`
annotation in the Minecraft/NeoForge jars.

### How a test is defined

1. **JSON definition** in
   `src/main/resources/data/lavainfused/test_instance/<id>.json`:

   ```json
   {
     "type": "minecraft:function",
     "environment": "minecraft:default",
     "function": "lavainfused:mod_loads",
     "structure": "minecraft:empty",
     "max_ticks": 100,
     "setup_ticks": 1,
     "required": true
   }
   ```

   - `type: minecraft:function` dispatches to `FunctionGameTestInstance`.
   - `environment`: reuse `minecraft:default` unless a custom environment is
     needed (`data/lavainfused/test_environment/<name>.json`).
   - `structure`: reuse `minecraft:empty` (build scenes with
     `helper.setBlock(...)`), or ship
     `data/lavainfused/structure/<name>.nbt` and reference
     `lavainfused:<name>`. Note the singular `structure` directory and `.nbt`.
   - `max_ticks` (required), `setup_ticks` (optional, default 0), `required`
     (optional, default true) plus other `TestData` keys (`rotation`,
     `manual_only`, `max_attempts`, `required_successes`, `sky_access`,
     `padding`).

2. **Function body** registered in `Registries.TEST_FUNCTION` via a
   `DeferredRegister`, wired to the mod event bus in `LavaInfused`:

   ```java
   public static final DeferredRegister<Consumer<GameTestHelper>> TEST_FUNCTIONS =
           DeferredRegister.create(Registries.TEST_FUNCTION, LavaInfused.MODID);

   public static final DeferredHolder<Consumer<GameTestHelper>, Consumer<GameTestHelper>> MY_TEST =
           TEST_FUNCTIONS.register("my_test", () -> helper -> {
               // assertions with helper.assertTrue(...), helper.assertBlockPresent(...), etc.
               helper.succeed();
           });
   ```

   The JSON and function IDs must match (`lavainfused:<fn>`).

   **Alternative:** register tests programmatically with a mod-bus
   `net.neoforged.neoforge.event.RegisterGameTestsEvent` listener
   (`registerEnvironment(...)`, `registerTest(...)`).

- `test_instance` and `test_environment` are datapack registries loaded on
  **every** world join. Invalid JSON or a missing `environment` id breaks
  normal world loading, not just tests. A missing `function` or structure only
  fails when the test runs. These JSON files ship inside release jars and are
  validated on every world load even though GameTests are disabled in
  production, so malformed test JSON can break released worlds — keep it valid
  in every change.
- GameTests are enabled automatically in every ModDevGradle dev run
  (`IS_RUNNING_IN_IDE` is patched to `!isProduction()`), and the
  `gameTestServer` run type sets `-Dneoforge.enableGameTest=true`. No
  `neoforge.mods.toml` change is needed. In production (released jars),
  GameTests are disabled.
- `neoforge.enabledGameTestNamespaces` is a no-op in NeoForge 26.1.2 and has
  been removed from `build.gradle`; the `--tests` filter is what scopes tests.

### Running GameTests

`build.gradle` configures the `gameTestServer` run with:

```
programArgument '--tests'
programArgument gameTestFilter      // default: "lavainfused:*"
programArgument '--report'
programArgument 'gametest-report.xml'
```

```sh
# All mod GameTests (headless; Gradle exits 0 on success, 1 on failure)
./gradlew --console=plain runGameTestServer

# Single test
./gradlew --console=plain runGameTestServer -PgametestTests=lavainfused:mod_loads
```

Behavior in 26.1.2:

- `--tests lavainfused:*` scopes the run to this mod's tests.
- **Zero tests without a filter exit 0** ("All 0 required tests passed :)"), so
  the `--tests` filter is the zero-test guard: a selector that matches nothing
  fails the run (the GameTestServer JVM calls `System.exit(-1)`, observed as a
  non-zero status — 255 on POSIX/Linux — and Gradle exits 1).
- Exit status: `./gradlew` exits 0 on success and 1 on any failure; the
  GameTestServer JVM itself exits with the number of failed required tests (a
  crash exits non-zero).
- Report: `run/gametest-report.xml` (deleted at the start of each run; it is
  only written once test execution begins). Log: `run/logs/latest.log`.
  Universe/world is recreated under `run/gametestserver`.
- **Never use Gradle `--args` on run tasks:** Gradle's `--args` replaces
  ModDevGradle's `@programArgsFile` argument and DevLaunch fails. Add
  `programArgument` entries in `build.gradle` instead.

### Baseline test

`lavainfused:mod_loads` (`ModGameTests.MOD_LOADS` +
`data/lavainfused/test_instance/mod_loads.json`) is the baseline smoke test: it
verifies the mod loads and the GameTest framework runs a function from it.

### Adding tests (TDD loop)

1. Write the GameTest JSON + function body (or register via
   `RegisterGameTestsEvent`) that fails first.
2. Run `./gradlew --console=plain runGameTestServer` and confirm the failure.
3. Implement the feature.
4. Re-run until green.
5. Update `docs/content.md` (entry, GameTest reference, counts), the matching
   `docs/` pages, `CLAUDE.md` if structure/conventions changed, and
   `mkdocs.yml` nav for any new page. Commit with a Conventional Commit; the
   release pipeline writes `CHANGELOG.md` and bumps `mod_version`.

Every new feature or bugfix must add at least one GameTest with a stable
`lavainfused:<id>`. Never merge with zero tests or with tests filtered out.

## Dedicated server

`./gradlew --console=plain runServer` starts the dedicated server with
`--nogui` (configured in `build.gradle`). It requires `run/eula.txt` with
`eula=true` — only accept the Minecraft EULA with the user's consent. The task
blocks until stopped and Gradle does not forward stdin to the server by default
(interactive `/test run lavainfused:*` / `stop` needs `standardInput = System.in`
on the `runServer` task and `--console=plain`). Prefer `runGameTestServer` for
automation.

## Datagen

`./gradlew --console=plain runData` runs the `data` run config (`clientData()`)
headlessly; output goes to `src/generated/resources` (which is a main-resource
`srcDir`). Review generated changes before committing. There are no datagen
providers yet.

## HeadlessMc (local headless client)

Installed locally: HeadlessMc `3.0.0-RC9` on `PATH` as `headlessmc` (Git Bash
resolves it to `C:/Users/jonma/AppData/Local/headlessmc/bin/headlessmc.exe`).
There is no `hmc` alias on `PATH`.

Current local state: one MSA account (`skylark193`), no versions, profiles, or
Java runtimes registered in HeadlessMc yet. `headlessmc launch --offline` is
**CI-only** — never use it for local verification or to bypass account
ownership. If the account token is stale, run `headlessmc account refresh
skylark193` (or `headlessmc login` and complete the device-code login in a
browser).

One-time setup (Git Bash, after building the mod jar):

```sh
export JAVA_HOME="C:/Program Files/Microsoft/jdk-25.0.5.103-hotspot"
cd "/c/Users/jonma/Documents/Visual Studio Code/lava-infused"

# Give HeadlessMc a Java 25 runtime (java list is empty). Either:
headlessmc -Dhmc.jline.enabled=false java install 25
# or point it at the installed JDK:
headlessmc -Dhmc.jline.enabled=false config set hmc.java.versions "C:/Program Files/Microsoft/jdk-25.0.5.103-hotspot"

headlessmc -Dhmc.jline.enabled=false account select skylark193

./gradlew --console=plain build
mkdir -p run/hmc/mods && cp build/libs/lavainfused-*.jar run/hmc/mods/

# Deterministic project-local game dir; omit the build number to use latest build (130).
headlessmc -Dhmc.jline.enabled=false profile add -n lavainfused-hmc \
  -d "C:/Users/jonma/Documents/Visual Studio Code/lava-infused/run/hmc" neoforge 26.1.2 130

# hmc-specifics is needed for stdin control / readiness checks (gui, click, text, quit).
headlessmc -Dhmc.jline.enabled=false config set hmc.launcher.auto-download-specifics true
# or: headlessmc mod add mod hmc-specifics lavainfused-hmc
```

Launch headlessly (blocking; streams the game log):

```sh
headlessmc -Dhmc.jline.enabled=false launch --headless lavainfused-hmc
```

`--headless` (alias `-lwjgl`) patches LWJGL so nothing renders. Add
`--jvm "-Djava.awt.headless=true"` if needed. Recommended `options.txt` lines in
the game directory: `pauseOnLostFocus:false`, `onboardAccessibility:false`,
`narrator:0`.

Automation recipe (Git Bash; scratch files stay in gitignored `run/`):

```sh
mkdir -p run/hmc-auto && cd run/hmc-auto
rm -f hmc.in hmc.log
mkfifo hmc.in
tail -f hmc.in | headlessmc -Dhmc.jline.enabled=false launch --headless lavainfused-hmc > hmc.log 2>&1 &
HMC_PID=$!
attempts=0
until grep -q "^Screen:" hmc.log; do
  if [ "$attempts" -ge 60 ] || ! kill -0 "$HMC_PID" 2>/dev/null; then
    echo "HeadlessMc did not become ready; see hmc.log" >&2
    tail -n 40 hmc.log >&2
    kill "$HMC_PID" 2>/dev/null
    exit 1
  fi
  echo "gui" > hmc.in
  attempts=$((attempts + 1))
  sleep 5
done
tail -n 40 hmc.log
echo "quit" > hmc.in
```

With hmc-specifics installed, lines sent to HeadlessMc's stdin are executed in
the running client: `gui` (dump screens/widgets/IDs), `click <id>`,
`text <id> "<text>"`, `/<command>`, `connect <address>`, `quit`, etc. These
verify widget trees and text, not pixels. On first use, confirm paths with
`headlessmc profile list` and command syntax with `headlessmc <command> --help`.

## CI workflows

All workflows run headless on `ubuntu-latest` with JDK 25 (Temurin) or Python
3.14 and use the workflow's `GITHUB_TOKEN` (no PAT or app secrets).

- `.github/workflows/branch.yml` — **Branch Pipeline** (`on: push` for all
  branches except `main`, plus `workflow_dispatch`; concurrency
  `branch-${{ github.ref }}` cancels superseded runs)
  - `build` (required check) — `./gradlew --console=plain build`, uploads
    `build/libs/lavainfused-*.jar`.
  - `gametest` (required check) — `./gradlew --console=plain runGameTestServer`
    (headless GameTestServer; fails on zero matching tests thanks to `--tests
    lavainfused:*`), uploads `run/gametest-report.xml`.
  - `docs` (required check) — installs `requirements-docs.txt`, runs
    `python -m mkdocs build --strict` with `NO_MKDOCS_2_WARNING=1`, uploads
    `site/`.
  - `textures` (pipeline gate, not a ruleset-required context) — installs
    `requirements-textures.txt` and runs `python tools/run_texture_tests.py`
    (fails if zero tests are discovered).
  - `publish` (push events only; skipped for `release/*` branches) — runs after
    `build`, `gametest`, `docs`, and `textures`. Fetches `origin/main`, skips if the branch has no diff,
    generates the PR title/body from commits with
    `.github/scripts/pr_metadata.py`, creates or updates a PR labelled
    `automated`, waits for `mergeStateStatus` to be mergeable (the required
    checks are already green from this run), squash-merges with
    `gh pr merge --squash`, deletes the merged remote branch via the Git refs
    API, then dispatches `main.yml` for the new `main` SHA
    (`gh workflow run main.yml --ref main -f sha=...`).
- `.github/workflows/main.yml` — **Main Pipeline** (`on: push` on `main` plus
  `workflow_dispatch` with optional `sha`; concurrency `main-pipeline`,
  `cancel-in-progress: false`)
  - `build`, `gametest`, `docs` (required check names) and `textures` (pipeline
    gate; the texture tests) — same checks as the branch pipeline, checked out
    at `inputs.sha || github.sha`.
  - `release` (needs build, gametest, docs, textures; `contents: write`,
    `pull-requests: write`, `actions: write`, `statuses: write`) — runs
    `.github/scripts/release.py plan`, prepares and merges the
    `release/vX.Y.Z` PR when a release is due. Because `GITHUB_TOKEN` pushes do
    not trigger `push` workflows, it dispatches `branch.yml` on the release
    branch, watches it with `gh run watch`, and then posts `build`, `gametest`,
    and `docs` commit statuses on the release head SHA (`workflow_dispatch`
    check runs are not included in the PR required-check rollup, and the
    ruleset's required checks are not pinned to an integration). It then
    squash-merges the PR, deletes the remote release branch via the Git refs
    API, builds `build/libs/lavainfused-X.Y.Z.jar` from the merged `main`, and
    creates the GitHub Release with the jar attached. Bootstrap case (no `v*`
    tag yet) publishes the current `mod_version` directly.
  - `deploy-docs` (needs docs, release; skipped unless `docs` passed on
    `refs/heads/main`; `pages: write`, `id-token: write`) — checks out latest
    `main`, rebuilds the site strictly, and deploys to GitHub Pages
    (`https://skylark193.github.io/lava-infused/`). Job concurrency group
    `pages` prevents overlapping deployments. It is not gated by `textures`
    (a texture failure skips `release` but does not block docs deployment when
    `docs` passes).
- `.github/workflows/runtime-test.yml` — **Runtime Test (Headless Client)**
  (`on: push`, `workflow_dispatch`; not a required check)
  - `runtime-test` — builds the mod, stages the jar into `run/mods/` (failing
    the step if no `lavainfused-*.jar` was copied), and runs
    `headlesshq/mc-runtime-test@5.1.0` with `mc: 26.1.2`, `modloader: neoforge`,
    `mc-runtime-test: neoforge`, `mc-runtime-test-version: 5.1.0`,
    `hmc-version: 3.0.0-RC9`, `java: 25`, `xvfb: false`, and
    `headlessmc-command: --jvm "-Djava.awt.headless=true
    -DMcRuntimeGameTest=false"`. With `xvfb: false` the action injects `-lwjgl`
    itself; do not pass `-lwjgl` again (HeadlessMc rejects the duplicate option).
    This is a headless client boot + world-load smoke test (production
    NeoForge GameTest discovery is unreliable, so GameTests stay in the
    `gametest` jobs).
  - Re-check the latest MC-Runtime-Test release before bumping the pinned tag.

Rules that keep the automation working:

- Only `build`, `gametest`, and `docs` are required checks in the
  `protect-main` ruleset; keep their job names/contexts unchanged. Their
  required contexts have no `integration_id` pin so the release job can post
  verified commit statuses after watching the dispatched Branch Pipeline run.
- The `textures` job runs in both pipelines and gates `publish`/`release` via
  `needs`, but is intentionally not a ruleset-required context; the release job
  still posts only the three required statuses.
- The ruleset keeps `require_extra_approval_for_unattributed_changes` disabled.
  GitHub defaults it to enabled, which blocks `GITHUB_TOKEN`-authored release
  PRs (their commits are unattributed) because GITHUB_TOKEN cannot approve.
- `GITHUB_TOKEN`-created pushes, merges, tags, and releases do not trigger
  `push`/`release` workflows, and `GITHUB_TOKEN` cannot bypass rulesets. The
  pipelines therefore chain with `workflow_dispatch` and merge with
  `gh pr merge --squash` after required checks pass — do not replace this with
  `--admin` or auto-merge.
- Do not add `pull_request` triggers to the branch/main pipelines: PRs created
  by `GITHUB_TOKEN` would create approval-required runs that conflict with the
  push runs.
- All workflow `uses:` references are pinned to full 40-character commit SHAs
  with trailing version comments (including third-party `gradle/actions/setup-gradle`
  and `headlesshq/mc-runtime-test`); Dependabot updates the pins. Do not
  reintroduce floating tags.
- CI jobs must remain headless (no GUI/xvfb window steps; `xvfb: false` with the
  action's `-lwjgl` patch for the client smoke test).

## What headless testing cannot verify

- Rendering, textures, item/block models, blockstates, particles, shaders,
  fonts, GUI visual layout/colors, animations, and anything requiring a GPU or
  framebuffer. `--headless` patches LWJGL to skip rendering, and MC-Runtime-Test
  uses `dummy-assets: true` by default; nothing inspects pixels.
- Client-only code (client classes, screens, renderers, client events/mixins,
  keybinds) never loads in `runGameTestServer` or `runServer`. Only a headless
  client launch (MC-Runtime-Test or local HeadlessMc) exercises it, and even
  then only widget trees/text via hmc-specifics `gui`/`click`/`text` — not
  pixels.
- Production (released-jar) GameTest discovery: `GameTestHooks.isGametestEnabled()`
  requires `!isProduction()`, so GameTests only run in dev/GameTestServer/dev
  harnesses.
- Generated animated textures: the texture generator tests check pixels, tile
  and loop continuity, item alpha preservation, sidecar JSON, and manifests,
  but not Minecraft atlas stitching, mipmaps, animation playback, GUI
  re-rendering, or perceived quality. Preview images in docs are generator
  output, not headless client verification. See
  [texture-generation.md](texture-generation.md).

For visual/GUI/asset work: state the limitation ("not verified headlessly"),
add the non-visual checks that do apply (build, datagen, JSON/resource
validation, GameTests, texture generator tests, optional headless client smoke
test), and record the caveat in docs/change notes.

## Troubleshooting

- **"Gradle requires JVM 17 or later ... configured to use JVM 11"** → set
  `JAVA_HOME` (and `PATH`) to JDK 25 as shown above.
- **Paths with spaces** → quote them.
- **Gradle daemon/cache oddities** → `./gradlew --stop`, or
  `--no-configuration-cache`; first run downloads Minecraft/NeoForge.
- **`runGameTestServer` fails with a non-zero exit / "found no tests"** → the
  `--tests` filter matched no tests (the JVM calls `System.exit(-1)`, observed
  as 255 on POSIX/Linux); check the test instance ID/namespace
  (`lavainfused:*`).
- **`runServer` exits asking for EULA** → create `run/eula.txt` only after the
  user agrees to the Minecraft EULA.
- **Out of memory in Gradle** → raise `org.gradle.jvmargs` in
  `gradle.properties` (template default is `-Xmx1G`).
- **HeadlessMc "Not logged in"** → `headlessmc account refresh skylark193`
  (or `headlessmc login`, which requires the human to complete the browser
  device-code step).
- **Texture generator tests fail to import `numpy`/`PIL`** → run
  `python -m pip install -r requirements-textures.txt` with Python 3.14.

## Evidence rule

Before claiming a change is complete, run `./gradlew --console=plain build`
and `./gradlew --console=plain runGameTestServer`, plus
`python tools/run_texture_tests.py` when the texture generator changes and
`NO_MKDOCS_2_WARNING=1 python -m mkdocs build --strict` when documentation
changes; report the actual results (pass/fail counts, errors). Never claim a
headless run verified visual output, including the in-game appearance or
animation of generated textures.
