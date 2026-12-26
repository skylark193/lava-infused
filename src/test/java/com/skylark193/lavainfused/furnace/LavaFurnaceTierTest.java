package com.skylark193.lavainfused.furnace;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class LavaFurnaceTierTest {
    @Test
    void tiersHaveExpectedDefaultsAndIds() {
        assertEquals(4, LavaFurnaceTier.values().length);

        assertEquals("lava_infused_furnace", LavaFurnaceTier.BASE.id());
        assertEquals("iron_lava_infused_furnace", LavaFurnaceTier.IRON.id());
        assertEquals("gold_lava_infused_furnace", LavaFurnaceTier.GOLD.id());
        assertEquals("diamond_lava_infused_furnace", LavaFurnaceTier.DIAMOND.id());

        assertEquals(150, LavaFurnaceTier.BASE.defaultSpeedPercent());
        assertEquals(175, LavaFurnaceTier.IRON.defaultSpeedPercent());
        assertEquals(200, LavaFurnaceTier.GOLD.defaultSpeedPercent());
        assertEquals(225, LavaFurnaceTier.DIAMOND.defaultSpeedPercent());
    }

    @Test
    void eachTierAddsTwentyFivePercentagePoints() {
        int[] speeds = {
                LavaFurnaceTier.BASE.defaultSpeedPercent(),
                LavaFurnaceTier.IRON.defaultSpeedPercent(),
                LavaFurnaceTier.GOLD.defaultSpeedPercent(),
                LavaFurnaceTier.DIAMOND.defaultSpeedPercent(),
        };
        for (int i = 1; i < speeds.length; i++) {
            assertEquals(speeds[i - 1] + 25, speeds[i]);
        }
    }

    @Test
    void translationsAndConfigKeysFollowNamingScheme() {
        String[] expectedConfigKeys = {
                "lavainfused.configuration.furnace_base_speed",
                "lavainfused.configuration.furnace_iron_speed",
                "lavainfused.configuration.furnace_gold_speed",
                "lavainfused.configuration.furnace_diamond_speed",
        };
        for (LavaFurnaceTier tier : LavaFurnaceTier.values()) {
            assertEquals("block.lavainfused." + tier.id(), tier.translationKey());
            assertEquals(expectedConfigKeys[tier.ordinal()], tier.configTranslationKey());
            assertEquals(tier, LavaFurnaceTier.byId(tier.id()));
        }
    }

    @Test
    void codecRoundTripsTier() {
        for (LavaFurnaceTier tier : LavaFurnaceTier.values()) {
            String encoded = LavaFurnaceTier.CODEC.encodeStart(
                    com.mojang.serialization.JsonOps.INSTANCE, tier).getOrThrow().getAsString();
            assertEquals(tier.id(), encoded);
            assertEquals(tier, LavaFurnaceTier.CODEC.parse(
                    com.mojang.serialization.JsonOps.INSTANCE,
                    new com.google.gson.JsonPrimitive(encoded)).getOrThrow());
        }
    }

    @Test
    void unknownIdThrows() {
        assertThrows(IllegalArgumentException.class, () -> LavaFurnaceTier.byId("unknown_furnace"));
    }
}
