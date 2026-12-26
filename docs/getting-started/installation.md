# Installation

## Requirements

| Component | Version |
| --- | --- |
| Minecraft | 26.1.2 |
| NeoForge | 26.1.2.130 or newer compatible |
| Java | 25 (bundled with the Minecraft launcher) |

## Optional compatibility mods

Lava-Infused needs nothing beyond NeoForge. Two mods enhance the
[Lava-Infused Furnaces](../gameplay/furnaces.md) when present and are declared
as optional dependencies in the mod metadata:

| Mod | Mod id | Version range | Side | What it adds |
| --- | --- | --- | --- | --- |
| [JEI](https://www.curseforge.com/minecraft/mc-mods/jei) | `jei` | 29.0.0 or newer | Client | Crafting-station catalysts for the vanilla smelting category, plus a per-furnace-tier fuel category showing live burn duration and smelted item counts — including the extended duration, boosted speed, and bonus output of [Lava-Infused Coal](../gameplay/ores.md) |
| [Jade](https://www.curseforge.com/minecraft/mc-mods/jade) | `jade` | 26.0.0 or newer | Client | Live furnace status, speed, fuel-adjustment, progress, and fuel read-outs in the Jade overlay, plus a Lava-Infused Coal bonus line while it is burning |

Both are optional dependencies declared client-side, so a dedicated server can
run Lava-Infused without either mod installed. JEI is purely client-side. Jade's
overlay is client-side, but its live furnace read-outs use Jade's server data
channel; installing Jade on a dedicated server enables those extra stats for
connected players. Installing Lava-Infused without either mod is fully
supported; only the extra read-outs are missing. Both integrations cover the
[Lava-Infused Furnaces](../gameplay/furnaces.md); the crushers work without
either mod.

## Other mods

No other mod is required, but Lava-Infused plays well with ore mods. At startup
it scans the item registry for raw ores with a matching ingot, reuses another
mod's dust when one exists, and otherwise generates a tinted dust item plus a
dust-to-ingot smelting recipe, so modded raw ores become crushable and
smeltable automatically. See [Raw-Ore Dusts](../gameplay/dusts.md).

## Install the mod

1. Install Minecraft 26.1.2 and NeoForge 26.1.2.130 (or a compatible newer
   NeoForge build) using the official NeoForge installer.
2. Open the [latest release](https://github.com/skylark193/lava-infused/releases/latest).
3. Download `lavainfused-<version>.jar` (the mod JAR, not the `-sources.jar`).
4. Place the JAR in your Minecraft `mods/` directory:
   - Windows: `%APPDATA%\.minecraft\mods\`
   - macOS: `~/Library/Application Support/minecraft/mods/`
   - Linux: `~/.minecraft/mods/`
5. Start Minecraft with the NeoForge profile.

For a dedicated server, place the same JAR in the server's `mods/` directory
and start the NeoForge server normally.

## Verify the download

Each release publishes `SHA256SUMS.txt` alongside the JARs:

```bash
# Linux
sha256sum -c SHA256SUMS.txt

# macOS
shasum -a 256 -c SHA256SUMS.txt
```

On Windows, run `certutil -hashfile lavainfused-<version>.jar SHA256` and
compare the output with `SHA256SUMS.txt`.

## Release artifacts

| Artifact | Purpose |
| --- | --- |
| `lavainfused-<version>.jar` | Installable mod JAR |
| `lavainfused-<version>-sources.jar` | Sources for modders and debuggers |
| `SHA256SUMS.txt` | SHA-256 checksums for both JARs |

## Troubleshooting

- **Game crashes on startup:** confirm you are running Minecraft 26.1.2 with
  NeoForge 26.1.2.130 or newer and Java 25.
- **Mod not listed:** ensure the JAR is in the correct `mods/` folder and that
  no duplicate older version of Lava-Infused is present.
- **Other issues:** search or open an issue in the
  [issue tracker](https://github.com/skylark193/lava-infused/issues).
