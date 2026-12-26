# Development Setup

## Prerequisites

- **Git**
- **JDK 25** (Temurin recommended; Gradle can also auto-provision it)
- **Python 3.11+** for the documentation site and the texture generator
- **Node.js 26.13+** for semantic-release tooling (optional; needed for local release dry-runs)

The NeoForge toolchain is downloaded automatically by Gradle through
`net.neoforged.moddev`.

## Clone and build

```bash
git clone https://github.com/skylark193/lava-infused.git
cd lava-infused
git config core.hooksPath .githooks   # enable local commit and pre-commit checks
./gradlew build
```

The Gradle wrapper (`./gradlew`) provisions Gradle 9.2.1.

## Common Gradle tasks

| Command | Purpose |
| --- | --- |
| `./gradlew build` | Compile, run JUnit tests, and build the mod JARs |
| `./gradlew test` | Run unit tests only |
| `./gradlew runClient` | Launch a development Minecraft client |
| `./gradlew runServer` | Launch a development dedicated server (`--nogui`) |
| `./gradlew runData` | Run NeoForge data generation into `src/generated/resources` |
| `./gradlew runGameTestServer` | Run registered NeoForge game tests, then exit |
| `./gradlew clean` | Delete build outputs |

Build outputs:

| Path | Description |
| --- | --- |
| `build/libs/lavainfused-<version>.jar` | Mod JAR |
| `build/libs/lavainfused-<version>-sources.jar` | Sources JAR |
| `build/generated/sources/modMetadata/` | Expanded `META-INF/neoforge.mods.toml` |

## Data generation

`./gradlew runData` regenerates everything in `src/generated/resources/`:
blockstates, block and item models, block tags, loot tables, recipes and their
advancements, the NeoForge `furnace_fuels` data map, worldgen configured/placed
features and biome modifiers, and `assets/lavainfused/lang/en_us.json`.

Furnace and crusher content is included: `ModRecipeProvider` emits the four
furnace and four crusher crafting recipes (and their `misc`-category
advancements), `ModBlockTagsProvider` adds all eight machine blocks to the
pickaxe/stone-tool tags, `ModBlockLootProvider` gives each a self-drop table,
and `ModModelProvider` emits the orientable furnace-style models. The furnace
and crusher speed and fuel-adjustment strings, the crusher GUI strings, and the
dynamic-dust pack title are emitted by `ModLanguageProvider`.

Ore and fuel content is included too: `ModBlockLootProvider` gives each Lava-Infused
ore a vanilla-style drop table, `ModBlockTagsProvider` adds the ores and storage
blocks to the pickaxe and tool-tier tags (plus the four vanilla ore family tags
and `minecraft:beacon_base_blocks`), `ModRecipeProvider` emits the four ore
smelting and four 3x3 condensing recipes, and `ModFuelDataMapProvider` writes
`data/neoforge/data_maps/item/furnace_fuels.json` with Lava-Infused Coal at 2400
burn ticks.

Runtime-generated raw-ore dust items are **not** datagen output:
`ModModelProvider` filters them out of item-definition validation, and
`DynamicDustPack` supplies their tinted item definitions, English names, and
`c:dusts` tags from a hidden built-in pack instead. Dust-to-ingot smelting
recipes are likewise injected at datapack load, not generated. See
[Raw-Ore Dusts](../gameplay/dusts.md).

- Providers are registered by `DataGenerators` (server-safe) and
  `ClientDataGenerators` (client-only model generation).
- The run passes `--existing src/main/resources`, so datagen is aware of assets
  that already exist outside the output directory.
- `build.gradle` puts `src/generated/resources` on the main resource path (and
  excludes `src/generated/**/.cache`), so generated JSON ships in the JAR and
  must be committed. Never hand-edit generated files; change the provider and
  rerun `runData`.

## Texture generation

Block textures are not hand-painted. `tools/lava_vein_textures.py` is a
standalone, Python-standard-library-only generator (its own PNG encoder and
decoder, no third-party packages) that overlays a periodic lava-vein field on a
base texture and writes an animated strip plus a `.png.mcmeta` file.

```bash
python3 tools/lava_vein_textures.py --help   # authoritative subcommand list
```

What it does:

- Builds a **seamlessly tiling** vein field on a square torus (integer wave
  modes plus a whole-tile drift), so left/right and top/bottom edges match.
- Loops exactly over the frame count, so the last frame blends into the first.
- Is **deterministic**: the same base texture, seed, and options always produce
  byte-identical output.
- Respects the source texture's alpha channel and silhouette, so alpha-masked
  item textures never gain lava outside their outline.
- Writes vertical frame strips: 16 frames of 16x16 by default, with
  `frametime` 10 and `interpolate` true in the accompanying `.mcmeta`.

Repository inputs and outputs:

| Path | Contents |
| --- | --- |
| `tools/textures/base/` | Block bases: `stone`, `cobblestone`, `deepslate`, `deepslate_top`, `cobbled_deepslate`. Ore bases: `ore_{coal,redstone,lapis,diamond}.png`. Storage-block bases: `block_{coal,redstone,lapis,diamond}.png`. Item bases: `item_{coal,redstone,lapis,diamond}.png`. Furnace bases: `furnace_{base,iron,gold,diamond}_{front,front_on,side,top}.png`. Crusher bases: `crusher_{base,iron,gold,diamond}_{front,front_on,side,top}.png` |
| `src/main/resources/assets/lavainfused/textures/block/` | Generated textures: `lava_infused_stone`, `lava_infused_cobblestone`, `lava_infused_deepslate_side`, `lava_infused_deepslate_top`, `lava_infused_cobbled_deepslate`, the four `lava_infused_*_ore` and four `lava_infused_*_block` textures, 16 furnace textures — `{lava_infused,iron_lava_infused,gold_lava_infused,diamond_lava_infused}_furnace_{front,front_on,side,top}.png` — and 16 crusher textures — `{lava_infused,iron_lava_infused,gold_lava_infused,diamond_lava_infused}_crusher_{front,front_on,side,top}.png` (each with a `.png.mcmeta`) |
| `src/main/resources/assets/lavainfused/textures/item/` | `lava_infused_{coal,redstone,lapis_lazuli,diamond}.png`, the animated material icons (each with a `.png.mcmeta`), and `generic_dust.png`, the grayscale dust icon tinted per material by the generated dust item definitions |

The `build` subcommand writes all groups: five Lava-Infused block textures,
16 animated furnace textures, 16 animated crusher textures (4 tiers x
`_front`, `_front_on`, `_side`, `_top`), the four ore and four storage-block
textures, the four animated material item textures, and the grayscale generic
dust icon. The base tier of each machine uses a stone body base, while the iron,
gold, and diamond tiers use Block of Iron, Block of Gold, and Block of Diamond
bases with machine faces, each overlaid with lava veins. The item bases are
alpha-masked, so the veins stay inside the material silhouette.

Each generated texture has a fixed seed and vein-width override declared in the
script's `ASSET_SPECS` table, so rerunning the build reproduces the committed
assets.

### Subcommands

Run `python3 tools/lava_vein_textures.py <subcommand> --help` for the full
option list. The subcommands are:

| Subcommand | Purpose |
| --- | --- |
| `bases` | Regenerate the bundled procedural base textures into `tools/textures/base` (`--out`) |
| `build` | Regenerate the bundled bases and every committed texture: the five Lava-Infused blocks, the 16 furnace textures, the 16 crusher textures, the four ore and four storage-block textures, the four material item textures, and the grayscale generic dust icon (`--base-dir`, `--out-dir`, `--preview-dir`) |
| `generate` | Overlay veins on a single base texture (`--base`, `--out`, `--seed`, plus width/speed/frame options) |
| `preview` | Write a scaled 2x2 contact sheet that tiles one frame in both axes at four animation stages |
| `stats` | Print frame count, opaque pixel share, and hot-pixel share for one or more textures |
| `self-test` | Run built-in checks for PNG round-trip, alpha masking, determinism, tiling, loop seams, and vein coverage |

Typical workflows:

```bash
# Regenerate the bases and every committed block texture
python3 tools/lava_vein_textures.py build

# Regenerate the bases and write tiled previews for visual review
python3 tools/lava_vein_textures.py build --preview-dir build/texture-previews

# Try a variant of one texture without touching the committed assets
python3 tools/lava_vein_textures.py generate \
  --base tools/textures/base/stone.png \
  --out build/lava_infused_stone_try.png \
  --seed 999 --outer-width 0.7

# Sanity checks before committing
python3 tools/lava_vein_textures.py self-test
python3 tools/lava_vein_textures.py stats \
  src/main/resources/assets/lavainfused/textures/block/*.png
```

!!! note "Review before commit"
    Generated PNGs are always inspected for seams, tiling, contrast, and
    palette before they are committed — visually via the `preview`/`stats`
    output and the `texture-inspector` subagent, and automatically via
    `self-test`. A change to the vein field or a base texture must be
    accompanied by regenerated `.png` and `.png.mcmeta` files.

## Unit tests

Unit tests run on a plain classpath: `build.gradle` adds the main source set's
Minecraft/NeoForge compile and runtime classpath to the test source set, and
tests execute with no FML bootstrap. ModDevGradle's `unitTest` support is not
used — it boots NeoForge inside the test JVM, and on NeoForge 26.1
(`noLegacyClasspath`) FML's module loader cannot see `build/classes/java/test`,
so every test class would fail with `ClassNotFoundException`.

This is why the furnace and crusher mechanics, the Lava-Infused Coal bonus
rules, the lava-vein replacement roll, and the raw-ore dust rules were split
into pure-logic classes that neither touch registries nor bootstrap Minecraft:

| Test | Covers |
| --- | --- |
| `furnace/LavaFurnaceMathTest` | Units-based progress, fuel units with and without fuel adjustment, clamping, and display formatting |
| `furnace/LavaFurnaceTierTest` | Tier ids, 150/175/200/225 defaults, the 25-point step between tiers, naming scheme, and codec round-trips |
| `crusher/LavaCrusherMathTest` | Crushing-cycle units, two-dust output, fuel units, cycles per fuel, and display formatting |
| `crusher/LavaCrusherTierTest` | Crusher tier ids, defaults, the 25-point step, config/translation naming, and codec round-trips |
| `fuel/LavaCoalBonusTest` | Bonus constants, 2400 vs 3200 machine burn ticks, the additive percentage-point speed bonus with its 400% clamp, the ten percent double-output roll window, and 16 smelted items per Lava-Infused Coal with fuel adjustment |
| `dust/DustMaterialsTest` | Raw-ore/dust/ingot path parsing, canonical path selection, display names, and tint stability |
| `dust/DustRecipeMatcherTest` | Detecting existing dust-to-ingot smelting recipes through direct ids and common dust tags |
| `config/LavaInfusedConfigTest` | Retroactive-generation toggle logic |
| `world/LavaVeinReplacementRuleTest` | The vein-replacement roll boundary at the 0.25 chance, extreme 0.0/1.0 chances, and out-of-range or `NaN` rolls |
| `world/LavaVeinPlacerTest`, `world/RetroactiveGenerationDataTest` | Deterministic vein planning and per-chunk `SavedData` |
| `ModInfoTest` | Metadata expansion properties |

Keep new tests pure logic: do not touch Minecraft bootstrap, registries, or FML
classes from them.

## Git hooks

After cloning, enable the repository hooks once:

```bash
git config core.hooksPath .githooks
```

- `pre-commit` blocks direct commits to `main` and refuses likely secret
  files. Use a short-lived branch instead of committing to `main`.
- `commit-msg` validates the Conventional Commit header and requires an
  informative body (at least 20 characters).
- CI re-validates every PR commit with `scripts/lint-commits.sh`.

## Documentation preview

```bash
python3 -m venv .venv
. .venv/bin/activate
pip install -r requirements-docs.txt
mkdocs serve
```

Open <http://127.0.0.1:8000/>. Use `mkdocs build --strict` to reproduce the CI
documentation check exactly.

## Optional compatibility mods in development

JEI and Jade are compile-only dependencies, added to the runtime classpath of
the development runs only:

```groovy
compileOnly 'mezz.jei:jei-26.1.2-neoforge:29.54.0.123'
localRuntime 'mezz.jei:jei-26.1.2-neoforge:29.54.0.123'
compileOnly 'maven.modrinth:nvQzSEkH:26.1.12+neoforge'   // Jade
localRuntime 'maven.modrinth:nvQzSEkH:26.1.12+neoforge'
```

`build.gradle` declares the BlameJared maven (JEI) and Modrinth maven (Jade)
repositories with restricted `content` filters. Using `localRuntime` rather than
`implementation` keeps both mods out of the shipped dependency set — they are
declared as optional in `neoforge.mods.toml` and the mod loads without them.

Both integration packages are guarded so a missing mod never breaks class
loading: JEI code lives under `client/compat/jei` (client-only, driven by
`@JeiPlugin`), and Jade code under `compat/jade` (driven by `@WailaPlugin`).

## Release tooling

```bash
npm ci
npm run release:dry   # semantic-release dry run; needs a configured git remote/token
```

See [Releasing](../project/releasing.md) for the complete release workflow.

## IDE tips

- **IntelliJ IDEA:** import the Gradle project (`build.gradle`); the ModDevGradle
  plugin generates run configurations after a Gradle sync.
- **VS Code:** open the repository and import the Gradle project with the
  Java/Gradle extension. ModDevGradle run configurations can be launched from
  Gradle or recreated in `.vscode/launch.json` (ignored by Git).

## Claude Code agents

When using Claude Code, follow the mandatory subagent routing in
[`CLAUDE.md`](https://github.com/skylark193/lava-infused/blob/main/CLAUDE.md):
delegate builds (`build-runner`), textures (`texture-inspector`), crash/architecture
diagnosis (`crash-architect`), documentation updates (`docs-maintainer`),
Git/release operations (`git-release-manager`), data generation
(`datagen-specialist`), and milestone code reviews (`code-reviewer`).
