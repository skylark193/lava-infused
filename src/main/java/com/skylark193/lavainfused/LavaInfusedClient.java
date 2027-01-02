package com.skylark193.lavainfused;

import com.skylark193.lavainfused.datagen.ModDatagen;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

@Mod(value = LavaInfused.MODID, dist = Dist.CLIENT)
public class LavaInfusedClient {
    public LavaInfusedClient(IEventBus modEventBus, ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        modEventBus.addListener(ModDatagen::gatherData);
    }
}
