package com.skylark193.lavainfused.world;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import net.minecraft.core.BlockPos;

/**
 * Pure, deterministic planner for retroactive lava-vein layouts.
 *
 * <p>The planner only proposes block positions inside a chunk; callers decide
 * whether each position holds the matching vanilla block and may be replaced.</p>
 */
public final class LavaVeinPlacer {
    /** The two vanilla blocks retroactive generation can replace. */
    public enum RetroactiveType {
        STONE,
        DEEPSLATE
    }

    private static final int CHUNK_SIZE = 16;
    private static final int VEIN_SIZE = 64;

    private static final int STONE_LOWER_MIN_Y = 0;
    private static final int STONE_LOWER_MAX_Y = 60;
    private static final int STONE_UPPER_MIN_Y = 64;
    private static final int STONE_UPPER_MAX_Y = 128;

    private static final long SALT_STONE_LOWER = 0x53544F4E454C4F57L;
    private static final long SALT_STONE_UPPER = 0x53544F4E45555050L;
    private static final long SALT_DEEPSLATE = 0x44454550534C4154L;

    private LavaVeinPlacer() {}

    /**
     * Plans the candidate vein positions for one chunk and chunk-generation
     * type. The result is deterministic for a given seed, chunk, type, and
     * height bounds.
     */
    public static List<BlockPos> planVeins(
            int chunkX,
            int chunkZ,
            long worldSeed,
            RetroactiveType type,
            int minY,
            int maxY) {
        if (type == null || minY > maxY) {
            return List.of();
        }

        int minX = chunkX * CHUNK_SIZE;
        int minZ = chunkZ * CHUNK_SIZE;
        List<BlockPos> positions = new ArrayList<>();
        Set<BlockPos> unique = new HashSet<>();

        switch (type) {
            case STONE -> {
                SplitMix64 lowerRandom = new SplitMix64(veinSeed(worldSeed, chunkX, chunkZ, SALT_STONE_LOWER));
                addVeins(lowerRandom, 2, STONE_LOWER_MIN_Y, STONE_LOWER_MAX_Y,
                        minY, maxY, minX, minZ, unique, positions);

                SplitMix64 upperRandom = new SplitMix64(veinSeed(worldSeed, chunkX, chunkZ, SALT_STONE_UPPER));
                if (upperRandom.nextInt(6) == 0) {
                    addVeins(upperRandom, 1, STONE_UPPER_MIN_Y, STONE_UPPER_MAX_Y,
                            minY, maxY, minX, minZ, unique, positions);
                }
            }
            case DEEPSLATE -> {
                SplitMix64 random = new SplitMix64(veinSeed(worldSeed, chunkX, chunkZ, SALT_DEEPSLATE));
                addVeins(random, 2, minY, 0, minY, maxY, minX, minZ, unique, positions);
            }
        }

        return List.copyOf(positions);
    }

    private static long veinSeed(long worldSeed, int chunkX, int chunkZ, long salt) {
        long hash = mix64(worldSeed ^ salt);
        hash = mix64(hash ^ chunkX);
        hash = mix64(hash ^ chunkZ);
        return hash;
    }

    private static long mix64(long value) {
        long z = value;
        z = (z ^ (z >>> 30)) * 0xBF58476D1CE4E5B9L;
        z = (z ^ (z >>> 27)) * 0x94D049BB133111EBL;
        return z ^ (z >>> 31);
    }

    private static void addVeins(
            SplitMix64 random,
            int count,
            int rangeMinY,
            int rangeMaxY,
            int minY,
            int maxY,
            int minX,
            int minZ,
            Set<BlockPos> unique,
            List<BlockPos> positions) {
        int lowY = Math.max(minY, rangeMinY);
        int highY = Math.min(maxY, rangeMaxY);
        if (lowY > highY) {
            return;
        }

        int maxX = minX + CHUNK_SIZE - 1;
        int maxZ = minZ + CHUNK_SIZE - 1;

        for (int vein = 0; vein < count; vein++) {
            int x = minX + random.nextInt(CHUNK_SIZE);
            int y = lowY + random.nextInt(highY - lowY + 1);
            int z = minZ + random.nextInt(CHUNK_SIZE);
            int direction = random.nextInt(6);

            for (int step = 0; step < VEIN_SIZE; step++) {
                BlockPos pos = new BlockPos(x, y, z);
                if (unique.add(pos)) {
                    positions.add(pos);
                }

                if (random.nextInt(5) == 0) {
                    direction = random.nextInt(6);
                }
                switch (direction) {
                    case 0 -> x++;
                    case 1 -> x--;
                    case 2 -> y++;
                    case 3 -> y--;
                    case 4 -> z++;
                    default -> z--;
                }

                x = Math.max(minX, Math.min(maxX, x));
                y = Math.max(lowY, Math.min(highY, y));
                z = Math.max(minZ, Math.min(maxZ, z));
            }
        }
    }

    /**
     * Small deterministic SplitMix64 generator so vein planning is independent
     * of Minecraft's random source state.
     */
    private static final class SplitMix64 {
        private long state;

        private SplitMix64(long seed) {
            this.state = seed;
        }

        private long nextLong() {
            long z = (this.state += 0x9E3779B97F4A7C15L);
            z = (z ^ (z >>> 30)) * 0xBF58476D1CE4E5B9L;
            z = (z ^ (z >>> 27)) * 0x94D049BB133111EBL;
            return z ^ (z >>> 31);
        }

        private int nextInt(int bound) {
            return (int) Long.remainderUnsigned(this.nextLong(), bound);
        }
    }
}
