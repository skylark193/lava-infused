package com.skylark193.lavainfused.fuel;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.skylark193.lavainfused.furnace.LavaFurnaceMath;
import org.junit.jupiter.api.Test;

class LavaCoalBonusTest {
    @Test
    void exposesBonusConstants() {
        assertEquals(2_400, LavaCoalBonus.VANILLA_BURN_TICKS);
        assertEquals(3_200, LavaCoalBonus.MACHINE_BURN_TICKS);
        assertEquals(25, LavaCoalBonus.SPEED_BONUS_PERCENT);
        assertEquals(400, LavaCoalBonus.MAX_SPEED_PERCENT);
        assertEquals(0.10F, LavaCoalBonus.DOUBLE_OUTPUT_CHANCE);
    }

    @Test
    void extendsBurnTicksOnlyForLavaCoal() {
        assertEquals(3_200, LavaCoalBonus.machineBurnTicks(2_400, true));
        assertEquals(2_400, LavaCoalBonus.machineBurnTicks(2_400, false));
        assertEquals(3_200, LavaCoalBonus.machineBurnTicks(100, true));
        assertEquals(100, LavaCoalBonus.machineBurnTicks(100, false));
    }

    @Test
    void addsSpeedBonusAdditivelyAndClamps() {
        assertEquals(175, LavaCoalBonus.effectiveSpeedPercent(150, true));
        assertEquals(200, LavaCoalBonus.effectiveSpeedPercent(175, true));
        assertEquals(225, LavaCoalBonus.effectiveSpeedPercent(200, true));
        assertEquals(250, LavaCoalBonus.effectiveSpeedPercent(225, true));
        assertEquals(125, LavaCoalBonus.effectiveSpeedPercent(100, true));
        assertEquals(400, LavaCoalBonus.effectiveSpeedPercent(375, true));
        assertEquals(400, LavaCoalBonus.effectiveSpeedPercent(400, true));
        assertEquals(400, LavaCoalBonus.effectiveSpeedPercent(999, false));
        assertEquals(100, LavaCoalBonus.effectiveSpeedPercent(50, false));
        assertEquals(125, LavaCoalBonus.effectiveSpeedPercent(50, true));
    }

    @Test
    void leavesSpeedUnchangedWithoutBonus() {
        assertEquals(150, LavaCoalBonus.effectiveSpeedPercent(150, false));
        assertEquals(175, LavaCoalBonus.effectiveSpeedPercent(175, false));
        assertEquals(200, LavaCoalBonus.effectiveSpeedPercent(200, false));
        assertEquals(225, LavaCoalBonus.effectiveSpeedPercent(225, false));
        assertEquals(400, LavaCoalBonus.effectiveSpeedPercent(400, false));
    }

    @Test
    void doublesOutputOnlyWithinTenPercentRoll() {
        assertTrue(LavaCoalBonus.shouldDoubleOutput(0.0F));
        assertTrue(LavaCoalBonus.shouldDoubleOutput(0.05F));
        assertTrue(LavaCoalBonus.shouldDoubleOutput(Math.nextDown(0.10F)));
        assertFalse(LavaCoalBonus.shouldDoubleOutput(0.10F));
        assertFalse(LavaCoalBonus.shouldDoubleOutput(0.5F));
        assertFalse(LavaCoalBonus.shouldDoubleOutput(Math.nextDown(1.0F)));
        assertFalse(LavaCoalBonus.shouldDoubleOutput(-0.01F));
        assertFalse(LavaCoalBonus.shouldDoubleOutput(1.0F));
        assertFalse(LavaCoalBonus.shouldDoubleOutput(Float.NaN));
    }

    @Test
    void lavaCoalYieldsSixteenItemsAtAdjustment() {
        double items = LavaFurnaceMath.itemsPerFuel(
                LavaCoalBonus.MACHINE_BURN_TICKS, 200, 150, true);
        assertEquals(16.0, items, 1e-9);
        assertEquals(12.0, LavaFurnaceMath.itemsPerFuel(
                LavaCoalBonus.VANILLA_BURN_TICKS, 200, 150, true), 1e-9);
        assertEquals(16.0, LavaFurnaceMath.itemsPerFuel(
                LavaCoalBonus.MACHINE_BURN_TICKS, 200, 225, true), 1e-9);
    }
}
