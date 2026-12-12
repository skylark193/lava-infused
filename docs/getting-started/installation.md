# Installation

## Requirements

Before installing Lava Infused, ensure you have:

- **Minecraft 26.1.2** installed via the official launcher
- **NeoForge 26.1.2.130** or later installed
- **Java 25** (included with Minecraft 26.1.2)

## Installing NeoForge

1. Download the NeoForge installer for Minecraft 26.1.2 from [neoforged.net](https://neoforged.net/)
2. Run the installer and select **Install Client**
3. Launch Minecraft once with the NeoForge profile to verify it works

## Installing Lava Infused

### From GitHub Releases

1. Go to [GitHub Releases](https://github.com/Skylark193/lava-infused/releases)
2. Download `lavainfused-<version>.jar` from the latest release
3. Place the JAR in your `mods` folder:
   - Windows: `%APPDATA%\.minecraft\mods`
   - macOS: `~/Library/Application Support/minecraft/mods`
   - Linux: `~/.minecraft/mods`

### From Source (Developers)

```bash
git clone https://github.com/Skylark193/lava-infused.git
cd lava-infused
./gradlew build --no-daemon
```

The built JAR will be in `build/libs/`.

## Verifying Installation

1. Launch Minecraft with the NeoForge profile
2. Open the **Mods** menu from the main screen
3. Verify **Lava Infused** appears in the list (v1.0.0)
4. Open a creative inventory — you should see a **Lava Infused** tab (lava bucket icon) before the Combat tab

## Troubleshooting

If the mod doesn't appear:

- Ensure NeoForge 26.1.2.130+ is installed (check the Mods screen)
- Check `logs/latest.log` for errors mentioning `lavainfused`
- Verify the JAR is in the correct `mods` folder for your NeoForge profile
- See [Troubleshooting](../support/troubleshooting.md) for more help