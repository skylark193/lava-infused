# Lava-Infused Ores, Items, Blocks & Fuel

Lava-Infused adds glowing variants of coal, redstone, lapis lazuli, diamond, iron, and gold ores, their items and storage blocks, worldgen vein replacement, condensing/crushing/smelting recipes, Lava-Infused Coal fuel bonuses for the mod's machines, full Lava-Infused tool sets (see [Tools](tools.md)), and Lava-Infused Smooth Stone plus Lava-Infuser machines (see [Lava-Infused Smooth Stone & Lava-Infusers](infuser.md)).

## Ores, items, and storage blocks

| Material | Ore | Item | Storage block |
|----------|------|------|---------------|
| Coal | Lava-Infused Coal Ore (`lavainfused:lava_infused_coal_ore`) | Lava-Infused Coal (`lavainfused:lava_infused_coal`) | Lava-Infused Block of Coal (`lavainfused:lava_infused_coal_block`) |
| Redstone | Lava-Infused Redstone Ore (`lavainfused:lava_infused_redstone_ore`) | Lava-Infused Redstone (`lavainfused:lava_infused_redstone`) | Lava-Infused Block of Redstone (`lavainfused:lava_infused_redstone_block`) |
| Lapis Lazuli | Lava-Infused Lapis Lazuli Ore (`lavainfused:lava_infused_lapis_ore`) | Lava-Infused Lapis Lazuli (`lavainfused:lava_infused_lapis_lazuli`) | Lava-Infused Block of Lapis (`lavainfused:lava_infused_lapis_block`) |
| Diamond | Lava-Infused Diamond Ore (`lavainfused:lava_infused_diamond_ore`) | Lava-Infused Diamond (`lavainfused:lava_infused_diamond`) | Lava-Infused Block of Diamond (`lavainfused:lava_infused_diamond_block`) |
| Iron | Lava-Infused Iron Ore (`lavainfused:lava_infused_iron_ore`) | Lava-Infused Iron Ingot (`lavainfused:lava_infused_iron_ingot`) | Lava-Infused Block of Iron (`lavainfused:lava_infused_iron_block`) |
| Gold | Lava-Infused Gold Ore (`lavainfused:lava_infused_gold_ore`) | Lava-Infused Gold Ingot (`lavainfused:lava_infused_gold_ingot`) | Lava-Infused Block of Gold (`lavainfused:lava_infused_gold_block`) |

All new blocks and items are in the **Lava-Infused** creative tab. Ores and storage blocks copy their vanilla counterparts' hardness, blast resistance, sounds, and map colors, and emit light level 4 with animated lava-vein textures. Item textures are animated and keep veins strictly inside the vanilla item silhouette.

### World generation

Lava-Infused ores do **not** generate as standalone ore blobs. Instead, each vanilla coal, redstone, lapis lazuli, diamond, iron, and gold vein placement has a **25% chance** to generate as the corresponding Lava-Infused ore vein instead, using exactly the same vein sizes, discard-on-air-exposure values, counts, and height ranges as the vanilla placed features (covering both stone and deepslate ore layers and all vanilla iron/gold placement variants). The other 75% of veins remain vanilla. This is implemented by wrapping vanilla ore placement with a Lava-Infused ore feature and replacing the vanilla placed features in Overworld biomes.

### Mining, drops, and enchantments

Pickaxe requirements match the vanilla counterparts:

- **Wooden pickaxe or better:** coal ore, redstone block, coal block
- **Stone pickaxe or better:** lapis lazuli ore, block of lapis, iron ore, block of iron
- **Iron pickaxe or better:** redstone ore, diamond ore, block of diamond, gold ore, block of gold

Ores drop their respective Lava-Infused item and support Silk Touch and Fortune with vanilla-equivalent behavior:

| Ore | Drop | Fortune behavior |
|-----|------|------------------|
| Lava-Infused Coal Ore | 1 Lava-Infused Coal | Ore drops (extra coal per level) |
| Lava-Infused Redstone Ore | 4–5 Lava-Infused Redstone | Uniform bonus count (+1 max per level) |
| Lava-Infused Lapis Lazuli Ore | 4–9 Lava-Infused Lapis Lazuli | Ore drops multiplier |
| Lava-Infused Diamond Ore | 1 Lava-Infused Diamond | Ore drops (extra diamond per level) |
| Lava-Infused Iron Ore | 1 Lava-Infused Iron Ingot | Ore drops (extra ingot per level) |
| Lava-Infused Gold Ore | 1 Lava-Infused Gold Ingot | Ore drops (extra ingot per level) |

Silk Touch always drops the ore block itself. Storage blocks drop themselves.

## Recipes

- **Condensing:** 3×3 recipe of each Lava-Infused item compresses into its corresponding storage block.
- **Crushing (Lava-Infused Crusher):** each Lava-Infused ore crushes into **3×** its respective Lava-Infused item. Base crushing time is 200 ticks, scaled by the crusher tier speed and Lava-Infused Coal bonuses.
- **Smelting:** each Lava-Infused ore smelts into **1×** its respective Lava-Infused item in 200 ticks, matching vanilla ore smelting experience (coal 0.1, redstone 0.7, lapis lazuli 0.2, iron 0.7, gold 1.0, diamond 1.0).

## Lava-Infused Coal fuel

Lava-Infused Coal is a fuel item with standard and machine-specific bonuses:

- **Standard furnaces (and other fuel consumers):** burns for **2400 ticks = 12 items** at 200 ticks per item (vanilla coal burns 1600 ticks = 8 items). It is registered through NeoForge's `neoforge:furnace_fuels` item data map.
- **Lava-Infused Furnace and Lava-Infused Crusher:** burns for **3200 ticks = 16 items** with the default fuel-adjustment setting (with fuel adjustment disabled, faster tiers process more items per fuel as usual).
- **Speed bonus:** while burning Lava-Infused Coal, the machine gains **+25 percentage points** of speed (for example 150% → 175%, 225% → 250%). The GUI info fly-out, Jade, and JEI fuel view reflect the boosted speed.
- **Double-output chance:** while burning Lava-Infused Coal, each completed recipe has a **10% chance** to double its output (for example 1 smelted item becomes 2, or 3 crushed items become 6). The extra output is placed in the machine's **bonus output slot**.

### Bonus output slot

Every Lava-Infused Furnace and Lava-Infused Crusher has two output slots next to each other: the normal output slot and the bonus output slot.

- Normal recipe output always goes to the normal output slot; bonus output from the 10% double-output chance goes to the bonus output slot.
- Processing only starts/continues when **both** output slots have enough room for the recipe's output. If either slot is full or holds a different item that cannot be stacked with the result, the machine pauses until space is freed.
- The bonus slot accepts no manual or hopper insertion; it can be emptied by the player or extracted by a hopper from below (along with the normal output).
- Shift-clicking the bonus slot moves its contents into the player inventory.

## Notes on cross-mod compatibility

- The Lava-Infused ores are added to the vanilla `minecraft:coal_ores`, `redstone_ores`, `lapis_ores`, `diamond_ores`, `iron_ores`, and `gold_ores` block and item tags in addition to the correct pickaxe mining tags.
- Smelting recipes for all six ores are available in vanilla furnaces and Lava-Infused Furnaces (and any other machine that accepts `minecraft:smelting` recipes).
- Lava-Infused Coal works as fuel anywhere NeoForge fuel values are used, including vanilla furnaces and other mods that read `FuelValues`.
