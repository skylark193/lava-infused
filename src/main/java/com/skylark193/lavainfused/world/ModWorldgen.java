package com.skylark193.lavainfused.world;

import java.util.List;
import java.util.Set;
import java.util.function.Supplier;

import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.registries.VanillaRegistries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration;
import net.minecraft.world.level.levelgen.placement.BiomeFilter;
import net.minecraft.world.level.levelgen.placement.CountPlacement;
import net.minecraft.world.level.levelgen.placement.HeightRangePlacement;
import net.minecraft.world.level.levelgen.placement.InSquarePlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.minecraft.world.level.levelgen.placement.RarityFilter;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockMatchTest;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.BiomeModifiers;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import com.skylark193.lavainfused.LavaInfused;
import com.skylark193.lavainfused.block.ModBlocks;

/**
 * Chunk-generation worldgen data for Lava-Infused Stone, Deepslate, and ores.
 *
 * <p>Vein sizes, counts, and height bands mirror vanilla granite/tuff-style
 * ore placement. Lava-Infused Stone targets only {@code minecraft:stone} and
 * Lava-Infused Deepslate targets only {@code minecraft:deepslate}.</p>
 *
 * <p>Vanilla coal, redstone, lapis, and diamond ore veins are replaced by
 * wrapper features that keep each vanilla placed feature's placement
 * modifiers. Every vein placement rolls {@link #LAVA_ORE_REPLACE_CHANCE} and
 * emits either a Lava-Infused ore vein of the same shape or the original
 * vanilla vein, so vanilla ore distribution is preserved on average.</p>
 */
public final class ModWorldgen {
    public static final ResourceKey<ConfiguredFeature<?, ?>> LAVA_INFUSED_STONE_FEATURE =
            configuredKey("lava_infused_stone");
    public static final ResourceKey<ConfiguredFeature<?, ?>> LAVA_INFUSED_DEEPSLATE_FEATURE =
            configuredKey("lava_infused_deepslate");

    public static final ResourceKey<PlacedFeature> LAVA_INFUSED_STONE_LOWER =
            placedKey("lava_infused_stone_lower");
    public static final ResourceKey<PlacedFeature> LAVA_INFUSED_STONE_UPPER =
            placedKey("lava_infused_stone_upper");
    public static final ResourceKey<PlacedFeature> LAVA_INFUSED_DEEPSLATE =
            placedKey("lava_infused_deepslate");

    public static final ResourceKey<BiomeModifier> ADD_LAVA_INFUSED_BLOCKS =
            biomeModifierKey("add_lava_infused_blocks");

    /** Removes the overworld vanilla ore placed features whose veins are replaced. */
    public static final ResourceKey<BiomeModifier> REMOVE_VANILLA_ORES =
            biomeModifierKey("remove_vanilla_ores");

    /** Adds the Lava-Infused replacement vein placed features to the overworld. */
    public static final ResourceKey<BiomeModifier> ADD_LAVA_INFUSED_ORES =
            biomeModifierKey("add_lava_infused_ores");

    /** Chance for each vanilla ore vein placement to become a Lava-Infused vein. */
    public static final float LAVA_ORE_REPLACE_CHANCE = 0.25F;

    private static final int VEIN_SIZE = 64;

    /** Maps one vanilla placed feature to its Lava-Infused replacement ore. */
    private record OreReplacement(
            ResourceKey<PlacedFeature> vanillaPlaced,
            String wrapperName,
            Supplier<Block> replacementBlock) {}

    private static final List<OreReplacement> ORE_REPLACEMENTS = List.of(
            new OreReplacement(
                    vanillaPlacedKey("ore_coal_lower"),
                    "lava_vein_coal_lower",
                    () -> ModBlocks.LAVA_INFUSED_COAL_ORE.get()),
            new OreReplacement(
                    vanillaPlacedKey("ore_coal_upper"),
                    "lava_vein_coal_upper",
                    () -> ModBlocks.LAVA_INFUSED_COAL_ORE.get()),
            new OreReplacement(
                    vanillaPlacedKey("ore_redstone"),
                    "lava_vein_redstone",
                    () -> ModBlocks.LAVA_INFUSED_REDSTONE_ORE.get()),
            new OreReplacement(
                    vanillaPlacedKey("ore_redstone_lower"),
                    "lava_vein_redstone_lower",
                    () -> ModBlocks.LAVA_INFUSED_REDSTONE_ORE.get()),
            new OreReplacement(
                    vanillaPlacedKey("ore_lapis"),
                    "lava_vein_lapis",
                    () -> ModBlocks.LAVA_INFUSED_LAPIS_ORE.get()),
            new OreReplacement(
                    vanillaPlacedKey("ore_lapis_buried"),
                    "lava_vein_lapis_buried",
                    () -> ModBlocks.LAVA_INFUSED_LAPIS_ORE.get()),
            new OreReplacement(
                    vanillaPlacedKey("ore_diamond"),
                    "lava_vein_diamond",
                    () -> ModBlocks.LAVA_INFUSED_DIAMOND_ORE.get()),
            new OreReplacement(
                    vanillaPlacedKey("ore_diamond_medium"),
                    "lava_vein_diamond_medium",
                    () -> ModBlocks.LAVA_INFUSED_DIAMOND_ORE.get()),
            new OreReplacement(
                    vanillaPlacedKey("ore_diamond_large"),
                    "lava_vein_diamond_large",
                    () -> ModBlocks.LAVA_INFUSED_DIAMOND_ORE.get()),
            new OreReplacement(
                    vanillaPlacedKey("ore_diamond_buried"),
                    "lava_vein_diamond_buried",
                    () -> ModBlocks.LAVA_INFUSED_DIAMOND_ORE.get()));

    /**
     * Lazily built vanilla datapack lookups, used during datagen to read the
     * vanilla ore configurations and placement modifiers being wrapped.
     */
    private static volatile HolderLookup.Provider vanillaRegistries;

    /** Datapack registry builder used by DataGen for worldgen JSON. */
    public static final RegistrySetBuilder DATAPACK_REGISTRIES = new RegistrySetBuilder()
            .add(Registries.CONFIGURED_FEATURE, ModWorldgen::bootstrapConfigured)
            .add(Registries.PLACED_FEATURE, ModWorldgen::bootstrapPlaced)
            .add(NeoForgeRegistries.Keys.BIOME_MODIFIERS, ModWorldgen::bootstrapBiomeModifiers);

    private ModWorldgen() {}

    private static ResourceKey<ConfiguredFeature<?, ?>> configuredKey(String name) {
        return ResourceKey.create(
                Registries.CONFIGURED_FEATURE,
                Identifier.fromNamespaceAndPath(LavaInfused.MODID, name));
    }

    private static ResourceKey<PlacedFeature> placedKey(String name) {
        return ResourceKey.create(
                Registries.PLACED_FEATURE,
                Identifier.fromNamespaceAndPath(LavaInfused.MODID, name));
    }

    private static ResourceKey<PlacedFeature> vanillaPlacedKey(String name) {
        return ResourceKey.create(
                Registries.PLACED_FEATURE,
                Identifier.withDefaultNamespace(name));
    }

    private static ResourceKey<BiomeModifier> biomeModifierKey(String name) {
        return ResourceKey.create(
                NeoForgeRegistries.Keys.BIOME_MODIFIERS,
                Identifier.fromNamespaceAndPath(LavaInfused.MODID, name));
    }

    private static HolderLookup.Provider vanillaRegistries() {
        HolderLookup.Provider lookup = vanillaRegistries;
        if (lookup == null) {
            synchronized (ModWorldgen.class) {
                lookup = vanillaRegistries;
                if (lookup == null) {
                    lookup = VanillaRegistries.createLookup();
                    vanillaRegistries = lookup;
                }
            }
        }
        return lookup;
    }

    /** Bootstrap callback for configured features. */
    public static void bootstrapConfigured(BootstrapContext<ConfiguredFeature<?, ?>> context) {
        context.register(LAVA_INFUSED_STONE_FEATURE, new ConfiguredFeature<>(
                Feature.ORE,
                new OreConfiguration(
                        new BlockMatchTest(Blocks.STONE),
                        ModBlocks.LAVA_INFUSED_STONE.get().defaultBlockState(),
                        VEIN_SIZE)));

        context.register(LAVA_INFUSED_DEEPSLATE_FEATURE, new ConfiguredFeature<>(
                Feature.ORE,
                new OreConfiguration(
                        new BlockMatchTest(Blocks.DEEPSLATE),
                        ModBlocks.LAVA_INFUSED_DEEPSLATE.get().defaultBlockState(),
                        VEIN_SIZE)));

        HolderGetter<PlacedFeature> vanillaPlaced =
                vanillaRegistries().lookupOrThrow(Registries.PLACED_FEATURE);
        for (OreReplacement entry : ORE_REPLACEMENTS) {
            PlacedFeature vanillaFeature = vanillaPlaced.getOrThrow(entry.vanillaPlaced()).value();
            if (!(vanillaFeature.feature().value().config() instanceof OreConfiguration vanillaConfig)) {
                throw new IllegalStateException("Expected ore configuration for " + entry.vanillaPlaced());
            }
            context.register(configuredKey(entry.wrapperName()), new ConfiguredFeature<>(
                    ModFeatures.LAVA_VEIN_REPLACEMENT.get(),
                    new LavaVeinReplacementConfig(
                            vanillaConfig,
                            replacementConfiguration(vanillaConfig, entry.replacementBlock().get()),
                            LAVA_ORE_REPLACE_CHANCE)));
        }
    }

    private static OreConfiguration replacementConfiguration(
            OreConfiguration vanillaConfig, Block replacementBlock) {
        BlockState replacementState = replacementBlock.defaultBlockState();
        List<OreConfiguration.TargetBlockState> targets = vanillaConfig.targetStates.stream()
                .map(target -> OreConfiguration.target(target.target, replacementState))
                .toList();
        return new OreConfiguration(
                targets, vanillaConfig.size, vanillaConfig.discardChanceOnAirExposure);
    }

    /** Bootstrap callback for placed features. */
    public static void bootstrapPlaced(BootstrapContext<PlacedFeature> context) {
        HolderGetter<ConfiguredFeature<?, ?>> configured = context.lookup(Registries.CONFIGURED_FEATURE);

        context.register(LAVA_INFUSED_STONE_LOWER, new PlacedFeature(
                configured.getOrThrow(LAVA_INFUSED_STONE_FEATURE),
                orePlacement(
                        CountPlacement.of(2),
                        HeightRangePlacement.uniform(
                                VerticalAnchor.absolute(0),
                                VerticalAnchor.absolute(60)))));

        context.register(LAVA_INFUSED_STONE_UPPER, new PlacedFeature(
                configured.getOrThrow(LAVA_INFUSED_STONE_FEATURE),
                orePlacement(
                        RarityFilter.onAverageOnceEvery(6),
                        HeightRangePlacement.uniform(
                                VerticalAnchor.absolute(64),
                                VerticalAnchor.absolute(128)))));

        context.register(LAVA_INFUSED_DEEPSLATE, new PlacedFeature(
                configured.getOrThrow(LAVA_INFUSED_DEEPSLATE_FEATURE),
                orePlacement(
                        CountPlacement.of(2),
                        HeightRangePlacement.uniform(
                                VerticalAnchor.aboveBottom(0),
                                VerticalAnchor.absolute(0)))));

        HolderGetter<PlacedFeature> vanillaPlaced =
                vanillaRegistries().lookupOrThrow(Registries.PLACED_FEATURE);
        for (OreReplacement entry : ORE_REPLACEMENTS) {
            List<PlacementModifier> placement =
                    vanillaPlaced.getOrThrow(entry.vanillaPlaced()).value().placement();
            context.register(placedKey(entry.wrapperName()), new PlacedFeature(
                    configured.getOrThrow(configuredKey(entry.wrapperName())),
                    placement));
        }
    }

    /** Bootstrap callback for the overworld biome modifiers. */
    public static void bootstrapBiomeModifiers(BootstrapContext<BiomeModifier> context) {
        HolderGetter<Biome> biomes = context.lookup(Registries.BIOME);
        HolderGetter<PlacedFeature> placed = context.lookup(Registries.PLACED_FEATURE);
        var overworld = biomes.getOrThrow(BiomeTags.IS_OVERWORLD);

        context.register(ADD_LAVA_INFUSED_BLOCKS, new BiomeModifiers.AddFeaturesBiomeModifier(
                overworld,
                HolderSet.direct(
                        placed.getOrThrow(LAVA_INFUSED_STONE_LOWER),
                        placed.getOrThrow(LAVA_INFUSED_STONE_UPPER),
                        placed.getOrThrow(LAVA_INFUSED_DEEPSLATE)),
                GenerationStep.Decoration.UNDERGROUND_ORES));

        // Resolve vanilla feature keys through the bootstrap lookup so the
        // generated holders belong to this registry set and serialize as ids.
        var removeTargets = ORE_REPLACEMENTS.stream()
                .map(entry -> placed.getOrThrow(entry.vanillaPlaced()))
                .toList();
        context.register(REMOVE_VANILLA_ORES, new BiomeModifiers.RemoveFeaturesBiomeModifier(
                overworld,
                HolderSet.direct(removeTargets),
                Set.of(GenerationStep.Decoration.UNDERGROUND_ORES)));

        context.register(ADD_LAVA_INFUSED_ORES, new BiomeModifiers.AddFeaturesBiomeModifier(
                overworld,
                HolderSet.direct(ORE_REPLACEMENTS.stream()
                        .map(entry -> placed.getOrThrow(placedKey(entry.wrapperName())))
                        .toList()),
                GenerationStep.Decoration.UNDERGROUND_ORES));
    }

    private static List<PlacementModifier> orePlacement(
            PlacementModifier frequencyModifier,
            PlacementModifier heightRange) {
        return List.of(frequencyModifier, InSquarePlacement.spread(), heightRange, BiomeFilter.biome());
    }
}
