# Crushers & Automatic Raw-Ore Dusts

Lava-Infused adds four tiered Lava-Infused Crushers that process raw ores into 2x dust, plus an automatic raw-ore dust system that supports vanilla and modded raw materials.

## Automatic raw-ore dust system

At startup, the mod scans the item registry for raw ore items (`raw_<material>` / `<material>_raw`) from vanilla and any other installed mods. For every detected material it resolves a dust item:

- **Existing dust reuse:** If another mod already provides a dust item for that material using standard item IDs such as `<material>_dust` or `dust_<material>`, that dust is reused and no duplicate is created. The runtime pack then also adds the resolved dust to the `c:dusts/<material>` tag.
- **Generated dust fallback:** If no dust exists, the mod registers `lavainfused:<material>_dust` (for example `lavainfused:iron_dust` or `lavainfused:tin_dust`).
- **Generic tinted icon:** All generated dusts share one grayscale dust icon texture (`lavainfused:item/generic_dust`) and are tinted at runtime based on the raw ore material using a per-material constant tint (known material colors for common metals, deterministic colors otherwise). Item model definitions are served from an in-memory client resource pack, so no duplicate textures are needed.
- **Standard tags & naming:** A runtime data pack adds every resolved dust (generated or reused) to the standard `c:dusts/<material>` tag and adds `#c:dusts/<material>` to the parent `c:dusts` tag, so other mods and recipes recognize the dusts. Generated dust IDs follow the `<material>_dust` convention, and display names are formatted as `<Material> Dust`.
- **Recipes:** On every datapack load the mod inspects existing recipes and injects missing ones via NeoForge's recipe JSON modification event:
  - One **crushing recipe** per material accepting any detected raw ore item(s) of that material and producing `2x` the resolved dust.
  - One **smelting recipe** per dust (200 ticks, 0.1 XP) turning the dust into its ingot, unless a smelting recipe that already converts that dust (item or `c:dusts/<material>` tag) into the ingot is present. Vanilla raw-ore-to-ingot smelting recipes are not mistaken for dust recipes. The ingot is determined from the raw ore's existing smelting recipe, falling back to matching `<material>_ingot` / `ingot_<material>` items.

## Lava-Infused Crushers

| Tier | Block | Block ID | Default speed | Speed range |
|------|-------|----------|---------------|-------------|
| Base | Lava-Infused Crusher | `lavainfused:lava_infused_crusher` | 150% | 100%–400% |
| Iron | Iron Lava-Infused Crusher | `lavainfused:iron_lava_infused_crusher` | 175% | 100%–400% |
| Gold | Gold Lava-Infused Crusher | `lavainfused:gold_lava_infused_crusher` | 200% | 100%–400% |
| Diamond | Diamond Lava-Infused Crusher | `lavainfused:diamond_lava_infused_crusher` | 225% | 100%–400% |

- **Architecture & speeds:** Crushers mirror the Lava-Infused Furnace architecture: fuel-powered with the same energy-based fuel handling, item-slot layout (raw ore input, fuel, dust output), idle fuel pausing, and the same per-tier speed configuration and fuel-burn adjustment toggle used by the furnaces (`lavaFurnaceBaseSpeed`, `lavaFurnaceIronSpeed`, `lavaFurnaceGoldSpeed`, `lavaFurnaceDiamondSpeed`, `lavaFurnaceFuelAdjustment`). Each tier keeps the same +25% step as its furnace counterpart.
- **Crushing behavior:** Crushers process detected raw-ore items (outputting **2x** the matching dust, using an existing cross-mod dust if detected or the auto-generated `lavainfused:<material>_dust`) as well as the six Lava-Infused ores (coal, redstone, lapis lazuli, diamond, iron, gold; 3x the corresponding Lava-Infused item). The input slot and hopper automation only accept items that have a crushing recipe. Base crushing time is 200 ticks scaled by the tier's speed percentage.
- **Lava-Infused Coal bonuses & bonus output slot:** Burning Lava-Infused Coal in a Crusher lasts 16 items, grants +25% speed, and gives a 10% double-output chance; extra output goes into the bonus output slot. Both output slots must have room before crushing starts/continues. See [Ores, Items & Fuel](ores-and-fuel.md).
- **Crafting:**
  - **Base:** 3×3 ring (empty center) of **Lava-Infused Stone**, **Lava-Infused Deepslate**, or any combination of the two.
  - **Iron:** 3×3 ring of **Block of Iron** around a **Lava-Infused Crusher**.
  - **Gold:** 3×3 ring of **Block of Gold** around an **Iron Lava-Infused Crusher**.
  - **Diamond:** 3×3 ring of **Block of Diamond** around a **Gold Lava-Infused Crusher**.
- **Mining & drops:** All four require at least a stone pickaxe to break, always drop themselves (preserving custom names), and appear in the **Lava-Infused** creative tab.
- **GUI:** Crushers open the same machine screen style as the furnaces, including the info button/fly-out panel with live speed, items left to burn, fuel remaining/total, progress, fuel-adjustment state, and active/idle status.
- **Textures:**
  - Base tier uses the stone block texture; iron/gold/diamond tiers use their respective block textures.
  - Each tier has an animated **blender-style top** with spinning blades embedded in a metal rim/hopper, an animated `_side` texture, and an animated `_bottom` texture.
  - Lava veins flow over the entire surface of all faces; the top's blade overlay completes an integer number of turns per loop so animation stays seamless. Generate and verify with `python3 tools/lava_texture_generator.py --all` and `python3 tools/verify_lava_textures.py`.

## Creative tab & generated items

The four crushers are added to the **Lava-Infused** creative tab, along with the auto-generated dust items from this mod. Detected dusts from other mods remain in their own mods' tabs and are reused by crusher and smelting recipes.

## Notes on cross-mod compatibility

- Generated dust items are registered dynamically during startup (before registries freeze) and are integrated via runtime-generated tags, item model definitions, and recipe JSONs, so no manual datapack edits are needed for modded raw ores.
- Existing dust names may use either `<material>_dust` or `dust_<material>` conventions; both are recognized when deciding whether to reuse a dust. Every resolved dust is additionally exposed through the `c:dusts/<material>` and `c:dusts` tags so tag-based cross-mod recipes can use it.
- Raw ores are discovered by the standard `raw_<material>` / `<material>_raw` item naming convention; raw-ore blocks (`BlockItem`s) are ignored.
