# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview & Metadata

Lava Infused is a NeoForge mod. The cleaned baseline registers a dedicated creative tab with a lazy vanilla lava-bucket icon; it does not yet register custom blocks, items, gameplay configuration, mixins, or data providers.

| Setting | Value |
| --- | --- |
| Mod ID | `lavainfused` |
| Display name | Lava Infused |
| Base package | `com.skylark193.lavainfused` |
| Minecraft | 26.1.2 |
| NeoForge | 26.1.2.130 |
| ModDevGradle plugin | 2.0.149 (`net.neoforged.moddev`) |
| Gradle wrapper | 9.2.1 |
| Java toolchain | 25 |
| Mappings | Official Mojang mappings (ModDevGradle default) |
| Initial SemVer | 1.0.0 |
| Repository | https://github.com/Skylark193/lava-infused |
| Documentation | https://Skylark193.github.io/lava-infused/ |

The repository and directory are named `lava-infused`; the sanitized mod ID and Java package use `lavainfused`. Never rename the package or namespace to contain hyphens.

## Repository Layout

```text
lava-infused/
├── .github/
│   ├── ISSUE_TEMPLATE/       # Bug/feature forms and contact links
│   ├── workflows/            # ci.yml, release.yml, docs.yml
│   └── PULL_REQUEST_TEMPLATE.md
├── .claude/                  # Ignored local task ledger
├── docs/                     # MkDocs user and development guides
│   ├── development/
│   ├── features/
│   ├── getting-started/
│   └── support/
├── gradle/wrapper/           # Gradle 9.2.1 wrapper
├── src/
│   ├── generated/resources/  # Reproducible DataGen output; commit when present
│   └── main/
│       ├── java/com/skylark193/lavainfused/LavaInfused.java
│       ├── resources/assets/lavainfused/lang/en_us.json
│       └── templates/META-INF/neoforge.mods.toml
├── build.gradle              # ModDevGradle, runs, sources JAR, metadata expansion
├── gradle.properties         # Exact versions, mod identity, SemVer
├── mkdocs.yml                # Material theme and documentation navigation
└── TEMPLATE_LICENSE.txt      # Retained NeoForged MDK third-party notice
```

`LavaInfused.java` is the common entry point and owns `CREATIVE_MODE_TABS` plus `LAVA_INFUSED_TAB`. Mod metadata is expanded from `gradle.properties` by `generateModMetadata`. There is no client entry point or `Config.java`; add either only with real functionality.

## Commands

Use JDK 25, not the host's older default Java. Run Gradle sequentially, never concurrently.

```bash
export JAVA_HOME=/path/to/jdk-25
export PATH="$JAVA_HOME/bin:$PATH"
export CI=true
unset DISPLAY

./gradlew runData --quiet --no-daemon
./gradlew clean build --quiet --no-daemon
./gradlew check --quiet --no-daemon
./gradlew test --tests <ClassName> --quiet --no-daemon
./gradlew --stop
```

On Windows, use `gradlew.bat` from PowerShell or `./gradlew` from Git Bash. `runClient` is reserved for the human maintainer and must not be launched by automation.

```bash
python -m venv .venv
.venv/bin/python -m pip install mkdocs-material       # Linux/macOS CI
.venv/bin/mkdocs build --strict --quiet               # Linux/macOS CI
.venv/Scripts/python -m pip install mkdocs-material   # Windows
.venv/Scripts/mkdocs build --strict --quiet           # Windows

gh repo view Skylark193/lava-infused
gh pr create --fill
gh pr checks <number>
gh run watch <run-id>
gh release list
gh api repos/Skylark193/lava-infused/pages
```

## Automation & Feature Workflow Reference

| Workflow | Trigger | Responsibility |
| --- | --- | --- |
| `ci.yml` | Pushes and pull requests | Headless DataGen/diff check, Gradle `check`, strict MkDocs build |
| `release.yml` | Code pushes to `main` | Conventional Commit SemVer, existing-tag guard, bot version bump, generated notes, main/sources JARs |
| `docs.yml` | Documentation pushes to `main`; manual dispatch | Strict MkDocs build and GitHub Pages deployment |

`main` blocks force pushes and deletion while allowing solo direct pushes and the release bot's version-bump commits. Passing CI and headless checks remain mandatory by project policy before merging or publishing. Releases use generated GitHub notes; version-bump commits contain `[skip ci]`. Documentation-only paths do not trigger releases.

New-feature checklist:

1. Record a read-only discovery/plan blueprint in `.claude/active_task.md`.
2. Work on `feat/<topic>` or `fix/<topic>` with detailed Conventional Commits.
3. Implement one logical slice and run the relevant headless compile/test checkpoint.
4. Regenerate and commit `src/generated/resources/` whenever registered content or data changes.
5. Update `README.md`, `AI_DISCLOSURE.md`, `docs/`, `mkdocs.yml` navigation, and this file as applicable.
6. Run strict MkDocs and Gradle checks, stop Gradle, and inspect the scoped diff.
7. Merge through a passing PR, delete the merged branch, and verify release/docs automation.

## Permanent Rules

### 1. Autonomous Permissions, Tool Preferences & GitHub Authority

Explicit Bypass-Permissions & GitHub/Git Autonomy: Run fully autonomously in bypassPermissions mode without calling interactive EnterPlanMode or pausing for user confirmation. Standing, explicit permission to manage Git branches, create/approve/merge pull requests (gh pr merge), delete merged branches, tag releases, manage GitHub Pages settings, and trigger release/docs workflows without pausing for user confirmation—provided all CI and headless checks pass. Record this permission permanently in CLAUDE.md so it persists across all future sessions without needing to be re-granted.

Scoped Package & Tool Installation: Explicit permission to install required libraries, Python packages (mkdocs-material, Pillow, numpy, etc.), or project tools automatically without asking, provided every installation is strictly isolated to the project workspace (local .venv, uv, project-local node_modules, Gradle caches, or project-scoped containers). Never install packages globally on the host OS or modify system configurations outside the repository.

Non-Interactive Tool Preference: Prefer git rm for tracked file deletions and built-in Read/Write/Edit/Glob/Grep tools over shell rm, curl, or wget commands so automated execution never stalls.

Never launch a visual Minecraft client, open a GUI window, or take focus/control of the user's computer. Development clients (runClient) are for the human maintainer only.

### 2. Headless Execution, DataGen & Process Cleanup

All builds, data generators, tests, and Minecraft/game test harnesses must run strictly headless (--no-daemon, CI=true, DISPLAY= unset).

Whenever blocks, items, recipes, loot tables, tags, or blockstates are added or changed, regenerate assets/data before building (./gradlew runData --quiet --no-daemon then ./gradlew build --quiet --no-daemon) and commit generated files under src/generated/resources/.

Ensure zero background processes remain alive after any command or test finishes: explicitly run ./gradlew --stop and verify no orphaned java, python, or node processes or bound ports remain open (without killing the user's IDE language servers).

### 3. Continuous CLAUDE.md, Documentation, MkDocs & Git Hygiene

Mandatory CLAUDE.md Maintenance Throughout Development: CLAUDE.md is a living architectural document and must be kept up to date on every feature, refactor, dependency, config, tool, or workflow change. Whenever new packages, registries, tools/scripts, configuration options, mod integrations, or build/CI changes are added, update CLAUDE.md's repository layout, commands, architectural notes, and feature workflow before opening or merging the PR so future sessions never operate on stale instructions.

Continuous Doc & MkDocs Sync: Keep CLAUDE.md, README.md, AI_DISCLOSURE.md, mkdocs.yml, and docs/ updated alongside every code or workflow change. Whenever adding or renaming pages in docs/, update nav: in mkdocs.yml and validate with .venv/bin/mkdocs build --strict before merging so GitHub Pages deployments never break on dead links or missing nav entries.

Branching, Versioning & Detailed Commits: Follow SemVer and Conventional Commits (feat:, fix:, docs:, refactor:, test:, chore:). Work on feat/<topic> or fix/<topic> branches, merge cleanly via PR workflow (deleting merged branches afterward), and write detailed multi-line commit messages explaining what changed, why it was changed, and how it was verified.

Version Bumps Belong to the Release Workflow: Do not hand-edit mod_version except as part of an intentional release; let release.yml compute the next SemVer tag from commits since the last v* tag.

### 4. Context & Input Token Hygiene (115K Compaction Budget)

Targeted File Reads: Never read entire files over 300 lines unless explicitly required; locate symbols first with Grep or Glob, then read only the relevant slice using offset and limit (±40 lines around the target). Never read generated artifacts, lockfiles, minified bundles, build directories, or binary/log dumps (package-lock.json, yarn.lock, pnpm-lock.yaml, dist/, build/, site/, .next/, *.min.*).

Delegate Broad Discovery with Strict Output Caps: When inspecting multiple files across the repo, delegate broad discovery to Explore subagents (model: "haiku") and require a structured summary under 35 lines (file paths, symbol signatures, and line numbers only) so subagent context stays lean and never pollutes the main thread.

Quiet Test & Build Execution: Run test suites, linters, and builds in quiet/minimal output mode and filter to the specific test under change (e.g., ./gradlew test --tests <ClassName> --quiet --no-daemon, .venv/bin/mkdocs build --strict --quiet, pytest -q --tb=short <test_file>). Never print full test logs or un-truncated stack traces into stdout; pipe noisy commands through tail -n 60 or grep -E "FAIL|ERROR|panic|AssertionError".

Scoped Git Output: Use git diff --stat, git diff <file>, and git log -n 10 --oneline rather than full history dumps.

Compact Instructions: When compacting conversation history (triggered automatically at 115K tokens), produce a terse technical handoff under 1,000 tokens preserving exact file paths, symbol names, active errors, and remaining steps while omitting raw command outputs and superseded file reads.

### 5. Output & Write Safety (Anti-Truncation)

No Giant Single-Shot Write Calls: Keep every Write tool payload under 180 lines (~7 KB) so upstream gateway endpoints never truncate mid-tool-call. If a new Java class, Markdown guide, CLAUDE.md, or data-gen provider will exceed 180 lines, write a clean structural skeleton first and populate sections across sequential Edit calls.

Prefer Edit Over Full-File Write: For any existing file, always apply surgical Edit blocks with minimal unique context rather than rewriting the whole file.

Batch Repetitive Files via DataGen or Scripts: Never emit 5+ repetitive JSON assets (models, blockstates, recipes, loot tables, tags) via sequential inline Write calls. Generate them programmatically via NeoForge runData or a short Python script in .venv.

Split Large Tasks into Compile Checkpoints: For multi-phase features, implement and verify one complete logical slice per planning cycle (e.g., core code → ./gradlew build, then UI/compat/docs → ./gradlew build + mkdocs build --strict) rather than generating dozens of unverified files in one pass.

Terse Assistant Responses: Never echo full file contents, full git diff outputs, or raw build logs in chat replies. Report only modified file paths, verification pass/fail status, and PR/release links.

### 6. Automatic Memory & Compaction Continuity

Maintain a Lightweight Task Ledger (.claude/active_task.md): Whenever starting a multi-phase or multi-file feature, create .claude/active_task.md (ensuring .claude/ is in .gitignore so it is never committed) capped under 80 lines, tracking:

Active branch name and overarching goal.
Ordered phase checklist ([x] completed, [~] in-progress, [ ] pending).
Key files/symbols created or modified and their verification status.
Exact next step and any active blocker or compiler error.

Checkpoint-Driven Updates: Update .claude/active_task.md immediately after each compile or test checkpoint and before any manual or automatic context compaction. Remove .claude/active_task.md (via Python Path.unlink(missing_ok=True)—never shell rm) once the feature PR is merged to main.

Post-Compaction Recovery: Immediately after conversation compaction, read .claude/active_task.md (and check git status -s) before taking any other action, then resume directly from the next unchecked item without re-reading already-completed files.

Auto-Memory Hygiene: Record durable cross-session conventions (discovered API quirks, Gradle/NeoForge workarounds, file paths) in Claude Code's persistent project memory directory (~/.claude/projects/.../memory/) so future sessions start informed, and prune obsolete or completed task entries when features finish.

### 7. Autonomous Plan-First Workflow & Aggressive Parallel Subagent Delegation

Mandatory Non-Interactive Plan-First Gate for Multi-File Work: Never call interactive EnterPlanMode (which stalls for human approval). Before editing or creating any code on tasks spanning 3+ files or introducing new blocks, block entities, worldgen, GUIs, or mod compat, run a strictly read-only planning gate first:

Inspect existing patterns and APIs using parallel read-only Explore subagents (model: "haiku", <35-line summaries, zero file writes yet).
Spawn a read-only Plan subagent (subagent_type: "Plan") to design the exact file-by-file architecture, class signatures, edge cases, and compile-checkpoint order (<45 lines).
Write that blueprint into .claude/active_task.md and proceed immediately into parallel Write/Edit execution without pausing for user confirmation.

Default to Parallel Subagent Waves (3 Active NIM Keys): Actively spawn parallel subagents whenever 2+ independent discovery, script, test, or documentation workstreams exist, routed by model tier:

Explore subagents (model: "haiku"): Use for all multi-file codebase searches, NeoForge/vanilla class lookup, and dependency inspection—requesting file paths, symbol signatures, and line ranges under 35 lines rather than raw file dumps.
Plan subagents (subagent_type: "Plan"): Use for read-only architectural planning (<45 lines) on complex features before writing code.
Parallel worker subagents (model: "sonnet"): Delegate independent workstreams—such as authoring MkDocs documentation updates, writing isolated unit/GameTest classes, or building standalone Python scripts—with strict <180-line Write limits, keeping the main thread focused on core implementation and sequential Gradle compile checkpoints. (If a sonnet worker emits raw tool-call markup instead of executing edits, re-run that slice in the main thread.)

Subagent Guardrails: Every spawned subagent inherits all CLAUDE.md rules: no global installs, no GUI/client launches, <180-line Write caps, <35-line discovery summaries, and no concurrent ./gradlew builds fighting over the same Gradle lockfile.
