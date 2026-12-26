package com.skylark193.lavainfused.config;

import com.skylark193.lavainfused.crusher.LavaCrusherMath;
import com.skylark193.lavainfused.crusher.LavaCrusherTier;
import com.skylark193.lavainfused.furnace.LavaFurnaceMath;
import com.skylark193.lavainfused.furnace.LavaFurnaceTier;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Common configuration for Lava-Infused.
 *
 * <p>All retroactive generation options default to {@code false}. A type of
 * retroactive generation only runs when both the master toggle and that
 * type's toggle are enabled. Furnace and crusher speeds default to
 * 150/175/200/225% and are read live every tick, in the GUI, and by optional
 * compat integrations.</p>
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

    /** Base Lava-Infused Furnace cooking speed percentage. */
    public static final ModConfigSpec.IntValue FURNACE_BASE_SPEED;

    /** Iron Lava-Infused Furnace cooking speed percentage. */
    public static final ModConfigSpec.IntValue FURNACE_IRON_SPEED;

    /** Gold Lava-Infused Furnace cooking speed percentage. */
    public static final ModConfigSpec.IntValue FURNACE_GOLD_SPEED;

    /** Diamond Lava-Infused Furnace cooking speed percentage. */
    public static final ModConfigSpec.IntValue FURNACE_DIAMOND_SPEED;

    /**
     * When enabled, fuel burn time is adjusted so every tier smelts the same
     * number of items per fuel as a vanilla furnace.
     */
    public static final ModConfigSpec.BooleanValue FURNACE_FUEL_ADJUSTMENT;

    /** Base Lava-Infused Crusher crushing speed percentage. */
    public static final ModConfigSpec.IntValue CRUSHER_BASE_SPEED;

    /** Iron Lava-Infused Crusher crushing speed percentage. */
    public static final ModConfigSpec.IntValue CRUSHER_IRON_SPEED;

    /** Gold Lava-Infused Crusher crushing speed percentage. */
    public static final ModConfigSpec.IntValue CRUSHER_GOLD_SPEED;

    /** Diamond Lava-Infused Crusher crushing speed percentage. */
    public static final ModConfigSpec.IntValue CRUSHER_DIAMOND_SPEED;

    /**
     * When enabled, fuel burn time is adjusted so every crusher tier crushes
     * the same number of raw ores per fuel as a baseline crusher.
     */
    public static final ModConfigSpec.BooleanValue CRUSHER_FUEL_ADJUSTMENT;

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

        FURNACE_BASE_SPEED = builder
                .comment("Cooking speed of the Lava-Infused Furnace as a percentage of a vanilla furnace.",
                        "Range: 100-400. Default: 150.")
                .translation(LavaFurnaceTier.BASE.configTranslationKey())
                .defineInRange(LavaFurnaceTier.BASE.configPath(), LavaFurnaceTier.BASE.defaultSpeedPercent(), 100, 400);

        FURNACE_IRON_SPEED = builder
                .comment("Cooking speed of the Iron Lava-Infused Furnace as a percentage of a vanilla furnace.",
                        "Range: 100-400. Default: 175.")
                .translation(LavaFurnaceTier.IRON.configTranslationKey())
                .defineInRange(LavaFurnaceTier.IRON.configPath(), LavaFurnaceTier.IRON.defaultSpeedPercent(), 100, 400);

        FURNACE_GOLD_SPEED = builder
                .comment("Cooking speed of the Gold Lava-Infused Furnace as a percentage of a vanilla furnace.",
                        "Range: 100-400. Default: 200.")
                .translation(LavaFurnaceTier.GOLD.configTranslationKey())
                .defineInRange(LavaFurnaceTier.GOLD.configPath(), LavaFurnaceTier.GOLD.defaultSpeedPercent(), 100, 400);

        FURNACE_DIAMOND_SPEED = builder
                .comment("Cooking speed of the Diamond Lava-Infused Furnace as a percentage of a vanilla furnace.",
                        "Range: 100-400. Default: 225.")
                .translation(LavaFurnaceTier.DIAMOND.configTranslationKey())
                .defineInRange(LavaFurnaceTier.DIAMOND.configPath(), LavaFurnaceTier.DIAMOND.defaultSpeedPercent(), 100, 400);

        FURNACE_FUEL_ADJUSTMENT = builder
                .comment("Adjusts fuel burn time for furnace speed so every tier smelts the same number of items per fuel.",
                        "When disabled, faster tiers smelt more items from the same fuel.")
                .translation(TRANSLATION_PREFIX + "furnace_fuel_adjustment")
                .define("furnaceFuelAdjustment", true);

        CRUSHER_BASE_SPEED = builder
                .comment("Crushing speed of the Lava-Infused Crusher as a percentage of the baseline crushing cycle.",
                        "Range: 100-400. Default: 150.")
                .translation(LavaCrusherTier.BASE.configTranslationKey())
                .defineInRange(LavaCrusherTier.BASE.configPath(), LavaCrusherTier.BASE.defaultSpeedPercent(), 100, 400);

        CRUSHER_IRON_SPEED = builder
                .comment("Crushing speed of the Iron Lava-Infused Crusher as a percentage of the baseline crushing cycle.",
                        "Range: 100-400. Default: 175.")
                .translation(LavaCrusherTier.IRON.configTranslationKey())
                .defineInRange(LavaCrusherTier.IRON.configPath(), LavaCrusherTier.IRON.defaultSpeedPercent(), 100, 400);

        CRUSHER_GOLD_SPEED = builder
                .comment("Crushing speed of the Gold Lava-Infused Crusher as a percentage of the baseline crushing cycle.",
                        "Range: 100-400. Default: 200.")
                .translation(LavaCrusherTier.GOLD.configTranslationKey())
                .defineInRange(LavaCrusherTier.GOLD.configPath(), LavaCrusherTier.GOLD.defaultSpeedPercent(), 100, 400);

        CRUSHER_DIAMOND_SPEED = builder
                .comment("Crushing speed of the Diamond Lava-Infused Crusher as a percentage of the baseline crushing cycle.",
                        "Range: 100-400. Default: 225.")
                .translation(LavaCrusherTier.DIAMOND.configTranslationKey())
                .defineInRange(LavaCrusherTier.DIAMOND.configPath(), LavaCrusherTier.DIAMOND.defaultSpeedPercent(), 100, 400);

        CRUSHER_FUEL_ADJUSTMENT = builder
                .comment("Adjusts fuel burn time for crusher speed so every tier crushes the same number of raw ores per fuel.",
                        "When disabled, faster tiers crush more raw ores from the same fuel.")
                .translation(TRANSLATION_PREFIX + "crusher_fuel_adjustment")
                .define("crusherFuelAdjustment", true);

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

    /** Returns this tier's configured cooking speed as a clamped percentage. */
    public static int getFurnaceSpeedPercent(LavaFurnaceTier tier) {
        int configured = switch (tier) {
            case BASE -> FURNACE_BASE_SPEED.get();
            case IRON -> FURNACE_IRON_SPEED.get();
            case GOLD -> FURNACE_GOLD_SPEED.get();
            case DIAMOND -> FURNACE_DIAMOND_SPEED.get();
        };
        return LavaFurnaceMath.clampSpeedPercent(configured);
    }

    /** Returns whether fuel burn time is currently adjusted for furnace speed. */
    public static boolean isFurnaceFuelAdjustmentEnabled() {
        return FURNACE_FUEL_ADJUSTMENT.get();
    }

    /** Returns this crusher tier's configured crushing speed as a clamped percentage. */
    public static int getCrusherSpeedPercent(LavaCrusherTier tier) {
        int configured = switch (tier) {
            case BASE -> CRUSHER_BASE_SPEED.get();
            case IRON -> CRUSHER_IRON_SPEED.get();
            case GOLD -> CRUSHER_GOLD_SPEED.get();
            case DIAMOND -> CRUSHER_DIAMOND_SPEED.get();
        };
        return LavaCrusherMath.clampSpeedPercent(configured);
    }

    /** Returns whether fuel burn time is currently adjusted for crusher speed. */
    public static boolean isCrusherFuelAdjustmentEnabled() {
        return CRUSHER_FUEL_ADJUSTMENT.get();
    }
}
