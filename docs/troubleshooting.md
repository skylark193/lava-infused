# Troubleshooting

## The Lava Infused tab is empty

This is expected. The current mod registers its creative tab but has no modded items or blocks yet. See [Current features and usage](usage.md).

## Lava Infused does not appear in the Mods screen

Check the following:

1. You launched Minecraft Java Edition through NeoForge, not vanilla, Fabric, or legacy Forge.
2. The instance runs Minecraft 26.1.2 and a compatible NeoForge version.
3. The main Lava Infused jar is directly inside the active instance's `mods` directory.
4. The jar was not unzipped and is not inside another nested folder.
5. Only one copy or version of Lava Infused is installed.

Then inspect the instance's `logs/latest.log` for messages mentioning `lavainfused`, mod discovery, or dependencies.

## The game reports an incompatible mod or Minecraft version

The current mod accepts Minecraft 26.1.2 only. Confirm the exact game version rather than relying on a launcher profile name. Use NeoForge 26.1.2.130 or newer that targets that same Minecraft version.

Do not edit the jar's metadata to bypass a version check. Use a build intended for your environment or follow the [development guide](development.md) to port and test the project properly.

## A multiplayer client cannot connect

Stop both the client and server, then verify that both have:

- The same Minecraft version
- Compatible NeoForge versions
- The same Lava Infused jar version in their respective `mods` directories

Restart the server after changing mods and check both logs for a mod-list or registry mismatch.

## The game or server crashes during startup

1. Remove duplicate Lava Infused jars.
2. Recheck the [compatibility requirements](compatibility.md).
3. Test with Lava Infused and its required NeoForge/Minecraft installation before combining it with a large modpack.
4. Preserve `logs/latest.log` and any file in `crash-reports/` from the failed run.

When requesting help from the place where you obtained the mod, include the Minecraft, NeoForge, Java, and Lava Infused versions; whether the failure is on a client or server; relevant log excerpts; and the steps that reproduce the problem.

## A local Gradle build fails before compiling the mod

Check that JDK 25 is selected for both `JAVA_HOME` and the command prompt running Gradle. A system default such as Java 11 is too old for this project's Gradle setup. The complete build instructions are in [Development](development.md).
