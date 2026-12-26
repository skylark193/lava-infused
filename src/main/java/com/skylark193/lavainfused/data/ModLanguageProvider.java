package com.skylark193.lavainfused.data;

import com.skylark193.lavainfused.LavaInfused;
import com.skylark193.lavainfused.block.ModBlocks;
import com.skylark193.lavainfused.config.LavaInfusedConfig;
import com.skylark193.lavainfused.creative.ModCreativeTabs;

import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.LanguageProvider;

/**
 * English translations for Lava-Infused blocks, creative tab, and config
 * options.
 */
public final class ModLanguageProvider extends LanguageProvider {
    public ModLanguageProvider(PackOutput output) {
        super(output, LavaInfused.MODID, "en_us");
    }

    @Override
    protected void addTranslations() {
        this.addBlock(ModBlocks.LAVA_INFUSED_STONE, "Lava-Infused Stone");
        this.addBlock(ModBlocks.LAVA_INFUSED_COBBLESTONE, "Lava-Infused Cobblestone");
        this.addBlock(ModBlocks.LAVA_INFUSED_DEEPSLATE, "Lava-Infused Deepslate");
        this.addBlock(ModBlocks.LAVA_INFUSED_COBBLED_DEEPSLATE, "Lava-Infused Cobbled Deepslate");

        this.add(ModCreativeTabs.LAVA_INFUSED_TITLE_KEY, "Lava-Infused");

        this.add(LavaInfusedConfig.TRANSLATION_PREFIX + "retroactive_generation",
                "Retroactive Generation");
        this.add(LavaInfusedConfig.TRANSLATION_PREFIX + "retroactive_stone_generation",
                "Retroactive Stone Generation");
        this.add(LavaInfusedConfig.TRANSLATION_PREFIX + "retroactive_deepslate_generation",
                "Retroactive Deepslate Generation");
    }
}
