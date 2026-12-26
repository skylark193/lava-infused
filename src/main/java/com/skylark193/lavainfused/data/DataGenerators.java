package com.skylark193.lavainfused.data;

import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

import com.skylark193.lavainfused.world.ModWorldgen;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.neoforged.neoforge.data.event.GatherDataEvent;

/**
 * Registers every DataGen provider for Lava-Infused.
 */
public final class DataGenerators {
    private DataGenerators() {}

    /**
     * Entry point wired to the mod event bus for client data runs, which are
     * used by {@code runData}. Registers the server-safe providers shared by
     * data runs; client-only model generation is handled separately by
     * {@code ClientDataGenerators} in the client distribution.
     */
    public static void gatherClientData(GatherDataEvent.Client event) {
        gatherData(event);
    }

    /** Entry point wired to the mod event bus for server-only data runs. */
    public static void gatherServerData(GatherDataEvent.Server event) {
        gatherData(event);
    }

    private static void gatherData(GatherDataEvent event) {
        event.createDatapackRegistryObjects(ModWorldgen.DATAPACK_REGISTRIES);

        PackOutput output = event.getGenerator().getPackOutput();
        CompletableFuture<HolderLookup.Provider> lookupProvider = event.getLookupProvider();

        event.addProvider(new ModBlockTagsProvider(output, lookupProvider));
        event.addProvider(new LootTableProvider(
                output,
                Set.of(),
                List.of(new LootTableProvider.SubProviderEntry(
                        ModBlockLootProvider::new, LootContextParamSets.BLOCK)),
                lookupProvider));
        event.addProvider(new ModRecipeProvider.Runner(output, lookupProvider));
        event.addProvider(new ModLanguageProvider(output));
        event.addProvider(new ModFuelDataMapProvider(output, lookupProvider));
    }
}
