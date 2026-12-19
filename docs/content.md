# Content Catalog

Last updated: 2026-12-19

**Content status: NONE YET** — fresh-start baseline. This catalog is
intentionally empty and must be updated in the same change as any content is
added or modified.

> Test infrastructure is tracked separately: the baseline `mod_loads` GameTest
> exists (`gametest/ModGameTests.java` + `data/lavainfused/test_instance/mod_loads.json`).
> It is not counted as gameplay content.

## Counts summary

| Category | Count |
|----------|-------|
| Blocks | 0 |
| Block entities | 0 |
| Items | 0 |
| Tools / armor / weapons | 0 |
| Food | 0 |
| Fluids | 0 |
| Entities | 0 |
| Spawn eggs | 0 |
| Effects / potions | 0 |
| Enchantments | 0 |
| Creative tabs | 0 |
| Recipes | 0 |
| Loot tables | 0 |
| Advancements | 0 |
| Tags | 0 |
| Worldgen features / biomes / structures | 0 |
| Damage types | 0 |
| Particles / sounds | 0 |
| GameTests | 1 (`lavainfused:mod_loads`) |

## How to update this file

When you add, change, or remove content:

1. Copy the entry template below into the matching category section and fill
   every field (write `none` / N/A rather than deleting fields).
2. Update the count in the counts summary table.
3. On the first real gameplay entry, remove the "NONE YET" banner above and
   replace category "None yet" placeholders with the entry.
4. Use a Conventional Commit (`feat:` for new content, `fix:` for fixes):
   the release pipeline generates `CHANGELOG.md` sections and bumps
   `mod_version` automatically from commit messages, so do not edit
   `CHANGELOG.md` by hand.
5. If a new registry or package appeared, update `docs/architecture.md` and
   `CLAUDE.md` as needed.
6. Add any new docs pages to the `nav:` list in `mkdocs.yml` (the site is built
   strictly).
7. Bump the "Last updated" date at the top of this file.

## Entry template

```markdown
### <Display Name> (`lavainfused:<id>`)

- **Type:** Block | Block item | Item | Entity | ... 
- **Status:** Planned | In progress | Done since x.y.z
- **Registry / class:** `<DeferredHolder field>` in `<class>`
- **Creative tab:** `<tab>` / none
- **Obtaining:** recipe / loot / worldgen / crafting station / none
- **Behavior & mechanics:** <summary>
- **Assets & lang keys:** `block.lavainfused.<id>`, `item.lavainfused.<id>`, textures/models paths
- **Data files / datagen provider:** paths or provider class
- **Tags:** `<tag ids>`
- **GameTest(s):** `lavainfused:<test id>`
- **Notes:** <anything else>
```

## Blocks

None yet.

## Block entities

None yet.

## Items

None yet.

## Tools, armor, and weapons

None yet.

## Food

None yet.

## Fluids

None yet.

## Entities

None yet.

## Spawn eggs

None yet.

## Effects and potions

None yet.

## Enchantments

None yet.

## Creative tabs

None yet.

## Recipes

None yet.

## Loot tables

None yet.

## Advancements

None yet.

## Tags

None yet.

## Worldgen

None yet.

## Damage types

None yet.

## Particles and sounds

None yet.

## GameTests

| Test ID | Function / JSON | Covers | Status |
|---------|-----------------|--------|--------|
| `lavainfused:mod_loads` | `ModGameTests.MOD_LOADS` / `data/lavainfused/test_instance/mod_loads.json` | Baseline smoke test: mod loads and a mod GameTest function runs | Done since 1.0.0 |

## Planned content (non-binding)

Nothing recorded yet. Label anything listed here as "Planned — not yet
implemented" and exclude it from the counts until it is registered.
