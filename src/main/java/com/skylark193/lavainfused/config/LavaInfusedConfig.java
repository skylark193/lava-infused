package com.skylark193.lavainfused.config;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Common configuration for Lava-Infused.
 *
 * <p>All retroactive generation options default to {@code false}. A type of
 * retroactive generation only runs when both the master toggle and that
 * type's toggle are enabled.</p>
 */
public final class LavaInfusedConfig {
    /** Prefix for configuration translation keys. */
    public static final String TRANSLATION_PREFIX = "lavainfused.configuration.";

    public static final ModConfigSpec SPEC;

    /** Master toggle for retroactive generation in existing chunks. */
    public static final ModConfigSpec.BooleanValue RETROACTIVE_GENERATION;

    /** Allows retroactive stone generation in existing chunks. */
    public static final ModConfigSpec.BooleanValue RETROACTIVE_STONE_GENERATION;

    /** Allows retroactive deepslate generation in existing chunks. */
    public static final ModConfigSpec.BooleanValue RETROACTIVE_DEEPSLATE_GENERATION;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();

        RETROACTIVE_GENERATION = builder
                .comment("Master toggle for retroactive generation in existing chunks.",
                        "When disabled, neither retroactive stone nor retroactive deepslate generation runs.")
                .translation(TRANSLATION_PREFIX + "retroactive_generation")
                .define("retroactiveGeneration", false);

        RETROACTIVE_STONE_GENERATION = builder
                .comment("Allows retroactive Lava-Infused Stone generation in existing chunks.",
                        "Only takes effect when retroactiveGeneration is also enabled.")
                .translation(TRANSLATION_PREFIX + "retroactive_stone_generation")
                .define("retroactiveStoneGeneration", false);

        RETROACTIVE_DEEPSLATE_GENERATION = builder
                .comment("Allows retroactive Lava-Infused Deepslate generation in existing chunks.",
                        "Only takes effect when retroactiveGeneration is also enabled.")
                .translation(TRANSLATION_PREFIX + "retroactive_deepslate_generation")
                .define("retroactiveDeepslateGeneration", false);

        SPEC = builder.build();
    }

    private LavaInfusedConfig() {}

    /**
     * Returns whether a retroactive generation type is allowed by both its
     * master toggle and its specific toggle.
     */
    public static boolean isRetroactiveGenerationEnabled(boolean masterEnabled, boolean typeEnabled) {
        return masterEnabled && typeEnabled;
    }

    /** Returns whether retroactive stone generation is currently enabled. */
    public static boolean shouldRetroactivelyGenerateStone() {
        return isRetroactiveGenerationEnabled(
                RETROACTIVE_GENERATION.get(),
                RETROACTIVE_STONE_GENERATION.get());
    }

    /** Returns whether retroactive deepslate generation is currently enabled. */
    public static boolean shouldRetroactivelyGenerateDeepslate() {
        return isRetroactiveGenerationEnabled(
                RETROACTIVE_GENERATION.get(),
                RETROACTIVE_DEEPSLATE_GENERATION.get());
    }
}
