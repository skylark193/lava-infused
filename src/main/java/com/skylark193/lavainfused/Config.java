package com.skylark193.lavainfused;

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

    public static final ModConfigSpec SPEC = BUILDER.build();

    private Config() {
    }
}
