# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

**Lava-Infused** is a NeoForge mod for Minecraft **26.1.2**, currently at a clean initial template stage with no gameplay content yet.

| Property | Value |
|----------|-------|
| Mod ID | `lavainfused` |
| Mod name | Lava-Infused |
| Package | `com.skylark193.lavainfused` |
| Minecraft | 26.1.2 |
| NeoForge | 26.1.2.130 |
| Java | 25 |
| Gradle | 9.9.4 (wrapper) |
| ModDevGradle | 2.0.152 |
| License | MIT (`LICENSE`; template attribution in `TEMPLATE_LICENSE.txt`) |
| Repository | https://github.com/skylark193/lava-infused |
| Docs site | https://skylark193.github.io/lava-infused/ |

The repo is a public GitHub repository using trunk-based development with fully automated CI, semantic versioning/releases, and MkDocs deployment.

## Commands

Always use the Gradle wrapper from the repository root.

| Task | Command |
|------|---------|
| Full build + JAR | `./gradlew build --no-daemon` |
| Compile only | `./gradlew compileJava --no-daemon` |
| Data generation | `./gradlew runData` |
| Headless game tests | `./gradlew runGameTestServer` |
| Docs build (strict) | `mkdocs build --strict --site-dir _site` |
| Docs preview | `mkdocs serve` (requires `pip install -r requirements-docs.txt`) |
| Local release dry-run | `python3 .github/scripts/prepare_release.py` (in a clean tree; it edits files) |

Output JAR: `build/libs/lavainfused-<version>.jar`.

**Do NOT run the Minecraft client** (`./gradlew runClient`) for testing or verification unless explicitly requested. Use headless builds and checks only (`build`, `compileJava`, `runGameTestServer`, `runData`, docs build). Automated checks and CI are headless.

## Repository Layout

- `src/main/java/com/skylark193/lavainfused/LavaInfused.java` — minimal `@Mod` entry point (`MODID`, `LOGGER`, two-parameter constructor `(IEventBus, ModContainer)`). Add `DeferredRegister` fields and event listeners here as features arrive.
- `src/main/resources/` — `assets/lavainfused/lang/en_us.json` (currently empty), `lavainfused.mixins.json` (empty mixin config, paired with the `[[mixins]]` block in the mods TOML).
- `src/main/templates/META-INF/neoforge.mods.toml` — mod metadata template; `${...}` placeholders are expanded by the `generateModMetadata` Gradle task from `gradle.properties`.
- `src/generated/resources/` — DataGen output (included in resources and committed).
- `gradle.properties` — Minecraft/NeoForge/mod versions and metadata (`mod_id`, `mod_name`, `mod_license`, `mod_version`, `mod_group_id`, `mod_authors`, `mod_repo_url`).
- `build.gradle` — NeoForge ModDevGradle setup (runs: client, server, gameTestServer, data; Java 25 toolchain).
- `docs/` + `mkdocs.yml` + `requirements-docs.txt` — MkDocs Material documentation site with light/dark mode, deployed to GitHub Pages.
- `.github/workflows/ci.yml` — CI build, PR validation/auto-merge, and automated release job.
- `.github/workflows/docs.yml` — docs build (PRs) and GitHub Pages deployment (main).
- `.github/scripts/prepare_release.py` — semantic version computation from Conventional Commits; updates `gradle.properties` and `CHANGELOG.md`.
- `.github/scripts/publish_release.sh` — racesafe publish loop: refreshes `origin/main`, builds the JAR, pushes the version commit and tag atomically, creates the GitHub Release, and dispatches docs deployment.
- `README.md`, `CHANGELOG.md`, `LICENSE`, `AI_DISCLOSURE.md`, `TEMPLATE_LICENSE.txt`.

## NeoForge 26.1.2 Notes

- `ResourceLocation` no longer exists in 26.1.2; use `net.minecraft.resources.Identifier` (e.g., `Identifier.parse(...)`, `Identifier.fromNamespaceAndPath(...)`).
- Use `DeferredRegister` (`net.neoforged.neoforge.registries`) registered on the mod event bus.
- Prefer `DataComponentType` over raw NBT for item data (1.20.5+).
- Prefer DataGen providers over hand-written JSON; output goes to `src/generated/resources`.
- Keep client-only code in client-only classes (`@Mod(value = MODID, dist = Dist.CLIENT)` or `@EventBusSubscriber(value = Dist.CLIENT)`). Avoid `@OnlyIn` (NeoForge logs an error-level warning when it is used on 26.1.2).
- Mixin compatibility level is `JAVA_25`; the empty config is valid and the `mixin` package can be created when the first mixin is added.
- `minecraft_version`, `neo_version`, and `mod_*` values in `gradle.properties` feed the expanded `neoforge.mods.toml`; keep `mod_id` and `LavaInfused.MODID` identical (`lavainfused`).
- Available tooling: MCP servers `neoforge-devdoc`, `minecraft-dev`, `mcmodding`, and custom agents `neoforge-architect` (API verification), `neoforge-builder` (compile loops), and `datagen-specialist` (DataGen).

## Git, Branches, and Commits

**Trunk-based development:** `main` is the only long-lived branch and must always be buildable. Use short-lived branches for changes and delete them after merge.

- Branch format: `<type>/<kebab-case-summary>` where type is one of `feat`, `fix`, `docs`, `refactor`, `perf`, `test`, `build`, `ci`, `chore`, `revert` (e.g., `feat/lava-core-blocks`). Dependabot branches are exempt.
- PR titles and commits must follow [Conventional Commits](https://www.conventionalcommits.org/): `<type>(<optional scope>): <summary>` with an informative description of what the change contains.
- Every commit must have an informative message; add a body when the summary alone is not enough. Claude-authored commits end with `Co-Authored-By: Claude Code <noreply@anthropic.com>`.
- Workflow for changes:
  1. Branch from `main` using the naming convention.
  2. Commit with Conventional Commit messages.
  3. Open a PR with a Conventional Commit title (PR template in `.github/pull_request_template.md`).
  4. Add the `automerge` label to squash-merge automatically after `build` and `pr-meta` pass (a final `auto-merge` job merges the PR and explicitly dispatches main CI/release and docs workflows). Dependabot PRs follow the same path.
- CI enforces branch naming and PR title format. Merges performed with `GITHUB_TOKEN` do not emit `push` events to other workflows, so the auto-merge job dispatches `ci.yml` and `docs.yml` on `main` via `workflow_dispatch`; direct pushes by the maintainer (or `gh pr merge --squash` using the authenticated user token) trigger the normal `push` workflows.

## Versioning, Releases, and Docs Automation

- Versioning is **Semantic Versioning** derived from Conventional Commits on `main`: breaking (`!` or `BREAKING CHANGE:`) → major, `feat` → minor, `fix`/`perf`/`revert` → patch; `docs`/`chore`/`ci`/`build`/`refactor`/`test`/`style` do not trigger a release by themselves.
- Do **not** manually bump `mod_version` or edit the generated sections of `CHANGELOG.md`. On a push to `main` (or dispatched main CI), the `release` job in `ci.yml`:
  1. Computes the next version (first run releases the declared `0.1.0`).
  2. Updates `gradle.properties` and inserts a dated section into `CHANGELOG.md`.
  3. Runs `publish_release.sh`, which refreshes `origin/main`, rebuilds the JAR, creates commit `chore(release): vX.Y.Z [skip ci]`, tags `vX.Y.Z`, pushes commit + tag atomically (retrying up to 3 times if `main` races), publishes a GitHub Release with the JAR and generated notes, and dispatches `docs.yml`.
- GitHub Pages is configured with `build_type=workflow`; `docs.yml` builds docs on PRs and deploys on `main` pushes and workflow dispatches.
- Docs deploy automatically to GitHub Pages on relevant pushes to `main` and via `workflow_dispatch`; PRs only build docs with `mkdocs build --strict`.
- Repository automation relies on repo settings: squash-only merges, auto-merge enabled, delete branch on merge, linear history, and protection against force pushes/deletions on `main`. Because the release job pushes a version commit directly to `main`, branch protection does not enforce a required status check; the `auto-merge` job gates automated PR merges on `build` and `pr-meta` succeeding in the same workflow run. If a release/manual change is needed, use `gh` CLI or update workflows accordingly; do not silently bypass automation.

## Documentation and Disclosure Requirements

- Update `docs/` for any user-facing change (installation, features, behavior, development steps). Preview with `mkdocs serve` and verify with `mkdocs build --strict`; never commit docs with strict warnings.
- Update `README.md` when public-facing setup/status changes.
- Keep `AI_DISCLOSURE.md` accurate if AI involvement changes; AI-assisted commits should carry the co-author trailer.
- License is MIT (`LICENSE`); keep `mod_license=MIT` in `gradle.properties` and `TEMPLATE_LICENSE.txt` for NeoForged MDK attribution.
- Never launch the Minecraft client for verification; rely on headless Gradle builds, `compileJava`, `runGameTestServer`, and docs builds.
