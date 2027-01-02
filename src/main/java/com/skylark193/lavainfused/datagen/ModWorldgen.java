package com.skylark193.lavainfused.datagen;

import java.util.List;

import com.skylark193.lavainfused.LavaInfused;
import com.skylark193.lavainfused.registry.ModBlocks;

import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderSet;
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

public final class ModWorldgen {
    public static final ResourceKey<ConfiguredFeature<?, ?>> LAVA_INFUSED_STONE_CONFIGURED = configuredKey("lava_infused_stone");
    public static final ResourceKey<ConfiguredFeature<?, ?>> LAVA_INFUSED_DEEPSLATE_CONFIGURED = configuredKey("lava_infused_deepslate");

    public static final ResourceKey<PlacedFeature> LAVA_INFUSED_STONE_UPPER = placedKey("lava_infused_stone_upper");
    public static final ResourceKey<PlacedFeature> LAVA_INFUSED_STONE_LOWER = placedKey("lava_infused_stone_lower");
    public static final ResourceKey<PlacedFeature> LAVA_INFUSED_DEEPSLATE = placedKey("lava_infused_deepslate");

    public static final ResourceKey<BiomeModifier> ADD_LAVA_INFUSED_ORES = ResourceKey.create(
            net.neoforged.neoforge.registries.NeoForgeRegistries.Keys.BIOME_MODIFIERS,
            Identifier.fromNamespaceAndPath(LavaInfused.MODID, "add_lava_infused_ores"));

    private ModWorldgen() {
    }

    private static ResourceKey<ConfiguredFeature<?, ?>> configuredKey(String name) {
        return ResourceKey.create(Registries.CONFIGURED_FEATURE, Identifier.fromNamespaceAndPath(LavaInfused.MODID, name));
    }

    private static ResourceKey<PlacedFeature> placedKey(String name) {
        return ResourceKey.create(Registries.PLACED_FEATURE, Identifier.fromNamespaceAndPath(LavaInfused.MODID, name));
    }

    public static void bootstrapConfigured(BootstrapContext<ConfiguredFeature<?, ?>> context) {
        context.register(LAVA_INFUSED_STONE_CONFIGURED, new ConfiguredFeature<>(
                Feature.ORE,
                new OreConfiguration(
                        new BlockMatchTest(Blocks.STONE),
                        ModBlocks.LAVA_INFUSED_STONE.get().defaultBlockState(),
                        64,
                        0.0F)));
        context.register(LAVA_INFUSED_DEEPSLATE_CONFIGURED, new ConfiguredFeature<>(
                Feature.ORE,
                new OreConfiguration(
                        new BlockMatchTest(Blocks.DEEPSLATE),
                        ModBlocks.LAVA_INFUSED_DEEPSLATE.get().defaultBlockState(),
                        64,
                        0.0F)));
    }

    public static void bootstrapPlaced(BootstrapContext<PlacedFeature> context) {
        HolderGetter<ConfiguredFeature<?, ?>> configuredFeatures = context.lookup(Registries.CONFIGURED_FEATURE);

        context.register(LAVA_INFUSED_STONE_UPPER, new PlacedFeature(
                configuredFeatures.getOrThrow(LAVA_INFUSED_STONE_CONFIGURED),
                List.of(
                        RarityFilter.onAverageOnceEvery(6),
                        InSquarePlacement.spread(),
                        HeightRangePlacement.uniform(VerticalAnchor.absolute(64), VerticalAnchor.absolute(128)),
                        BiomeFilter.biome())));
        context.register(LAVA_INFUSED_STONE_LOWER, new PlacedFeature(
                configuredFeatures.getOrThrow(LAVA_INFUSED_STONE_CONFIGURED),
                List.of(
                        CountPlacement.of(2),
                        InSquarePlacement.spread(),
                        HeightRangePlacement.uniform(VerticalAnchor.absolute(0), VerticalAnchor.absolute(60)),
                        BiomeFilter.biome())));
        context.register(LAVA_INFUSED_DEEPSLATE, new PlacedFeature(
                configuredFeatures.getOrThrow(LAVA_INFUSED_DEEPSLATE_CONFIGURED),
                List.of(
                        CountPlacement.of(2),
                        InSquarePlacement.spread(),
                        HeightRangePlacement.uniform(VerticalAnchor.bottom(), VerticalAnchor.absolute(0)),
                        BiomeFilter.biome())));
    }

    public static void bootstrapBiomeModifiers(BootstrapContext<BiomeModifier> context) {
        HolderGetter<PlacedFeature> placedFeatures = context.lookup(Registries.PLACED_FEATURE);
        HolderSet.Named<Biome> overworldBiomes = context.lookup(Registries.BIOME).getOrThrow(BiomeTags.IS_OVERWORLD);

        context.register(ADD_LAVA_INFUSED_ORES, new BiomeModifiers.AddFeaturesBiomeModifier(
                overworldBiomes,
                HolderSet.direct(
                        placedFeatures.getOrThrow(LAVA_INFUSED_STONE_UPPER),
                        placedFeatures.getOrThrow(LAVA_INFUSED_STONE_LOWER),
                        placedFeatures.getOrThrow(LAVA_INFUSED_DEEPSLATE)),
                GenerationStep.Decoration.UNDERGROUND_ORES));
    }
}
