package com.skylark193.lavainfused.furnace;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class LavaFurnaceMathTest {
    @Test
    void clampsSpeedPercentToSupportedRange() {
        assertEquals(100, LavaFurnaceMath.clampSpeedPercent(0));
        assertEquals(100, LavaFurnaceMath.clampSpeedPercent(100));
        assertEquals(225, LavaFurnaceMath.clampSpeedPercent(225));
        assertEquals(400, LavaFurnaceMath.clampSpeedPercent(400));
        assertEquals(400, LavaFurnaceMath.clampSpeedPercent(999));
    }

    @Test
    void computesTargetUnitsFromCookTime() {
        assertEquals(20_000L, LavaFurnaceMath.targetUnits(200));
        assertEquals(100L, LavaFurnaceMath.targetUnits(1));
        assertEquals(100L, LavaFurnaceMath.targetUnits(0));
    }

    @Test
    void computesFuelUnitsWithAndWithoutAdjustment() {
        assertEquals(0L, LavaFurnaceMath.fuelUnits(0, 200, true));
        assertEquals(0L, LavaFurnaceMath.fuelUnits(-5, 200, true));
        assertEquals(160_000L, LavaFurnaceMath.fuelUnits(1_600, 200, true));
        assertEquals(320_000L, LavaFurnaceMath.fuelUnits(1_600, 200, false));
        assertEquals(640_000L, LavaFurnaceMath.fuelUnits(1_600, 999, false));
    }

    @Test
    void adjustedFuelSmeltsSameItemsAtEverySpeed() {
        int burnTicks = 1_600;
        int cookTicks = 200;
        double expected = 8.0;
        assertEquals(expected, LavaFurnaceMath.itemsPerFuel(burnTicks, cookTicks, 100, true), 1e-9);
        assertEquals(expected, LavaFurnaceMath.itemsPerFuel(burnTicks, cookTicks, 150, true), 1e-9);
        assertEquals(expected, LavaFurnaceMath.itemsPerFuel(burnTicks, cookTicks, 225, true), 1e-9);
        assertEquals(expected, LavaFurnaceMath.itemsPerFuel(burnTicks, cookTicks, 400, true), 1e-9);
    }

    @Test
    void disabledAdjustmentLetsFasterTiersSmeltMorePerFuel() {
        int burnTicks = 1_600;
        int cookTicks = 200;
        assertEquals(8.0, LavaFurnaceMath.itemsPerFuel(burnTicks, cookTicks, 100, false), 1e-9);
        assertEquals(12.0, LavaFurnaceMath.itemsPerFuel(burnTicks, cookTicks, 150, false), 1e-9);
        assertEquals(16.0, LavaFurnaceMath.itemsPerFuel(burnTicks, cookTicks, 200, false), 1e-9);
        assertEquals(18.0, LavaFurnaceMath.itemsPerFuel(burnTicks, cookTicks, 225, false), 1e-9);
        assertTrue(LavaFurnaceMath.itemsPerFuel(burnTicks, cookTicks, 225, false)
                > LavaFurnaceMath.itemsPerFuel(burnTicks, cookTicks, 100, false));
    }

    @Test
    void computesDurationAndTimePerItemInTenthsOfSeconds() {
        // 1600 vanilla ticks adjusted: 160000 units; at 200% speed = 800 ticks = 40s.
        assertEquals(400L, LavaFurnaceMath.fuelDurationTenthsSeconds(160_000L, 200));
        // 200 cook ticks at 200% speed = 100 ticks = 5s.
        assertEquals(50L, LavaFurnaceMath.timePerItemTenthsSeconds(200, 200));
        // 50 cook ticks at 400% speed = 12.5 ticks.
        assertEquals(6L, LavaFurnaceMath.timePerItemTenthsSeconds(50, 400));
        assertEquals(2_700.0, LavaFurnaceMath.fuelDurationTicks(540_000L, 200), 1e-9);
    }

    @Test
    void computesItemsLeftAndProgressPermille() {
        assertEquals(80L, LavaFurnaceMath.itemsLeftTenths(160_000L, 200));
        assertEquals(0L, LavaFurnaceMath.itemsLeftTenths(0L, 200));
        assertEquals(9L, LavaFurnaceMath.itemsLeftTenths(19_999L, 200));
        assertEquals(10L, LavaFurnaceMath.itemsLeftTenths(20_000L, 200));

        assertEquals(0, LavaFurnaceMath.progressPermille(0L, 20_000L));
        assertEquals(250, LavaFurnaceMath.progressPermille(5_000L, 20_000L));
        assertEquals(1000, LavaFurnaceMath.progressPermille(20_000L, 20_000L));
        assertEquals(1000, LavaFurnaceMath.progressPermille(30_000L, 20_000L));
        assertEquals(0, LavaFurnaceMath.progressPermille(100L, 0L));
    }

    @Test
    void computesLitProgressPermille() {
        assertEquals(0, LavaFurnaceMath.litProgressPermille(0L, 20_000L));
        assertEquals(0, LavaFurnaceMath.litProgressPermille(100L, 0L));
        assertEquals(1, LavaFurnaceMath.litProgressPermille(1L, 20_000L));
        assertEquals(500, LavaFurnaceMath.litProgressPermille(10_000L, 20_000L));
        assertEquals(1000, LavaFurnaceMath.litProgressPermille(20_000L, 20_000L));
        assertEquals(1000, LavaFurnaceMath.litProgressPermille(25_000L, 20_000L));
    }

    @Test
    void clampsTicksForDisplay() {
        assertEquals(0, LavaFurnaceMath.ticksForDisplay(-100L));
        assertEquals(0, LavaFurnaceMath.ticksForDisplay(99L));
        assertEquals(1, LavaFurnaceMath.ticksForDisplay(100L));
        assertEquals(200, LavaFurnaceMath.ticksForDisplay(20_000L));
        assertEquals(Short.MAX_VALUE, LavaFurnaceMath.ticksForDisplay(Long.MAX_VALUE / 2));
    }

    @Test
    void formatsTenthsAndSeconds() {
        assertEquals("0.0", LavaFurnaceMath.formatTenths(0L));
        assertEquals("12.5", LavaFurnaceMath.formatTenths(125L));
        assertEquals("0.0", LavaFurnaceMath.formatTenths(-3L));
        assertEquals("3.2", LavaFurnaceMath.formatTenths(32L));
        assertEquals("12.5s", LavaFurnaceMath.formatTenthsSeconds(125L));
        assertEquals("0.0s", LavaFurnaceMath.formatTenthsSeconds(0L));
    }
}
