package com.skylark193.lavainfused.world;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.skylark193.lavainfused.world.LavaVeinPlacer.RetroactiveType;

import net.minecraft.core.BlockPos;

class LavaVeinPlacerTest {
    private static final int WORLD_MIN_Y = -64;
    private static final int WORLD_MAX_Y = 319;
    private static final long WORLD_SEED = 123_456_789L;

    @Test
    void stoneVeinsAreUniqueAndInsideChunkAndStoneHeightBands() {
        List<BlockPos> positions = LavaVeinPlacer.planVeins(
                3, -7, WORLD_SEED, RetroactiveType.STONE, WORLD_MIN_Y, WORLD_MAX_Y);

        assertFalse(positions.isEmpty());
        assertEquals(positions.size(), new HashSet<>(positions).size());

        boolean foundUpperVein = false;
        for (BlockPos pos : positions) {
            assertInsideChunk(3, -7, pos);
            boolean lower = pos.getY() >= 0 && pos.getY() <= 60;
            boolean upper = pos.getY() >= 64 && pos.getY() <= 128;
            assertTrue(lower || upper, "Unexpected stone vein height: " + pos.getY());
            foundUpperVein |= upper;
        }

        // Over many chunks the rare upper band must occur at least once.
        boolean anyUpper = foundUpperVein;
        for (int chunkX = 0; chunkX < 128 && !anyUpper; chunkX++) {
            List<BlockPos> other = LavaVeinPlacer.planVeins(
                    chunkX, 11, WORLD_SEED, RetroactiveType.STONE, WORLD_MIN_Y, WORLD_MAX_Y);
            anyUpper = other.stream().anyMatch(pos -> pos.getY() >= 64);
        }
        assertTrue(anyUpper, "Expected occasional upper stone veins");
    }

    @Test
    void deepslateVeinsStayInsideChunkAndDeepslateHeightBand() {
        List<BlockPos> positions = LavaVeinPlacer.planVeins(
                -12, 5, WORLD_SEED, RetroactiveType.DEEPSLATE, WORLD_MIN_Y, WORLD_MAX_Y);

        assertFalse(positions.isEmpty());
        assertEquals(positions.size(), new HashSet<>(positions).size());
        for (BlockPos pos : positions) {
            assertInsideChunk(-12, 5, pos);
            assertTrue(pos.getY() >= WORLD_MIN_Y && pos.getY() <= 0,
                    "Deepslate vein out of range: " + pos.getY());
        }
    }

    @Test
    void veinPlanningIsDeterministicAndSeedDependent() {
        List<BlockPos> first = LavaVeinPlacer.planVeins(
                9, 4, WORLD_SEED, RetroactiveType.STONE, WORLD_MIN_Y, WORLD_MAX_Y);
        List<BlockPos> repeated = LavaVeinPlacer.planVeins(
                9, 4, WORLD_SEED, RetroactiveType.STONE, WORLD_MIN_Y, WORLD_MAX_Y);
        List<BlockPos> otherSeed = LavaVeinPlacer.planVeins(
                9, 4, WORLD_SEED + 1, RetroactiveType.STONE, WORLD_MIN_Y, WORLD_MAX_Y);
        List<BlockPos> otherChunk = LavaVeinPlacer.planVeins(
                10, 4, WORLD_SEED, RetroactiveType.STONE, WORLD_MIN_Y, WORLD_MAX_Y);
        List<BlockPos> otherType = LavaVeinPlacer.planVeins(
                9, 4, WORLD_SEED, RetroactiveType.DEEPSLATE, WORLD_MIN_Y, WORLD_MAX_Y);

        assertEquals(first, repeated);
        assertNotEquals(first, otherSeed);
        assertNotEquals(first, otherChunk);
        assertNotEquals(first, otherType);
    }

    @Test
    void heightBoundsClampOrSkipVeins() {
        List<BlockPos> clampedDeepslate = LavaVeinPlacer.planVeins(
                0, 0, WORLD_SEED, RetroactiveType.DEEPSLATE, WORLD_MIN_Y, -20);
        assertFalse(clampedDeepslate.isEmpty());
        assertTrue(clampedDeepslate.stream().allMatch(pos -> pos.getY() >= WORLD_MIN_Y && pos.getY() <= -20));

        assertTrue(LavaVeinPlacer.planVeins(
                0, 0, WORLD_SEED, RetroactiveType.STONE, WORLD_MIN_Y, -1).isEmpty());
        assertTrue(LavaVeinPlacer.planVeins(
                0, 0, WORLD_SEED, RetroactiveType.DEEPSLATE, 1, WORLD_MAX_Y).isEmpty());
        assertTrue(LavaVeinPlacer.planVeins(
                0, 0, WORLD_SEED, RetroactiveType.STONE, 10, 0).isEmpty());
    }

    private static void assertInsideChunk(int chunkX, int chunkZ, BlockPos pos) {
        int minX = chunkX * 16;
        int minZ = chunkZ * 16;
        assertTrue(pos.getX() >= minX && pos.getX() <= minX + 15,
                "X outside chunk: " + pos.getX());
        assertTrue(pos.getZ() >= minZ && pos.getZ() <= minZ + 15,
                "Z outside chunk: " + pos.getZ());
    }
}
