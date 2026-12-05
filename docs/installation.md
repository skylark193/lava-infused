# Installation

## Before you begin

Check the [compatibility requirements](compatibility.md). The current jar supports Minecraft Java Edition 26.1.2 with NeoForge, not Fabric or legacy Forge.

Back up important worlds before installing, updating, or removing any mod.

## Obtain the jar

Download `lavainfused-<version>.jar` from [GitHub Releases](https://github.com/skylark193/lava-infused/releases/latest). Each release also provides a matching `.jar.sha256` checksum file. To check the download on Windows, run `certutil -hashfile lavainfused-<version>.jar SHA256` and compare the displayed hash with the checksum file.

You can also [build the jar from source](development.md#build-the-mod). Source-built jars are development artifacts rather than signed or separately verified releases.

Do not unzip the jar. Place only the main mod jar in the `mods` folder, not the checksum file, temporary files, or build directories.

## Install for single-player

1. Install and select a NeoForge profile for Minecraft 26.1.2 in your launcher.
2. Open the instance's game directory. With the default Minecraft launcher layout on Windows, this is normally `%appdata%\.minecraft`; custom launchers and instances may use another location.
3. Copy the Lava Infused jar into the `mods` directory. Create that directory only if your NeoForge installation has not already done so.
4. Start Minecraft with the NeoForge profile.
5. Open the Mods screen and confirm that **Lava Infused** appears.

## Install on a dedicated server and multiplayer client

1. Install a NeoForge 26.1.2 dedicated server.
2. Copy the Lava Infused jar into the server's `mods` directory.
3. Install the same mod version in each connecting client's `mods` directory.
4. Restart the server before clients connect.

Both sides should run the same Minecraft, NeoForge, and Lava Infused versions. Do not treat the mod as server-only or client-only.

## Update the mod

1. Back up your worlds.
2. Stop the game or server completely.
3. Remove the old Lava Infused jar and add the replacement. Keeping multiple versions in `mods` can cause duplicate-mod errors.
4. Review the [changelog](../CHANGELOG.md) and [compatibility guide](compatibility.md) for the new version.
5. Start the game or server and check the log for errors.

## Uninstall the mod

Stop the game or server, back up the world, and remove the Lava Infused jar from every `mods` directory where it was installed.

The current version adds no world content. Future versions may add blocks or items that cannot safely remain in a world after the mod is removed; consult the release notes before uninstalling a future content release.
