package com.skylark193.lavainfused.dust;

import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Pure name parsing, display naming, and tint lookup for raw-ore dusts.
 *
 * <p>Kept free of Minecraft classes so detection and colour rules can be unit
 * tested without bootstrapping the game.</p>
 */
public final class DustMaterials {
    private static final Pattern RAW_PREFIX = Pattern.compile("^raw_([a-z0-9_]+)$");
    private static final Pattern RAW_SUFFIX = Pattern.compile("^([a-z0-9_]+)_raw$");
    private static final Pattern DUST_SUFFIX = Pattern.compile("^([a-z0-9_]+)_dust$");
    private static final Pattern DUST_PREFIX = Pattern.compile("^dust_([a-z0-9_]+)$");
    private static final Pattern INGOT_SUFFIX = Pattern.compile("^([a-z0-9_]+)_ingot$");
    private static final Pattern INGOT_PREFIX = Pattern.compile("^ingot_([a-z0-9_]+)$");

    private static final Map<String, Integer> KNOWN_TINTS = Map.ofEntries(
            Map.entry("iron", 0xD8D8D8),
            Map.entry("copper", 0xE0794A),
            Map.entry("gold", 0xF7E15A),
            Map.entry("tin", 0xB8C4CC),
            Map.entry("lead", 0x6E7291),
            Map.entry("silver", 0xE6ECF0),
            Map.entry("nickel", 0xC9CED8),
            Map.entry("zinc", 0xBFC9A8),
            Map.entry("aluminum", 0xD9DEE3),
            Map.entry("aluminium", 0xD9DEE3),
            Map.entry("cobalt", 0x4A7FDB),
            Map.entry("tungsten", 0x6A6A78),
            Map.entry("platinum", 0xCFE3E8),
            Map.entry("uranium", 0x7BD35A),
            Map.entry("osmium", 0x8899BB),
            Map.entry("iridium", 0xB8B8DF),
            Map.entry("titanium", 0xB8BCC8),
            Map.entry("chromium", 0xC8D2D9),
            Map.entry("manganese", 0xB8A8C8),
            Map.entry("magnesium", 0xD8D8B8),
            Map.entry("lithium", 0xE0E8F0),
            Map.entry("bronze", 0xD08C4A),
            Map.entry("brass", 0xE0C05A),
            Map.entry("steel", 0x9AA0A8),
            Map.entry("electrum", 0xF0E28A),
            Map.entry("invar", 0xA8A294),
            Map.entry("constantan", 0xB89A7A),
            Map.entry("mythril", 0x7CE0D8),
            Map.entry("mithril", 0x7CE0D8),
            Map.entry("orichalcum", 0xE07A54),
            Map.entry("adamantite", 0xB03060),
            Map.entry("netherite", 0x6A5A60),
            Map.entry("rose_gold", 0xE8A090),
            Map.entry("bismuth", 0xD8A8D0),
            Map.entry("antimony", 0xC8C8D8));

    private DustMaterials() {}

    /** Extracts the material name from a raw-ore item path such as {@code raw_iron}. */
    public static Optional<String> rawMaterial(String path) {
        return firstMatch(RAW_PREFIX, RAW_SUFFIX, path);
    }

    /** Extracts the material name from a dust item path such as {@code iron_dust} or {@code dust_iron}. */
    public static Optional<String> dustMaterial(String path) {
        return firstMatch(DUST_SUFFIX, DUST_PREFIX, path);
    }

    /** Extracts the material name from an ingot item path such as {@code iron_ingot}. */
    public static Optional<String> ingotMaterial(String path) {
        return firstMatch(INGOT_SUFFIX, INGOT_PREFIX, path);
    }

    /** Registry path used for an auto-generated dust item. */
    public static String generatedDustPath(String material) {
        return material + "_dust";
    }

    /** Canonical dust path preferred when several mods register the same material dust. */
    public static boolean isCanonicalDustPath(String path, String material) {
        return (material + "_dust").equals(path);
    }

    /** Canonical ingot path preferred when selecting the smelting target. */
    public static boolean isCanonicalIngotPath(String path, String material) {
        return (material + "_ingot").equals(path);
    }

    /** Human-readable material name, e.g. {@code tungsten_steel} -> {@code Tungsten Steel}. */
    public static String displayName(String material) {
        if (material == null || material.isEmpty()) {
            return "";
        }
        StringBuilder builder = new StringBuilder(material.length());
        boolean capitalize = true;
        for (int i = 0; i < material.length(); i++) {
            char c = material.charAt(i);
            if (c == '_') {
                if (builder.length() > 0 && builder.charAt(builder.length() - 1) != ' ') {
                    builder.append(' ');
                }
                capitalize = true;
            } else if (capitalize) {
                builder.append(Character.toTitleCase(c));
                capitalize = false;
            } else {
                builder.append(c);
            }
        }
        return builder.toString();
    }

    /** Display name for a generated dust item, e.g. {@code Iron Dust}. */
    public static String dustDisplayName(String material) {
        return displayName(material) + " Dust";
    }

    /**
     * Stable RGB tint for a material. Known materials use hand-picked ore
     * colours; unknown materials fall back to a deterministic muted hue derived
     * from the material name so both client and server agree.
     */
    public static int tintColor(String material) {
        if (material == null || material.isEmpty()) {
            return 0xC8C8C8;
        }
        Integer known = KNOWN_TINTS.get(material.toLowerCase(Locale.ROOT));
        if (known != null) {
            return known;
        }
        int hash = fnv1a(material);
        float hue = (hash & 0xFFFF) / 65536.0F;
        float saturation = 0.35F + ((hash >>> 16) & 0xFF) / 255.0F * 0.25F;
        float value = 0.82F + ((hash >>> 24) & 0xFF) / 255.0F * 0.12F;
        return hsvToRgb(hue, saturation, value);
    }

    private static float saturate(float value) {
        return Math.clamp(value, 0.0F, 1.0F);
    }

    private static int hsvToRgb(float hue, float saturation, float value) {
        float h = saturate(hue) * 6.0F;
        float s = saturate(saturation);
        float v = saturate(value);
        int sector = (int) Math.floor(h) % 6;
        float fraction = h - (float) Math.floor(h);
        float p = v * (1.0F - s);
        float q = v * (1.0F - s * fraction);
        float t = v * (1.0F - s * (1.0F - fraction));
        float r;
        float g;
        float b;
        switch (sector) {
            case 0 -> {
                r = v;
                g = t;
                b = p;
            }
            case 1 -> {
                r = q;
                g = v;
                b = p;
            }
            case 2 -> {
                r = p;
                g = v;
                b = t;
            }
            case 3 -> {
                r = p;
                g = q;
                b = v;
            }
            case 4 -> {
                r = t;
                g = p;
                b = v;
            }
            default -> {
                r = v;
                g = p;
                b = q;
            }
        }
        int red = Math.clamp(Math.round(r * 255.0F), 0, 255);
        int green = Math.clamp(Math.round(g * 255.0F), 0, 255);
        int blue = Math.clamp(Math.round(b * 255.0F), 0, 255);
        return (red << 16) | (green << 8) | blue;
    }

    private static int fnv1a(String value) {
        int hash = 0x811C9DC5;
        for (int i = 0; i < value.length(); i++) {
            hash ^= value.charAt(i);
            hash *= 0x01000193;
        }
        return hash;
    }

    private static Optional<String> firstMatch(Pattern first, Pattern second, String path) {
        if (path == null || path.isEmpty()) {
            return Optional.empty();
        }
        Matcher matcher = first.matcher(path);
        if (matcher.matches()) {
            return Optional.of(matcher.group(1));
        }
        matcher = second.matcher(path);
        if (matcher.matches()) {
            return Optional.of(matcher.group(1));
        }
        return Optional.empty();
    }
}
