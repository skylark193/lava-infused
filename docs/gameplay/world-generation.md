# World Generation

Lava-Infused content generates in the Overworld in three ways: the Lava-Infused
stone and deepslate blocks generate as their own veins in newly created terrain;
a quarter of every vanilla coal, redstone, lapis, and diamond ore vein becomes the
matching Lava-Infused ore instead; and an optional one-time **retroactive
generation** pass converts stone and deepslate in chunks that already exist.

## Chunk generation

Worldgen data is declared in `com.skylark193.lavainfused.world.ModWorldgen` and
written to `src/generated/resources/` by `./gradlew runData`.

### Configured features

Both stone-type features use the vanilla `minecraft:ore` feature type with a vein
size of 64 and a `minecraft:block_match` predicate, so they only replace their
exact vanilla source block:

| Configured feature | Replaces | Replaced with | Vein size |
| --- | --- | --- | --- |
| `lavainfused:lava_infused_stone` | `minecraft:stone` | `lavainfused:lava_infused_stone` | 64 |
| `lavainfused:lava_infused_deepslate` | `minecraft:deepslate` | `lavainfused:lava_infused_deepslate` | 64 |

### Placed features

| Placed feature | Frequency | Height range (absolute Y) |
| --- | --- | --- |
| `lavainfused:lava_infused_stone_lower` | 2 per chunk | 0 to 60 |
| `lavainfused:lava_infused_stone_upper` | `rarity_filter` with chance 6 (on average once per 6 chunks) | 64 to 128 |
| `lavainfused:lava_infused_deepslate` | 2 per chunk | `above_bottom(0)` to 0 |

Each placed feature applies `in_square` spread and a biome filter in addition to
its frequency and height modifiers.

### Biome modifier

The biome modifier `lavainfused:add_lava_infused_blocks`
(`data/lavainfused/neoforge/biome_modifier/add_lava_infused_blocks.json`) adds
all three placed features to `#minecraft:is_overworld` at the
`neoforge:add_features` step `underground_ores`. The Nether and End are
untouched.

## Lava-Infused ore vein replacement

Rather than adding new ore veins, the mod **intercepts** vanilla ore veins: 25%
of every coal, redstone, lapis, and diamond ore vein that would have generated
becomes the matching Lava-Infused ore instead, keeping the exact vanilla shape,
size, and distribution.

### How it works

`com.skylark193.lavainfused.world.LavaVeinReplacementFeature` is a custom
configured-feature type (`lavainfused:lava_vein_replacement`, registered by
`ModFeatures`) that wraps a vanilla `minecraft:ore` placement:

1. Two `OreConfiguration`s are stored in the feature config — the original
   `vanilla` ore config and a `replacement` config that keeps the vanilla target
   predicates, vein size, and `discard_chance_on_air_exposure` but targets the
   Lava-Infused ore block.
2. Each time the feature runs for a vein position, it makes one uniform roll
   (`LavaVeinReplacementRule.shouldReplace`) against `replace_chance`.
3. On a hit it delegates to `Feature.ORE.place(...)` with the replacement
   configuration; on a miss it uses the vanilla one. Because the roll is per
   vein and the shape comes from the vanilla config, replaced veins are
   indistinguishable from vanilla ones apart from the block.

The chance is the constant `ModWorldgen.LAVA_ORE_REPLACE_CHANCE = 0.25F`.

### Wrapped vanilla placed features

Ten vanilla placed features are wrapped, one per vein placement, and each wrapper
placed feature reuses the **original** placement modifiers, so heights, counts,
and rarity are unchanged:

| Vanilla placed feature | Wrapper configured/placed feature | Lava-Infused ore |
| --- | --- | --- |
| `minecraft:ore_coal_lower` | `lavainfused:lava_vein_coal_lower` | Lava-Infused Coal Ore |
| `minecraft:ore_coal_upper` | `lavainfused:lava_vein_coal_upper` | Lava-Infused Coal Ore |
| `minecraft:ore_redstone` | `lavainfused:lava_vein_redstone` | Lava-Infused Redstone Ore |
| `minecraft:ore_redstone_lower` | `lavainfused:lava_vein_redstone_lower` | Lava-Infused Redstone Ore |
| `minecraft:ore_lapis` | `lavainfused:lava_vein_lapis` | Lava-Infused Lapis Lazuli Ore |
| `minecraft:ore_lapis_buried` | `lavainfused:lava_vein_lapis_buried` | Lava-Infused Lapis Lazuli Ore |
| `minecraft:ore_diamond` | `lavainfused:lava_vein_diamond` | Lava-Infused Diamond Ore |
| `minecraft:ore_diamond_medium` | `lavainfused:lava_vein_diamond_medium` | Lava-Infused Diamond Ore |
| `minecraft:ore_diamond_large` | `lavainfused:lava_vein_diamond_large` | Lava-Infused Diamond Ore |
| `minecraft:ore_diamond_buried` | `lavainfused:lava_vein_diamond_buried` | Lava-Infused Diamond Ore |

### Biome modifiers

Two biome modifiers, both targeting `#minecraft:is_overworld` at the
`underground_ores` step, swap the vanilla veins for the wrappers:

| Biome modifier | Type | Effect |
| --- | --- | --- |
| `lavainfused:remove_vanilla_ores` | `neoforge:remove_features` | Removes the ten vanilla ore placed features listed above |
| `lavainfused:add_lava_infused_ores` | `neoforge:add_features` | Adds the ten `lavainfused:lava_vein_*` wrapper placed features |

!!! note "Removing features does not affect existing chunks"
    Biome modifiers only apply during chunk generation, so already-generated
    terrain keeps whatever ore it has. Retroactive generation does not touch ores
    either — it converts stone and deepslate only.

Because the replacement is a per-vein roll inside the mod's own feature, the
overall amount of each ore in a new world is unchanged: the same number of veins
generate, and a quarter of them are simply the Lava-Infused variant. The ore
blocks themselves, their drops, and their recipes are documented in
[Ores and Lava-Infused Coal](ores.md).

## Retroactive generation

Existing worlds have no Lava-Infused veins, so the mod can optionally convert
existing Overworld stone and deepslate into Lava-Infused variants. This is
opt-in and off by default.

### Configuration

The options live in the common config file
`config/lavainfused-common.toml`, defined by
`com.skylark193.lavainfused.config.LavaInfusedConfig`.

| Option | Default | Label in the config screen |
| --- | --- | --- |
| `retroactiveGeneration` | `false` | Retroactive Generation |
| `retroactiveStoneGeneration` | `false` | Retroactive Stone Generation |
| `retroactiveDeepslateGeneration` | `false` | Retroactive Deepslate Generation |

`retroactiveGeneration` is the master toggle. A type of retroactive generation
runs only when **both** the master toggle and that type's toggle are enabled:

| `retroactiveGeneration` | Type toggle | Result |
| --- | --- | --- |
| `false` | either | No retroactive generation for that type |
| `true` | `false` | No retroactive generation for that type |
| `true` | `true` | That type is retroactively generated |

### How it behaves

`com.skylark193.lavainfused.world.RetroactiveGeneration` is subscribed to
`NeoForge.EVENT_BUS` for chunk load, server tick (post), and server stopping
events from the common constructor.

- **Existing chunks only.** Newly generated chunks already contain worldgen
  veins, so they are recorded as processed for both types and are never
  retroactively modified — even if a toggle is enabled later.
- **Per-chunk, per-type state.** Processed chunks are recorded in the
  `SavedData` `lavainfused:retroactive_generation` stored in the Overworld's
  data storage, with a separate list for stone chunks and deepslate chunks.
- **Enabling a type later still works.** Because disabled types are not marked
  as processed, turning a toggle on after the fact lets old chunks be processed
  the next time they load.
- **Bounded work per tick.** Up to 16 queued chunks are processed per server
  tick; chunk load events are queued and handled after the tick so the chunk is
  fully available. Any work left in the queue is dropped when the server stops.
- **Overworld only.** Chunks in other dimensions are ignored.
- **Source blocks only.** Only `minecraft:stone` (for stone veins) and
  `minecraft:deepslate` (for deepslate veins) are replaced; air, ores, caves,
  and other blocks are left alone — including the vanilla and Lava-Infused ores,
  which retroactive generation never converts.
- **Deepslate axis is preserved.** Retroactive deepslate keeps the `axis` value
  of the block it replaces.

### Placement layout

Retroactive veins are planned by `com.skylark193.lavainfused.world.LavaVeinPlacer`
using the world seed, chunk coordinates, and a per-type salt, so the layout is
deterministic and independent of the world's random state. Vein size is 64
steps per vein, matching the chunk-generation vein size. Stone gets two veins
in the 0–60 band plus one vein in the 64–128 band on roughly one chunk in six;
deepslate gets two veins from the world floor up to Y 0. Positions are clamped
to the chunk and to the enabled height band.

### Practical notes

!!! warning "Config changes are not immediate"
    Changing the configuration file does not retro-scan already-loaded chunks.
    Chunks are only evaluated when they load, so enable the toggles and restart
    the server (or re-enter the affected areas) for old chunks to be picked up.

To generate Lava-Infused blocks in an existing world:

1. Set `retroactiveGeneration = true` in `config/lavainfused-common.toml`.
2. Enable `retroactiveStoneGeneration`, `retroactiveDeepslateGeneration`, or
   both, as desired.
3. Restart the server or reload the world. Chunks are processed at up to 16 per
   tick and each one is recorded as done, so the pass is one-time per chunk.

Newly created chunks receive their veins from worldgen regardless of these
settings. Newly created chunks also receive the Lava-Infused ore veins through
the replacement features described above.

## See also

- [Blocks and Items](blocks.md) — the four blocks generated here and what they
  craft into.
- [Ores and Lava-Infused Coal](ores.md) — the four Lava-Infused ores that replace
  part of the vanilla ore veins.
- [Lava-Infused Crushers](crushers.md) — how the stone and deepslate forms craft
  into the crushing tiers.