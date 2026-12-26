package com.skylark193.lavainfused.crusher;

/**
 * Pure arithmetic backing the accelerated Lava-Infused crusher.
 *
 * <p>Progress and fuel use the same "units" model as the Lava-Infused furnace:
 * one baseline tick is {@link #UNITS_PER_TICK} units and a tier running at
 * speed {@code S} percent consumes and applies {@code S} units per active
 * tick. Fuel is worth {@code vanillaBurnTicks * 100} units while fuel
 * adjustment is enabled.</p>
 */
public final class LavaCrusherMath {
    /** Units processed per tick at 100% speed. */
    public static final long UNITS_PER_TICK = 100L;

    /** Minimum allowed speed percentage. */
    public static final int MIN_SPEED_PERCENT = 100;

    /** Maximum allowed speed percentage. */
    public static final int MAX_SPEED_PERCENT = 400;

    /** Baseline time to crush one raw ore, in ticks. */
    public static final int DEFAULT_CRUSH_TIME_TICKS = 200;

    /** Dust items produced per crushed raw ore. */
    public static final int OUTPUT_COUNT = 2;

    /** Lava-Infused material items produced per crushed Lava-Infused ore. */
    public static final int LAVA_ORE_OUTPUT_COUNT = 3;

    private LavaCrusherMath() {}

    /** Clamps a configured speed percentage into the supported range. */
    public static int clampSpeedPercent(int speedPercent) {
        return Math.clamp(speedPercent, MIN_SPEED_PERCENT, MAX_SPEED_PERCENT);
    }

    /** Units required to finish one crushing cycle. */
    public static long targetUnits(int crushTimeTicks) {
        return (long) Math.max(1, crushTimeTicks) * UNITS_PER_TICK;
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

    /** Number of crushing cycles a single fuel item can power at the given speed. */
    public static double cyclesPerFuel(int vanillaBurnTicks, int crushTimeTicks, int speedPercent, boolean adjustFuel) {
        long units = fuelUnits(vanillaBurnTicks, speedPercent, adjustFuel);
        return units == 0L ? 0.0 : (double) units / targetUnits(crushTimeTicks);
    }

    /** Active ticks a fuel charge lasts at the given speed. */
    public static double fuelDurationTicks(long fuelUnits, int speedPercent) {
        return (double) fuelUnits / clampSpeedPercent(speedPercent);
    }

    /** Fuel duration in tenths of a second (matching vanilla burn-time display). */
    public static long fuelDurationTenthsSeconds(long fuelUnits, int speedPercent) {
        return fuelUnits / (2L * clampSpeedPercent(speedPercent));
    }

    /** Time to crush one item in tenths of a second. */
    public static long timePerItemTenthsSeconds(int crushTimeTicks, int speedPercent) {
        return targetUnits(crushTimeTicks) / (2L * clampSpeedPercent(speedPercent));
    }

    /** Crushing cycles still powered by current fuel, in tenths of a cycle. */
    public static long cyclesLeftTenths(long fuelUnits, int crushTimeTicks) {
        return fuelUnits * 10L / targetUnits(crushTimeTicks);
    }

    /** Crushing progress in permille (0..1000). */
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
