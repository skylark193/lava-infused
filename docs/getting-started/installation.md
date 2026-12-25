# Installation

## Requirements

| Component | Version |
| --- | --- |
| Minecraft | 26.1.2 |
| NeoForge | 26.1.2.130 or newer compatible |
| Java | 25 (bundled with the Minecraft launcher) |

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
