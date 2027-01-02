package com.skylark193.lavainfused.registry;

import com.skylark193.lavainfused.LavaInfused;
import com.skylark193.lavainfused.crusher.LavaInfusedCrusherBlockEntity;
import com.skylark193.lavainfused.furnace.LavaInfusedFurnaceBlockEntity;
import com.skylark193.lavainfused.infuser.LavaInfusedInfuserBlockEntity;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, LavaInfused.MODID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<LavaInfusedFurnaceBlockEntity>> LAVA_INFUSED_FURNACE = BLOCK_ENTITY_TYPES.register(
            "lava_infused_furnace",
            () -> new BlockEntityType<>(
                    LavaInfusedFurnaceBlockEntity::new,
                    ModBlocks.LAVA_INFUSED_FURNACE.get(),
                    ModBlocks.IRON_LAVA_INFUSED_FURNACE.get(),
                    ModBlocks.GOLD_LAVA_INFUSED_FURNACE.get(),
                    ModBlocks.DIAMOND_LAVA_INFUSED_FURNACE.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<LavaInfusedCrusherBlockEntity>> LAVA_INFUSED_CRUSHER = BLOCK_ENTITY_TYPES.register(
            "lava_infused_crusher",
            () -> new BlockEntityType<>(
                    LavaInfusedCrusherBlockEntity::new,
                    ModBlocks.LAVA_INFUSED_CRUSHER.get(),
                    ModBlocks.IRON_LAVA_INFUSED_CRUSHER.get(),
                    ModBlocks.GOLD_LAVA_INFUSED_CRUSHER.get(),
                    ModBlocks.DIAMOND_LAVA_INFUSED_CRUSHER.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<LavaInfusedInfuserBlockEntity>> LAVA_INFUSER = BLOCK_ENTITY_TYPES.register(
            "lava_infuser",
            () -> new BlockEntityType<>(
                    LavaInfusedInfuserBlockEntity::new,
                    ModBlocks.LAVA_INFUSER.get(),
                    ModBlocks.IRON_LAVA_INFUSER.get(),
                    ModBlocks.GOLD_LAVA_INFUSER.get(),
                    ModBlocks.DIAMOND_LAVA_INFUSER.get()));

    private ModBlockEntities() {
    }

    public static void register(IEventBus modEventBus) {
        BLOCK_ENTITY_TYPES.register(modEventBus);
    }
}
