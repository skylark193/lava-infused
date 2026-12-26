package com.skylark193.lavainfused.world;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration;

/**
 * Configuration for a Lava-Infused vein replacement feature.
 *
 * <p>Each vein placement rolls once against {@link #replaceChance()}: on a hit
 * the {@link #replacement()} ore configuration is generated instead of the
 * {@link #vanilla()} one. Both configurations share the vanilla vein's size
 * and air-exposure discard chance so replaced veins keep the same shape.</p>
 */
public record LavaVeinReplacementConfig(
        OreConfiguration vanilla,
        OreConfiguration replacement,
        float replaceChance) implements FeatureConfiguration {
    public static final Codec<LavaVeinReplacementConfig> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            OreConfiguration.CODEC.fieldOf("vanilla").forGetter(LavaVeinReplacementConfig::vanilla),
            OreConfiguration.CODEC.fieldOf("replacement").forGetter(LavaVeinReplacementConfig::replacement),
            Codec.floatRange(0.0F, 1.0F).fieldOf("replace_chance").forGetter(LavaVeinReplacementConfig::replaceChance))
            .apply(instance, LavaVeinReplacementConfig::new));

    public LavaVeinReplacementConfig {
        if (replaceChance < 0.0F || replaceChance > 1.0F) {
            throw new IllegalArgumentException("replaceChance must be in [0, 1], got " + replaceChance);
        }
    }

    /** Whether a uniform roll in {@code [0, 1)} produces the replacement vein. */
    public static boolean shouldReplace(float roll, float replaceChance) {
        return LavaVeinReplacementRule.shouldReplace(roll, replaceChance);
    }

    /** Selects the ore configuration to generate for the given uniform roll. */
    public OreConfiguration select(float roll) {
        return shouldReplace(roll, this.replaceChance) ? this.replacement : this.vanilla;
    }
}
