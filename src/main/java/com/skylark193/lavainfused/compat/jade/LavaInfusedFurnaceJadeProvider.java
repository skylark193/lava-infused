package com.skylark193.lavainfused.compat.jade;

import com.skylark193.lavainfused.LavaInfused;
import com.skylark193.lavainfused.furnace.LavaInfusedFurnaceBlockEntity;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.StreamServerDataProvider;

/**
 * Streams live Lava-Infused Furnace status to Jade clients. All values come from the block
 * entity's live getters so config changes are reflected without restarting.
 */
public enum LavaInfusedFurnaceJadeProvider implements StreamServerDataProvider<BlockAccessor, LavaInfusedFurnaceJadeProvider.Data> {
    INSTANCE;

    private static final Identifier UID = Identifier.fromNamespaceAndPath(LavaInfused.MODID, "lava_furnace_stats");

    @Override
    public Identifier getUid() {
        return UID;
    }

    @Override
    public boolean shouldRequestData(BlockAccessor accessor) {
        return accessor.getBlockEntity() instanceof LavaInfusedFurnaceBlockEntity;
    }

    @Override
    public Data streamData(BlockAccessor accessor) {
        LavaInfusedFurnaceBlockEntity furnace = (LavaInfusedFurnaceBlockEntity) accessor.getBlockEntity();
        return new Data(
                furnace.speedPercent(),
                furnace.getLitTimeRemaining(),
                furnace.getLitTotalTime(),
                furnace.getProgressPermille(),
                furnace.getItemsLeftToBurn(),
                furnace.isActive(),
                furnace.isFuelAdjustmentEnabled(),
                furnace.hasReservedFuel(),
                furnace.getTierOrdinal());
    }

    @Override
    public StreamCodec<RegistryFriendlyByteBuf, Data> streamCodec() {
        return Data.STREAM_CODEC;
    }

    public record Data(
            int speedPercent,
            int litTimeRemaining,
            int litTotalTime,
            int progressPermille,
            int itemsLeft,
            boolean active,
            boolean adjustEnabled,
            boolean reservedFuel,
            int tierOrdinal) {
        public static final StreamCodec<RegistryFriendlyByteBuf, Data> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, Data::speedPercent,
                ByteBufCodecs.VAR_INT, Data::litTimeRemaining,
                ByteBufCodecs.VAR_INT, Data::litTotalTime,
                ByteBufCodecs.VAR_INT, Data::progressPermille,
                ByteBufCodecs.VAR_INT, Data::itemsLeft,
                ByteBufCodecs.BOOL, Data::active,
                ByteBufCodecs.BOOL, Data::adjustEnabled,
                ByteBufCodecs.BOOL, Data::reservedFuel,
                ByteBufCodecs.VAR_INT, Data::tierOrdinal,
                Data::new);
    }
}
