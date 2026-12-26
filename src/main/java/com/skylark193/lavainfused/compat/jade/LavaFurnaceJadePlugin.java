package com.skylark193.lavainfused.compat.jade;

import com.skylark193.lavainfused.LavaInfused;
import com.skylark193.lavainfused.block.LavaFurnaceBlock;
import com.skylark193.lavainfused.block.entity.LavaFurnaceBlockEntity;

import net.minecraft.resources.Identifier;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;

/**
 * Jade integration entry point for Lava-Infused furnaces.
 */
@WailaPlugin
public final class LavaFurnaceJadePlugin implements IWailaPlugin {
    public static final Identifier FURNACE_UID = Identifier.fromNamespaceAndPath(LavaInfused.MODID, "lava_furnace");

    @Override
    public void register(IWailaCommonRegistration registration) {
        registration.registerBlockDataProvider(LavaFurnaceJadeServerData.INSTANCE, LavaFurnaceBlockEntity.class);
    }

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        registration.registerBlockComponent(LavaFurnaceJadeClientProvider.INSTANCE, LavaFurnaceBlock.class);
    }
}
