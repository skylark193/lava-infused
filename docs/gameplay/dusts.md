# Raw-Ore Dusts

Lava-Infused makes every raw ore in a modpack **crushable into a dust that
smelts into its ingot**, without requiring any mod to add dusts of its own. The
work happens automatically at startup: raw-ore, dust, and ingot item ids are
scanned from the item registry, missing dusts are registered dynamically, and
missing dust-to-ingot smelting recipes are injected at datapack load.

This is what makes the [Lava-Infused Crushers](crushers.md) work on modded raw
ores out of the box, and it is also useful on its own: any dust the mod provides
gets a smelting recipe, so a Crusher's output is always worth something.

## Detection

`com.skylark193.lavainfused.dust.DustRegistry` subscribes to the item
`RegisterEvent` at `EventPriority.LOWEST`, so the scan runs after every other
mod has registered its items. `DustCatalog` then walks the whole item registry,
skipping `BlockItem`s, and collects three groups of ids by naming convention
(`DustMaterials` holds the patterns):

| Group | Accepted paths | Example |
| --- | --- | --- |
| Raw ore | `raw_<material>` or `<material>_raw` | `raw_iron`, `tin_raw` |
| Dust | `<material>_dust` or `dust_<material>` | `iron_dust`, `dust_tin` |
| Ingot | `<material>_ingot` or `ingot_<material>` | `iron_ingot`, `ingot_tin` |

Names are lowercase `[a-z0-9_]+`, so mixed-case ids never match.

A raw ore only becomes crushable when its material also has a **matching ingot**
— without an ingot there is no smelting target for the dust, so the raw ore is
skipped entirely.

## Choosing a dust

For each raw-ore material:

1. If another mod already registered a matching dust, that dust is **reused** and
   no duplicate is created. Candidates are ordered by preference: the raw ore's
   own namespace first, then the canonical `<material>_dust` path, then id order.
2. Otherwise a generic dust is registered as
   **`lavainfused:<material>_dust`**, unless an item with that exact id already
   exists.

Existing dusts that have a matching ingot are recorded in the catalog even when
no raw ore exists for them, so they can still receive a smelting recipe.

## Generated dust items

Generated dusts are plain items using **one reusable grayscale texture**,
`textures/item/generic_dust.png`, tinted per material rather than shipping one
PNG per metal. The tint comes from `DustMaterials.tintColor`:

- A fixed table of known materials (iron, gold, copper, tin, lead, silver,
  nickel, zinc, aluminium, cobalt, tungsten, platinum, uranium, osmium,
  iridium, titanium, chromium, manganese, magnesium, lithium, bronze, brass,
  steel, electrum, invar, constantan, mythril/mithril, orichalcum, adamantite,
  netherite, rose gold, bismuth, antimony).
- For any other material, a **deterministic muted hue** derived from an FNV-1a
  hash of the material name, so the client and server always agree and the
  colour is stable across restarts.

Because the tint is a constant per item, one texture and one item model
(`lavainfused:item/generic_dust`) cover every generated dust.

Generated dusts appear in the **Lava-Infused** creative tab alongside the mod's
blocks (`ModCreativeTabs`).

## Hidden virtual packs

Generated items exist at registry time but their assets and tags do not, so
`com.skylark193.lavainfused.dust.DynamicDustPack` adds two hidden built-in packs
in `AddPackFindersEvent`, selected and forced on (`Pack.Position.TOP`,
hidden in the pack list):

| Pack | Contents |
| --- | --- |
| `lavainfused:dynamic_dusts` (client resources) | `items/<material>_dust.json` item definitions using a tinted `minecraft:model` of `lavainfused:item/generic_dust`, plus `lang/en_us.json` entries named `<Material> Dust` |
| `lavainfused:dynamic_dusts_data` (server data, `c` namespace) | `tags/item/dusts.json` and one `tags/item/dusts/<material>.json` per generated dust, listing the generated dust ids |

Both packs derive their contents from `DustCatalog` when they are opened, so the
catalog is always populated before resources are read, and both are empty when
no dust was generated. `ModModelProvider` explicitly excludes generated dusts
from datagen item-definition validation, because the client pack supplies their
definitions instead.

The `c:dusts` and `c:dusts/<material>` tags mean other mods' recipes and tag
queries can consume the generated dusts like any other dust.

## Smelting recipe injection

At datapack load, `com.skylark193.lavainfused.dust.DustRecipeInjector` handles
`ModifyRecipeJsonsEvent` on the NeoForge event bus. For **every** detected dust
with a matching ingot — generated or provided by another mod — it checks the
loaded recipe JSONs for an existing `minecraft:smelting` recipe whose ingredient
covers that dust and whose result is the ingot. If none exists, it injects one:

| Field | Value |
| --- | --- |
| `type` | `minecraft:smelting` |
| `category` | `misc` |
| `ingredient` | the dust item id |
| `result` | the matching ingot id |
| `cookingtime` | 200 ticks (10 s) |
| `experience` | 0.1 |

The matching check (`DustRecipeMatcher`) recognises an ingredient as covering the
dust when it names the dust id directly or references a common dust tag:
`#c:dusts`, `#c:dusts/<material>`, or the `forge:` equivalents. Ingredient
objects, nested arrays, and both `item`/`id` and `tag` key spellings are handled,
and malformed recipe JSON is ignored rather than breaking recipe loading.

Injected recipes are named
`lavainfused:<dust path>_to_<ingot path>_smelting`, with a namespace prefix and a
numeric suffix added if that id is already taken. The number injected is logged
at startup.

!!! note "Existing mod recipes win"
    Nothing is injected when a modpack already smelts that dust into that ingot,
    so pack-specific results, cooking times, and experience are preserved.

## Where this shows up

- [Lava-Infused Crushers](crushers.md) accept any raw ore in this catalog and
  yield two of its dust per ore. The mod's own Lava-Infused ores bypass this path
  entirely and crush into three of their material item instead.
- Any Lava-Infused Furnace — or a vanilla furnace — smelts the injected dusts
  into ingots at the 200-tick baseline, or faster.

## See also

- [Lava-Infused Crushers](crushers.md) — the crushing machine and its tiers.
- [Lava-Infused Furnaces](furnaces.md) — accelerated smelting of the resulting
  dusts.
- [Ores and Lava-Infused Coal](ores.md) — the mod's own ores and their crushing
  and smelting recipes.