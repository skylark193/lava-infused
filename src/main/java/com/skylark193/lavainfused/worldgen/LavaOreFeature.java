package com.skylark193.lavainfused.worldgen;

import java.util.List;

import com.mojang.serialization.Codec;

import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration;

/**
 * Ore feature that delegates to vanilla {@link Feature#ORE}, choosing either the base targets or
 * the replacement targets based on {@link LavaOreConfiguration#chance()}.
 */
public class LavaOreFeature extends Feature<LavaOreConfiguration> {
    public LavaOreFeature(Codec<LavaOreConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<LavaOreConfiguration> context) {
        LavaOreConfiguration config = context.config();
        OreConfiguration base = config.base();
        List<OreConfiguration.TargetBlockState> chosenTargets = context.random().nextFloat() < config.chance()
                ? config.replacementTargets()
                : base.targetStates;
        OreConfiguration chosen = new OreConfiguration(chosenTargets, base.size, base.discardChanceOnAirExposure);
        FeaturePlaceContext<OreConfiguration> delegate = new FeaturePlaceContext<>(
                context.topFeature(),
                context.level(),
                context.chunkGenerator(),
                context.random(),
                context.origin(),
                chosen);
        return Feature.ORE.place(delegate);
    }
}
