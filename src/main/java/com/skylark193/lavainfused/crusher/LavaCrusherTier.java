package com.skylark193.lavainfused.crusher;

import com.mojang.serialization.Codec;

/**
 * The four Lava-Infused crusher tiers.
 *
 * <p>Kept free of Minecraft registry classes so it can be used by unit tests
 * without bootstrapping the game.</p>
 */
public enum LavaCrusherTier {
    BASE("lava_infused_crusher", 150, "crusherBaseSpeed", "crusher_base_speed"),
    IRON("iron_lava_infused_crusher", 175, "crusherIronSpeed", "crusher_iron_speed"),
    GOLD("gold_lava_infused_crusher", 200, "crusherGoldSpeed", "crusher_gold_speed"),
    DIAMOND("diamond_lava_infused_crusher", 225, "crusherDiamondSpeed", "crusher_diamond_speed");

    /** Codec stored on {@link com.skylark193.lavainfused.block.LavaCrusherBlock}. */
    public static final Codec<LavaCrusherTier> CODEC = Codec.STRING.xmap(LavaCrusherTier::byId, LavaCrusherTier::id);

    private final String id;
    private final int defaultSpeedPercent;
    private final String configPath;
    private final String configTranslationKey;

    LavaCrusherTier(String id, int defaultSpeedPercent, String configPath, String configTranslationKey) {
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

    /** Default crushing speed as a percentage of the baseline 200-tick cycle. */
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
    public static LavaCrusherTier byId(String id) {
        for (LavaCrusherTier tier : values()) {
            if (tier.id.equals(id)) {
                return tier;
            }
        }
        throw new IllegalArgumentException("Unknown Lava-Infused crusher tier: " + id);
    }
}
