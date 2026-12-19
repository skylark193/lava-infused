# Documentation

Last updated: 2026-12-19

This directory is the maintainer and AI-agent source of truth for project facts.
The user-facing landing page is [`../README.md`](../README.md); the short
operational instructions for agents live in [`../CLAUDE.md`](../CLAUDE.md).

**Current status:** fresh-start baseline (2026-12-19) — all MDK example code has
been removed and there is no gameplay content yet. `content.md` is intentionally
empty and must be populated as content is added.

## Index

| File | Scope | Update when |
|------|-------|-------------|
| [architecture.md](architecture.md) | Project structure, toolchain, entry points, registration/metadata/resource pipelines, mixin setup | Packages, entry points, registries, metadata flow, datagen, or mixin setup change |
| [content.md](content.md) | Living catalog of all gameplay content (blocks, items, entities, recipes, ...) plus counts | Any content is added, changed, or removed |
| [testing.md](testing.md) | Headless-only testing policy, test layers, GameTest format, HeadlessMc, CI, limits of headless testing | Test commands, GameTest format/IDs, CI workflows, or testing rules change |
| [development.md](development.md) | Setup, commands, conventions, adding-content checklists, datagen, release process, troubleshooting | Toolchain, commands, conventions, or workflow change |

Related files outside `docs/`:

| File | Purpose |
|------|---------|
| [../README.md](../README.md) | User-facing project overview, build/install instructions, links |
| [../CLAUDE.md](../CLAUDE.md) | Agent instructions and mandatory development rules |
| [../CHANGELOG.md](../CHANGELOG.md) | Notable changes (Keep a Changelog format) |
| [../AI_DISCLOSURE.md](../AI_DISCLOSURE.md) | AI-assistance disclosure |
| [../LICENSE](../LICENSE) | Project MIT license (Copyright (c) 2026 skylark193) |
| [../TEMPLATE_LICENSE.txt](../TEMPLATE_LICENSE.txt) | Upstream NeoForged MDK MIT notice (keep unchanged) |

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

## Change-to-doc matrix

| Change | Update |
|--------|--------|
| New block, item, entity, recipe, loot table, tag, worldgen feature, etc. | `content.md` (entry + counts + status), `CHANGELOG.md` `[Unreleased]` |
| Registration, package, or entry-point change | `architecture.md`, `CLAUDE.md` (Architecture / Key Files), `CHANGELOG.md` |
| Build command, dependency, JDK, Gradle, toolchain, or version change | `development.md`, `README.md` (Supported versions / commands), `CLAUDE.md` (Commands / Gotchas) |
| Test harness, GameTest ID, CI workflow, or testing rule change | `testing.md`, `CLAUDE.md` (Commands / Testing), `CHANGELOG.md` |
| New coding convention or gotcha | `development.md` and/or `CLAUDE.md` (Code Style / Gotchas) |
| Datagen provider or generated-resource change | `architecture.md`, `content.md`, `CHANGELOG.md` |
| Release / version bump | `CHANGELOG.md` (move `[Unreleased]`), `README.md`, `gradle.properties`, `development.md` release checklist |
| AI tooling or development-process change | `AI_DISCLOSURE.md` (and its "Last updated" date), `CLAUDE.md` |

## Writing style

- Concise and factual; use exact file paths, IDs, and versions in backticks.
- Use explicit status labels: `Planned`, `In progress`, `Done since x.y.z`, `None yet`.
- No speculative content presented as fact; mark ideas as "Planned — not yet implemented".
- Keep each `docs/` page self-contained with a header and a `Last updated` line.

## Review cadence

Re-read `docs/` before any release and whenever `CLAUDE.md` is edited; refresh
the "Last updated" / "Last reviewed" dates.
