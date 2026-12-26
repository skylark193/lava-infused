package com.skylark193.lavainfused.block;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.skylark193.lavainfused.block.entity.LavaCrusherBlockEntity;
import com.skylark193.lavainfused.block.entity.ModBlockEntities;
import com.skylark193.lavainfused.crusher.LavaCrusherTier;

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
 * A tiered Lava-Infused crusher.
 *
 * <p>Uses the vanilla furnace block state ({@code FACING}, {@code LIT}) so
 * furnace-style orientable models and block state generation apply directly.
 * {@link LavaCrusherBlockEntity} handles raw-ore detection, speed, and fuel
 * mechanics.</p>
 */
public class LavaCrusherBlock extends AbstractFurnaceBlock {
    public static final MapCodec<LavaCrusherBlock> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            LavaCrusherTier.CODEC.fieldOf("tier").forGetter(LavaCrusherBlock::tier),
            BlockBehaviour.propertiesCodec())
            .apply(instance, LavaCrusherBlock::new));

    private final LavaCrusherTier tier;

    public LavaCrusherBlock(LavaCrusherTier tier, BlockBehaviour.Properties properties) {
        super(properties);
        this.tier = tier;
    }

    /** Returns which crusher tier this block belongs to. */
    public LavaCrusherTier tier() {
        return tier;
    }

    @Override
    protected MapCodec<? extends AbstractFurnaceBlock> codec() {
        return CODEC;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new LavaCrusherBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(
            Level level, BlockState state, BlockEntityType<T> type) {
        if (level instanceof ServerLevel serverLevel) {
            return createTickerHelper(
                    type,
                    ModBlockEntities.LAVA_CRUSHER.get(),
                    (innerLevel, pos, blockState, entity) ->
                            LavaCrusherBlockEntity.serverTick(serverLevel, pos, blockState, entity));
        }
        return null;
    }

    @Override
    protected void openContainer(Level level, BlockPos pos, Player player) {
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof LavaCrusherBlockEntity) {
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
                level.playLocalSound(x, y, z, SoundEvents.FURNACE_FIRE_CRACKLE, SoundSource.BLOCKS, 1.0F, 0.85F, false);
            }

            Direction direction = state.getValue(FACING);
            Direction.Axis axis = direction.getAxis();
            double ss = random.nextDouble() * 0.6 - 0.3;
            double dx = axis == Direction.Axis.X ? direction.getStepX() * 0.52 : ss;
            double dy = random.nextDouble() * 6.0 / 16.0;
            double dz = axis == Direction.Axis.Z ? direction.getStepZ() * 0.52 : ss;
            level.addParticle(ParticleTypes.SMOKE, x + dx, y + dy, z + dz, 0.0, 0.0, 0.0);
            if (random.nextDouble() < 0.5) {
                level.addParticle(ParticleTypes.LAVA, x + dx, y + dy, z + dz, 0.0, 0.0, 0.0);
            }
        }
    }
}
