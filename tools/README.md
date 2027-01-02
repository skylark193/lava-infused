# Lava-Infused Tools

Development utilities that are not part of the mod JAR.

## Animated lava-vein texture generator

`lava_texture_generator.py` applies slow-flowing animated lava veins to a base
block or item texture and writes a Minecraft animated texture strip plus its
`.png.mcmeta` animation descriptor.

Requirements: Python 3.10+, Pillow and NumPy (`pip install -r requirements-textures.txt`).

### Features

- **Toroidal block connectivity:** Block-mode veins are generated on a torus
  with periodic domain warping and periodic flow waves. Tiling the same texture
  next to itself is seamless on all four edges, and the last animation frame
  loops seamlessly into the first, so identical adjacent blocks connect and the
  lava flows across block boundaries.
- **Item silhouette masking:** Item-mode textures keep the source alpha channel
  untouched and only paint veins on opaque pixels, so no lava appears outside
  the item bounds.
- **Configurable variety:** Presets in `lava_texture_presets.json` control seed,
  Voronoi plate count (`cells`), vein width, warp strength, anisotropic stretch,
  flow wave vectors, heat, glow, charring, opacity, frame count, and frame time.
  Different presets produce different vein motifs; matching blocks share one
  texture so they connect with each other.
- **Realistic blending:** Veins have hot-to-cool lava temperature gradients,
  moving bright pulses, widened junctions, semi-transparent edges, a charred
  crust ring, a subtle glow halo, and base-luminance modulation so the original
  rock/item texture stays visible and integrated.
- **Output:** 16x16 frames stacked vertically (12 frames by default) with
  `frametime: 10` and `interpolate: true` for slow, smooth lava flow.
- **Composite base layers:** Presets can use `base_layers` instead of a single
  `source` to build a base texture from multiple vanilla textures before veins
  are applied. Supported blends are `normal`, `luminance` (with optional `gamma`
  for stronger furnace-face relief), `screen`, and `difference` (overlay only
  where it differs from a `reference` texture, used for lit furnace openings).
  This produces the tiered furnace faces: the vanilla furnace base for the base
  tier, and the iron/gold/diamond block texture with the furnace face and lit
  opening applied for upgrade tiers.
- **Animated overlays:** Presets can include an `animated_overlay` of type
  `blender` (`blades`, `turns_per_loop`, `sweep`, `metal_color`,
  `highlight_color`, `cavity_color`, rim/hub radii). A rotating three-blade
  blender top is rendered per frame on top of the base stone/iron/gold/diamond
  block texture, then lava veins are applied over the whole tile. Blade rotation
  completes an integer number of turns per animation loop, so the top stays
  seamless with the lava-vein loop.
- **Crusher presets:** `lava_infused_crusher_*`, `iron_lava_infused_crusher_*`,
  `gold_lava_infused_crusher_*`, and `diamond_lava_infused_crusher_*` produce
  `_top` (animated blender top), `_side`, and `_bottom` textures.
- **Ore, item, and storage-block presets:** `lava_infused_{coal,redstone,lapis,diamond}_ore`,
  `lava_infused_{coal,redstone,lapis_lazuli,diamond}`, and
  `lava_infused_{coal,redstone,lapis,diamond}_block` produce animated textures
  for the Lava-Infused ores, items, and storage blocks. Item presets run in
  `item` mode so veins stay strictly inside the vanilla item silhouette.
- **Base tinting:** Presets can apply an optional `base_tint` object
  (`{"color": "#RRGGBB", "strength": 0.0-1.0, "gain": 1.0}`) after base layers
  and before lava veins. It colorizes the base while preserving its luminance
  shading, producing tier-tinted machine textures (iron, gold, and diamond
  infusers) from the same smooth-stone + furnace-front base.
- **Smooth stone and infuser presets:** `lava_infused_smooth_stone` produces the
  seamless smooth-stone block; `lava_infuser_{front,front_on,side,top}` plus
  `iron_`, `gold_`, and `diamond_` variants produce the four Lava-Infuser tiers
  using smooth stone + furnace front/side/top luminance layers, with base tints
  for the three upgrade tiers.
- **Iron/gold ore, ingot, block, and tool presets:** `lava_infused_{iron,gold}_{ore,block}`,
  `lava_infused_{iron,gold}_ingot`, and `lava_infused_{stone,iron,gold,diamond}_{pickaxe,shovel,axe,sword,hoe}`
  produce animated textures for the additional ores/storage blocks, ingots, and the 20 Lava-Infused tools.
  Tool and ingot presets run in `item` mode so veins stay strictly inside each vanilla item silhouette.
  Gold-tier tool presets read vanilla `golden_*` item textures.
- **Generic dust icon:** `generate_generic_dust_icon.py` creates the reusable
  grayscale dust pile texture at
  `src/main/resources/assets/lavainfused/textures/item/generic_dust.png`; the
  runtime auto-dust system tints this icon per raw ore via item model tints.

### Usage

Generate all configured presets (reads vanilla textures from the local
Minecraft client JAR discovered in the Gradle/Prism caches):

```bash
python3 tools/lava_texture_generator.py --all
```

Outputs go to `src/main/resources/assets/lavainfused/textures/block/` for
block-mode presets and `.../textures/item/` for item-mode presets. Use
`--output-dir DIR` to write elsewhere and `--client-jar PATH` to point at a
specific Minecraft client JAR (or set `MINECRAFT_CLIENT_JAR`).

Generate a single preset or a custom item texture:

```bash
# One preset with an explicit output path
python3 tools/lava_texture_generator.py --preset lava_infused_stone \
  --output /tmp/lava_infused_stone.png

# Item mode: respects transparency; override individual generator parameters
python3 tools/lava_texture_generator.py --preset lava_infused_stone --mode item \
  --base path/to/item.png --output /tmp/animated_item.png \
  --seed 99 --cells 5 --width 0.08 --heat-bias 0.14 --flow "1,0;0,1"

# Inspect available presets
python3 tools/lava_texture_generator.py --list-presets
```

Any preset parameter can be defined in a custom JSON file passed with
`--presets path/to/presets.json`. Keys in `defaults` apply to every preset,
and keys in `presets.<name>` override them. A preset requires at least `seed`
and `source` (`source` is the path inside the Minecraft client JAR, e.g.
`assets/minecraft/textures/item/diamond.png`); set `mode` to `item` for items.

### Verification

`verify_lava_textures.py` checks every generated preset for:

- valid square frame strip dimensions and `.png.mcmeta` animation metadata
- exact alpha preservation and stray pixels (including item silhouette masking)
- seamless tiling ratios across left/right and top/bottom edges
- seamless animation looping (last frame to first frame)
- lava coverage, brightness contrast, and animation motion
- veins reaching all block tile edges for connectivity
- base rock texture visibility and luminance correlation in cool areas
  (skipped for animated-overlay and already warm-toned bases such as the
  redstone block)
- unique seeds, hashes, and visually distinct motifs across presets

```bash
python3 tools/verify_lava_textures.py
```

The verifier reads each preset from its mode-specific output directory and
also runs an item-masking test against the vanilla diamond item texture. It
prints PASS/FAIL for every check.
