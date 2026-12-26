package com.skylark193.lavainfused.furnace;

/**
 * Pure arithmetic backing the accelerated Lava-Infused furnace.
 *
 * <p>Progress and fuel are tracked in "units" where one vanilla furnace tick
 * is {@link #UNITS_PER_TICK} units. A tier running at speed {@code S} percent
 * consumes and applies {@code S} units per active tick. Fuel is worth
 * {@code vanillaBurnTicks * 100} units while fuel adjustment is enabled, so
 * every tier smelts the same number of items per fuel as a vanilla furnace;
 * with adjustment disabled fuel is worth {@code vanillaBurnTicks * S} units,
 * letting faster tiers smelt more items per fuel.</p>
 */
public final class LavaFurnaceMath {
    /** Units processed per tick at 100% speed. */
    public static final long UNITS_PER_TICK = 100L;

    /** Minimum allowed speed percentage. */
    public static final int MIN_SPEED_PERCENT = 100;

    /** Maximum allowed speed percentage. */
    public static final int MAX_SPEED_PERCENT = 400;

    /** Vanilla cook time fallback, in ticks. */
    public static final int DEFAULT_COOK_TIME_TICKS = 200;

    private LavaFurnaceMath() {}

    /** Clamps a configured speed percentage into the supported range. */
    public static int clampSpeedPercent(int speedPercent) {
        return Math.clamp(speedPercent, MIN_SPEED_PERCENT, MAX_SPEED_PERCENT);
    }

    /** Units required to finish one recipe with the given vanilla cook time. */
    public static long targetUnits(int cookTimeTicks) {
        return (long) Math.max(1, cookTimeTicks) * UNITS_PER_TICK;
    }

    /**
     * Fuel value in units for one fuel item.
     *
     * @param vanillaBurnTicks vanilla burn duration in ticks
     * @param speedPercent tier speed percentage
     * @param adjustFuel whether fuel burn time is adjusted for speed
     */
    public static long fuelUnits(int vanillaBurnTicks, int speedPercent, boolean adjustFuel) {
        if (vanillaBurnTicks <= 0) {
            return 0L;
        }
        if (adjustFuel) {
            return (long) vanillaBurnTicks * UNITS_PER_TICK;
        }
        return (long) vanillaBurnTicks * clampSpeedPercent(speedPercent);
    }

    /** Number of items a single fuel item can smelt at the given speed. */
    public static double itemsPerFuel(int vanillaBurnTicks, int cookTimeTicks, int speedPercent, boolean adjustFuel) {
        long units = fuelUnits(vanillaBurnTicks, speedPercent, adjustFuel);
        return units == 0L ? 0.0 : (double) units / targetUnits(cookTimeTicks);
    }

    /** Active ticks a fuel charge lasts at the given speed. */
    public static double fuelDurationTicks(long fuelUnits, int speedPercent) {
        return (double) fuelUnits / clampSpeedPercent(speedPercent);
    }

    /** Fuel duration in tenths of a second (matching vanilla burn-time display). */
    public static long fuelDurationTenthsSeconds(long fuelUnits, int speedPercent) {
        return fuelUnits / (2L * clampSpeedPercent(speedPercent));
    }

    /** Time to smelt one item in tenths of a second. */
    public static long timePerItemTenthsSeconds(int cookTimeTicks, int speedPercent) {
        // targetUnits / (2 * speed) = cookTimeTicks * 100 / (2 * speed)
        return targetUnits(cookTimeTicks) / (2L * clampSpeedPercent(speedPercent));
    }

    /** Items still smeltable from current fuel, in tenths of an item. */
    public static long itemsLeftTenths(long fuelUnits, int cookTimeTicks) {
        return fuelUnits * 10L / targetUnits(cookTimeTicks);
    }

    /** Cooking progress in permille (0..1000). */
    public static int progressPermille(long progressUnits, long targetUnits) {
        if (targetUnits <= 0L) {
            return 0;
        }
        long permille = progressUnits * 1000L / targetUnits;
        return (int) Math.clamp(permille, 0L, 1000L);
    }

    /** Lit-fuel progress in permille (0..1000), 0 when unlit. */
    public static int litProgressPermille(long fuelRemainingUnits, long fuelTotalUnits) {
        if (fuelRemainingUnits <= 0L || fuelTotalUnits <= 0L) {
            return 0;
        }
        long permille = fuelRemainingUnits * 1000L / fuelTotalUnits;
        return (int) Math.clamp(permille, 1L, 1000L);
    }

    /** Whole ticks represented by a unit count, clamped to a synced short. */
    public static int ticksForDisplay(long units) {
        return (int) Math.clamp(units / UNITS_PER_TICK, 0L, Short.MAX_VALUE);
    }

    /** Formats a tenths value as a single-decimal number, e.g. {@code "12.5"}. */
    public static String formatTenths(long tenths) {
        long safe = Math.max(0L, tenths);
        return (safe / 10L) + "." + (safe % 10L);
    }

    /** Formats tenths of a second as e.g. {@code "12.5s"}. */
    public static String formatTenthsSeconds(long tenths) {
        return formatTenths(tenths) + "s";
    }
}
