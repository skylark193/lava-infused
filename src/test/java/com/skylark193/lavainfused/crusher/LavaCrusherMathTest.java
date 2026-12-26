package com.skylark193.lavainfused.crusher;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class LavaCrusherMathTest {
    @Test
    void exposesCycleAndOutputConstants() {
        assertEquals(200, LavaCrusherMath.DEFAULT_CRUSH_TIME_TICKS);
        assertEquals(2, LavaCrusherMath.OUTPUT_COUNT);
        assertEquals(3, LavaCrusherMath.LAVA_ORE_OUTPUT_COUNT);
    }

    @Test
    void clampsSpeedPercentToSupportedRange() {
        assertEquals(100, LavaCrusherMath.clampSpeedPercent(0));
        assertEquals(100, LavaCrusherMath.clampSpeedPercent(100));
        assertEquals(225, LavaCrusherMath.clampSpeedPercent(225));
        assertEquals(400, LavaCrusherMath.clampSpeedPercent(400));
        assertEquals(400, LavaCrusherMath.clampSpeedPercent(999));
    }

    @Test
    void computesTargetUnitsFromCrushTime() {
        assertEquals(20_000L, LavaCrusherMath.targetUnits(200));
        assertEquals(100L, LavaCrusherMath.targetUnits(1));
        assertEquals(100L, LavaCrusherMath.targetUnits(0));
    }

    @Test
    void computesFuelUnitsWithAndWithoutAdjustment() {
        assertEquals(0L, LavaCrusherMath.fuelUnits(0, 200, true));
        assertEquals(0L, LavaCrusherMath.fuelUnits(-5, 200, true));
        assertEquals(160_000L, LavaCrusherMath.fuelUnits(1_600, 200, true));
        assertEquals(320_000L, LavaCrusherMath.fuelUnits(1_600, 200, false));
        assertEquals(640_000L, LavaCrusherMath.fuelUnits(1_600, 999, false));
    }

    @Test
    void adjustedFuelCrushesSameCyclesAtEverySpeed() {
        int burnTicks = 1_600;
        int crushTicks = 200;
        double expected = 8.0;
        assertEquals(expected, LavaCrusherMath.cyclesPerFuel(burnTicks, crushTicks, 100, true), 1e-9);
        assertEquals(expected, LavaCrusherMath.cyclesPerFuel(burnTicks, crushTicks, 150, true), 1e-9);
        assertEquals(expected, LavaCrusherMath.cyclesPerFuel(burnTicks, crushTicks, 225, true), 1e-9);
        assertEquals(expected, LavaCrusherMath.cyclesPerFuel(burnTicks, crushTicks, 400, true), 1e-9);
    }

    @Test
    void disabledAdjustmentLetsFasterTiersCrushMorePerFuel() {
        int burnTicks = 1_600;
        int crushTicks = 200;
        assertEquals(8.0, LavaCrusherMath.cyclesPerFuel(burnTicks, crushTicks, 100, false), 1e-9);
        assertEquals(12.0, LavaCrusherMath.cyclesPerFuel(burnTicks, crushTicks, 150, false), 1e-9);
        assertEquals(16.0, LavaCrusherMath.cyclesPerFuel(burnTicks, crushTicks, 200, false), 1e-9);
        assertEquals(18.0, LavaCrusherMath.cyclesPerFuel(burnTicks, crushTicks, 225, false), 1e-9);
        assertTrue(LavaCrusherMath.cyclesPerFuel(burnTicks, crushTicks, 225, false)
                > LavaCrusherMath.cyclesPerFuel(burnTicks, crushTicks, 100, false));
    }

    @Test
    void computesDurationAndTimePerCycleInTenthsOfSeconds() {
        assertEquals(400L, LavaCrusherMath.fuelDurationTenthsSeconds(160_000L, 200));
        assertEquals(50L, LavaCrusherMath.timePerItemTenthsSeconds(200, 200));
        assertEquals(6L, LavaCrusherMath.timePerItemTenthsSeconds(50, 400));
        assertEquals(2_700.0, LavaCrusherMath.fuelDurationTicks(540_000L, 200), 1e-9);
    }

    @Test
    void computesCyclesLeftAndProgressPermille() {
        assertEquals(80L, LavaCrusherMath.cyclesLeftTenths(160_000L, 200));
        assertEquals(0L, LavaCrusherMath.cyclesLeftTenths(0L, 200));
        assertEquals(9L, LavaCrusherMath.cyclesLeftTenths(19_999L, 200));
        assertEquals(10L, LavaCrusherMath.cyclesLeftTenths(20_000L, 200));

        assertEquals(0, LavaCrusherMath.progressPermille(0L, 20_000L));
        assertEquals(250, LavaCrusherMath.progressPermille(5_000L, 20_000L));
        assertEquals(1000, LavaCrusherMath.progressPermille(20_000L, 20_000L));
        assertEquals(1000, LavaCrusherMath.progressPermille(30_000L, 20_000L));
        assertEquals(0, LavaCrusherMath.progressPermille(100L, 0L));
    }

    @Test
    void computesLitProgressPermille() {
        assertEquals(0, LavaCrusherMath.litProgressPermille(0L, 20_000L));
        assertEquals(0, LavaCrusherMath.litProgressPermille(100L, 0L));
        assertEquals(1, LavaCrusherMath.litProgressPermille(1L, 20_000L));
        assertEquals(500, LavaCrusherMath.litProgressPermille(10_000L, 20_000L));
        assertEquals(1000, LavaCrusherMath.litProgressPermille(20_000L, 20_000L));
        assertEquals(1000, LavaCrusherMath.litProgressPermille(25_000L, 20_000L));
    }

    @Test
    void clampsTicksForDisplay() {
        assertEquals(0, LavaCrusherMath.ticksForDisplay(-100L));
        assertEquals(0, LavaCrusherMath.ticksForDisplay(99L));
        assertEquals(1, LavaCrusherMath.ticksForDisplay(100L));
        assertEquals(200, LavaCrusherMath.ticksForDisplay(20_000L));
        assertEquals(Short.MAX_VALUE, LavaCrusherMath.ticksForDisplay(Long.MAX_VALUE / 2));
    }

    @Test
    void formatsTenthsAndSeconds() {
        assertEquals("0.0", LavaCrusherMath.formatTenths(0L));
        assertEquals("12.5", LavaCrusherMath.formatTenths(125L));
        assertEquals("0.0", LavaCrusherMath.formatTenths(-3L));
        assertEquals("3.2", LavaCrusherMath.formatTenths(32L));
        assertEquals("12.5s", LavaCrusherMath.formatTenthsSeconds(125L));
        assertEquals("0.0s", LavaCrusherMath.formatTenthsSeconds(0L));
    }
}
