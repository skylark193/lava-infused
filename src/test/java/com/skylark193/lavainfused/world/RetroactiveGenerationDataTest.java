package com.skylark193.lavainfused.world;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.google.gson.JsonElement;
import com.mojang.serialization.JsonOps;
import com.skylark193.lavainfused.world.LavaVeinPlacer.RetroactiveType;

import net.minecraft.resources.Identifier;

class RetroactiveGenerationDataTest {
    private static final long STONE_CHUNK_KEY = 0x00000001_FFFFFFFEL;
    private static final long DEEPSLATE_CHUNK_KEY = 0xFFFFFFFD_00000004L;

    @Test
    void tracksStoneAndDeepslateChunksIndependently() {
        RetroactiveGenerationData data = new RetroactiveGenerationData();

        assertFalse(data.isProcessed(RetroactiveType.STONE, STONE_CHUNK_KEY));
        assertFalse(data.isProcessed(RetroactiveType.DEEPSLATE, DEEPSLATE_CHUNK_KEY));

        data.markProcessed(RetroactiveType.STONE, STONE_CHUNK_KEY);
        data.markProcessed(RetroactiveType.DEEPSLATE, DEEPSLATE_CHUNK_KEY);

        assertTrue(data.isProcessed(RetroactiveType.STONE, STONE_CHUNK_KEY));
        assertFalse(data.isProcessed(RetroactiveType.DEEPSLATE, STONE_CHUNK_KEY));
        assertTrue(data.isProcessed(RetroactiveType.DEEPSLATE, DEEPSLATE_CHUNK_KEY));
        assertFalse(data.isProcessed(RetroactiveType.STONE, DEEPSLATE_CHUNK_KEY));
        assertTrue(data.isDirty());
    }

    @Test
    void codecRoundTripsProcessedChunks() {
        long firstStone = 0x00000005_00000006L;
        long secondStone = 0xFFFFFFF9_00000008L;
        long deepslate = 0x00000009_FFFFFFF6L;

        RetroactiveGenerationData data = new RetroactiveGenerationData();
        data.markProcessed(RetroactiveType.STONE, firstStone);
        data.markProcessed(RetroactiveType.STONE, secondStone);
        data.markProcessed(RetroactiveType.DEEPSLATE, deepslate);
        data.setDirty(false);

        JsonElement json = RetroactiveGenerationData.CODEC
                .encodeStart(JsonOps.INSTANCE, data)
                .getOrThrow();
        RetroactiveGenerationData decoded = RetroactiveGenerationData.CODEC
                .parse(JsonOps.INSTANCE, json)
                .getOrThrow();

        assertTrue(decoded.isProcessed(RetroactiveType.STONE, firstStone));
        assertTrue(decoded.isProcessed(RetroactiveType.STONE, secondStone));
        assertFalse(decoded.isProcessed(RetroactiveType.STONE, deepslate));
        assertTrue(decoded.isProcessed(RetroactiveType.DEEPSLATE, deepslate));
        assertFalse(decoded.isDirty());

        decoded.markProcessed(RetroactiveType.STONE, firstStone);
        assertFalse(decoded.isDirty(), "Already processed chunks do not dirty saved data");
        decoded.markProcessed(RetroactiveType.DEEPSLATE, secondStone);
        assertTrue(decoded.isDirty());
    }

    @Test
    void savedDataTypeUsesModNamespace() {
        assertEquals(
                Identifier.fromNamespaceAndPath("lavainfused", "retroactive_generation"),
                RetroactiveGenerationData.TYPE.id());
    }
}
