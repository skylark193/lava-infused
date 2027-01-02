package com.skylark193.lavainfused.worldgen;

import com.skylark193.lavainfused.Config;
import com.skylark193.lavainfused.registry.ModAttachments;
import com.skylark193.lavainfused.registry.ModAttachments.RetroState;
import com.skylark193.lavainfused.registry.ModBlocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.neoforged.neoforge.event.level.ChunkEvent;

public final class RetroactiveGeneration {
    private static final int VEINS_PER_CHUNK = 2;
    private static final int VEIN_SIZE = 64;
    private static final int ORIGIN_ATTEMPTS = 64;
    private static final int MAX_STEPS = 256;
    private static final long STONE_SALT = 0x51A7E5L;
    private static final long DEEPSLATE_SALT = 0xD33B5A7EL;

    private RetroactiveGeneration() {
    }

    public static void onChunkLoad(ChunkEvent.Load event) {
        if (!(event.getLevel() instanceof ServerLevel level)) {
            return;
        }
        LevelChunk chunk = event.getChunk();

        // Naturally generated chunks already contain worldgen veins; never process them retroactively.
        if (event.isNewChunk()) {
            chunk.setData(ModAttachments.RETRO_STATE.get(), RetroState.DONE);
            return;
        }

        RetroState state = chunk.getExistingDataOrNull(ModAttachments.RETRO_STATE.get());
        if (state == null) {
            state = RetroState.NONE;
        }

        if (!Config.RETROACTIVE_GENERATION.getAsBoolean()) {
            return;
        }

        boolean doStone = Config.RETROACTIVE_STONE_GENERATION.getAsBoolean() && !state.stoneDone();
        boolean doDeepslate = Config.RETROACTIVE_DEEPSLATE_GENERATION.getAsBoolean() && !state.deepslateDone();
        if (!doStone && !doDeepslate) {
            return;
        }

        long worldSeed = level.getSeed();
        if (doStone) {
            generateVeins(level, chunk, Blocks.STONE, ModBlocks.LAVA_INFUSED_STONE.get().defaultBlockState(), worldSeed, STONE_SALT);
        }
        if (doDeepslate) {
            generateVeins(level, chunk, Blocks.DEEPSLATE, ModBlocks.LAVA_INFUSED_DEEPSLATE.get().defaultBlockState(), worldSeed, DEEPSLATE_SALT);
        }

        chunk.setData(ModAttachments.RETRO_STATE.get(), new RetroState(state.stoneDone() || doStone, state.deepslateDone() || doDeepslate));
    }

    private static void generateVeins(ServerLevel level, LevelChunk chunk, Block target, BlockState replacement, long worldSeed, long salt) {
        int minY = level.getMinY();
        int maxY = level.getMaxY();
        if (!chunkMayContainTarget(chunk, target, minY, maxY)) {
            return;
        }

        ChunkPos chunkPos = chunk.getPos();
        long seed = worldSeed * 31L + chunkPos.pack() * 0x9E3779B97F4A7C15L + salt;
        RandomSource random = RandomSource.create(seed);

        for (int vein = 0; vein < VEINS_PER_CHUNK; vein++) {
            BlockPos.MutableBlockPos origin = findTargetOrigin(chunk, chunkPos, target, minY, maxY, random);
            if (origin == null) {
                continue;
            }
            carveVein(chunk, chunkPos, target, replacement, origin, minY, maxY, random);
        }
    }

    private static boolean chunkMayContainTarget(LevelChunk chunk, Block target, int minY, int maxY) {
        LevelChunkSection[] sections = chunk.getSections();
        for (int i = 0; i < sections.length; i++) {
            LevelChunkSection section = sections[i];
            if (section == null) {
                continue;
            }
            int sectionMinY = SectionPos.sectionToBlockCoord(chunk.getSectionYFromSectionIndex(i));
            if (sectionMinY + 16 <= minY || sectionMinY >= maxY) {
                continue;
            }
            if (section.maybeHas(state -> state.is(target))) {
                return true;
            }
        }
        return false;
    }

    private static BlockPos.MutableBlockPos findTargetOrigin(LevelChunk chunk, ChunkPos chunkPos, Block target, int minY, int maxY, RandomSource random) {
        int minX = chunkPos.getMinBlockX();
        int minZ = chunkPos.getMinBlockZ();
        int height = maxY - minY;
        if (height <= 0) {
            return null;
        }
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int attempt = 0; attempt < ORIGIN_ATTEMPTS; attempt++) {
            int x = minX + random.nextInt(16);
            int y = minY + random.nextInt(height);
            int z = minZ + random.nextInt(16);
            pos.set(x, y, z);
            if (chunk.getBlockState(pos).is(target)) {
                return pos;
            }
        }
        return null;
    }

    private static void carveVein(LevelChunk chunk, ChunkPos chunkPos, Block target, BlockState replacement, BlockPos.MutableBlockPos origin, int minY, int maxY, RandomSource random) {
        int minX = chunkPos.getMinBlockX();
        int maxX = chunkPos.getMaxBlockX();
        int minZ = chunkPos.getMinBlockZ();
        int maxZ = chunkPos.getMaxBlockZ();

        int x = origin.getX();
        int y = origin.getY();
        int z = origin.getZ();

        int dx = random.nextInt(3) - 1;
        int dy = random.nextInt(3) - 1;
        int dz = random.nextInt(3) - 1;
        if (dx == 0 && dy == 0 && dz == 0) {
            dx = 1;
        }

        int placed = 0;
        for (int step = 0; step < MAX_STEPS && placed < VEIN_SIZE; step++) {
            placed += brush(chunk, target, replacement, x, y, z, minX, maxX, minZ, maxZ, minY, maxY);

            dx += random.nextInt(3) - 1;
            dy += random.nextInt(3) - 1;
            dz += random.nextInt(3) - 1;
            dx = clamp(dx, -1, 1);
            dy = clamp(dy, -1, 1);
            dz = clamp(dz, -1, 1);
            if (dx == 0 && dy == 0 && dz == 0) {
                dx = random.nextBoolean() ? 1 : -1;
            }

            x += dx;
            y += dy;
            z += dz;

            if (x < minX) {
                x = minX;
                dx = -dx;
            } else if (x > maxX) {
                x = maxX;
                dx = -dx;
            }
            if (z < minZ) {
                z = minZ;
                dz = -dz;
            } else if (z > maxZ) {
                z = maxZ;
                dz = -dz;
            }
            if (y < minY) {
                y = minY;
                dy = -dy;
            } else if (y >= maxY) {
                y = maxY - 1;
                dy = -dy;
            }
        }
    }

    private static int brush(LevelChunk chunk, Block target, BlockState replacement, int cx, int cy, int cz, int minX, int maxX, int minZ, int maxZ, int minY, int maxY) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        int placed = 0;
        placed += tryReplace(chunk, target, replacement, pos, cx, cy, cz, minX, maxX, minZ, maxZ, minY, maxY);
        placed += tryReplace(chunk, target, replacement, pos, cx + 1, cy, cz, minX, maxX, minZ, maxZ, minY, maxY);
        placed += tryReplace(chunk, target, replacement, pos, cx - 1, cy, cz, minX, maxX, minZ, maxZ, minY, maxY);
        placed += tryReplace(chunk, target, replacement, pos, cx, cy + 1, cz, minX, maxX, minZ, maxZ, minY, maxY);
        placed += tryReplace(chunk, target, replacement, pos, cx, cy - 1, cz, minX, maxX, minZ, maxZ, minY, maxY);
        placed += tryReplace(chunk, target, replacement, pos, cx, cy, cz + 1, minX, maxX, minZ, maxZ, minY, maxY);
        placed += tryReplace(chunk, target, replacement, pos, cx, cy, cz - 1, minX, maxX, minZ, maxZ, minY, maxY);
        return placed;
    }

    private static int tryReplace(LevelChunk chunk, Block target, BlockState replacement, BlockPos.MutableBlockPos pos, int x, int y, int z, int minX, int maxX, int minZ, int maxZ, int minY, int maxY) {
        if (x < minX || x > maxX || z < minZ || z > maxZ || y < minY || y >= maxY) {
            return 0;
        }
        pos.set(x, y, z);
        if (!chunk.getBlockState(pos).is(target)) {
            return 0;
        }
        chunk.setBlockState(pos, replacement, Block.UPDATE_SKIP_ALL_SIDEEFFECTS);
        return 1;
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }
}
