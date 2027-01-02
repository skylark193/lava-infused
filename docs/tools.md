# Lava-Infused Tools

Lava-Infused adds a full tool set (**pickaxe, shovel, axe, sword, hoe**) for four material tiers: **Stone, Iron, Gold, and Diamond** (20 tools total). Every tool is crafted with standard vanilla tool patterns using Lava-Infused materials and appears in the **Lava-Infused** creative tab.

## Tool tiers

All Lava-Infused tools keep the mining tier, attack damage, attack speed, and repair material of their vanilla counterpart, while gaining boosted durability and mining speed and gold-level enchantability:

| Tier | Base material | Durability (vanilla → Lava-Infused) | Mining speed (vanilla → Lava-Infused) | Enchantability | Mining tier rules |
|------|---------------|--------------------------------------|----------------------------------------|----------------|-------------------|
| Stone | Lava-Infused stone-family blocks | 131 → **197** (+50%) | 4.0 → **5.0** (+25%) | 22 (gold-level) | Same as stone tools |
| Iron | Lava-Infused Iron Ingot | 250 → **375** (+50%) | 6.0 → **7.5** (+25%) | 22 (gold-level) | Same as iron tools |
| Gold | Lava-Infused Gold Ingot | 32 → **48** (+50%) | 12.0 → **15.0** (+25%) | 22 (gold-level) | Same as gold tools |
| Diamond | Lava-Infused Diamond | 1561 → **2342** (+50%) | 8.0 → **10.0** (+25%) | 22 (gold-level) | Same as diamond tools |

Durability is rounded to the nearest integer so each tool has at least 50% more durability than its vanilla counterpart. Attack damage and attack speed match the vanilla tool of the same type and tier (for example, the Lava-Infused Diamond Sword has the same attack damage and speed as a vanilla diamond sword). Enchantability is **22** for all tiers, matching gold tools.

## Tool list

Each tier includes all five tools:

| Tool type | Stone | Iron | Gold | Diamond |
|-----------|-------|------|------|---------|
| Pickaxe | Lava-Infused Stone Pickaxe | Lava-Infused Iron Pickaxe | Lava-Infused Gold Pickaxe | Lava-Infused Diamond Pickaxe |
| Shovel | Lava-Infused Stone Shovel | Lava-Infused Iron Shovel | Lava-Infused Gold Shovel | Lava-Infused Diamond Shovel |
| Axe | Lava-Infused Stone Axe | Lava-Infused Iron Axe | Lava-Infused Gold Axe | Lava-Infused Diamond Axe |
| Sword | Lava-Infused Stone Sword | Lava-Infused Iron Sword | Lava-Infused Gold Sword | Lava-Infused Diamond Sword |
| Hoe | Lava-Infused Stone Hoe | Lava-Infused Iron Hoe | Lava-Infused Gold Hoe | Lava-Infused Diamond Hoe |

Item IDs follow `lavainfused:lava_infused_<tier>_<tool>` (for example, `lavainfused:lava_infused_iron_pickaxe`). All tools have animated lava-vein textures masked to the vanilla tool silhouette.

## Crafting

Tools use standard vanilla patterns with sticks (`#`) and the tier material (`X`):

- **Pickaxe:** `XXX` / ` # ` / ` # `
- **Shovel:** `X` / `#` / `#`
- **Axe:** `XX` / `X#` / ` #`
- **Sword:** `X` / `X` / `#`
- **Hoe:** `XX` / ` #` / ` #`

Tier materials (`X`):

- **Stone:** any Lava-Infused stone-family block — Lava-Infused Stone, Lava-Infused Cobblestone, Lava-Infused Deepslate, or Lava-Infused Cobbled Deepslate.
- **Iron:** Lava-Infused Iron Ingot.
- **Gold:** Lava-Infused Gold Ingot.
- **Diamond:** Lava-Infused Diamond.

## Enchanting and tags

All 20 tools are added to the vanilla `minecraft:pickaxes`, `shovels`, `axes`, `swords`, and `hoes` item tags. Those tags are referenced by vanilla's `minecraft:enchantable/*` tags, so the tools support the usual mining, weapon, durability, and vanishing enchantments (including Efficiency, Fortune, Silk Touch, Unbreaking, Mending, Sharpness, etc.) with gold-level enchantability.

Tools repair using the same vanilla tier materials as their vanilla counterparts (`#minecraft:stone_tool_materials`, `#minecraft:iron_tool_materials`, `#minecraft:gold_tool_materials`, `#minecraft:diamond_tool_materials`).
