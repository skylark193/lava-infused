package com.skylark193.lavainfused.client.event;

import com.skylark193.lavainfused.LavaInfused;
import com.skylark193.lavainfused.client.screen.LavaCrusherScreen;
import com.skylark193.lavainfused.client.screen.LavaFurnaceScreen;
import com.skylark193.lavainfused.inventory.ModMenus;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

/**
 * Client-only screen registrations.
 */
@EventBusSubscriber(modid = LavaInfused.MODID, value = Dist.CLIENT)
public final class ClientScreenEvents {
    private ClientScreenEvents() {}

    @SubscribeEvent
    public static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenus.LAVA_FURNACE.get(), LavaFurnaceScreen::new);
        event.register(ModMenus.LAVA_CRUSHER.get(), LavaCrusherScreen::new);
    }
}
