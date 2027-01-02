# Lava-Infused Smooth Stone & Lava-Infusers

Lava-Infused adds a glowing **Lava-Infused Smooth Stone** block and four tiers of **Lava-Infuser** machines (Base, Iron, Gold, Diamond). The Infuser converts regular vanilla items and blocks into their Lava-Infused versions using a dedicated `lavainfused:infusing` recipe type. It does not process standard furnace smelting recipes.

## Lava-Infused Smooth Stone

- **Block ID:** `lavainfused:lava_infused_smooth_stone`
- Copies vanilla Smooth Stone's properties with animated lava-vein textures and light level 4.
- Mineable with any pickaxe (same tier requirement as vanilla Smooth Stone) and drops itself.
- **Recipe:** smelt `Lava-Infused Stone` in a furnace (or Lava-Infused Furnace) to obtain `Lava-Infused Smooth Stone` (200 ticks, 0.1 XP).
- Added to the **Lava-Infused** creative tab.

## Lava-Infuser tiers

| Tier | Block | Block ID | Base speed |
|------|-------|----------|------------|
| Base | Lava-Infuser | `lavainfused:lava_infuser` | 100% |
| Iron | Iron Lava-Infuser | `lavainfused:iron_lava_infuser` | 125% |
| Gold | Gold Lava-Infuser | `lavainfused:gold_lava_infuser` | 150% |
| Diamond | Diamond Lava-Infuser | `lavainfused:diamond_lava_infuser` | 175% |

All four tiers are stone-pickaxe machines that drop themselves (preserving custom names), use directional furnace-style models with lit/unlit front textures, and appear in the **Lava-Infused** creative tab. Base tier uses the stone-toned Smooth Stone + furnace-front texture; Iron, Gold, and Diamond tiers use the same base tinted to their respective metal color.

## Crafting

- **Base Lava-Infuser:** 3×3 ring of **Lava-Infused Smooth Stone** around **Lava-Infused Redstone** (the Lava-Infused redstone dust item) in the center:

  ```
  S S S
  S R S
  S S S
  ```

  (`S` = Lava-Infused Smooth Stone, `R` = Lava-Infused Redstone)

- **Iron Lava-Infuser:** top row of 3× **Lava-Infused Redstone**, center **Lava-Infuser**, and the remaining 5 slots filled with **Lava-Infused Block of Iron**:

  ```
  R R R
  B I B
  B B B
  ```

  (`R` = Lava-Infused Redstone, `B` = Lava-Infused Block of Iron, `I` = Lava-Infuser)

- **Gold Lava-Infuser:** same pattern with **Lava-Infused Block of Gold** around an **Iron Lava-Infuser**.
- **Diamond Lava-Infuser:** same pattern with **Lava-Infused Block of Diamond** around a **Gold Lava-Infuser**.

## Infusing recipes

The Lava-Infuser accepts only `lavainfused:infusing` recipes; standard `minecraft:smelting` recipes are never processed. Infusing recipes convert regular vanilla variants into their Lava-Infused counterparts:

- **Materials:** Coal → Lava-Infused Coal; Redstone → Lava-Infused Redstone; Lapis Lazuli → Lava-Infused Lapis Lazuli; Diamond → Lava-Infused Diamond; Iron Ingot → Lava-Infused Iron Ingot; Gold Ingot → Lava-Infused Gold Ingot.
- **Storage blocks:** Coal Block, Redstone Block, Lapis Block, Diamond Block, Iron Block, and Gold Block → their Lava-Infused storage blocks.
- **Stone family:** Stone, Cobblestone, Deepslate, Cobbled Deepslate, and Smooth Stone → their Lava-Infused blocks (including Lava-Infused Smooth Stone).

Each infusing recipe takes **800 ticks** at 100% speed (four times a standard 200-tick smelting recipe). The input slot, hopper automation, and quick-move only accept items that have an infusing recipe.

## Slow processing & fuel behavior

The Infuser uses the same energy-based fuel reserve model and Lava-Infused Coal bonuses as the Lava-Infused Furnace and Crusher:

- **Normal fuels:** all vanilla/NeoForge furnace fuels work. Because an infusing recipe takes 800 ticks instead of 200, a piece of coal (1600 burn ticks = 8 items in a standard furnace) processes only **2 items** in a Base Lava-Infuser at 100% speed with the default fuel-adjustment setting (125/150/175% tiers are faster, but fuel adjustment keeps the same items per fuel).
- **Lava-Infused Coal:** burns for **3200 ticks** in Lava-Infused machines (16 standard furnace items = 4 infusing items at 800 ticks each), grants **+25% speed** while burning (e.g., Base 100% → 125%, Diamond 175% → 200%), and gives a **10% double-output chance**.
- **Bonus output slot:** like the Furnace and Crusher, the Infuser has a second output slot for bonus outputs. Processing only starts/continues when both output slots have room for the recipe's output; hoppers can extract from below but cannot insert into either output slot.
- **Fuel adjustment toggle:** the shared `lavaFurnaceFuelAdjustment` config setting applies to the Infuser. With fuel adjustment enabled (default), one coal processes 2 infusing items at any tier; when disabled, faster tiers process more items per fuel (as with the other Lava-Infused machines).

The machine GUI reuses the furnace-style screen with the top-right info button/fly-out showing live speed, items left, fuel remaining/total, progress, fuel adjustment state, and active/idle (`Status: Infusing`) state.
