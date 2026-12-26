package com.skylark193.lavainfused.data;

import java.util.concurrent.CompletableFuture;

import com.skylark193.lavainfused.item.ModItems;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.DataMapProvider;
import net.neoforged.neoforge.registries.datamaps.builtin.FurnaceFuel;
import net.neoforged.neoforge.registries.datamaps.builtin.NeoForgeDataMaps;

/**
 * Furnace fuel data map entries for Lava-Infused items.
 *
 * <p>Lava-Infused Coal burns for 2400 ticks in standard furnaces, matching
 * twelve vanilla smelts.</p>
 */
public final class ModFuelDataMapProvider extends DataMapProvider {
    public ModFuelDataMapProvider(
            PackOutput packOutput, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(packOutput, lookupProvider);
    }

    @Override
    protected void gather(HolderLookup.Provider provider) {
        this.builder(NeoForgeDataMaps.FURNACE_FUELS).add(
                ModItems.LAVA_INFUSED_COAL.get().builtInRegistryHolder(),
                new FurnaceFuel(2400),
                false);
    }

    @Override
    public String getName() {
        return "Lava-Infused data maps";
    }
}
