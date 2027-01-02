package com.skylark193.lavainfused;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;
import com.skylark193.lavainfused.dust.DynamicDustPack;
import com.skylark193.lavainfused.dust.DynamicDusts;
import com.skylark193.lavainfused.dust.DynamicRecipes;
import com.skylark193.lavainfused.registry.ModAttachments;
import com.skylark193.lavainfused.registry.ModBlockEntities;
import com.skylark193.lavainfused.registry.ModBlocks;
import com.skylark193.lavainfused.registry.ModCreativeTabs;
import com.skylark193.lavainfused.registry.ModFeatures;
import com.skylark193.lavainfused.registry.ModItems;
import com.skylark193.lavainfused.registry.ModMenus;
import com.skylark193.lavainfused.registry.ModRecipes;
import com.skylark193.lavainfused.worldgen.RetroactiveGeneration;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddPackFindersEvent;
import net.neoforged.neoforge.event.ModifyRecipeJsonsEvent;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.event.level.ChunkEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

// The value here should match an entry in the META-INF/neoforge.mods.toml file
@Mod(LavaInfused.MODID)
public class LavaInfused {
    // Define mod id in a common place for everything to reference
    public static final String MODID = "lavainfused";
    // Directly reference a slf4j logger
    public static final Logger LOGGER = LogUtils.getLogger();

    // The constructor for the mod class is the first code that is run when your mod is loaded.
    // FML will recognize some parameter types like IEventBus or ModContainer and pass them in automatically.
    public LavaInfused(IEventBus modEventBus, ModContainer modContainer) {
        ModBlocks.register(modEventBus);
        ModItems.register(modEventBus);
        ModFeatures.register(modEventBus);
        ModBlockEntities.register(modEventBus);
        ModMenus.register(modEventBus);
        ModRecipes.register(modEventBus);
        ModCreativeTabs.register(modEventBus);
        ModAttachments.register(modEventBus);

        // Dynamic raw-ore dusts: created after all mods' item registrations, served by a runtime pack,
        // and accompanied by runtime smelting/crushing recipes derived from the resolved materials.
        modEventBus.addListener(RegisterEvent.class, DynamicDusts::onRegister);
        modEventBus.addListener(AddPackFindersEvent.class, DynamicDustPack::onAddPackFinders);
        NeoForge.EVENT_BUS.addListener(ModifyRecipeJsonsEvent.class, DynamicRecipes::onModifyRecipeJsons);
        // Custom recipe types are not synced to clients by default; send them so client-side recipe consumers can see them.
        NeoForge.EVENT_BUS.addListener(OnDatapackSyncEvent.class,
                event -> event.sendRecipes(ModRecipes.CRUSHER_TYPE.get(), ModRecipes.INFUSING_TYPE.get()));

        modContainer.registerConfig(ModConfig.Type.COMMON, Config.SPEC);

        NeoForge.EVENT_BUS.addListener(ChunkEvent.Load.class, RetroactiveGeneration::onChunkLoad);

        LOGGER.debug("{} initialized", MODID);
    }
}
