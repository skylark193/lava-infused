package com.skylark193.lavainfused.worldgen;

import java.util.List;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration;

/**
 * Wraps a vanilla ore configuration and, with a configurable chance, swaps its target states for
 * replacement targets (e.g. Lava-Infused ores). The base size and discard-on-air-exposure values
 * are always preserved so the replacement vein matches the vanilla vein shape.
 */
public record LavaOreConfiguration(
        OreConfiguration base,
        List<OreConfiguration.TargetBlockState> replacementTargets,
        float chance) implements FeatureConfiguration {
    public static final Codec<LavaOreConfiguration> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            OreConfiguration.CODEC.fieldOf("base").forGetter(LavaOreConfiguration::base),
            Codec.list(OreConfiguration.TargetBlockState.CODEC).fieldOf("replacement_targets").forGetter(LavaOreConfiguration::replacementTargets),
            Codec.floatRange(0.0F, 1.0F).fieldOf("chance").forGetter(LavaOreConfiguration::chance)
    ).apply(instance, LavaOreConfiguration::new));

    public LavaOreConfiguration {
        replacementTargets = List.copyOf(replacementTargets);
        chance = Math.max(0.0F, Math.min(1.0F, chance));
    }
}
