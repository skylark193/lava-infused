# Lava-Infused Furnaces

Lava-Infused adds four tiered furnaces that smelt faster than a vanilla furnace while keeping useful fuel efficiency.

## Tiers

| Tier | Block | Block ID | Default speed | Speed range | Fuel per item (adjustment on) |
|------|-------|----------|---------------|-------------|-------------------------------|
| Base | Lava-Infused Furnace | `lavainfused:lava_infused_furnace` | 150% | 100%–400% | Same as vanilla |
| Iron | Iron Lava-Infused Furnace | `lavainfused:iron_lava_infused_furnace` | 175% | 100%–400% | Same as vanilla |
| Gold | Gold Lava-Infused Furnace | `lavainfused:gold_lava_infused_furnace` | 200% | 100%–400% | Same as vanilla |
| Diamond | Diamond Lava-Infused Furnace | `lavainfused:diamond_lava_infused_furnace` | 225% | 100%–400% | Same as vanilla |

- All four furnaces are animated (lit and unlit front textures) with lava-vein variants of the furnace face.
- All four require at least a **stone pickaxe** to mine, drop themselves when mined, and are available in the **Lava-Infused** creative tab.
- Smelting progress is scaled by the configured speed percentage (e.g. 150% takes about two-thirds of vanilla's time for a standard 200-tick recipe).
- Lava-Infused Coal fuel burns for 16 items in Lava-Infused machines and grants +25% speed plus a 10% double-output chance; extra output goes into the second bonus output slot. Lava-Infused Coal, Redstone, Lapis Lazuli, Diamond, Iron, and Gold ores can be smelted into their Lava-Infused items. See [Ores, Items & Fuel](ores-and-fuel.md).
- Fuel burn time is scaled by `100 / speed` when fuel burn adjustment is enabled, so every tier smelts the same number of items per unit of fuel (e.g. coal still smelts 8 items). Disable the toggle to let faster tiers smelt more items per fuel.
- Fuel is only consumed while there is a valid, smeltable recipe and room for the output; fuel does not burn away while the furnace is idle or the output is full.

## Crafting

- **Base:** 3×3 ring (8 items) of **Lava-Infused Cobblestone**, **Lava-Infused Cobbled Deepslate**, or any combination of the two, with an empty center. Result: Lava-Infused Furnace.
- **Iron:** 3×3 ring of **Block of Iron** around a **Lava-Infused Furnace** in the center. Result: Iron Lava-Infused Furnace.
- **Gold:** 3×3 ring of **Block of Gold** around an **Iron Lava-Infused Furnace** in the center. Result: Gold Lava-Infused Furnace.
- **Diamond:** 3×3 ring of **Block of Diamond** around a **Gold Lava-Infused Furnace** in the center. Result: Diamond Lava-Infused Furnace.

The furnace recipes, blockstates, models, loot tables, block tags, and translations are generated through DataGen.

## Configuration

All furnace options live in the common config file (`config/lavainfused-common.toml`) and are available in the in-game config screen. The four tier speed options and the fuel-adjustment toggle are shared with the matching [Lava-Infused Crusher](crushers-and-dusts.md) tiers; the fuel-adjustment toggle also applies to [Lava-Infusers](infuser.md). They are read live: changes apply to smelting/crushing behavior, the machine GUI, Jade, and JEI without restarting.

| Option | Default | Range | Description |
|--------|---------|-------|-------------|
| `lavaFurnaceBaseSpeed` | `150` | 100–400 | Smelting speed of the base Lava-Infused Furnace as a percentage of vanilla |
| `lavaFurnaceIronSpeed` | `175` | 100–400 | Smelting speed of the Iron Lava-Infused Furnace |
| `lavaFurnaceGoldSpeed` | `200` | 100–400 | Smelting speed of the Gold Lava-Infused Furnace |
| `lavaFurnaceDiamondSpeed` | `225` | 100–400 | Smelting speed of the Diamond Lava-Infused Furnace |
| `lavaFurnaceFuelAdjustment` | `true` | boolean | Scale fuel burn durations by `100 / speed` so each tier smelts the same items per fuel; disable to let faster tiers smelt more items per fuel |

## GUI info fly-out

Every Lava-Infused Furnace screen has an **i** info button in the top-right corner of the GUI. Clicking it toggles a fly-out panel to the right of the furnace showing live furnace stats:

- Current speed percentage (from config)
- Items left to burn with the current fuel
- Fuel remaining and total fuel duration (seconds)
- Current smelting progress percentage
- Whether fuel burn adjustment is enabled
- Whether the furnace is actively smelting or idle

The fly-out area is registered with JEI so the ingredient list moves aside while it is open.

## JEI integration

- All four furnace blocks are registered as crafting stations for the vanilla **Smelting** recipe category, so each furnace displays the smelting recipes it can process.
- The smelting progress arrow is clickable to show all smelting recipes.
- The burn/flame icon is clickable to show all valid fuels in a tier-specific fuel category with burn duration and items-per-fuel adjusted to the current speed and fuel-adjustment config.
- JEI recipe transfer works for smelting recipes (input slot) and fuel entries (fuel slot).
- The open GUI fly-out area is reported to JEI so it does not overlap.

## Jade integration

Looking at any of the four furnaces with Jade installed shows a live tooltip with the configured speed, items left to burn, fuel remaining, smelting progress, fuel-adjustment state, and active/idle status. Values are provided from the server and reflect the current config.

## Textures

The furnace textures are produced by the reusable lava-vein generator in [`tools/`](https://github.com/skylark193/lava-infused/tree/main/tools):

- The base tier starts from the vanilla furnace front/side/top textures with lava veins applied.
- The iron, gold, and diamond tiers composite the corresponding block texture with the furnace face (including a lit opening variant) and then apply lava veins.
- The generator's `base_layers` support `luminance` (with gamma), `difference`, `normal`, and `screen` blends for composite furnace faces. Run `python3 tools/lava_texture_generator.py --all` and `python3 tools/verify_lava_textures.py` to regenerate and verify all textures.
