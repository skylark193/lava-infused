# Compatibility

## Supported environment

| Component | Current requirement |
| --- | --- |
| Minecraft Java Edition | 26.1.2 only |
| NeoForge | 26.1.2.130 or newer compatible with Minecraft 26.1.2 |
| Java | 25 |
| Lava Infused mod ID | `lavainfused` |
| Distribution | Common mod; install on both client and dedicated server |

The Minecraft version range in the mod metadata is `[26.1.2]`, so other Minecraft versions are intentionally rejected even if a jar appears to load far enough to show an error.

## Loaders and editions

- **NeoForge:** supported.
- **Fabric:** not supported by this artifact.
- **Legacy Forge:** not supported by this artifact.
- **Minecraft Bedrock Edition:** not supported.

Do not use a compatibility layer unless its own documentation explicitly supports this combination; compatibility layers are not part of the project's tested setup.

## Multiplayer

Install matching mod versions on the dedicated server and each client. The mod registers a creative tab through common code and is not designated as client-only or server-only.

## Other mods

No specific third-party mod incompatibilities are currently documented. That is not a guarantee that every modpack combination works. Add mods in small groups and check `logs/latest.log` or the server console if a problem appears.

## Development compatibility

The Gradle build targets Java 25. An older system `JAVA_HOME`, including Java 11, can prevent Gradle itself from starting even though the mod's Java configuration is correct. See [Development](development.md) for build setup.

Changing the supported Minecraft or NeoForge version requires updating `gradle.properties`, verifying API and resource compatibility, and revising this documentation and the README. A successful compile alone does not establish gameplay compatibility.
