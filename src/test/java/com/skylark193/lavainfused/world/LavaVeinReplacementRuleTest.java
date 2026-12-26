package com.skylark193.lavainfused.world;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class LavaVeinReplacementRuleTest {
    @Test
    void replacesBelowChance() {
        assertTrue(LavaVeinReplacementRule.shouldReplace(0.0F, 0.25F));
        assertTrue(LavaVeinReplacementRule.shouldReplace(0.2499F, 0.25F));
        assertTrue(LavaVeinReplacementRule.shouldReplace(Math.nextDown(0.25F), 0.25F));
    }

    @Test
    void keepsVanillaAtOrAboveChance() {
        assertFalse(LavaVeinReplacementRule.shouldReplace(0.25F, 0.25F));
        assertFalse(LavaVeinReplacementRule.shouldReplace(0.2501F, 0.25F));
        assertFalse(LavaVeinReplacementRule.shouldReplace(0.9999F, 0.25F));
    }

    @Test
    void handlesExtremeChancesAndOutOfRangeRolls() {
        assertFalse(LavaVeinReplacementRule.shouldReplace(0.0F, 0.0F));
        assertFalse(LavaVeinReplacementRule.shouldReplace(0.5F, 0.0F));
        assertTrue(LavaVeinReplacementRule.shouldReplace(0.0F, 1.0F));
        assertTrue(LavaVeinReplacementRule.shouldReplace(0.9999F, 1.0F));
        assertFalse(LavaVeinReplacementRule.shouldReplace(1.0F, 1.0F));
        assertFalse(LavaVeinReplacementRule.shouldReplace(-0.01F, 0.25F));
        assertFalse(LavaVeinReplacementRule.shouldReplace(Float.NaN, 0.25F));
        assertFalse(LavaVeinReplacementRule.shouldReplace(0.1F, Float.NaN));
    }
}
