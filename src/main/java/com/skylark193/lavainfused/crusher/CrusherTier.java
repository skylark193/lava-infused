package com.skylark193.lavainfused.crusher;

import com.skylark193.lavainfused.Config;
import com.skylark193.lavainfused.furnace.FurnaceTier;

import net.minecraft.util.StringRepresentable;

/**
 * The four tiers of Lava-Infused Crusher. The block id doubles as the serialized name and the
 * enum ordinal is sent to clients through container data. Ordinals intentionally match
 * {@link FurnaceTier} so the shared furnace menu/screen logic can map ordinals back to a tier.
 * Crushers share the furnace speed configuration per tier.
 */
public enum CrusherTier implements StringRepresentable {
    BASE("lava_infused_crusher", "base"),
    IRON("iron_lava_infused_crusher", "iron"),
    GOLD("gold_lava_infused_crusher", "gold"),
    DIAMOND("diamond_lava_infused_crusher", "diamond");

    private final String blockId;
    private final String shortName;

    CrusherTier(String blockId, String shortName) {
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

    public int speedPercent() {
        return Config.speedPercent(FurnaceTier.byOrdinal(this.ordinal()));
    }

    public static CrusherTier byOrdinal(int ordinal) {
        CrusherTier[] values = values();
        return ordinal >= 0 && ordinal < values.length ? values[ordinal] : BASE;
    }
}
