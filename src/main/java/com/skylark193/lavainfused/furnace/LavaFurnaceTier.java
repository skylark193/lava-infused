package com.skylark193.lavainfused.furnace;

import com.mojang.serialization.Codec;

/**
 * The four Lava-Infused furnace tiers.
 *
 * <p>Kept free of Minecraft registry classes so it can be used by unit tests
 * without bootstrapping the game.</p>
 */
public enum LavaFurnaceTier {
    BASE("lava_infused_furnace", 150, "furnaceBaseSpeed", "furnace_base_speed"),
    IRON("iron_lava_infused_furnace", 175, "furnaceIronSpeed", "furnace_iron_speed"),
    GOLD("gold_lava_infused_furnace", 200, "furnaceGoldSpeed", "furnace_gold_speed"),
    DIAMOND("diamond_lava_infused_furnace", 225, "furnaceDiamondSpeed", "furnace_diamond_speed");

    /** Codec stored on {@link com.skylark193.lavainfused.block.LavaFurnaceBlock}. */
    public static final Codec<LavaFurnaceTier> CODEC = Codec.STRING.xmap(LavaFurnaceTier::byId, LavaFurnaceTier::id);

    private final String id;
    private final int defaultSpeedPercent;
    private final String configPath;
    private final String configTranslationKey;

    LavaFurnaceTier(String id, int defaultSpeedPercent, String configPath, String configTranslationKey) {
        this.id = id;
        this.defaultSpeedPercent = defaultSpeedPercent;
        this.configPath = configPath;
        this.configTranslationKey = "lavainfused.configuration." + configTranslationKey;
    }

    /** Registry id for the block and its block item. */
    public String id() {
        return id;
    }

    /** Translation key for the block name. */
    public String translationKey() {
        return "block.lavainfused." + id;
    }

    /** Default cooking speed as a percentage of the vanilla furnace. */
    public int defaultSpeedPercent() {
        return defaultSpeedPercent;
    }

    /** Configuration file path for this tier's speed option. */
    public String configPath() {
        return configPath;
    }

    /** Translation key for this tier's speed option. */
    public String configTranslationKey() {
        return configTranslationKey;
    }

    /** Returns the tier with the given registry id, or throws if unknown. */
    public static LavaFurnaceTier byId(String id) {
        for (LavaFurnaceTier tier : values()) {
            if (tier.id.equals(id)) {
                return tier;
            }
        }
        throw new IllegalArgumentException("Unknown Lava-Infused furnace tier: " + id);
    }
}
