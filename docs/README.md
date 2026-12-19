# Documentation

Last updated: 2026-12-19

This directory is the maintainer and AI-agent source of truth for project facts
**and** the source for the published MkDocs Material documentation site at
<https://skylark193.github.io/lava-infused/>. The user-facing landing page is
[`../README.md`](../README.md); the short operational instructions for agents
live in [`../CLAUDE.md`](../CLAUDE.md).

**Current status:** fresh-start baseline (2026-12-19) — all MDK example code has
been removed and there is no gameplay content yet. `content.md` is intentionally
empty and must be populated as content is added.

## Index

| File | Scope | Update when |
|------|-------|-------------|
| [index.md](index.md) | Documentation site landing page (not part of the maintainer docs index) | Project status, supported versions table, installation steps, or site links change |
| [getting-started.md](getting-started.md) | User installation and verification guide for clients and dedicated servers | Requirements, installation steps, verification instructions, or troubleshooting change |
| [architecture.md](architecture.md) | Project structure, toolchain, entry points, registration/metadata/resource pipelines, texture generation tooling, mixin setup, GitHub automation and docs site | Packages, entry points, registries, metadata flow, datagen, tooling, mixin setup, workflows, or repository configuration change |
| [content.md](content.md) | Living catalog of all gameplay content (blocks, items, entities, recipes, ...) plus counts | Any content is added, changed, or removed |
| [texture-generation.md](texture-generation.md) | Reusable animated lava-vein texture generator: features, usage, options, output `.mcmeta`/manifest format, seeding, algorithm, verification, headless caveats | Generator CLI/algorithm/settings, output format, requirements, or headless verification behavior change |
| [testing.md](testing.md) | Headless-only testing policy, test layers, GameTest format, HeadlessMc, CI, limits of headless testing | Test commands, GameTest format/IDs, CI workflows, or testing rules change |
| [development.md](development.md) | Setup, commands, conventions, adding-content checklists, datagen, GitHub automation and release pipeline, documentation site maintenance, troubleshooting | Toolchain, commands, conventions, workflows, or tooling change |
| [changelog.md](changelog.md) | Site wrapper including root `CHANGELOG.md` via snippets | Never edit directly — edit `../CHANGELOG.md` |
| [license.md](license.md) | Site page including root `LICENSE` via snippets | Never edit directly — edit `../LICENSE` |
| [ai_disclosure.md](ai_disclosure.md) | Site wrapper including root `AI_DISCLOSURE.md` via snippets | Never edit directly — edit `../AI_DISCLOSURE.md` |
| [README.md](README.md) | This maintainer index (excluded from the published site via `exclude_docs`) | Documentation structure or policy changes |

Related files outside `docs/`:

| File | Purpose |
|------|---------|
| [../mkdocs.yml](../mkdocs.yml) | MkDocs Material site configuration, theme, strict validation, and `nav:` |
| [../requirements-docs.txt](../requirements-docs.txt) | Pinned Python packages for the docs build |
| [../requirements-textures.txt](../requirements-textures.txt) | Pinned Python packages for the texture generator |
| [../tools/lava_textures/](../tools/lava_textures/) | Reusable animated lava-vein texture generator package and tests |
| [../tools/generate_textures.py](../tools/generate_textures.py) | Command-line launcher for the texture generator |
| [../tools/run_texture_tests.py](../tools/run_texture_tests.py) | Texture test runner with a zero-test guard (used by CI) |
| [assets/](assets/) | Static images used by documentation pages |
| [../README.md](../README.md) | User-facing project overview, build/install instructions, links, badges |
| [../CLAUDE.md](../CLAUDE.md) | Agent instructions and mandatory development rules |
| [../CONTRIBUTING.md](../CONTRIBUTING.md) | Contributor workflow, Conventional Commits, automation, verification |
| [../SECURITY.md](../SECURITY.md) | Private vulnerability reporting policy |
| [../SUPPORT.md](../SUPPORT.md) | Where to get help |
| [../CODE_OF_CONDUCT.md](../CODE_OF_CONDUCT.md) | Contributor Covenant 2.1 |
| [../CHANGELOG.md](../CHANGELOG.md) | Notable changes (Keep a Changelog; written by the release pipeline) |
| [../AI_DISCLOSURE.md](../AI_DISCLOSURE.md) | AI-assistance disclosure |
| [../LICENSE](../LICENSE) | Project MIT license (Copyright (c) 2026 skylark193) |
| [../TEMPLATE_LICENSE.txt](../TEMPLATE_LICENSE.txt) | Upstream NeoForged MDK MIT notice (keep unchanged) |
| [../.github/workflows/](../.github/workflows/) | `branch.yml`, `main.yml`, `runtime-test.yml` CI/CD pipelines |
| [../.github/scripts/](../.github/scripts/) | `release.py` (SemVer/changelog plan/apply), `pr_metadata.py` (PR title/body) |
| [../.github/dependabot.yml](../.github/dependabot.yml) | Dependabot config for Actions, Gradle, and pip dependencies |

## Update policy (mandatory)

1. **Same-change rule.** Documentation changes ship in the same commit/PR as
   the code change they describe. A content or structural change without a
   matching docs update is incomplete.
2. **Never leave docs stale.** Fix stale or contradictory docs immediately; do
   not defer them. Replace "None yet" placeholders when the first item lands.
3. **CLAUDE.md stays in sync.** `CLAUDE.md` holds the short operational
   summary; `docs/` holds the detail. Update both when structure, commands,
   conventions, testing, or gotchas change — link rather than duplicate.
4. **Update the "Last updated" date** at the top of the file you change.
5. **Published site stays buildable.** Add every new `docs/` page to the `nav:`
   list in `mkdocs.yml` and run
   `NO_MKDOCS_2_WARNING=1 python -m mkdocs build --strict` from the repository
   root; any warning fails the `docs` check and the Pages deployment. Edit the
   root files (`CHANGELOG.md`, `LICENSE`, `AI_DISCLOSURE.md`), not their
   `docs/` snippet wrappers, and do not link to `docs/README.md` from site
   pages (it is excluded — use its GitHub URL).
6. **Changelog and version are automated.** `CHANGELOG.md` dated sections and
   `gradle.properties` `mod_version` are written by the release pipeline from
   Conventional Commits. Do not edit them by hand; use appropriate commit types
   (`feat:`, `fix:`, `docs:`, ...).

## Change-to-doc matrix

| Change | Update |
|--------|--------|
| New block, item, entity, recipe, loot table, tag, worldgen feature, etc. | `content.md` (entry + counts + status), `CHANGELOG.md` is auto-generated from `feat:`/`fix:` commits |
| New docs page | Add the page to `nav:` in `mkdocs.yml`; bump its "Last updated" line |
| Registration, package, or entry-point change | `architecture.md`, `CLAUDE.md` (Architecture / Key Files) |
| Build command, dependency, JDK, Gradle, toolchain, or version change | `development.md`, `README.md` (Supported versions / commands), `CLAUDE.md` (Commands / Gotchas), `architecture.md` (Platform) |
| Test harness, GameTest ID, CI workflow, or testing rule change | `testing.md`, `development.md` (release pipeline), `architecture.md` (automation), `CLAUDE.md` (Commands / Testing) |
| Workflow, ruleset, release script, or Pages configuration change | `architecture.md` (GitHub automation), `development.md` (release pipeline / troubleshooting), `testing.md` (CI workflows), `CLAUDE.md` |
| Docs site theme, plugin, Python dependency, or `mkdocs.yml` change | `requirements-docs.txt` (if deps), `architecture.md`, `development.md`, `README.md` |
| Texture generator CLI, algorithm, settings, dependencies, output format, or manifest change | `texture-generation.md`, `architecture.md`, `development.md`, `testing.md` (if test/CI changes), `README.md` (if user-facing), `CLAUDE.md` |
| New coding convention or gotcha | `development.md` and/or `CLAUDE.md` (Code Style / Gotchas) |
| Datagen provider or generated-resource change | `architecture.md`, `content.md` |
| Release / version bump | Automatic: release pipeline updates `CHANGELOG.md` and `gradle.properties`; re-check `README.md` / `docs/` only if behavior or versions changed |
| Community files, issues, support, or security process change | `README.md` links, `SUPPORT.md`, `SECURITY.md`, `CONTRIBUTING.md`, `CLAUDE.md` |
| AI tooling or development-process change | `AI_DISCLOSURE.md` (and its "Last updated" date), `CLAUDE.md` |

## Writing style

- Concise and factual; use exact file paths, IDs, and versions in backticks.
- Use explicit status labels: `Planned`, `In progress`, `Done since x.y.z`, `None yet`.
- No speculative content presented as fact; mark ideas as "Planned — not yet implemented".
- Keep each `docs/` page self-contained with a header and a `Last updated` line.
- Use site-relative Markdown links between `docs/` pages so MkDocs can validate
  them; use full GitHub URLs for files outside the published site
  (`docs/README.md`, `CONTRIBUTING.md`, etc.).

## Review cadence

Re-read `docs/` before any release and whenever `CLAUDE.md` is edited; refresh
the "Last updated" / "Last reviewed" dates. The site is rebuilt strictly for
every branch and deployed from `main` after each Main Pipeline run.
