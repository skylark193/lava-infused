package com.skylark193.lavainfused.world;

import java.util.List;

import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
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
 * Chunk-generation worldgen data for Lava-Infused Stone and Deepslate.
 *
 * <p>Vein sizes, counts, and height bands mirror vanilla granite/tuff-style
 * ore placement. Lava-Infused Stone targets only {@code minecraft:stone} and
 * Lava-Infused Deepslate targets only {@code minecraft:deepslate}.</p>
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
            ResourceKey.create(
                    NeoForgeRegistries.Keys.BIOME_MODIFIERS,
                    Identifier.fromNamespaceAndPath(LavaInfused.MODID, "add_lava_infused_blocks"));

    private static final int VEIN_SIZE = 64;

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
    }

    /** Bootstrap callback for the overworld biome modifier. */
    public static void bootstrapBiomeModifiers(BootstrapContext<BiomeModifier> context) {
        HolderGetter<Biome> biomes = context.lookup(Registries.BIOME);
        HolderGetter<PlacedFeature> placed = context.lookup(Registries.PLACED_FEATURE);

        context.register(ADD_LAVA_INFUSED_BLOCKS, new BiomeModifiers.AddFeaturesBiomeModifier(
                biomes.getOrThrow(BiomeTags.IS_OVERWORLD),
                HolderSet.direct(
                        placed.getOrThrow(LAVA_INFUSED_STONE_LOWER),
                        placed.getOrThrow(LAVA_INFUSED_STONE_UPPER),
                        placed.getOrThrow(LAVA_INFUSED_DEEPSLATE)),
                GenerationStep.Decoration.UNDERGROUND_ORES));
    }

    private static List<PlacementModifier> orePlacement(
            PlacementModifier frequencyModifier,
            PlacementModifier heightRange) {
        return List.of(frequencyModifier, InSquarePlacement.spread(), heightRange, BiomeFilter.biome());
    }
}
