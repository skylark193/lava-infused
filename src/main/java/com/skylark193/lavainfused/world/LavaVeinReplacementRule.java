package com.skylark193.lavainfused.world;

/**
 * Registry-free decision rule shared by the Lava-Infused vein replacement
 * feature and unit tests, kept out of {@link LavaVeinReplacementConfig} so
 * the decision logic can be tested without loading Minecraft bootstrap
 * classes.
 */
public final class LavaVeinReplacementRule {
    private LavaVeinReplacementRule() {
    }

    /**
     * Whether a uniform roll in {@code [0, 1)} selects the replacement vein.
     *
     * @param roll          uniform random roll in {@code [0, 1)}
     * @param replaceChance replacement probability in {@code [0, 1]}
     */
    public static boolean shouldReplace(float roll, float replaceChance) {
        return roll >= 0.0F && roll < 1.0F && roll < replaceChance;
    }
}
