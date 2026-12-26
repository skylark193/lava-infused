package com.skylark193.lavainfused.fuel;

/**
 * Pure constants and helpers for Lava-Infused Coal fuel bonuses in
 * Lava-Infused furnaces and crushers.
 *
 * <p>In vanilla furnaces the coal burns for 2400 ticks (12 items). Mod
 * machines treat it as 3200 ticks (16 items) and, while that charge burns,
 * add {@link #SPEED_BONUS_PERCENT} percentage points to the configured machine
 * speed and roll {@link #DOUBLE_OUTPUT_CHANCE} for an extra bonus output per
 * finished item.</p>
 */
public final class LavaCoalBonus {
    /** Vanilla burn duration of a Lava-Infused Coal in ticks (12 items). */
    public static final int VANILLA_BURN_TICKS = 2400;

    /** Burn duration of a Lava-Infused Coal in Lava-Infused machines in ticks (16 items). */
    public static final int MACHINE_BURN_TICKS = 3200;

    /** Additive speed bonus percentage points while a Lava-Infused Coal charge burns. */
    public static final int SPEED_BONUS_PERCENT = 25;

    /** Maximum speed percentage accepted by the machine math. */
    public static final int MAX_SPEED_PERCENT = 400;

    /** Chance per finished item to place an extra copy in the bonus output slot. */
    public static final float DOUBLE_OUTPUT_CHANCE = 0.10F;

    private LavaCoalBonus() {}

    /** Burn ticks for a fuel charge in a mod machine. */
    public static int machineBurnTicks(int vanillaBurnTicks, boolean lavaInfusedCoal) {
        return lavaInfusedCoal ? MACHINE_BURN_TICKS : vanillaBurnTicks;
    }

    /**
     * Effective speed percentage for a machine tick, adding the lazy Lava-Infused
     * Coal speed bonus while one of its charges burns. The result is capped at
     * {@link #MAX_SPEED_PERCENT} to match the machine math.
     */
    public static int effectiveSpeedPercent(int configuredSpeedPercent, boolean lavaInfusedCoalBurning) {
        int clamped = Math.clamp(configuredSpeedPercent, 100, MAX_SPEED_PERCENT);
        return lavaInfusedCoalBurning ? Math.min(MAX_SPEED_PERCENT, clamped + SPEED_BONUS_PERCENT) : clamped;
    }

    /** Whether a roll in {@code [0, 1)} grants an extra bonus output. */
    public static boolean shouldDoubleOutput(float roll) {
        return roll >= 0.0F && roll < DOUBLE_OUTPUT_CHANCE;
    }
}
