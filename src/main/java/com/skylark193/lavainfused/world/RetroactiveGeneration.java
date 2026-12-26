package com.skylark193.lavainfused.world;

import java.util.List;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

import com.skylark193.lavainfused.block.ModBlocks;
import com.skylark193.lavainfused.config.LavaInfusedConfig;
import com.skylark193.lavainfused.world.LavaVeinPlacer.RetroactiveType;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.neoforge.event.level.ChunkEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * Performs one-time retroactive Lava-Infused generation in existing overworld
 * chunks when the matching config toggles are enabled.
 *
 * <p>Chunk load events are queued and processed on the next server tick because
 * server chunk load events fire before the chunk is promoted to full status.</p>
 */
public final class RetroactiveGeneration {
    private static final int MAX_CHUNKS_PER_TICK = 16;

    private static final Queue<PendingChunk> PENDING_CHUNKS = new ConcurrentLinkedQueue<>();

    private record PendingChunk(ServerLevel level, ChunkPos pos, boolean newChunk) {}

    private RetroactiveGeneration() {}

    /** Queues an overworld chunk for retroactive processing after it loads. */
    public static void onChunkLoad(ChunkEvent.Load event) {
        Level level = event.getChunk().getLevel();
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        if (serverLevel.dimension() != Level.OVERWORLD) {
            return;
        }
        if (!event.isNewChunk()
                && !LavaInfusedConfig.shouldRetroactivelyGenerateStone()
                && !LavaInfusedConfig.shouldRetroactivelyGenerateDeepslate()) {
            return;
        }
        PENDING_CHUNKS.add(new PendingChunk(serverLevel, event.getChunk().getPos(), event.isNewChunk()));
    }

    /** Processes a bounded batch of queued chunks after each server tick. */
    public static void onServerTick(ServerTickEvent.Post event) {
        for (int processed = 0; processed < MAX_CHUNKS_PER_TICK && !PENDING_CHUNKS.isEmpty(); processed++) {
            PendingChunk pending = PENDING_CHUNKS.poll();
            if (pending == null) {
                break;
            }
            if (pending.level().getServer() != event.getServer()) {
                continue;
            }
            processChunk(pending);
        }
    }

    /** Drops any pending work when the server stops. */
    public static void onServerStopping(ServerStoppingEvent event) {
        PENDING_CHUNKS.clear();
    }

    private static void processChunk(PendingChunk pending) {
        ServerLevel level = pending.level();
        ChunkPos chunkPos = pending.pos();
        boolean newChunk = pending.newChunk();
        boolean stoneEnabled = !newChunk && LavaInfusedConfig.shouldRetroactivelyGenerateStone();
        boolean deepslateEnabled = !newChunk && LavaInfusedConfig.shouldRetroactivelyGenerateDeepslate();
        if (!newChunk && !stoneEnabled && !deepslateEnabled) {
            return;
        }

        long chunkKey = chunkPos.pack();
        RetroactiveGenerationData data =
                level.getDataStorage().computeIfAbsent(RetroactiveGenerationData.TYPE);

        if (newChunk) {
            // Newly generated chunks already contain worldgen veins; never
            // retroactively modify them if configs are enabled later.
            data.markProcessed(RetroactiveType.STONE, chunkKey);
            data.markProcessed(RetroactiveType.DEEPSLATE, chunkKey);
            return;
        }

        LevelChunk chunk = level.getChunkSource().getChunkNow(chunkPos.x(), chunkPos.z());
        if (chunk == null) {
            // Do not mark the chunk so it can be retried after a future load.
            return;
        }

        long worldSeed = level.getSeed();
        int minY = level.getMinY();
        int maxY = level.getMaxY();

        if (stoneEnabled && !data.isProcessed(RetroactiveType.STONE, chunkKey)) {
            placeVeins(level, chunkPos, RetroactiveType.STONE, worldSeed, minY, maxY);
            data.markProcessed(RetroactiveType.STONE, chunkKey);
        }
        if (deepslateEnabled && !data.isProcessed(RetroactiveType.DEEPSLATE, chunkKey)) {
            placeVeins(level, chunkPos, RetroactiveType.DEEPSLATE, worldSeed, minY, maxY);
            data.markProcessed(RetroactiveType.DEEPSLATE, chunkKey);
        }
    }

    private static void placeVeins(
            ServerLevel level,
            ChunkPos chunkPos,
            RetroactiveType type,
            long worldSeed,
            int minY,
            int maxY) {
        List<BlockPos> positions = LavaVeinPlacer.planVeins(
                chunkPos.x(), chunkPos.z(), worldSeed, type, minY, maxY);
        Block sourceBlock = switch (type) {
            case STONE -> Blocks.STONE;
            case DEEPSLATE -> Blocks.DEEPSLATE;
        };
        BlockState replacement = switch (type) {
            case STONE -> ModBlocks.LAVA_INFUSED_STONE.get().defaultBlockState();
            case DEEPSLATE -> ModBlocks.LAVA_INFUSED_DEEPSLATE.get().defaultBlockState();
        };

        for (BlockPos pos : positions) {
            BlockState current = level.getBlockState(pos);
            if (!current.is(sourceBlock)) {
                continue;
            }

            BlockState placed = replacement;
            if (type == RetroactiveType.DEEPSLATE) {
                placed = placed.setValue(
                        RotatedPillarBlock.AXIS,
                        current.getValue(RotatedPillarBlock.AXIS));
            }
            level.setBlock(pos, placed, Block.UPDATE_ALL);
        }
    }
}
