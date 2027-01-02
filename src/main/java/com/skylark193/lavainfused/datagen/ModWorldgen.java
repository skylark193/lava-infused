package com.skylark193.lavainfused.datagen;

import java.util.List;
import java.util.Set;

import com.skylark193.lavainfused.LavaInfused;
import com.skylark193.lavainfused.registry.ModBlocks;
import com.skylark193.lavainfused.registry.ModFeatures;
import com.skylark193.lavainfused.worldgen.LavaOreConfiguration;

import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.placement.OrePlacements;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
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
import net.minecraft.world.level.levelgen.placement.RarityFilter;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockMatchTest;
import net.minecraft.world.level.levelgen.structure.templatesystem.TagMatchTest;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.BiomeModifiers;

public final class ModWorldgen {
    private static final float REPLACEMENT_CHANCE = 0.25F;

    public static final ResourceKey<ConfiguredFeature<?, ?>> LAVA_INFUSED_STONE_CONFIGURED = configuredKey("lava_infused_stone");
    public static final ResourceKey<ConfiguredFeature<?, ?>> LAVA_INFUSED_DEEPSLATE_CONFIGURED = configuredKey("lava_infused_deepslate");

    public static final ResourceKey<ConfiguredFeature<?, ?>> LAVA_INFUSED_COAL_ORE_UPPER_CONFIGURED = configuredKey("lava_infused_coal_ore_upper");
    public static final ResourceKey<ConfiguredFeature<?, ?>> LAVA_INFUSED_COAL_ORE_LOWER_CONFIGURED = configuredKey("lava_infused_coal_ore_lower");
    public static final ResourceKey<ConfiguredFeature<?, ?>> LAVA_INFUSED_REDSTONE_ORE_CONFIGURED = configuredKey("lava_infused_redstone_ore");
    public static final ResourceKey<ConfiguredFeature<?, ?>> LAVA_INFUSED_LAPIS_ORE_CONFIGURED = configuredKey("lava_infused_lapis_ore");
    public static final ResourceKey<ConfiguredFeature<?, ?>> LAVA_INFUSED_LAPIS_ORE_BURIED_CONFIGURED = configuredKey("lava_infused_lapis_ore_buried");
    public static final ResourceKey<ConfiguredFeature<?, ?>> LAVA_INFUSED_DIAMOND_ORE_CONFIGURED = configuredKey("lava_infused_diamond_ore");
    public static final ResourceKey<ConfiguredFeature<?, ?>> LAVA_INFUSED_DIAMOND_ORE_MEDIUM_CONFIGURED = configuredKey("lava_infused_diamond_ore_medium");
    public static final ResourceKey<ConfiguredFeature<?, ?>> LAVA_INFUSED_DIAMOND_ORE_LARGE_CONFIGURED = configuredKey("lava_infused_diamond_ore_large");
    public static final ResourceKey<ConfiguredFeature<?, ?>> LAVA_INFUSED_DIAMOND_ORE_BURIED_CONFIGURED = configuredKey("lava_infused_diamond_ore_buried");
    public static final ResourceKey<ConfiguredFeature<?, ?>> LAVA_INFUSED_IRON_ORE_CONFIGURED = configuredKey("lava_infused_iron_ore");
    public static final ResourceKey<ConfiguredFeature<?, ?>> LAVA_INFUSED_IRON_ORE_SMALL_CONFIGURED = configuredKey("lava_infused_iron_ore_small");
    public static final ResourceKey<ConfiguredFeature<?, ?>> LAVA_INFUSED_GOLD_ORE_CONFIGURED = configuredKey("lava_infused_gold_ore");
    public static final ResourceKey<ConfiguredFeature<?, ?>> LAVA_INFUSED_GOLD_ORE_BURIED_CONFIGURED = configuredKey("lava_infused_gold_ore_buried");

    public static final ResourceKey<PlacedFeature> LAVA_INFUSED_STONE_UPPER = placedKey("lava_infused_stone_upper");
    public static final ResourceKey<PlacedFeature> LAVA_INFUSED_STONE_LOWER = placedKey("lava_infused_stone_lower");
    public static final ResourceKey<PlacedFeature> LAVA_INFUSED_DEEPSLATE = placedKey("lava_infused_deepslate");

    public static final ResourceKey<PlacedFeature> LAVA_INFUSED_COAL_ORE_UPPER = placedKey("lava_infused_coal_ore_upper");
    public static final ResourceKey<PlacedFeature> LAVA_INFUSED_COAL_ORE_LOWER = placedKey("lava_infused_coal_ore_lower");
    public static final ResourceKey<PlacedFeature> LAVA_INFUSED_REDSTONE_ORE = placedKey("lava_infused_redstone_ore");
    public static final ResourceKey<PlacedFeature> LAVA_INFUSED_REDSTONE_ORE_LOWER = placedKey("lava_infused_redstone_ore_lower");
    public static final ResourceKey<PlacedFeature> LAVA_INFUSED_LAPIS_ORE = placedKey("lava_infused_lapis_ore");
    public static final ResourceKey<PlacedFeature> LAVA_INFUSED_LAPIS_ORE_BURIED = placedKey("lava_infused_lapis_ore_buried");
    public static final ResourceKey<PlacedFeature> LAVA_INFUSED_DIAMOND_ORE = placedKey("lava_infused_diamond_ore");
    public static final ResourceKey<PlacedFeature> LAVA_INFUSED_DIAMOND_ORE_MEDIUM = placedKey("lava_infused_diamond_ore_medium");
    public static final ResourceKey<PlacedFeature> LAVA_INFUSED_DIAMOND_ORE_LARGE = placedKey("lava_infused_diamond_ore_large");
    public static final ResourceKey<PlacedFeature> LAVA_INFUSED_DIAMOND_ORE_BURIED = placedKey("lava_infused_diamond_ore_buried");
    public static final ResourceKey<PlacedFeature> LAVA_INFUSED_IRON_ORE_UPPER = placedKey("lava_infused_iron_ore_upper");
    public static final ResourceKey<PlacedFeature> LAVA_INFUSED_IRON_ORE_MIDDLE = placedKey("lava_infused_iron_ore_middle");
    public static final ResourceKey<PlacedFeature> LAVA_INFUSED_IRON_ORE_SMALL = placedKey("lava_infused_iron_ore_small");
    public static final ResourceKey<PlacedFeature> LAVA_INFUSED_GOLD_ORE_EXTRA = placedKey("lava_infused_gold_ore_extra");
    public static final ResourceKey<PlacedFeature> LAVA_INFUSED_GOLD_ORE = placedKey("lava_infused_gold_ore");
    public static final ResourceKey<PlacedFeature> LAVA_INFUSED_GOLD_ORE_LOWER = placedKey("lava_infused_gold_ore_lower");

    public static final ResourceKey<BiomeModifier> ADD_LAVA_INFUSED_ORES = ResourceKey.create(
            net.neoforged.neoforge.registries.NeoForgeRegistries.Keys.BIOME_MODIFIERS,
            Identifier.fromNamespaceAndPath(LavaInfused.MODID, "add_lava_infused_ores"));
    public static final ResourceKey<BiomeModifier> REMOVE_VANILLA_ORES = ResourceKey.create(
            net.neoforged.neoforge.registries.NeoForgeRegistries.Keys.BIOME_MODIFIERS,
            Identifier.fromNamespaceAndPath(LavaInfused.MODID, "remove_vanilla_ores"));
    public static final ResourceKey<BiomeModifier> ADD_LAVA_INFUSED_REPLACEMENT_ORES = ResourceKey.create(
            net.neoforged.neoforge.registries.NeoForgeRegistries.Keys.BIOME_MODIFIERS,
            Identifier.fromNamespaceAndPath(LavaInfused.MODID, "add_lava_infused_replacement_ores"));

    private ModWorldgen() {
    }

    private static ResourceKey<ConfiguredFeature<?, ?>> configuredKey(String name) {
        return ResourceKey.create(Registries.CONFIGURED_FEATURE, Identifier.fromNamespaceAndPath(LavaInfused.MODID, name));
    }

    private static ResourceKey<PlacedFeature> placedKey(String name) {
        return ResourceKey.create(Registries.PLACED_FEATURE, Identifier.fromNamespaceAndPath(LavaInfused.MODID, name));
    }

    private static LavaOreConfiguration lavaOre(Block stoneOre, Block deepslateOre, Block replacementOre, int size, float discard) {
        TagMatchTest stoneReplaceables = new TagMatchTest(BlockTags.STONE_ORE_REPLACEABLES);
        TagMatchTest deepslateReplaceables = new TagMatchTest(BlockTags.DEEPSLATE_ORE_REPLACEABLES);
        OreConfiguration base = new OreConfiguration(
                List.of(
                        OreConfiguration.target(stoneReplaceables, stoneOre.defaultBlockState()),
                        OreConfiguration.target(deepslateReplaceables, deepslateOre.defaultBlockState())),
                size,
                discard);
        List<OreConfiguration.TargetBlockState> replacementTargets = List.of(
                OreConfiguration.target(stoneReplaceables, replacementOre.defaultBlockState()),
                OreConfiguration.target(deepslateReplaceables, replacementOre.defaultBlockState()));
        return new LavaOreConfiguration(base, replacementTargets, REPLACEMENT_CHANCE);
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

        context.register(LAVA_INFUSED_COAL_ORE_UPPER_CONFIGURED, new ConfiguredFeature<>(
                ModFeatures.LAVA_ORE.get(),
                lavaOre(Blocks.COAL_ORE, Blocks.DEEPSLATE_COAL_ORE, ModBlocks.LAVA_INFUSED_COAL_ORE.get(), 17, 0.0F)));
        context.register(LAVA_INFUSED_COAL_ORE_LOWER_CONFIGURED, new ConfiguredFeature<>(
                ModFeatures.LAVA_ORE.get(),
                lavaOre(Blocks.COAL_ORE, Blocks.DEEPSLATE_COAL_ORE, ModBlocks.LAVA_INFUSED_COAL_ORE.get(), 17, 0.5F)));
        context.register(LAVA_INFUSED_REDSTONE_ORE_CONFIGURED, new ConfiguredFeature<>(
                ModFeatures.LAVA_ORE.get(),
                lavaOre(Blocks.REDSTONE_ORE, Blocks.DEEPSLATE_REDSTONE_ORE, ModBlocks.LAVA_INFUSED_REDSTONE_ORE.get(), 8, 0.0F)));
        context.register(LAVA_INFUSED_LAPIS_ORE_CONFIGURED, new ConfiguredFeature<>(
                ModFeatures.LAVA_ORE.get(),
                lavaOre(Blocks.LAPIS_ORE, Blocks.DEEPSLATE_LAPIS_ORE, ModBlocks.LAVA_INFUSED_LAPIS_ORE.get(), 7, 0.0F)));
        context.register(LAVA_INFUSED_LAPIS_ORE_BURIED_CONFIGURED, new ConfiguredFeature<>(
                ModFeatures.LAVA_ORE.get(),
                lavaOre(Blocks.LAPIS_ORE, Blocks.DEEPSLATE_LAPIS_ORE, ModBlocks.LAVA_INFUSED_LAPIS_ORE.get(), 7, 1.0F)));
        context.register(LAVA_INFUSED_DIAMOND_ORE_CONFIGURED, new ConfiguredFeature<>(
                ModFeatures.LAVA_ORE.get(),
                lavaOre(Blocks.DIAMOND_ORE, Blocks.DEEPSLATE_DIAMOND_ORE, ModBlocks.LAVA_INFUSED_DIAMOND_ORE.get(), 4, 0.5F)));
        context.register(LAVA_INFUSED_DIAMOND_ORE_MEDIUM_CONFIGURED, new ConfiguredFeature<>(
                ModFeatures.LAVA_ORE.get(),
                lavaOre(Blocks.DIAMOND_ORE, Blocks.DEEPSLATE_DIAMOND_ORE, ModBlocks.LAVA_INFUSED_DIAMOND_ORE.get(), 8, 0.5F)));
        context.register(LAVA_INFUSED_DIAMOND_ORE_LARGE_CONFIGURED, new ConfiguredFeature<>(
                ModFeatures.LAVA_ORE.get(),
                lavaOre(Blocks.DIAMOND_ORE, Blocks.DEEPSLATE_DIAMOND_ORE, ModBlocks.LAVA_INFUSED_DIAMOND_ORE.get(), 12, 0.7F)));
        context.register(LAVA_INFUSED_DIAMOND_ORE_BURIED_CONFIGURED, new ConfiguredFeature<>(
                ModFeatures.LAVA_ORE.get(),
                lavaOre(Blocks.DIAMOND_ORE, Blocks.DEEPSLATE_DIAMOND_ORE, ModBlocks.LAVA_INFUSED_DIAMOND_ORE.get(), 8, 1.0F)));
        context.register(LAVA_INFUSED_IRON_ORE_CONFIGURED, new ConfiguredFeature<>(
                ModFeatures.LAVA_ORE.get(),
                lavaOre(Blocks.IRON_ORE, Blocks.DEEPSLATE_IRON_ORE, ModBlocks.LAVA_INFUSED_IRON_ORE.get(), 9, 0.0F)));
        context.register(LAVA_INFUSED_IRON_ORE_SMALL_CONFIGURED, new ConfiguredFeature<>(
                ModFeatures.LAVA_ORE.get(),
                lavaOre(Blocks.IRON_ORE, Blocks.DEEPSLATE_IRON_ORE, ModBlocks.LAVA_INFUSED_IRON_ORE.get(), 4, 0.0F)));
        context.register(LAVA_INFUSED_GOLD_ORE_CONFIGURED, new ConfiguredFeature<>(
                ModFeatures.LAVA_ORE.get(),
                lavaOre(Blocks.GOLD_ORE, Blocks.DEEPSLATE_GOLD_ORE, ModBlocks.LAVA_INFUSED_GOLD_ORE.get(), 9, 0.0F)));
        context.register(LAVA_INFUSED_GOLD_ORE_BURIED_CONFIGURED, new ConfiguredFeature<>(
                ModFeatures.LAVA_ORE.get(),
                lavaOre(Blocks.GOLD_ORE, Blocks.DEEPSLATE_GOLD_ORE, ModBlocks.LAVA_INFUSED_GOLD_ORE.get(), 9, 0.5F)));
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

        context.register(LAVA_INFUSED_COAL_ORE_UPPER, new PlacedFeature(
                configuredFeatures.getOrThrow(LAVA_INFUSED_COAL_ORE_UPPER_CONFIGURED),
                List.of(
                        CountPlacement.of(30),
                        InSquarePlacement.spread(),
                        HeightRangePlacement.uniform(VerticalAnchor.absolute(136), VerticalAnchor.top()),
                        BiomeFilter.biome())));
        context.register(LAVA_INFUSED_COAL_ORE_LOWER, new PlacedFeature(
                configuredFeatures.getOrThrow(LAVA_INFUSED_COAL_ORE_LOWER_CONFIGURED),
                List.of(
                        CountPlacement.of(20),
                        InSquarePlacement.spread(),
                        HeightRangePlacement.triangle(VerticalAnchor.absolute(0), VerticalAnchor.absolute(192)),
                        BiomeFilter.biome())));
        context.register(LAVA_INFUSED_REDSTONE_ORE, new PlacedFeature(
                configuredFeatures.getOrThrow(LAVA_INFUSED_REDSTONE_ORE_CONFIGURED),
                List.of(
                        CountPlacement.of(4),
                        InSquarePlacement.spread(),
                        HeightRangePlacement.uniform(VerticalAnchor.bottom(), VerticalAnchor.absolute(15)),
                        BiomeFilter.biome())));
        context.register(LAVA_INFUSED_REDSTONE_ORE_LOWER, new PlacedFeature(
                configuredFeatures.getOrThrow(LAVA_INFUSED_REDSTONE_ORE_CONFIGURED),
                List.of(
                        CountPlacement.of(8),
                        InSquarePlacement.spread(),
                        HeightRangePlacement.triangle(VerticalAnchor.aboveBottom(-32), VerticalAnchor.aboveBottom(32)),
                        BiomeFilter.biome())));
        context.register(LAVA_INFUSED_LAPIS_ORE, new PlacedFeature(
                configuredFeatures.getOrThrow(LAVA_INFUSED_LAPIS_ORE_CONFIGURED),
                List.of(
                        CountPlacement.of(2),
                        InSquarePlacement.spread(),
                        HeightRangePlacement.triangle(VerticalAnchor.absolute(-32), VerticalAnchor.absolute(32)),
                        BiomeFilter.biome())));
        context.register(LAVA_INFUSED_LAPIS_ORE_BURIED, new PlacedFeature(
                configuredFeatures.getOrThrow(LAVA_INFUSED_LAPIS_ORE_BURIED_CONFIGURED),
                List.of(
                        CountPlacement.of(4),
                        InSquarePlacement.spread(),
                        HeightRangePlacement.uniform(VerticalAnchor.bottom(), VerticalAnchor.absolute(64)),
                        BiomeFilter.biome())));
        context.register(LAVA_INFUSED_DIAMOND_ORE, new PlacedFeature(
                configuredFeatures.getOrThrow(LAVA_INFUSED_DIAMOND_ORE_CONFIGURED),
                List.of(
                        CountPlacement.of(7),
                        InSquarePlacement.spread(),
                        HeightRangePlacement.triangle(VerticalAnchor.aboveBottom(-80), VerticalAnchor.aboveBottom(80)),
                        BiomeFilter.biome())));
        context.register(LAVA_INFUSED_DIAMOND_ORE_MEDIUM, new PlacedFeature(
                configuredFeatures.getOrThrow(LAVA_INFUSED_DIAMOND_ORE_MEDIUM_CONFIGURED),
                List.of(
                        CountPlacement.of(2),
                        InSquarePlacement.spread(),
                        HeightRangePlacement.uniform(VerticalAnchor.absolute(-64), VerticalAnchor.absolute(-4)),
                        BiomeFilter.biome())));
        context.register(LAVA_INFUSED_DIAMOND_ORE_LARGE, new PlacedFeature(
                configuredFeatures.getOrThrow(LAVA_INFUSED_DIAMOND_ORE_LARGE_CONFIGURED),
                List.of(
                        RarityFilter.onAverageOnceEvery(9),
                        InSquarePlacement.spread(),
                        HeightRangePlacement.triangle(VerticalAnchor.aboveBottom(-80), VerticalAnchor.aboveBottom(80)),
                        BiomeFilter.biome())));
        context.register(LAVA_INFUSED_DIAMOND_ORE_BURIED, new PlacedFeature(
                configuredFeatures.getOrThrow(LAVA_INFUSED_DIAMOND_ORE_BURIED_CONFIGURED),
                List.of(
                        CountPlacement.of(4),
                        InSquarePlacement.spread(),
                        HeightRangePlacement.triangle(VerticalAnchor.aboveBottom(-80), VerticalAnchor.aboveBottom(80)),
                        BiomeFilter.biome())));
        context.register(LAVA_INFUSED_IRON_ORE_UPPER, new PlacedFeature(
                configuredFeatures.getOrThrow(LAVA_INFUSED_IRON_ORE_CONFIGURED),
                List.of(
                        CountPlacement.of(90),
                        InSquarePlacement.spread(),
                        HeightRangePlacement.triangle(VerticalAnchor.absolute(80), VerticalAnchor.absolute(384)),
                        BiomeFilter.biome())));
        context.register(LAVA_INFUSED_IRON_ORE_MIDDLE, new PlacedFeature(
                configuredFeatures.getOrThrow(LAVA_INFUSED_IRON_ORE_CONFIGURED),
                List.of(
                        CountPlacement.of(10),
                        InSquarePlacement.spread(),
                        HeightRangePlacement.triangle(VerticalAnchor.absolute(-24), VerticalAnchor.absolute(56)),
                        BiomeFilter.biome())));
        context.register(LAVA_INFUSED_IRON_ORE_SMALL, new PlacedFeature(
                configuredFeatures.getOrThrow(LAVA_INFUSED_IRON_ORE_SMALL_CONFIGURED),
                List.of(
                        CountPlacement.of(10),
                        InSquarePlacement.spread(),
                        HeightRangePlacement.uniform(VerticalAnchor.bottom(), VerticalAnchor.absolute(72)),
                        BiomeFilter.biome())));
        context.register(LAVA_INFUSED_GOLD_ORE_EXTRA, new PlacedFeature(
                configuredFeatures.getOrThrow(LAVA_INFUSED_GOLD_ORE_CONFIGURED),
                List.of(
                        CountPlacement.of(50),
                        InSquarePlacement.spread(),
                        HeightRangePlacement.uniform(VerticalAnchor.absolute(32), VerticalAnchor.absolute(256)),
                        BiomeFilter.biome())));
        context.register(LAVA_INFUSED_GOLD_ORE, new PlacedFeature(
                configuredFeatures.getOrThrow(LAVA_INFUSED_GOLD_ORE_BURIED_CONFIGURED),
                List.of(
                        CountPlacement.of(4),
                        InSquarePlacement.spread(),
                        HeightRangePlacement.triangle(VerticalAnchor.absolute(-64), VerticalAnchor.absolute(32)),
                        BiomeFilter.biome())));
        context.register(LAVA_INFUSED_GOLD_ORE_LOWER, new PlacedFeature(
                configuredFeatures.getOrThrow(LAVA_INFUSED_GOLD_ORE_BURIED_CONFIGURED),
                List.of(
                        CountPlacement.of(UniformInt.of(0, 1)),
                        InSquarePlacement.spread(),
                        HeightRangePlacement.uniform(VerticalAnchor.absolute(-64), VerticalAnchor.absolute(-48)),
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

        context.register(REMOVE_VANILLA_ORES, new BiomeModifiers.RemoveFeaturesBiomeModifier(
                overworldBiomes,
                HolderSet.direct(
                        placedFeatures.getOrThrow(OrePlacements.ORE_COAL_UPPER),
                        placedFeatures.getOrThrow(OrePlacements.ORE_COAL_LOWER),
                        placedFeatures.getOrThrow(OrePlacements.ORE_REDSTONE),
                        placedFeatures.getOrThrow(OrePlacements.ORE_REDSTONE_LOWER),
                        placedFeatures.getOrThrow(OrePlacements.ORE_LAPIS),
                        placedFeatures.getOrThrow(OrePlacements.ORE_LAPIS_BURIED),
                        placedFeatures.getOrThrow(OrePlacements.ORE_DIAMOND),
                        placedFeatures.getOrThrow(OrePlacements.ORE_DIAMOND_MEDIUM),
                        placedFeatures.getOrThrow(OrePlacements.ORE_DIAMOND_LARGE),
                        placedFeatures.getOrThrow(OrePlacements.ORE_DIAMOND_BURIED),
                        placedFeatures.getOrThrow(OrePlacements.ORE_IRON_UPPER),
                        placedFeatures.getOrThrow(OrePlacements.ORE_IRON_MIDDLE),
                        placedFeatures.getOrThrow(OrePlacements.ORE_IRON_SMALL),
                        placedFeatures.getOrThrow(OrePlacements.ORE_GOLD),
                        placedFeatures.getOrThrow(OrePlacements.ORE_GOLD_LOWER),
                        placedFeatures.getOrThrow(OrePlacements.ORE_GOLD_EXTRA)),
                Set.of(GenerationStep.Decoration.UNDERGROUND_ORES)));

        context.register(ADD_LAVA_INFUSED_REPLACEMENT_ORES, new BiomeModifiers.AddFeaturesBiomeModifier(
                overworldBiomes,
                HolderSet.direct(
                        placedFeatures.getOrThrow(LAVA_INFUSED_COAL_ORE_UPPER),
                        placedFeatures.getOrThrow(LAVA_INFUSED_COAL_ORE_LOWER),
                        placedFeatures.getOrThrow(LAVA_INFUSED_REDSTONE_ORE),
                        placedFeatures.getOrThrow(LAVA_INFUSED_REDSTONE_ORE_LOWER),
                        placedFeatures.getOrThrow(LAVA_INFUSED_LAPIS_ORE),
                        placedFeatures.getOrThrow(LAVA_INFUSED_LAPIS_ORE_BURIED),
                        placedFeatures.getOrThrow(LAVA_INFUSED_DIAMOND_ORE),
                        placedFeatures.getOrThrow(LAVA_INFUSED_DIAMOND_ORE_MEDIUM),
                        placedFeatures.getOrThrow(LAVA_INFUSED_DIAMOND_ORE_LARGE),
                        placedFeatures.getOrThrow(LAVA_INFUSED_DIAMOND_ORE_BURIED),
                        placedFeatures.getOrThrow(LAVA_INFUSED_IRON_ORE_UPPER),
                        placedFeatures.getOrThrow(LAVA_INFUSED_IRON_ORE_MIDDLE),
                        placedFeatures.getOrThrow(LAVA_INFUSED_IRON_ORE_SMALL),
                        placedFeatures.getOrThrow(LAVA_INFUSED_GOLD_ORE_EXTRA),
                        placedFeatures.getOrThrow(LAVA_INFUSED_GOLD_ORE),
                        placedFeatures.getOrThrow(LAVA_INFUSED_GOLD_ORE_LOWER)),
                GenerationStep.Decoration.UNDERGROUND_ORES));
    }
}
