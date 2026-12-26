package com.skylark193.lavainfused.crusher;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class LavaCrusherTierTest {
    @Test
    void tiersHaveExpectedDefaultsAndIds() {
        assertEquals(4, LavaCrusherTier.values().length);

        assertEquals("lava_infused_crusher", LavaCrusherTier.BASE.id());
        assertEquals("iron_lava_infused_crusher", LavaCrusherTier.IRON.id());
        assertEquals("gold_lava_infused_crusher", LavaCrusherTier.GOLD.id());
        assertEquals("diamond_lava_infused_crusher", LavaCrusherTier.DIAMOND.id());

        assertEquals(150, LavaCrusherTier.BASE.defaultSpeedPercent());
        assertEquals(175, LavaCrusherTier.IRON.defaultSpeedPercent());
        assertEquals(200, LavaCrusherTier.GOLD.defaultSpeedPercent());
        assertEquals(225, LavaCrusherTier.DIAMOND.defaultSpeedPercent());
    }

    @Test
    void eachTierAddsTwentyFivePercentagePoints() {
        int[] speeds = {
                LavaCrusherTier.BASE.defaultSpeedPercent(),
                LavaCrusherTier.IRON.defaultSpeedPercent(),
                LavaCrusherTier.GOLD.defaultSpeedPercent(),
                LavaCrusherTier.DIAMOND.defaultSpeedPercent(),
        };
        for (int i = 1; i < speeds.length; i++) {
            assertEquals(speeds[i - 1] + 25, speeds[i]);
        }
    }

    @Test
    void translationsAndConfigKeysFollowNamingScheme() {
        String[] expectedConfigKeys = {
                "lavainfused.configuration.crusher_base_speed",
                "lavainfused.configuration.crusher_iron_speed",
                "lavainfused.configuration.crusher_gold_speed",
                "lavainfused.configuration.crusher_diamond_speed",
        };
        for (LavaCrusherTier tier : LavaCrusherTier.values()) {
            assertEquals("block.lavainfused." + tier.id(), tier.translationKey());
            assertEquals(expectedConfigKeys[tier.ordinal()], tier.configTranslationKey());
            assertEquals(tier, LavaCrusherTier.byId(tier.id()));
        }
    }

    @Test
    void codecRoundTripsTier() {
        for (LavaCrusherTier tier : LavaCrusherTier.values()) {
            String encoded = LavaCrusherTier.CODEC.encodeStart(
                    com.mojang.serialization.JsonOps.INSTANCE, tier).getOrThrow().getAsString();
            assertEquals(tier.id(), encoded);
            assertEquals(tier, LavaCrusherTier.CODEC.parse(
                    com.mojang.serialization.JsonOps.INSTANCE,
                    new com.google.gson.JsonPrimitive(encoded)).getOrThrow());
        }
    }

    @Test
    void unknownIdThrows() {
        assertThrows(IllegalArgumentException.class, () -> LavaCrusherTier.byId("unknown_crusher"));
    }
}
