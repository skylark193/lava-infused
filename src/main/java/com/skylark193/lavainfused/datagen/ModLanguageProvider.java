package com.skylark193.lavainfused.datagen;

import com.skylark193.lavainfused.LavaInfused;
import com.skylark193.lavainfused.registry.ModBlocks;

import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.LanguageProvider;

public class ModLanguageProvider extends LanguageProvider {
    public ModLanguageProvider(PackOutput output) {
        super(output, LavaInfused.MODID, "en_us");
    }

    @Override
    protected void addTranslations() {
        addBlock(ModBlocks.LAVA_INFUSED_STONE, "Lava-Infused Stone");
        addBlock(ModBlocks.LAVA_INFUSED_COBBLESTONE, "Lava-Infused Cobblestone");
        addBlock(ModBlocks.LAVA_INFUSED_DEEPSLATE, "Lava-Infused Deepslate");
        addBlock(ModBlocks.LAVA_INFUSED_COBBLED_DEEPSLATE, "Lava-Infused Cobbled Deepslate");

        add("itemGroup.lavainfused", "Lava-Infused");

        add("lavainfused.configuration.title", "Lava-Infused Settings");
        add("lavainfused.configuration.section.lavainfused.common.toml", "Lava-Infused Settings");
        add("lavainfused.configuration.section.lavainfused.common.toml.title", "Lava-Infused Settings");
        add("lavainfused.configuration.retroactiveGeneration", "Retroactive Generation");
        add("lavainfused.configuration.retroactiveGeneration.tooltip",
                "Master toggle for one-time retroactive generation of Lava-Infused blocks in existing chunks. "
                        + "When enabled, the specific retroactive stone and/or deepslate toggles below must also be enabled "
                        + "for retroactive generation to occur. Newly generated chunks are handled by normal worldgen instead.");
        add("lavainfused.configuration.retroactiveStoneGeneration", "Retroactive Stone Generation");
        add("lavainfused.configuration.retroactiveStoneGeneration.tooltip",
                "Allows one-time retroactive generation of Lava-Infused Stone in existing chunks. "
                        + "Requires retroactiveGeneration to be enabled as well. Only replaces Stone.");
        add("lavainfused.configuration.retroactiveDeepslateGeneration", "Retroactive Deepslate Generation");
        add("lavainfused.configuration.retroactiveDeepslateGeneration.tooltip",
                "Allows one-time retroactive generation of Lava-Infused Deepslate in existing chunks. "
                        + "Requires retroactiveGeneration to be enabled as well. Only replaces Deepslate.");
    }
}
