# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

**Lava-Infused** is a NeoForge mod for Minecraft **26.1.2** that adds four glowing stone-family blocks with animated, tileable lava-vein textures, smelting recipes, Overworld ore generation, optional one-time retroactive generation, four tiered Lava-Infused Furnaces with JEI/Jade integration, and four tiered Lava-Infused Crushers backed by an automatic raw-ore dust system.

| Property | Value |
|----------|-------|
| Mod ID | `lavainfused` |
| Mod name | Lava-Infused |
| Package | `com.skylark193.lavainfused` |
| Minecraft | 26.1.2 |
| NeoForge | 26.1.2.130 |
| Java | 25 |
| Gradle | 9.9.4 (wrapper) |
| ModDevGradle | 2.0.152 |
| License | MIT (`LICENSE`; template attribution in `TEMPLATE_LICENSE.txt`) |
| Repository | https://github.com/skylark193/lava-infused |
| Docs site | https://skylark193.github.io/lava-infused/ |

The repo is a public GitHub repository using trunk-based development with fully automated CI, semantic versioning/releases, and MkDocs deployment.

## Commands

Always use the Gradle wrapper from the repository root.

| Task | Command |
|------|---------|
| Full build + JAR | `./gradlew build --no-daemon` |
| Compile only | `./gradlew compileJava --no-daemon` |
| Data generation | `./gradlew runData --no-daemon` |
| Headless game tests | `./gradlew runGameTestServer` |
| Regenerate lava textures | `python3 tools/lava_texture_generator.py --all` |
| Regenerate generic dust icon | `python3 tools/generate_generic_dust_icon.py` |
| Verify lava textures | `python3 tools/verify_lava_textures.py` |
| Docs build (strict) | `mkdocs build --strict --site-dir _site` |
| Docs preview | `mkdocs serve` (requires `pip install -r requirements-docs.txt`) |
| Local release dry-run | `python3 .github/scripts/prepare_release.py` (in a clean tree; it edits files) |

Output JAR: `build/libs/lavainfused-<version>.jar`.

**Do NOT run the Minecraft client** (`./gradlew runClient`) for testing or verification unless explicitly requested. Use headless builds and checks only (`build`, `compileJava`, `runGameTestServer`, `runData`, docs build, texture verifier). Automated checks and CI are headless.

## Repository Layout

- `src/main/java/com/skylark193/lavainfused/LavaInfused.java` — `@Mod` entry point; registers blocks, creative tab, attachments, common config, and the game-bus `ChunkEvent.Load` listener.
- `src/main/java/com/skylark193/lavainfused/LavaInfusedClient.java` — client-only `@Mod(dist = Dist.CLIENT)` entry point; registers the config screen factory, DataGen listener, and `RegisterMenuScreensEvent` for the furnace screen.
- `src/main/java/com/skylark193/lavainfused/Config.java` — `ModConfigSpec` common config: retroactive toggles (`retroactiveGeneration`, `retroactiveStoneGeneration`, `retroactiveDeepslateGeneration`, default `false`) and furnace options (`lavaFurnaceBaseSpeed` 150, `lavaFurnaceIronSpeed` 175, `lavaFurnaceGoldSpeed` 200, `lavaFurnaceDiamondSpeed` 225 in range 100–400; `lavaFurnaceFuelAdjustment` default `true`). Helpers `speedPercent(FurnaceTier)` and `fuelAdjustmentEnabled()` read live values with safe defaults.
- `src/main/java/com/skylark193/lavainfused/registry/` — `ModBlocks` (4 stone blocks + 4 tiered furnaces + 4 tiered crushers + BlockItems, helpers `furnaceBlockFor`/`furnaceItemFor`/`furnaceBlocks`, `crusherBlockFor`/`crusherItemFor`/`crusherBlocks`), `ModBlockEntities` (`lava_infused_furnace` and `lava_infused_crusher`, each shared by all 4 tiers), `ModMenus` (`lava_infused_furnace` and `lava_infused_crusher`), `ModRecipes` (`lavainfused:crushing` recipe serializer/type/recipe-book category), `ModCreativeTabs`, `ModAttachments` (`retro_state` attachment).
- `src/main/java/com/skylark193/lavainfused/furnace/` — `FurnaceTier` enum, `LavaInfusedFurnaceBlock`, `LavaInfusedFurnaceBlockEntity` (extends `AbstractFurnaceBlockEntity implements ContainerData`; energy-based fuel reserve; custom tick), `LavaInfusedFurnaceMenu` (12 synced data slots; protected constructor accepts a `MenuType<?>`).
- `src/main/java/com/skylark193/lavainfused/crusher/` — `CrusherTier` enum (mirrors `FurnaceTier` ordinals and speed config), `CrusherRecipe` (extends `AbstractCookingRecipe`; custom recipe type/serializer/category), `LavaInfusedCrusherBlock`, `LavaInfusedCrusherBlockEntity` (mirrors furnace energy/fuel/progress model; input restricted to raw ores), `LavaInfusedCrusherMenu` (extends furnace menu; only raw ores accepted).
- `src/main/java/com/skylark193/lavainfused/dust/` — runtime automatic dust system: `DynamicDusts` (scans raw ores/dusts/ingots on the `BLOCK_ENTITY_TYPE` register event; reuses existing `<material>_dust`/`dust_<material>` items or registers `AutoDustItem`s; immutable snapshot), `AutoDustItem` (translated `<Material> Dust` name and tint), `DynamicDustPack` + `DynamicPackResources` (in-memory runtime pack serving `c:tags/item/dusts/<material>.json`, `c:tags/item/dusts.json`, and constant-tinted item definitions for generated dusts), `DynamicRecipes` (`ModifyRecipeJsonsEvent`; injects dust-to-ingot smelting recipes when no equivalent exists and 2x dust crushing recipes for all raw ore variants).
- `src/main/java/com/skylark193/lavainfused/client/` — `AbstractLavaInfusedMachineScreen` (shared furnace/crusher screen with `i` button and right-side info fly-out; `getFlyoutArea()` for JEI), `LavaInfusedFurnaceScreen`, `LavaInfusedCrusherScreen`.
- `src/main/java/com/skylark193/lavainfused/compat/jei/` — `@JeiPlugin` plugin, 4 tier fuel categories, dynamic `ISimpleRecipeManagerPlugin` fuel recipes, GUI click/extra-area handler, recipe transfer handlers.
- `src/main/java/com/skylark193/lavainfused/compat/jade/` — `@WailaPlugin` plugin, streamed server data provider, client tooltip provider.
- `src/main/java/com/skylark193/lavainfused/worldgen/RetroactiveGeneration.java` — `ChunkEvent.Load` handler for one-time existing-chunk vein generation; new chunks are marked done (worldgen already handles them).
- `src/main/java/com/skylark193/lavainfused/datagen/` — NeoForge 26.1.2 DataGen providers: `ModDatagen`, `ModModelProvider`, `ModLanguageProvider`, `ModBlockLoot`, `ModRecipeProvider`, `ModBlockTagsProvider`, `ModWorldgen`.
- `src/main/resources/` — animated block/furnace/crusher textures (`assets/lavainfused/textures/block/*.png` + `.png.mcmeta`), generic dust icon (`assets/lavainfused/textures/item/generic_dust.png` + model `assets/lavainfused/models/item/generic_dust.json`), `lavainfused.mixins.json`. Generated lang lives in `src/generated/resources`, not `src/main/resources`.
- `src/main/templates/META-INF/neoforge.mods.toml` — mod metadata template; `${...}` placeholders are expanded by `generateModMetadata` from `gradle.properties`.
- `src/generated/resources/` — committed DataGen output (blockstates, models, item definitions, recipes, loot tables, tags, lang, worldgen configured/placed features and biome modifier).
- `tools/` — reusable animated lava-vein texture generator (`lava_texture_generator.py`) with `base_layers` composite sources and the `animated_overlay` blender crusher top, presets (`lava_texture_presets.json`), verifier (`verify_lava_textures.py`), generic dust icon generator (`generate_generic_dust_icon.py`), README. Dependencies in `requirements-textures.txt`.
- `gradle.properties` — Minecraft/NeoForge/mod versions and metadata (`mod_id`, `mod_name`, `mod_license`, `mod_version`, `mod_group_id`, `mod_authors`, `mod_repo_url`) plus `jei_version=29.54.0.123` and `jade_version=26.1.12+neoforge`.
- `build.gradle` — NeoForge ModDevGradle setup (runs: client, server, gameTestServer, data; Java 25 toolchain); BlameJared and Modrinth Maven repos; compileOnly + localRuntime JEI/Jade integration dependencies.
- `docs/` + `mkdocs.yml` + `requirements-docs.txt` — MkDocs Material documentation site with light/dark mode, deployed to GitHub Pages.
- `.github/workflows/ci.yml` — CI build, PR validation/auto-merge, and automated release job.
- `.github/workflows/docs.yml` — docs build (PRs) and GitHub Pages deployment (main).
- `.github/scripts/prepare_release.py` / `publish_release.sh` — semantic versioning/changelog and race-safe release publishing.
- `README.md`, `CHANGELOG.md`, `LICENSE`, `AI_DISCLOSURE.md`, `TEMPLATE_LICENSE.txt`.

## Gameplay Architecture

- Blocks: `lava_infused_stone`, `lava_infused_cobblestone`, `lava_infused_deepslate`, `lava_infused_cobbled_deepslate`. All are plain `Block`s copying vanilla properties via `BlockBehaviour.Properties.ofFullCopy(...)` with `.lightLevel(state -> 4)`.
- Mining: all four are in `minecraft:mineable/pickaxe` and `minecraft:needs_stone_tool`; wooden pickaxes cannot harvest. Loot: stone/deepslate use Silk Touch dispatch (self with Silk Touch, cobbled variant otherwise); cobbled variants drop self.
- Recipes: smelting `lava_infused_cobblestone` -> `lava_infused_stone` and `lava_infused_cobbled_deepslate` -> `lava_infused_deepslate` (200 ticks, 0.1 xp).
- Worldgen: Overworld biome modifier (`neoforge:add_features`, `#minecraft:is_overworld`, `underground_ores`) adds `lava_infused_stone_upper` (rarity 6, y 64..128), `lava_infused_stone_lower` (count 2, y 0..60), and `lava_infused_deepslate` (count 2, bottom..0). Configured ore features use size 64 and exact `BlockMatchTest` targets: stone replaces only `minecraft:stone`; deepslate replaces only `minecraft:deepslate`.
- Retroactive generation: `ChunkEvent.Load`; new chunks are marked `RetroState.DONE` (worldgen already ran). Existing chunks run once per type only when `retroactiveGeneration` AND the matching specific toggle are true; flags persist in the `neoforge:attachments` chunk data. Generation uses deterministic per-chunk random-walk vein blobs (2 veins x 64 target blocks max, 7-block brush) and `chunk.setBlockState(pos, state, Block.UPDATE_SKIP_ALL_SIDEEFFECTS)`.
- Textures: 16x16 frames, 12 frames stacked vertically (16x192) with `.png.mcmeta` `{animation:{frametime:10, interpolate:true}}`. Toroidal Voronoi + periodic flow waves give seamless block connectivity; item mode preserves alpha and masks veins to the item silhouette. Presets live in `tools/lava_texture_presets.json` and support `base_layers` composite sources (`normal`, `luminance` with `gamma`, `screen`, `difference`) used for furnace faces over iron/gold/diamond block textures. Verify with `python3 tools/verify_lava_textures.py`.
- Furnaces: `lava_infused_furnace`, `iron_lava_infused_furnace`, `gold_lava_infused_furnace`, `diamond_lava_infused_furnace`; defaults 150/175/200/225% speed (100–400 configurable). Fuel is stored as energy (1 vanilla fuel tick = 1000 energy); adjusted mode consumes `10 * speed` energy/tick so items per fuel stay vanilla, unadjusted consumes 1000/tick so faster tiers smelt more; fuel only burns while a valid recipe can smelt (pauses when idle/output full). Lit blockstate is on only while actively processing with reserved fuel.
- Crushers: `lava_infused_crusher`, `iron_lava_infused_crusher`, `gold_lava_infused_crusher`, `diamond_lava_infused_crusher`. Non-directional blocks using `_top`/`_side`/`_bottom` textures (blender top overlay in presets); share the furnace tier speed config and fuel-adjustment rules, and the same 12-slot ContainerData layout/menu/screen. Custom `lavainfused:crushing` recipe (extends `AbstractCookingRecipe`, 200 ticks, 1 raw ore -> 2 dust) injected per detected material via `ModifyRecipeJsonsEvent`; only detected raw ores can enter the input slot (block entity and menu). Crafting: base = 3x3 ring of Lava-Infused Stone/Deepslate; upgrades = iron/gold/diamond block ring around the previous crusher. Pickaxe-mineable, needs stone tool, drops itself.
- Automatic dusts: raw ores detected by item ID prefix/suffix `raw_*`/`*_raw` (non-BlockItem) during the `Registries.BLOCK_ENTITY_TYPE` `RegisterEvent` (all ITEM registrations are complete, ITEM registry still unfrozen). Existing foreign `<material>_dust`/`dust_<material>` items are reused; otherwise `lavainfused:<material>_dust` (`AutoDustItem`) is registered with a generic grayscale icon and per-material constant tint (known palette or deterministic HSV). Runtime pack (added on `AddPackFindersEvent`) serves `c:dusts/<material>` and `c:dusts` item tags plus `assets/lavainfused/items/<dust>.json` constant-tint definitions. `DynamicRecipes` injects smelting dust->ingot (200 ticks, 0.1 XP) when no existing recipe matches the dust item/tag for that ingot, and crushing raw ore(s)->2 dust; ingot resolved from raw-ore smelting or `<material>_ingot` fallback. Generated dusts appear in the creative tab.
- Model/datagen note: `ModModelProvider.getKnownItems()` filters out `AutoDustItem` because generated dust item definitions are served by the runtime client pack; crushers use `createTrivialBlock(..., TexturedModel.CUBE_TOP_BOTTOM)`.
- Furnace syncing: BE implements `ContainerData` with 12 slots (0/1 lit remaining/total scaled, 2/3 progress permille/1000, 4–7 hi/lo split lit ticks, 8 speed %, 9 items left, 10 tier ordinal, 11 flags: 1 reserved fuel, 2 active, 4 fuel-adjusted). Menu extends `AbstractFurnaceMenu`; client constructor uses `SimpleContainer(3)` + `SimpleContainerData(12)`. GUI flyout is drawn from `extractRenderState`; JEI gets `getFlyoutArea()` as absolute `Rect2i`.
- JEI: `FurnaceFuelRecipePlugin` implements `ISimpleRecipeManagerPlugin`, enumerating client `level.fuelValues()` via `stack.getBurnTime(RecipeType.SMELTING, level.fuelValues())`; `FurnaceFuelCategory.draw` reads current `Config` each frame so adjusted burn times/items reflect live config changes. Progress arrow click area `(78,32,28,23)` -> `RecipeTypes.SMELTING`; flame `(56,36,14,14)` -> tier fuel category. Smelting catalysts: all four furnace items. Fuel catalysts: matching tier block. Flyout extra area returned dynamically by `LavaFurnaceGuiHandler.getGuiExtraAreas`.
- Jade: `@WailaPlugin`; `LavaInfusedFurnaceJadeProvider` implements `StreamServerDataProvider<BlockAccessor, Data>` with `StreamCodec.composite`; client provider reads `decodeFromData(accessor)` and adds tagged translation lines. A tooltip-collected callback attempts to remove Jade's built-in `MC_FURNACE` lines.

## NeoForge 26.1.2 Notes

- `ResourceLocation` is `net.minecraft.resources.Identifier`; `getMinBuildHeight/getMaxBuildHeight` -> `getMinY/getMaxY`; `ChunkPos.toLong()` -> `ChunkPos.pack()`.
- `BlockBehaviour.Properties.ofFullCopy(Block)` copies hardness, resistance, sound, map color, and `requiresCorrectToolForDrops`; `.lightLevel(ToIntFunction<BlockState>)` sets emission. `requiresCorrectToolForDrops()` alone does not set a minimum tier tag — add `minecraft:needs_stone_tool` explicitly.
- NeoForge 26.1.2 has **no** `BlockStateProvider`/`ItemModelProvider` and no `GatherDataEvent.includeClient/includeServer/getExistingFileHelper`. Use vanilla `net.minecraft.client.data.models.ModelProvider` (constructor `(PackOutput, modId)`) with `BlockModelGenerators.createTrivialCube(block)`; item definitions for BlockItems auto-generate under `assets/<ns>/items/`.
- Listen to `GatherDataEvent.Client` (the project's `data` run uses `clientData()`); register providers via `event.createProvider(...)` and worldgen via `event.createDatapackRegistryObjects(RegistrySetBuilder)`.
- Data pack directories are singular: `recipe/`, `loot_table/`, `tags/block/`. NeoForge biome modifiers generate to `data/<ns>/neoforge/biome_modifier/`.
- `OreConfiguration` targets use `RuleTest` (`BlockMatchTest` / `TagMatchTest`), not `BlockPredicate`.
- Chunk data attachments: register `AttachmentType` on `NeoForgeRegistries.ATTACHMENT_TYPES`; there is no `AttachmentRegistry`. Use `AttachmentType.builder(...).serialize(MapCodec, shouldSerialize).build()` and `chunk.getExistingDataOrNull/setData`.
- `ChunkEvent.Load.isNewChunk()` distinguishes newly generated vs disk-loaded chunks. The event fires before `ChunkStatus.FULL`; mutate the chunk directly with `LevelChunk.setBlockState(..., Block.UPDATE_SKIP_ALL_SIDEEFFECTS)` (updates heightmaps/queues light checks). New chunks must be marked done or a later reload would treat them as pre-existing.
- Config screen keys: `lavainfused.configuration.title`, `lavainfused.configuration.section.lavainfused.common.toml(.title)`, and `lavainfused.configuration.<optionKey>(.tooltip)`; comments provide tooltip fallback. Block-item translations use `block.lavainfused.<path>` (do not add both block and item translation for the same key).
- 26.1.2 GUI uses `GuiGraphicsExtractor` (`extractBackground`/`extractContents`/`extractRenderState`, `fill`, `outline`, `text(font, Component, x, y, color, false)`), `Button.builder(message, onPress).bounds(...).tooltip(Tooltip.create(...)).build()`, and `Screen.addRenderableWidget` (absolute screen coords). `AbstractRecipeBookScreen.extractRenderState` calls `super.extractContents` non-virtually, so custom overlays must be drawn from an overridden `extractRenderState` only (overriding `extractContents` too is bypassed/double-draw risk).
- 26.1.2 item definitions: `ClientItem` JSON wraps `{"model":{"type":"minecraft:model","model":"<id>","tints":[...]}}`; tint source `{"type":"minecraft:constant","value":<0xRRGGBB int>}` (constructor adds alpha). `ModelProvider` validates all items from `getKnownItems()` have item definitions, so filter runtime-only items.
- `AbstractFurnaceBlockEntity.setRecipeUsed` accepts any `RecipeHolder<?>` and `getRecipesToAwardAndPopExperience` casts stored recipes to `AbstractCookingRecipe`; custom cooking-type recipes should still extend `AbstractCookingRecipe` to award XP safely. Pass `RecipeType.SMELTING` to the super constructor when fuel values/recipe book should match a furnace.
- Dynamic runtime recipes: `ModifyRecipeJsonsEvent` (`NeoForge.EVENT_BUS`) provides `getRecipeJsons()` keyed by recipe `Identifier` and `getOps().getter(Registries.ITEM)` for tag lookups; injected JSON uses the same string/array ingredient and `{id,count}` result formats as generated JSON. `AddPackFindersEvent` + a custom `AbstractPackResources` can serve generated tags/models from an in-memory pack at `Pack.Position.TOP`; tags merge across packs unless `replace` is set.
- `BlockEntity` persistence uses `ValueInput`/`ValueOutput` (`getIntOr`, `putInt`), not raw `CompoundTag`. `AbstractFurnaceBlockEntity` has a protected constructor `(BlockEntityType<?>, BlockPos, BlockState, RecipeType<? extends AbstractCookingRecipe>)`, protected `items` NonNullList, but private lit/cooking fields and a static `serverTick`; write a custom instance tick and do not call `super.serverTick`. Copy vanilla's private `consumeFuel`/`canBurn`/`burn` helpers; use `getCraftingRemainder()` returning `ItemStackTemplate`, and call inherited `setRecipeUsed` for XP/recipe tracking.
- 26.1.2 fuel: `level.fuelValues()`, `stack.getBurnTime(RecipeType.SMELTING, fuelValues)`; data-driven `neoforge:furnace_fuels` item data map. No `BlockEntityType.Builder` — use `new BlockEntityType<>(factory, blocks...)`. `MenuType` constructor takes `(MenuSupplier, FeatureFlagSet)`. `ClientboundContainerSetDataPacket` syncs data slots as shorts; split larger ints into hi/lo slots.
- JEI 29.54.0.123 uses `Identifier`; plugin discovery via `@JeiPlugin`; dynamic recipes via `IAdvancedRegistration.addSimpleRecipeManagerPlugin`; `IRecipeManager` has no remove/refresh method, so live config values are computed in category `draw`. `IGuiContainerHandler.getGuiClickableAreas` coords are GUI-relative; `getGuiExtraAreas` `Rect2i`s are absolute screen coords and polled each frame. Jade 26.1.12+neoforge uses `@WailaPlugin`, `StreamServerDataProvider`/`StreamCodec.composite`, `@JeiPlugin`/Jade optional deps are compileOnly + localRuntime.
- Keep client-only code in client-only classes (`@Mod(value = MODID, dist = Dist.CLIENT)` or `@EventBusSubscriber(value = Dist.CLIENT)`). Avoid `@OnlyIn` (except on client-only screen classes where the project uses `@OnlyIn(Dist.CLIENT)`).
- Mixin compatibility level is `JAVA_25`; the empty config is valid.
- `minecraft_version`, `neo_version`, and `mod_*` values in `gradle.properties` feed the expanded `neoforge.mods.toml`; keep `mod_id` and `LavaInfused.MODID` identical (`lavainfused`).
- Available tooling: MCP servers `neoforge-devdoc`, `minecraft-dev`, `mcmodding`, and custom agents `neoforge-architect` (API verification), `neoforge-builder` (compile loops), and `datagen-specialist` (DataGen).

## Git, Branches, and Commits

**Trunk-based development:** `main` is the only long-lived branch and must always be buildable. Use short-lived branches for changes and delete them after merge.

- Branch format: `<type>/<kebab-case-summary>` where type is one of `feat`, `fix`, `docs`, `refactor`, `perf`, `test`, `build`, `ci`, `chore`, `revert` (e.g., `feat/lava-core-blocks`). Dependabot branches are exempt.
- PR titles and commits must follow [Conventional Commits](https://www.conventionalcommits.org/): `<type>(<optional scope>): <summary>` with an informative description of what the change contains.
- Every commit must have an informative message; add a body when the summary alone is not enough. Claude-authored commits end with `Co-Authored-By: Claude Code <noreply@anthropic.com>`.
- Workflow for changes:
  1. Branch from `main` using the naming convention.
  2. Commit with Conventional Commit messages.
  3. Open a PR with a Conventional Commit title (PR template in `.github/pull_request_template.md`).
  4. Add the `automerge` label to squash-merge automatically after `build` and `pr-meta` pass (a final `auto-merge` job merges the PR and explicitly dispatches main CI/release and docs workflows). Dependabot PRs follow the same path.
- CI enforces branch naming and PR title format. Merges performed with `GITHUB_TOKEN` do not emit `push` events to other workflows, so the auto-merge job dispatches `ci.yml` and `docs.yml` on `main` via `workflow_dispatch`; direct pushes by the maintainer (or `gh pr merge --squash` using the authenticated user token) trigger the normal `push` workflows.

## Versioning, Releases, and Docs Automation

- Versioning is **Semantic Versioning** derived from Conventional Commits on `main`: breaking (`!` or `BREAKING CHANGE:`) → major, `feat` → minor, `fix`/`perf`/`revert` → patch; `docs`/`chore`/`ci`/`build`/`refactor`/`test`/`style` do not trigger a release by themselves.
- Do **not** manually bump `mod_version` or edit the generated sections of `CHANGELOG.md`. On a push to `main` (or dispatched main CI), the `release` job in `ci.yml`:
  1. Computes the next version (first run releases the declared `0.1.0`).
  2. Updates `gradle.properties` and inserts a dated section into `CHANGELOG.md`.
  3. Runs `publish_release.sh`, which refreshes `origin/main`, rebuilds the JAR, creates commit `chore(release): vX.Y.Z [skip ci]`, tags `vX.Y.Z`, pushes commit + tag atomically (retrying up to 3 times if `main` races), publishes a GitHub Release with the JAR and generated notes, and dispatches `docs.yml`.
- GitHub Pages is configured with `build_type=workflow`; `docs.yml` builds docs on PRs and deploys on `main` pushes and workflow dispatches.
- Docs deploy automatically to GitHub Pages on relevant pushes to `main` and via `workflow_dispatch`; PRs only build docs with `mkdocs build --strict`.
- Repository automation relies on repo settings: squash-only merges, auto-merge enabled, delete branch on merge, linear history, and protection against force pushes/deletions on `main`. Because the release job pushes a version commit directly to `main`, branch protection does not enforce a required status check; the `auto-merge` job gates automated PR merges on `build` and `pr-meta` succeeding in the same workflow run. If a release/manual change is needed, use `gh` CLI or update workflows accordingly; do not silently bypass automation.

## Documentation and Disclosure Requirements

- Update `docs/` for any user-facing change (installation, features, behavior, development steps). Preview with `mkdocs serve` and verify with `mkdocs build --strict`; never commit docs with strict warnings.
- Update `README.md` and `CHANGELOG.md` (`## [Unreleased]` section) for feature changes.
- Keep `AI_DISCLOSURE.md` accurate if AI involvement changes; AI-assisted commits should carry the co-author trailer.
- License is MIT (`LICENSE`); keep `mod_license=MIT` in `gradle.properties` and `TEMPLATE_LICENSE.txt` for NeoForged MDK attribution.
- Never launch the Minecraft client for verification; rely on headless Gradle builds, `compileJava`, `runData`, `runGameTestServer`, texture verification, and docs builds.
