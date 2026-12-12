# Frequently Asked Questions

## General

### What is Lava Infused?

Lava Infused is a NeoForge mod in **early development**. The current baseline registers only a creative mode tab; it does not yet add custom items or blocks.

### What Minecraft version does it support?

**Minecraft 26.1.2** only, with **NeoForge 26.1.2.130+**. It will not work on other versions.

### Is it a Fabric/Forge mod?

It is a **NeoForge** mod. It will not work on Fabric, Forge, or Quilt.

### Where can I download it?

Currently only from [GitHub Releases](https://github.com/Skylark193/lava-infused/releases) or by building from source. No mod-host publication is currently configured.

## Gameplay

### What items/blocks does it add?

**None yet.** The current version only registers an empty creative mode tab named "Lava Infused" with a lava bucket icon.

### How do I craft the items?

Not applicable — no items exist yet.

### Does it work in survival?

The mod loads in survival, but adds no survival content. The creative tab is only accessible in Creative mode.

### Is there a config file?

**No.** See [Configuration](../getting-started/configuration.md) — no configuration options exist currently. When configuration is added, it will be documented there.

## Technical

### What is the mod ID?

`lavainfused` (all lowercase)

### What is the namespace?

`lavainfused` — all registry entries use this namespace (e.g., `lavainfused:lava_infused_tab`)

### What Java version is required?

**Java 25** — Minecraft 26.1.2 bundles Java 25. Do not use Java 21 or 24.

### Can I use it in a modpack?

Yes, once content exists. Currently there is nothing to include. The license is MIT.

### Does it have an API?

No API exists yet.

### How do I report a bug?

Open an issue at [GitHub Issues](https://github.com/Skylark193/lava-infused/issues) with logs and reproduction steps.

## Development

### How do I build from source?

```bash
./gradlew build --no-daemon
```

See [Building](../development/building.md) for details.

### How do I run the data generator?

```bash
./gradlew runData --no-daemon
```

Currently generates zero files.

### Where is the main mod class?

`src/main/java/com/skylark193/lavainfused/LavaInfused.java`

### What mappings are used?

Official Mojang mappings via ModDevGradle defaults.

### How do I contribute?

See [Contributing](../development/contributing.md) for branch naming, commit conventions, and PR process.