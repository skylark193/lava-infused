package com.skylark193.lavainfused.block.entity;

import com.skylark193.lavainfused.LavaInfused;
import com.skylark193.lavainfused.block.ModBlocks;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Block entity registrations for Lava-Infused content.
 */
public final class ModBlockEntities {
    /** Deferred register for all mod block entities. */
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, LavaInfused.MODID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<LavaFurnaceBlockEntity>> LAVA_FURNACE =
            BLOCK_ENTITIES.register("lava_furnace", () -> new BlockEntityType<>(
                    LavaFurnaceBlockEntity::new,
                    ModBlocks.LAVA_INFUSED_FURNACE.get(),
                    ModBlocks.IRON_LAVA_INFUSED_FURNACE.get(),
                    ModBlocks.GOLD_LAVA_INFUSED_FURNACE.get(),
                    ModBlocks.DIAMOND_LAVA_INFUSED_FURNACE.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<LavaCrusherBlockEntity>> LAVA_CRUSHER =
            BLOCK_ENTITIES.register("lava_crusher", () -> new BlockEntityType<>(
                    LavaCrusherBlockEntity::new,
                    ModBlocks.LAVA_INFUSED_CRUSHER.get(),
                    ModBlocks.IRON_LAVA_INFUSED_CRUSHER.get(),
                    ModBlocks.GOLD_LAVA_INFUSED_CRUSHER.get(),
                    ModBlocks.DIAMOND_LAVA_INFUSED_CRUSHER.get()));

    private ModBlockEntities() {}
}
