package com.skylark193.lavainfused.block;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.skylark193.lavainfused.block.entity.LavaFurnaceBlockEntity;
import com.skylark193.lavainfused.block.entity.ModBlockEntities;
import com.skylark193.lavainfused.furnace.LavaFurnaceTier;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.RandomSource;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

/**
 * A tiered Lava-Infused furnace.
 *
 * <p>Uses the vanilla furnace block state ({@code FACING}, {@code LIT}) and
 * lets {@link LavaFurnaceBlockEntity} handle the configurable speed/fuel
 * mechanics.</p>
 */
public class LavaFurnaceBlock extends AbstractFurnaceBlock {
    public static final MapCodec<LavaFurnaceBlock> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            LavaFurnaceTier.CODEC.fieldOf("tier").forGetter(LavaFurnaceBlock::tier),
            BlockBehaviour.propertiesCodec())
            .apply(instance, LavaFurnaceBlock::new));

    private final LavaFurnaceTier tier;

    public LavaFurnaceBlock(LavaFurnaceTier tier, BlockBehaviour.Properties properties) {
        super(properties);
        this.tier = tier;
    }

    /** Returns which furnace tier this block belongs to. */
    public LavaFurnaceTier tier() {
        return tier;
    }

    @Override
    protected MapCodec<? extends AbstractFurnaceBlock> codec() {
        return CODEC;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new LavaFurnaceBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(
            Level level, BlockState state, BlockEntityType<T> type) {
        if (level instanceof ServerLevel serverLevel) {
            return createTickerHelper(
                    type,
                    ModBlockEntities.LAVA_FURNACE.get(),
                    (innerLevel, pos, blockState, entity) ->
                            LavaFurnaceBlockEntity.serverTick(serverLevel, pos, blockState, entity));
        }
        return null;
    }

    @Override
    protected void openContainer(Level level, BlockPos pos, Player player) {
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof LavaFurnaceBlockEntity) {
            player.openMenu((MenuProvider) blockEntity);
            player.awardStat(Stats.INTERACT_WITH_FURNACE);
        }
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(LIT)) {
            double x = pos.getX() + 0.5;
            double y = pos.getY();
            double z = pos.getZ() + 0.5;
            if (random.nextDouble() < 0.1) {
                level.playLocalSound(x, y, z, SoundEvents.FURNACE_FIRE_CRACKLE, SoundSource.BLOCKS, 1.0F, 1.0F, false);
            }

            Direction direction = state.getValue(FACING);
            Direction.Axis axis = direction.getAxis();
            double ss = random.nextDouble() * 0.6 - 0.3;
            double dx = axis == Direction.Axis.X ? direction.getStepX() * 0.52 : ss;
            double dy = random.nextDouble() * 6.0 / 16.0;
            double dz = axis == Direction.Axis.Z ? direction.getStepZ() * 0.52 : ss;
            level.addParticle(ParticleTypes.SMOKE, x + dx, y + dy, z + dz, 0.0, 0.0, 0.0);
            level.addParticle(ParticleTypes.FLAME, x + dx, y + dy, z + dz, 0.0, 0.0, 0.0);
        }
    }
}
