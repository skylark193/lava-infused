package com.skylark193.lavainfused.compat.jade;

import com.skylark193.lavainfused.furnace.LavaInfusedFurnaceBlock;
import com.skylark193.lavainfused.furnace.LavaInfusedFurnaceBlockEntity;

import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.JadeIds;
import snownee.jade.api.WailaPlugin;

@WailaPlugin
public final class LavaInfusedJadePlugin implements IWailaPlugin {
    public LavaInfusedJadePlugin() {
    }

    @Override
    public void register(IWailaCommonRegistration registration) {
        registration.registerBlockDataProvider(LavaInfusedFurnaceJadeProvider.INSTANCE, LavaInfusedFurnaceBlockEntity.class);
    }

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        registration.registerBlockComponent(LavaInfusedFurnaceJadeClientProvider.INSTANCE, LavaInfusedFurnaceBlock.class);
        registration.addTooltipCollectedCallback((box, accessor) -> {
            if (accessor instanceof BlockAccessor blockAccessor
                    && blockAccessor.getBlockEntity() instanceof LavaInfusedFurnaceBlockEntity) {
                box.getTooltip().remove(JadeIds.MC_FURNACE);
            }
        });
    }
}
