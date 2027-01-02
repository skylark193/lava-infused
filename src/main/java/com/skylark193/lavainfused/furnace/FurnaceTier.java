package com.skylark193.lavainfused.furnace;

import com.skylark193.lavainfused.Config;

import net.minecraft.util.StringRepresentable;

/**
 * The four tiers of Lava-Infused Furnace. The block id doubles as the serialized name and the
 * enum ordinal is sent to clients through container data.
 */
public enum FurnaceTier implements StringRepresentable {
    BASE("lava_infused_furnace", "base"),
    IRON("iron_lava_infused_furnace", "iron"),
    GOLD("gold_lava_infused_furnace", "gold"),
    DIAMOND("diamond_lava_infused_furnace", "diamond");

    private final String blockId;
    private final String shortName;

    FurnaceTier(String blockId, String shortName) {
        this.blockId = blockId;
        this.shortName = shortName;
    }

    public String blockId() {
        return this.blockId;
    }

    public String shortName() {
        return this.shortName;
    }

    @Override
    public String getSerializedName() {
        return this.blockId;
    }

    public String blockDescriptionId() {
        return "block.lavainfused." + this.blockId;
    }

    public String fuelCategoryId() {
        return "lava_furnace_fuel_" + this.shortName;
    }

    public int speedPercent() {
        return Config.speedPercent(this);
    }

    public static FurnaceTier byOrdinal(int ordinal) {
        FurnaceTier[] values = values();
        return ordinal >= 0 && ordinal < values.length ? values[ordinal] : BASE;
    }
}
