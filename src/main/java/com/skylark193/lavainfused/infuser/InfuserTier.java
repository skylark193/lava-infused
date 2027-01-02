package com.skylark193.lavainfused.infuser;

import net.minecraft.util.StringRepresentable;

/**
 * The four tiers of Lava-Infused Infuser. The block id doubles as the serialized name and the
 * enum ordinal is sent to clients through container data. Unlike furnaces and crushers, infuser
 * speeds are fixed per tier and are not affected by the furnace speed configuration.
 */
public enum InfuserTier implements StringRepresentable {
    BASE("lava_infuser", "base", 100),
    IRON("iron_lava_infuser", "iron", 125),
    GOLD("gold_lava_infuser", "gold", 150),
    DIAMOND("diamond_lava_infuser", "diamond", 175);

    private final String blockId;
    private final String shortName;
    private final int baseSpeedPercent;

    InfuserTier(String blockId, String shortName, int baseSpeedPercent) {
        this.blockId = blockId;
        this.shortName = shortName;
        this.baseSpeedPercent = baseSpeedPercent;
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

    public int baseSpeedPercent() {
        return this.baseSpeedPercent;
    }

    public int speedPercent() {
        return this.baseSpeedPercent;
    }

    public static InfuserTier byOrdinal(int ordinal) {
        InfuserTier[] values = values();
        return ordinal >= 0 && ordinal < values.length ? values[ordinal] : BASE;
    }
}
