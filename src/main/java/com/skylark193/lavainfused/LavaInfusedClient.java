package com.skylark193.lavainfused;

import com.skylark193.lavainfused.client.LavaInfusedCrusherScreen;
import com.skylark193.lavainfused.client.LavaInfusedFurnaceScreen;
import com.skylark193.lavainfused.client.LavaInfusedInfuserScreen;
import com.skylark193.lavainfused.datagen.ModDatagen;
import com.skylark193.lavainfused.registry.ModMenus;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

@Mod(value = LavaInfused.MODID, dist = Dist.CLIENT)
public class LavaInfusedClient {
    public LavaInfusedClient(IEventBus modEventBus, ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        modEventBus.addListener(ModDatagen::gatherData);
        modEventBus.addListener(RegisterMenuScreensEvent.class, event -> {
            event.register(ModMenus.LAVA_INFUSED_FURNACE_MENU.get(), LavaInfusedFurnaceScreen::new);
            event.register(ModMenus.LAVA_INFUSED_CRUSHER_MENU.get(), LavaInfusedCrusherScreen::new);
            event.register(ModMenus.LAVA_INFUSER_MENU.get(), LavaInfusedInfuserScreen::new);
        });
    }
}
