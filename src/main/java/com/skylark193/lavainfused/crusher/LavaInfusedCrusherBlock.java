package com.skylark193.lavainfused.crusher;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.skylark193.lavainfused.registry.ModBlockEntities;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.stats.Stats;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jspecify.annotations.Nullable;

/**
 * Tiered Lava-Infused Crusher block. Non-directional; the top texture animates via its mcmeta file,
 * so no blockstate properties are needed.
 */
public class LavaInfusedCrusherBlock extends BaseEntityBlock {
    public static final MapCodec<LavaInfusedCrusherBlock> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            StringRepresentable.fromEnum(CrusherTier::values).fieldOf("tier").forGetter(LavaInfusedCrusherBlock::tier),
            BlockBehaviour.propertiesCodec()
    ).apply(instance, LavaInfusedCrusherBlock::new));

    private final CrusherTier tier;

    public LavaInfusedCrusherBlock(CrusherTier tier, BlockBehaviour.Properties properties) {
        super(properties);
        this.tier = tier;
    }

    public CrusherTier tier() {
        return this.tier;
    }

    @Override
    public MapCodec<LavaInfusedCrusherBlock> codec() {
        return CODEC;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos worldPosition, BlockState blockState) {
        return new LavaInfusedCrusherBlockEntity(worldPosition, blockState);
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState blockState, BlockEntityType<T> type) {
        if (level instanceof ServerLevel serverLevel) {
            return createTickerHelper(
                    type,
                    ModBlockEntities.LAVA_INFUSED_CRUSHER.get(),
                    (innerLevel, pos, state, entity) -> entity.tick(serverLevel, pos, state));
        }
        return null;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!level.isClientSide()) {
            BlockEntity blockEntity = level.getBlockEntity(pos);
            if (blockEntity instanceof LavaInfusedCrusherBlockEntity crusher) {
                player.openMenu((MenuProvider) crusher);
                player.awardStat(Stats.INTERACT_WITH_FURNACE);
                return InteractionResult.SUCCESS;
            }
            return InteractionResult.PASS;
        }
        return InteractionResult.SUCCESS;
    }
}
