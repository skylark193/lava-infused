package com.skylark193.lavainfused.world;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import com.skylark193.lavainfused.LavaInfused;
import com.skylark193.lavainfused.world.LavaVeinPlacer.RetroactiveType;

import net.minecraft.resources.Identifier;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

/**
 * Persistent record of chunks that have already received one-time retroactive
 * generation, tracked separately for stone and deepslate.
 */
public final class RetroactiveGenerationData extends SavedData {
    /** Saved data identifier within the overworld data storage. */
    public static final Identifier DATA_ID =
            Identifier.fromNamespaceAndPath(LavaInfused.MODID, "retroactive_generation");

    static final Codec<RetroactiveGenerationData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.LONG.listOf()
                    .optionalFieldOf("stone_chunks", List.of())
                    .forGetter(data -> data.sortedChunks(data.processedStoneChunks)),
            Codec.LONG.listOf()
                    .optionalFieldOf("deepslate_chunks", List.of())
                    .forGetter(data -> data.sortedChunks(data.processedDeepslateChunks)))
            .apply(instance, RetroactiveGenerationData::new));

    /** Type descriptor used with {@code SavedDataStorage#computeIfAbsent}. */
    public static final SavedDataType<RetroactiveGenerationData> TYPE =
            new SavedDataType<>(DATA_ID, RetroactiveGenerationData::new, CODEC);

    private final Set<Long> processedStoneChunks = new HashSet<>();
    private final Set<Long> processedDeepslateChunks = new HashSet<>();

    /** Creates empty saved data for a world that has not recorded any chunks yet. */
    public RetroactiveGenerationData() {}

    private RetroactiveGenerationData(List<Long> stoneChunks, List<Long> deepslateChunks) {
        this.processedStoneChunks.addAll(stoneChunks);
        this.processedDeepslateChunks.addAll(deepslateChunks);
    }

    private List<Long> sortedChunks(Set<Long> chunks) {
        return chunks.stream().sorted().toList();
    }

    /** Returns whether the given chunk was already processed for this type. */
    public boolean isProcessed(RetroactiveType type, long chunkKey) {
        return switch (type) {
            case STONE -> this.processedStoneChunks.contains(chunkKey);
            case DEEPSLATE -> this.processedDeepslateChunks.contains(chunkKey);
        };
    }

    /** Marks the given chunk as processed for this type. */
    public void markProcessed(RetroactiveType type, long chunkKey) {
        boolean added = switch (type) {
            case STONE -> this.processedStoneChunks.add(chunkKey);
            case DEEPSLATE -> this.processedDeepslateChunks.add(chunkKey);
        };
        if (added) {
            this.setDirty();
        }
    }
}
