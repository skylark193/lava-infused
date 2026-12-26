package com.skylark193.lavainfused.client.data;

import com.skylark193.lavainfused.LavaInfused;

import net.minecraft.data.PackOutput;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.data.event.GatherDataEvent;

/**
 * Client-only DataGen wiring, kept separate so dedicated servers never load
 * {@code net.minecraft.client.data.models.ModelProvider}.
 */
@EventBusSubscriber(modid = LavaInfused.MODID, value = Dist.CLIENT)
public final class ClientDataGenerators {
    private ClientDataGenerators() {}

    @SubscribeEvent
    public static void gatherData(GatherDataEvent.Client event) {
        PackOutput output = event.getGenerator().getPackOutput();
        event.addProvider(new ModModelProvider(output));
    }
}
