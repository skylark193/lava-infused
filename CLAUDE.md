# CLAUDE.md

This file is the operating guide for AI coding agents (Claude Code) working in
this repository. Read it before making any change. User instructions in the
current conversation take precedence over this file; when in doubt, follow
trunk-based discipline and the mandatory routing rules below.

## Project overview

| Property | Value |
| --- | --- |
| Mod name | Lava-Infused |
| Mod ID | `lavainfused` |
| Java package | `com.skylark193.lavainfused` |
| Minecraft | 26.1.2 |
| NeoForge | 26.1.2.130 |
| Java | 25 |
| Gradle / plugin | 9.2.1 wrapper, ModDevGradle 2.0.151 |
| License | MIT (`LICENSE`) |
| Repository | <https://github.com/skylark193/lava-infused> |
| Docs site | <https://skylark193.github.io/lava-infused/> |
| Default branch | `main` (protected, trunk-based development) |

**Current state:** first gameplay milestone, extended with furnaces. Four
Lava-Infused blocks (stone, cobblestone, deepslate, cobbled deepslate) are
registered with animated textures, a creative tab, light level 4,
pickaxe/stone-tool tags, silk-touch-aware loot, and smelting recipes. Overworld
ore features generate Lava-Infused Stone and Deepslate in chunk generation, and
an opt-in config gates one-time retroactive generation in existing chunks.

Four tiered Lava-Infused furnaces (base 150%, iron 175%, gold 200%, diamond
225% default speed) extend `AbstractFurnaceBlock`/`AbstractFurnaceBlockEntity`
with a configurable, units-based cooking loop, a live GUI info fly-out panel, a
furnace menu with live container data, and optional JEI (per-tier fuel
categories) and Jade (live status overlay) integrations. Both compat mods are
client-side optional dependencies. Datagen output lives in
`src/generated/resources/`, and the reusable texture generator lives in
`tools/lava_vein_textures.py`.

## Mandatory: Subagent Delegation & Routing

These rules are **mandatory** for every Claude Code session and all future
development in this repository. They exist to keep the main session's context
lean and to route work to the right model. Do not work around them.

1. **PNG textures → `texture-inspector` (uses `cc-vision`).**
   Always delegate `.png` texture visual inspections (seams, contrast, palette,
   tiling, transparency) to the `texture-inspector` subagent. Never attempt to
   visually inspect PNG files directly in the main session.
2. **Builds, tests, and noisy CLI output → `build-runner` (uses `cc-subagent`).**
   Always delegate Gradle builds, test runs, and noisy command-line log
   parsing to the `build-runner` subagent. Only the concise result or the
   exact `Caused by:` block and failing file/line numbers should be returned to
   the main session to keep context lean.
3. **Repeated failures or complex architecture → `crash-architect` (uses `cc-architect`).**
   If a NeoForge crash log or build error fails to resolve after 2 attempts —
   or before implementing complex multi-file architecture (registries,
   capabilities, data sync, GUIs) — stop and delegate read-only root-cause
   diagnosis and planning to the `crash-architect` subagent. The main session
   implements the returned fix plan.
4. **Documentation updates → `docs-maintainer` (uses `cc-subagent`).**
   Delegate all MkDocs documentation (`docs/`, `mkdocs.yml`), `README.md`, and
   `CHANGELOG.md` updates to the `docs-maintainer` subagent so documentation
   edits stay out of the main Java coding session. `CHANGELOG.md` is generated
   by semantic-release, so do not hand-edit it in feature work; delegate any
   documented release-recovery changelog update.
5. **Trunk-based Git and release operations → `git-release-manager` (uses `cc-subagent`).**
   Delegate trunk-based Git operations, informative commit creation, SemVer
   tagging, pull request management, and GitHub CLI CI/release status checks to
   the `git-release-manager` subagent. Automated tagging and releases remain
   owned by semantic-release; delegate manual recovery tagging only as allowed
   by the release recovery rules below.
6. **Data generation → `datagen-specialist` (uses `cc-workhorse`).**
   Delegate NeoForge DataGen providers and generated JSON asset work
   (blockstates, models, recipes, loot tables, tags, lang files) to the
   `datagen-specialist` subagent to isolate boilerplate data work from core mod
   logic.
7. **Milestone and pre-release audits → `code-reviewer` (uses `cc-architect`).**
   Delegate read-only milestone and pre-release audits (side-safety, registry
   integrity, JEI/Jade compatibility, and regression checks) to the
   `code-reviewer` subagent before cutting a release JAR. Only invoke it at
   milestone boundaries to conserve `cc-architect` usage.

### Agent roster

Subagent definitions live in `.claude/agents/*.md`. The `model` field uses the
local gateway aliases (`cc-vision`, `cc-subagent`, `cc-workhorse`,
`cc-architect`).

| Subagent | Model | Permissions | Use for |
| --- | --- | --- | --- |
| `texture-inspector` | `cc-vision` | Read, Glob | Visual inspection of generated/modified PNG textures; returns a critique and concrete fixes |
| `build-runner` | `cc-subagent` | Bash, Read, Grep, Glob | Gradle builds/tests and noisy CLI runs; returns only success summary or exact failure details |
| `crash-architect` | `cc-architect` | Read, Grep, Glob | Read-only root-cause diagnosis after 2 failed attempts and planning complex multi-file architecture |
| `code-reviewer` | `cc-architect` | Read, Grep, Glob | Read-only milestone/pre-release audit (side-safety, registry integrity, JEI/Jade compatibility, regressions) |
| `docs-maintainer` | `cc-subagent` | Read, Write, Edit, Glob | Keeping MkDocs pages (`docs/`, `mkdocs.yml`), README, and changelog in sync with code changes |
| `datagen-specialist` | `cc-workhorse` | Read, Write, Edit, Glob, Grep | NeoForge DataGen providers and generated JSON assets (blockstates, models, recipes, loot tables, tags, lang) |
| `git-release-manager` | `cc-subagent` | Bash, Read, Glob | Trunk-based Git operations, Conventional Commits, SemVer tags/releases, PRs, release/CI status checks |

### Applying the routing rules

- Use the `Agent` tool with `subagent_type` set to the agent name.
- The custom agent registry is loaded when a Claude Code session starts. If
  `Agent` reports that an agent type is unavailable, stop and tell the user
  the session must be restarted to load `.claude/agents/` — do not silently
  inspect PNGs or run Gradle in the main session instead. (In a session that
  cannot be restarted, `general-purpose` with `model: haiku` maps to
  `cc-subagent`, the inherited session model stands in for `cc-workhorse`, and
  `model: opus` maps to `cc-architect`; never emulate `texture-inspector` in
  the main session.)
- Delegate first, summarize second: pass the subagent the exact command or
  files plus the output format you need, and keep only the returned summary
  in the main session.
- `crash-architect` and `code-reviewer` are read-only. The main session
  implements their plans.
- Never delegate secret handling or repository-administration actions to a
  subagent.

## Codebase analysis and map

```text
.
├── .claude/agents/             # Project subagent definitions (7 agents)
├── .githooks/
│   ├── commit-msg              # Conventional Commit + body validation
│   └── pre-commit              # Blocks direct main commits and secret files
├── .github/
│   ├── workflows/              # ci, pr-lint, codeql, scorecard, auto-merge, release, docs, labeler
│   ├── dependabot.yml          # Weekly updates: actions, gradle, pip, npm
│   ├── ISSUE_TEMPLATE/         # Bug report and feature request forms
│   └── pull_request_template.md
├── docs/                       # MkDocs Material pages (dark mode)
├── scripts/
│   ├── configure-github.sh     # Idempotent repo settings, rulesets, policy, labels, deploy key
│   ├── set-version.mjs         # Writes mod_version into gradle.properties
│   ├── build-release.sh        # Clean build, verifies JARs, writes SHA256SUMS.txt
│   ├── upload-release-assets.sh# gh release upload for JARs + checksums
│   └── lint-commits.sh         # Validates every commit in a range
├── vendor/
│   └── semantic-release-npm-stub/  # Local no-op replacing unused @semantic-release/npm
├── tools/
│   ├── lava_vein_textures.py   # Stdlib PNG generator for animated lava-vein textures
│   └── textures/base/          # Procedural bases: blocks + furnace_{base,iron,gold,diamond}_* faces
├── src/main/java/com/skylark193/lavainfused/
│   ├── LavaInfused.java        # Common @Mod entry point (MODID, NAME, LOGGER)
│   ├── LavaInfusedClient.java  # Client-only @Mod entry point
│   ├── block/                  # ModBlocks (deferred registrations + properties), LavaFurnaceBlock
│   ├── block/entity/           # ModBlockEntities, LavaFurnaceBlockEntity (units-based cooking loop)
│   ├── item/ModItems.java      # Block item registrations
│   ├── inventory/              # ModMenus, LavaFurnaceMenu (furnace menu + live container data)
│   ├── creative/ModCreativeTabs.java  # Mod creative tab
│   ├── config/LavaInfusedConfig.java  # Common config (retroactive toggles + furnace speeds/fuel)
│   ├── furnace/                # LavaFurnaceTier, LavaFurnaceMath (registry-free pure logic)
│   ├── data/                   # Server-safe DataGenerators + tags, loot, recipes, lang
│   ├── compat/jade/            # Optional Jade integration (@WailaPlugin, client-side)
│   ├── client/data/            # Client-only model provider + GatherDataEvent.Client subscription
│   ├── client/event/           # ClientScreenEvents (menu screen registration)
│   ├── client/screen/          # LavaFurnaceScreen (vanilla furnace GUI + info fly-out panel)
│   ├── client/compat/jei/      # Optional JEI integration (@JeiPlugin, per-tier fuel categories)
│   └── world/                  # Worldgen keys/features, vein planner, retroactive SavedData
├── src/main/resources/
│   ├── lavainfused.mixins.json # Empty mixin config (package: ...mixin)
│   └── assets/lavainfused/textures/block/  # Generated animated block + furnace textures + .mcmeta
├── src/generated/resources/    # DataGen output (do not hand-edit)
├── src/main/templates/META-INF/neoforge.mods.toml  # Metadata template (+ optional jei/jade deps)
├── src/test/java/com/skylark193/lavainfused/
│   ├── ModInfoTest.java
│   ├── config/LavaInfusedConfigTest.java
│   ├── furnace/                # Pure-logic LavaFurnaceMath and LavaFurnaceTier tests
│   └── world/                  # Pure-logic vein planner and SavedData tests
├── build.gradle                # ModDevGradle build, JUnit 5, sources JAR, metadata expansion
├── gradle.properties           # Versions + mod metadata (mod_version is release-managed)
├── .releaserc.json             # semantic-release plugins
├── package.json / package-lock.json  # Release tooling only (private, not published)
├── mkdocs.yml / requirements-docs.txt # Documentation site
├── README.md, CONTRIBUTING.md, SECURITY.md, CODE_OF_CONDUCT.md
├── AI_DISCLOSURE.md, LICENSE, NOTICE, TEMPLATE_LICENSE.txt, CHANGELOG.md
```

Key facts:

- `build.gradle` sets version/group from `gradle.properties`, enables Java 25
  toolchain, adds `mavenCentral()` for JUnit, uses `withSourcesJar()`, and
  registers `generateModMetadata` to expand `${...}` placeholders in
  `src/main/templates` into `build/generated/sources/modMetadata`.
- `generateModMetadata` placeholders: `minecraft_version`,
  `minecraft_version_range`, `neo_version`, `mod_id`, `mod_name`,
  `mod_license`, `mod_version`. Do not put literal `${...}` text in comments
  inside the metadata template — Groovy template expansion will try to
  evaluate it.
- `neoForge.runs` defines `client`, `server`, `gameTestServer`, and `data`
  (`runClient`, `runServer`, `runGameTestServer`, `runData`).
- `lavainfused.mixins.json` is empty; mixins (when needed) go in
  `com.skylark193.lavainfused.mixin` and must be listed there.
- Blocks, block entities, items, menus, the creative tab, config, worldgen
  features, retroactive generation, furnaces, and DataGen providers live in
  dedicated packages (`block/`, `block/entity/`, `item/`, `inventory/`,
  `creative/`, `config/`, `data/`, `furnace/`, `client/data/`, `client/screen/`,
  `world/`). Keep the `@Mod` constructors thin.
- `furnace/LavaFurnaceTier` and `furnace/LavaFurnaceMath` must stay free of
  Minecraft registry/bootstrap classes so `./gradlew test` covers the furnace
  mechanics without FML. Keep new pure furnace math there rather than in the
  block entity.
- Furnace mechanics in one line: 100 units per vanilla tick, `speed%` units
  consumed and applied per active tick; fuel is only charged when a valid recipe
  exists and the output slot has room, so idle/blocked furnaces pause without
  wasting stored fuel. Speed and fuel-adjustment config values are read live
  every tick (not cached at registration).
- Optional compat mods: `build.gradle` adds the BlameJared maven (JEI
  `mezz.jei:jei-26.1.2-neoforge:29.54.0.123`) and Modrinth maven (Jade
  `maven.modrinth:nvQzSEkH:26.1.12+neoforge`), each as `compileOnly` +
  `localRuntime` so they load in dev runs but never ship as dependencies.
  `neoforge.mods.toml` declares `jei` (`[29.0.0,)`) and `jade` (`[26.0.0,)`) as
  optional, CLIENT-side. Never promote these to `implementation`/required.
- `DataGenerators` registers listeners only for the concrete
  `GatherDataEvent.Client` and `GatherDataEvent.Server` subtypes;
  `ClientDataGenerators` is client-only and subscribed with `@EventBusSubscriber`.
- Unit tests run on a plain JUnit classpath that reuses main's Minecraft and
  NeoForge classpath (`sourceSets.test.*Classpath += sourceSets.main.*Classpath`
  in `build.gradle`) instead of ModDevGradle's `unitTest { enable() }` (see
  `build.gradle` for why). Tests must stay pure logic: do not touch Minecraft
  bootstrap/registries/FML classes in unit tests.
- `package.json` is release tooling only (private, never published).
  `@semantic-release/npm` is not used and is replaced by the local stub in
  `vendor/semantic-release-npm-stub/` so `npm ci` does not install the npm CLI
  with its vulnerable bundled dependencies. Do not add the npm plugin to
  `.releaserc.json` without removing the stub; keep `npm audit` clean.

## Commands

Route Gradle and noisy commands through `build-runner`.

| Task | Command |
| --- | --- |
| Full build + tests | `./gradlew build --console=plain` |
| Unit tests only | `./gradlew test --console=plain` |
| Development client | `./gradlew runClient` |
| Development server | `./gradlew runServer` |
| Data generation | `./gradlew runData` |
| Game tests | `./gradlew runGameTestServer` (no game tests exist yet; expected to fail) |
| Clean | `./gradlew clean` |
| Docs preview | `mkdocs serve` (after `pip install -r requirements-docs.txt`) |
| Docs strict build | `mkdocs build --strict` |
| Commit lint | `bash scripts/lint-commits.sh <base> HEAD` |
| Release dry run | `npm ci && npm run release:dry` |
| Release tooling audit | `npm ci && npm audit --audit-level=moderate` (or `npm run audit`) |
| CI status | `gh run list --branch main --limit 10` / `gh pr checks <pr>` |

Build outputs: `build/libs/lavainfused-<version>.jar` and
`build/libs/lavainfused-<version>-sources.jar`.

## Coding conventions

- Java 25, package root `com.skylark193.lavainfused`. Use `MODID`/`NAME`
  constants from `LavaInfused`; never hardcode the mod id in more than one
  place.
- **Side safety:** common code must never load client-only classes or APIs on
  a dedicated server. Put client-only code under a `client` package or in
  `LavaInfusedClient`.
- **Registration:** use `DeferredRegister` for blocks, items, block entities,
  entities, creative tabs, etc.; register deferred registers on the mod event
  bus in the common constructor. Keep the entry point thin.
- **Data generation:** add providers in a `data` package and register them in
  `GatherDataEvent`; output to `src/generated/resources/`. Never hand-edit
  generated files; regenerate with `./gradlew runData`.
- **Mixins:** only when events/capabilities/attachments cannot solve the
  problem. Keep them minimal and listed in `lavainfused.mixins.json`.
- **Resources:** namespace `lavainfused`. Every user-visible string needs a
  translation key; add it in `ModLanguageProvider`, which generates
  `src/generated/resources/assets/lavainfused/lang/en_us.json` (there is no
  hand-written lang file to edit).
- **Textures:** generate them with `python3 tools/lava_vein_textures.py build`
  (bases in `tools/textures/base/`, output to
  `src/main/resources/assets/lavainfused/textures/block/`); never hand-paint
  committed block textures. Inspect every new/changed PNG with
  `texture-inspector` before committing; fix reported issues (seams, contrast,
  palette, tiling, transparency).
- **Tests:** add JUnit 5 tests for pure logic (furnace mechanics live in
  `src/test/java/.../furnace/`); add GameTests for in-game behavior when
  appropriate. Run `./gradlew build` via `build-runner` before opening a PR.
- **No example/template leftovers:** do not reintroduce the MDK example block,
  item, creative tab, config, or "Example Mod" strings.
- **Formatting:** 4-space indentation, UTF-8, LF line endings, no trailing
  whitespace; keep imports explicit and remove unused imports.
- **Comments:** explain why, not what; no commented-out code or TODOs without
  an issue reference.

## Trunk-based Git workflow

`main` is the only long-lived branch and is always releasable. Direct commits
and pushes to `main` are blocked; every change goes through a short-lived
branch and a pull request.

### Branch naming

```text
<type>/<short-kebab-case-slug>[optional -issue-number]
```

Allowed types: `feat`, `fix`, `docs`, `style`, `refactor`, `perf`, `test`,
`build`, `ci`, `chore`, `revert`. Examples: `feat/lava-vein-blocks`,
`fix/server-crash-on-startup`, `docs/installation-troubleshooting`,
`chore/update-neoforge`.

Keep branches short-lived (aim for under two days of work); rebase or merge
latest `main` before marking a PR ready. Never force-push shared branches or
`main`.

### Commit messages

Every commit must follow Conventional Commits and include a body (enforced by
`.githooks/commit-msg` and CI):

```text
<type>(<optional-scope>)!: <imperative summary, ≤ 72 chars, no trailing period>

What changed and why it changed. Mention user-visible effects, affected
packages/files, and how the change was verified (build, tests, runClient,
docs build). Note any AI assistance when it is non-obvious.

Refs: #123
```

- Subject: lowercase type/scope, imperative mood, ≤ 72 characters, no ending
  period.
- Body: required, at least 20 characters, separated from the subject by a
  blank line; explain **what**, **why**, and **how verified**.
- Breaking changes: add `!` after type/scope and a `BREAKING CHANGE:` footer.
- Valid types and release effects: `feat` → minor; `fix`, `perf`, `revert` →
  patch; `!` / `BREAKING CHANGE:` → major; `docs`, `style`, `refactor`,
  `test`, `build`, `ci`, `chore` → no release.
- Do not use `fixup!`, `squash!`, or `amend!` prefixes; squash locally
  instead.
- The commit subject becomes user-facing release-note text for `feat`/`fix`,
  so write it for end users.

### Pull requests

- Open a PR from the `push`-ed branch to `main` with `gh pr create`.
- PR title must be a valid Conventional Commit subject (squash merges use the
  PR title). The PR body must summarize what changed, why, testing performed,
  linked issues (`Closes #N`), and any AI-assistance disclosure.
- Use the repository PR template (`.github/pull_request_template.md`).
- Required checks: `build`, `docs-build`, `lint`, `dependency-review` (and
  CodeQL when it runs). Do not merge while checks are red or pending.
- Trusted PRs are merged (squash) by `auto-merge.yml` once required checks
  pass: it arms auto-merge, merges when ready, polls for readiness, deletes
  the head branch, and dispatches `docs.yml` + `release.yml` with
  `workflow_dispatch` because `GITHUB_TOKEN` merges emit no `push` events.
  If auto-merge does not apply (e.g., untrusted fork), the maintainer
  reviews and merges.
- Delete the remote branch after a manual merge (`--delete-branch`); the
  auto-merge workflow deletes it automatically.

### Standard Claude Code Git sequence for a task

Delegate this sequence to `git-release-manager` (or follow it directly as the
maintainer):

```bash
git switch main
git pull --ff-only origin main
git switch -c feat/<slug>
# ... implement, verify via build-runner and docs-maintainer ...
bash scripts/lint-commits.sh origin/main HEAD   # after committing locally
git push -u origin feat/<slug>
gh pr create --base main --fill     # or with explicit title/body
gh pr checks <pr> --watch           # or delegate checks to git-release-manager
```

Never push directly to `main`; never rewrite history on `main`; never commit
secrets. Enable local hooks once with `git config core.hooksPath .githooks`.

## Releases and versioning

Versioning and releases are fully automated by semantic-release
(`.releaserc.json`, `release.yml`, `scripts/`). **Never** edit
`gradle.properties`'s `mod_version` or `CHANGELOG.md` in feature work, and
never create releases or tags by hand unless recovering from a documented
automation failure.

Release flow on push to `main`:

1. `@semantic-release/commit-analyzer` picks the SemVer bump from commits
   since the last tag.
2. `@semantic-release/changelog` updates `CHANGELOG.md`.
3. `@semantic-release/exec` runs `scripts/set-version.mjs <version>` and
   `scripts/build-release.sh <version>` (clean Gradle build, verifies JARs,
   writes `build/libs/SHA256SUMS.txt`).
4. `@semantic-release/git` commits `CHANGELOG.md` + `gradle.properties` as
   `chore(release): v<version> [skip ci]` and pushes the commit/tag over SSH
   using the `RELEASE_DEPLOY_KEY` deploy key (`DeployKey` bypass actor on the
   main and tag rulesets; GitHub rejects the Actions app as a bypass actor
   on personal-account repos).
5. `@semantic-release/github` creates the GitHub Release; then exec's
   `publishCmd` runs `scripts/upload-release-assets.sh <version>` using `gh`
   to attach the mod JAR, sources JAR, and `SHA256SUMS.txt`.
6. The workflow dispatches `docs.yml` when HEAD is tagged so the site shows
   the new changelog and version despite `[skip ci]`.

Rules:

- Use `feat`/`fix`/`perf`/`revert` or breaking markers when a change should
  trigger a release; use `chore(release)` only for the automated release
  commit.
- If a release fails, inspect the `Release` workflow log via
  `build-runner`/`gh run view --log-failed`, fix the root cause on a branch
  via PR, and re-run with `gh workflow run release.yml`. Do not hand-tag.
- Release artifacts must include a downloadable JAR on the GitHub Release.

## Documentation (MkDocs)

- Site config: `mkdocs.yml` (Material theme; dark mode preferred/automatic
  with toggle). Docs source: `docs/`. Dependencies:
  `requirements-docs.txt`.
- Keep docs in sync in the same PR whenever behavior, commands, config,
  architecture, or workflow changes. Update `README.md` and `docs/` pages;
  update `docs/project/architecture.md` when the code structure changes.
- Pages that mirror root files use `{% include "../FILE.md" %}` via
  `mkdocs-include-markdown-plugin`; do not duplicate their content manually.
- Validate with `mkdocs build --strict` (run in CI as `docs-build`).
- Deployment to GitHub Pages is automatic on push to `main` (`docs.yml`).
- Delegate documentation updates to `docs-maintainer` instead of editing them
  in the main Java coding session (see the release rules for `CHANGELOG.md`).

## Repository automation reference

| Workflow | Trigger | Purpose |
| --- | --- | --- |
| `ci.yml` | PR/push to `main`, manual | `build` (Gradle build + tests + release tooling `npm audit`), `docs-build` (`mkdocs build --strict`), `dependency-review` (PRs), Gradle wrapper validation |
| `pr-lint.yml` | PR events | `lint`: validates PR title and commit message range |
| `codeql.yml` | PR/push to `main`, weekly | CodeQL Java analysis |
| `scorecard.yml` | push to `main`, weekly | OpenSSF Scorecard |
| `auto-merge.yml` | PR events, workflow_run, manual | Arms auto-merge, squash-merges trusted PRs, deletes the head branch, and dispatches Docs/Release after `GITHUB_TOKEN` merges |
| `release.yml` | push to `main`, workflow_dispatch, manual (dry-run input) | semantic-release versioning, changelog, tag, release, JAR upload; pushes through the `RELEASE_DEPLOY_KEY` deploy key; dispatches Docs after a release |
| `docs.yml` | push to `main`, workflow_dispatch, manual | Build MkDocs and deploy to GitHub Pages |
| `labeler.yml` | `pull_request_target` events | Path-based labels from `.github/labeler.yml`; requires the repository Actions policy allowing `pull_request_target` for this workflow |

Repository configuration (managed via GitHub API, reproducible with
`scripts/configure-github.sh`): trunk `main`, squash-only merges, delete
branch on merge, auto-merge enabled, repo ruleset requiring PRs + required
checks + linear history, tag ruleset protecting `v*`, GitHub Pages from
Actions, private vulnerability reporting, Dependabot alerts/security updates,
topics, labels, issue templates, Actions default token read-only, and an
Actions policy allowing `pull_request_target` only for `labeler.yml` (GitHub
blocks it by default on public repositories). Bypass actors: repository admins
via pull requests only, and the release deploy key (`DeployKey`) for the
automated release commit/tag — GitHub rejects the GitHub Actions app as a
bypass actor on personal-account repositories. Write-only secret files and
temporary key material must never be committed.

## Security and safety

- Never commit `.env`, tokens, credentials, or private keys (pre-commit hook
  also blocks common patterns).
- Do not print or exfiltrate secrets; redact tokens in logs.
- Do not run destructive commands (`git reset --hard`, `git push --force`, mass
  deletions) without explicit user confirmation.
- Report vulnerabilities privately per `SECURITY.md`; never open public issues
  for them.
- Pin third-party GitHub Actions by commit SHA with a version comment; update
  via Dependabot PRs.
- Automated agents must not alter repository administration settings or
  security features without explicit user approval.

## Definition of done for a task

- [ ] Change implemented on a `<type>/<slug>` branch (not `main`).
- [ ] `./gradlew build` passed via `build-runner`; tests added/updated.
- [ ] Docs updated and `mkdocs build --strict` passed via `build-runner`.
- [ ] New/changed PNGs inspected by `texture-inspector`.
- [ ] Commit(s) follow Conventional Commits with informative bodies;
      `scripts/lint-commits.sh` passed.
- [ ] Branch pushed and PR opened with a Conventional Commit title, full
      description, and testing notes.
- [ ] Required checks green; auto-merge/merge completed.
- [ ] No example/template leftovers, secrets, or generated artifacts committed.
