package com.skylark193.lavainfused;

import com.skylark193.lavainfused.furnace.FurnaceTier;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class Config {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.BooleanValue RETROACTIVE_GENERATION = BUILDER
            .comment(
                    "Master toggle for one-time retroactive generation of Lava-Infused blocks in existing chunks.",
                    "When enabled, the specific retroactive stone and/or deepslate toggles below must also be enabled",
                    "for retroactive generation to occur. Newly generated chunks are handled by normal worldgen instead.")
            .define("retroactiveGeneration", false);

    public static final ModConfigSpec.BooleanValue RETROACTIVE_STONE_GENERATION = BUILDER
            .comment(
                    "Allows one-time retroactive generation of Lava-Infused Stone in existing chunks.",
                    "Requires retroactiveGeneration to be enabled as well. Only replaces Stone.")
            .define("retroactiveStoneGeneration", false);

    public static final ModConfigSpec.BooleanValue RETROACTIVE_DEEPSLATE_GENERATION = BUILDER
            .comment(
                    "Allows one-time retroactive generation of Lava-Infused Deepslate in existing chunks.",
                    "Requires retroactiveGeneration to be enabled as well. Only replaces Deepslate.")
            .define("retroactiveDeepslateGeneration", false);

    public static final ModConfigSpec.IntValue LAVA_FURNACE_BASE_SPEED = BUILDER
            .comment(
                    "Smelting speed of the base Lava-Infused Furnace, in percent of vanilla furnace speed (100 = vanilla).",
                    "Higher values finish each item faster; Valid range: 100..400.")
            .defineInRange("lavaFurnaceBaseSpeed", 150, 100, 400);

    public static final ModConfigSpec.IntValue LAVA_FURNACE_IRON_SPEED = BUILDER
            .comment(
                    "Smelting speed of the Iron Lava-Infused Furnace, in percent of vanilla furnace speed (100 = vanilla).",
                    "Higher values finish each item faster; Valid range: 100..400.")
            .defineInRange("lavaFurnaceIronSpeed", 175, 100, 400);

    public static final ModConfigSpec.IntValue LAVA_FURNACE_GOLD_SPEED = BUILDER
            .comment(
                    "Smelting speed of the Gold Lava-Infused Furnace, in percent of vanilla furnace speed (100 = vanilla).",
                    "Higher values finish each item faster; Valid range: 100..400.")
            .defineInRange("lavaFurnaceGoldSpeed", 200, 100, 400);

    public static final ModConfigSpec.IntValue LAVA_FURNACE_DIAMOND_SPEED = BUILDER
            .comment(
                    "Smelting speed of the Diamond Lava-Infused Furnace, in percent of vanilla furnace speed (100 = vanilla).",
                    "Higher values finish each item faster; Valid range: 100..400.")
            .defineInRange("lavaFurnaceDiamondSpeed", 225, 100, 400);

    public static final ModConfigSpec.BooleanValue LAVA_FURNACE_FUEL_ADJUSTMENT = BUILDER
            .comment(
                    "When true, fuel burn time is scaled by 100/speed so every tier smelts the same items per fuel.",
                    "When false, faster tiers smelt more items per fuel.")
            .define("lavaFurnaceFuelAdjustment", true);

    public static final ModConfigSpec SPEC = BUILDER.build();

    private Config() {
    }

    public static int speedPercent(FurnaceTier tier) {
        ModConfigSpec.IntValue value = switch (tier) {
            case BASE -> LAVA_FURNACE_BASE_SPEED;
            case IRON -> LAVA_FURNACE_IRON_SPEED;
            case GOLD -> LAVA_FURNACE_GOLD_SPEED;
            case DIAMOND -> LAVA_FURNACE_DIAMOND_SPEED;
        };
        int raw;
        try {
            raw = value.getAsInt();
        } catch (IllegalStateException | NullPointerException e) {
            raw = value.getDefault();
        }
        return Math.max(100, Math.min(400, raw));
    }

    public static boolean fuelAdjustmentEnabled() {
        try {
            return LAVA_FURNACE_FUEL_ADJUSTMENT.get();
        } catch (IllegalStateException | NullPointerException e) {
            return LAVA_FURNACE_FUEL_ADJUSTMENT.getDefault();
        }
    }
}
