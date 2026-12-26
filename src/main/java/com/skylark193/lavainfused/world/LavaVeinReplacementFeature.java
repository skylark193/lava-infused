package com.skylark193.lavainfused.world;

import com.mojang.serialization.Codec;

import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration;

/**
 * Replaces a vanilla ore vein with a Lava-Infused variant on a per-vein roll.
 *
 * <p>Biome modifiers remove the vanilla placed feature and add a wrapper placed
 * feature with the same placement modifiers. Each time the wrapper runs for a
 * vein position it rolls the configured chance and delegates to the vanilla
 * {@code minecraft:ore} feature with either the replacement or the original
 * ore configuration, preserving vanilla vein geometry and air-exposure
 * rules.</p>
 */
public final class LavaVeinReplacementFeature extends Feature<LavaVeinReplacementConfig> {
    public LavaVeinReplacementFeature(Codec<LavaVeinReplacementConfig> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<LavaVeinReplacementConfig> context) {
        LavaVeinReplacementConfig config = context.config();
        OreConfiguration selected = config.select(context.random().nextFloat());
        return Feature.ORE.place(
                selected, context.level(), context.chunkGenerator(), context.random(), context.origin());
    }
}
