# Development

## Prerequisites

- JDK **25**
- Git
- A network connection for the first Gradle build (dependencies are downloaded automatically)

The repository includes the Gradle wrapper (`gradlew`), so a separate Gradle installation is not required.

## Getting started

```bash
git clone https://github.com/skylark193/lava-infused.git
cd lava-infused
./gradlew build --no-daemon
```

The mod JAR is written to `build/libs/lavainfused-<version>.jar`.

## Useful Gradle tasks

| Task | Purpose |
|------|---------|
| `./gradlew build --no-daemon` | Full build, including checks and JAR packaging |
| `./gradlew compileJava --no-daemon` | Compile mod sources only |
| `./gradlew runData --no-daemon` | Run NeoForge data generation into `src/generated/resources` |
| `./gradlew runGameTestServer` | Run registered GameTests headlessly |
| `./gradlew runClient` | Launch the development client (not used by automated checks) |
| `./gradlew runServer` | Launch the development server |

!!! warning "Headless verification"
    Automated checks and CI use headless Gradle builds only (`build`, `compileJava`, `runGameTestServer`). Do not start the Minecraft client when a headless check is sufficient.

## Project layout

```text
.
├── .github/
│   ├── scripts/              # Release/version helper scripts
│   └── workflows/            # CI, docs deployment, PR automation
├── docs/                     # MkDocs documentation site sources
├── gradle/wrapper/           # Gradle wrapper
├── src/
│   ├── generated/resources/  # Output of data generation (committed)
│   └── main/
│       ├── java/com/skylark193/lavainfused/  # Mod sources and DataGen providers
│       ├── resources/        # Assets, block/item textures, mixin config
│       └── templates/META-INF/neoforge.mods.toml  # Expanded mod metadata
├── tools/                    # Reusable development tools (lava texture generator)
├── build.gradle              # NeoForge ModDev build configuration
├── gradle.properties         # Minecraft/NeoForge/mod versions and metadata
├── mkdocs.yml                # Documentation site configuration
├── requirements-docs.txt     # Python docs dependencies
└── requirements-textures.txt # Python texture generator dependencies
```

## Versions and metadata

- Minecraft, NeoForge, and mod versions live in [`gradle.properties`](https://github.com/skylark193/lava-infused/blob/main/gradle.properties).
- `mod_version` is updated automatically by the release workflow. Do not edit it by hand for ordinary changes.
- `src/main/templates/META-INF/neoforge.mods.toml` contains placeholders expanded by the `generateModMetadata` Gradle task.

## Animated lava-vein textures

The block textures in `src/main/resources/assets/lavainfused/textures/block/`
are generated with the reusable tool in `tools/`:

```bash
pip install -r requirements-textures.txt
python3 tools/lava_texture_generator.py --all
python3 tools/verify_lava_textures.py
```

- Block textures are 12-frame animated strips (`16x192` PNGs with `.png.mcmeta`).
- The generator uses toroidal vein networks and periodic flow waves so identical
  adjacent blocks connect seamlessly; item mode preserves transparency and masks
  veins to the item silhouette.
- Presets in `tools/lava_texture_presets.json` control vein density, width,
  warp, anisotropy, flow directions, heat, glow, charring, and seed for unique
  motifs. See [tools/README.md](https://github.com/skylark193/lava-infused/blob/main/tools/README.md)
  for generator and verification details.

## Documentation preview

Docs use [MkDocs Material](https://squidfunk.github.io/mkdocs-material/) with light and dark themes.

```bash
python3 -m venv .venv-docs
source .venv-docs/bin/activate
pip install -r requirements-docs.txt
mkdocs serve          # Local preview at http://127.0.0.1:8000
mkdocs build --strict # Verify the site builds cleanly
```

## Tech stack notes

- Use NeoForge `DeferredRegister` for registries.
- Use `DataComponentType` for item data instead of raw NBT.
- Prefer DataGen providers over hand-written JSON resources.
- Keep client-only code in client-only classes (`Dist.CLIENT`).
- Mod ID `lavainfused` must match `LavaInfused.MODID` and `META-INF/neoforge.mods.toml`.
