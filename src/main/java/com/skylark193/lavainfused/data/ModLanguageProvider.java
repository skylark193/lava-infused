package com.skylark193.lavainfused.data;

import com.skylark193.lavainfused.LavaInfused;
import com.skylark193.lavainfused.block.ModBlocks;
import com.skylark193.lavainfused.config.LavaInfusedConfig;
import com.skylark193.lavainfused.creative.ModCreativeTabs;
import com.skylark193.lavainfused.crusher.LavaCrusherTier;
import com.skylark193.lavainfused.item.ModItems;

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
        this.addBlock(ModBlocks.LAVA_INFUSED_COAL_ORE, "Lava-Infused Coal Ore");
        this.addBlock(ModBlocks.LAVA_INFUSED_REDSTONE_ORE, "Lava-Infused Redstone Ore");
        this.addBlock(ModBlocks.LAVA_INFUSED_LAPIS_ORE, "Lava-Infused Lapis Lazuli Ore");
        this.addBlock(ModBlocks.LAVA_INFUSED_DIAMOND_ORE, "Lava-Infused Diamond Ore");
        this.addBlock(ModBlocks.LAVA_INFUSED_COAL_BLOCK, "Lava-Infused Coal Block");
        this.addBlock(ModBlocks.LAVA_INFUSED_REDSTONE_BLOCK, "Lava-Infused Redstone Block");
        this.addBlock(ModBlocks.LAVA_INFUSED_LAPIS_BLOCK, "Lava-Infused Lapis Lazuli Block");
        this.addBlock(ModBlocks.LAVA_INFUSED_DIAMOND_BLOCK, "Lava-Infused Diamond Block");
        this.addBlock(ModBlocks.LAVA_INFUSED_FURNACE, "Lava-Infused Furnace");
        this.addBlock(ModBlocks.IRON_LAVA_INFUSED_FURNACE, "Iron Lava-Infused Furnace");
        this.addBlock(ModBlocks.GOLD_LAVA_INFUSED_FURNACE, "Gold Lava-Infused Furnace");
        this.addBlock(ModBlocks.DIAMOND_LAVA_INFUSED_FURNACE, "Diamond Lava-Infused Furnace");
        for (LavaCrusherTier tier : LavaCrusherTier.values()) {
            this.addBlock(ModBlocks.crusher(tier), switch (tier) {
                case BASE -> "Lava-Infused Crusher";
                case IRON -> "Iron Lava-Infused Crusher";
                case GOLD -> "Gold Lava-Infused Crusher";
                case DIAMOND -> "Diamond Lava-Infused Crusher";
            });
        }

        this.addItem(ModItems.LAVA_INFUSED_COAL, "Lava-Infused Coal");
        this.addItem(ModItems.LAVA_INFUSED_REDSTONE, "Lava-Infused Redstone");
        this.addItem(ModItems.LAVA_INFUSED_LAPIS_LAZULI, "Lava-Infused Lapis Lazuli");
        this.addItem(ModItems.LAVA_INFUSED_DIAMOND, "Lava-Infused Diamond");

        this.add(ModCreativeTabs.LAVA_INFUSED_TITLE_KEY, "Lava-Infused");

        this.add(LavaInfusedConfig.TRANSLATION_PREFIX + "retroactive_generation",
                "Retroactive Generation");
        this.add(LavaInfusedConfig.TRANSLATION_PREFIX + "retroactive_stone_generation",
                "Retroactive Stone Generation");
        this.add(LavaInfusedConfig.TRANSLATION_PREFIX + "retroactive_deepslate_generation",
                "Retroactive Deepslate Generation");

        this.add(LavaInfusedConfig.TRANSLATION_PREFIX + "furnace_base_speed",
                "Lava-Infused Furnace Speed (100-400)");
        this.add(LavaInfusedConfig.TRANSLATION_PREFIX + "furnace_iron_speed",
                "Iron Lava-Infused Furnace Speed (100-400)");
        this.add(LavaInfusedConfig.TRANSLATION_PREFIX + "furnace_gold_speed",
                "Gold Lava-Infused Furnace Speed (100-400)");
        this.add(LavaInfusedConfig.TRANSLATION_PREFIX + "furnace_diamond_speed",
                "Diamond Lava-Infused Furnace Speed (100-400)");
        this.add(LavaInfusedConfig.TRANSLATION_PREFIX + "furnace_fuel_adjustment",
                "Adjust Fuel Burn Time for Furnace Speed");

        this.add(LavaInfusedConfig.TRANSLATION_PREFIX + "crusher_base_speed",
                "Lava-Infused Crusher Speed (%)");
        this.add(LavaInfusedConfig.TRANSLATION_PREFIX + "crusher_iron_speed",
                "Iron Lava-Infused Crusher Speed (%)");
        this.add(LavaInfusedConfig.TRANSLATION_PREFIX + "crusher_gold_speed",
                "Gold Lava-Infused Crusher Speed (%)");
        this.add(LavaInfusedConfig.TRANSLATION_PREFIX + "crusher_diamond_speed",
                "Diamond Lava-Infused Crusher Speed (%)");
        this.add(LavaInfusedConfig.TRANSLATION_PREFIX + "crusher_fuel_adjustment",
                "Crusher Fuel Adjustment");

        this.add("gui.lavainfused.furnace.info_button", "i");
        this.add("gui.lavainfused.furnace.info_button.tooltip", "Show furnace details");
        this.add("gui.lavainfused.furnace.info.status", "Status: %s");
        this.add("gui.lavainfused.furnace.info.speed", "Speed: %s%%");
        this.add("gui.lavainfused.furnace.info.fuel_adjustment", "Fuel adjustment: %s");
        this.add("gui.lavainfused.furnace.info.progress", "Progress: %s%%");
        this.add("gui.lavainfused.furnace.info.time_per_item", "Time per item: %s");
        this.add("gui.lavainfused.furnace.info.items_left", "Items left in fuel: %s");
        this.add("gui.lavainfused.furnace.info.fuel", "Fuel: %s / %s");
        this.add("gui.lavainfused.furnace.info.lava_coal_bonus", "Lava-Infused Coal bonus: %s");
        this.add("gui.lavainfused.furnace.status.smelting", "Smelting");
        this.add("gui.lavainfused.furnace.status.paused", "Paused (fuel stored)");
        this.add("gui.lavainfused.furnace.status.idle", "Idle");
        this.add("gui.lavainfused.furnace.on", "On");
        this.add("gui.lavainfused.furnace.off", "Off");

        this.add("gui.lavainfused.crusher.info_button", "Info");
        this.add("gui.lavainfused.crusher.info_button.tooltip", "Toggle crusher details");
        this.add("gui.lavainfused.crusher.status.crushing", "Crushing");
        this.add("gui.lavainfused.crusher.status.paused", "Paused");
        this.add("gui.lavainfused.crusher.status.idle", "Idle");
        this.add("gui.lavainfused.crusher.on", "On");
        this.add("gui.lavainfused.crusher.off", "Off");
        this.add("gui.lavainfused.crusher.info.status", "Status: %s");
        this.add("gui.lavainfused.crusher.info.speed", "Speed: %s%%");
        this.add("gui.lavainfused.crusher.info.fuel_adjustment", "Fuel adjustment: %s");
        this.add("gui.lavainfused.crusher.info.progress", "Progress: %s%%");
        this.add("gui.lavainfused.crusher.info.time_per_item", "Time per item: %s");
        this.add("gui.lavainfused.crusher.info.items_left", "Items left in fuel: %s");
        this.add("gui.lavainfused.crusher.info.fuel", "Fuel: %s / %s");
        this.add("gui.lavainfused.crusher.info.lava_coal_bonus", "Lava-Infused Coal bonus: %s");

        this.add("pack.lavainfused.dynamic_dusts", "Lava-Infused Dynamic Dusts");
        this.add("pack.lavainfused.dynamic_dusts.description",
                "Generated dust item models and translations for detected raw ores.");

        this.add("gui.lavainfused.jei.fuel_category", "%s Fuels");
        this.add("gui.lavainfused.jei.fuel.duration", "Burns for %s");
        this.add("gui.lavainfused.jei.fuel.smelt_count", "At %s%% speed: %s items");
        this.add("gui.lavainfused.jei.fuel.tooltip.duration", "Lasts %s at current speed");
        this.add("gui.lavainfused.jei.fuel.tooltip.adjustment", "Speed-adjusted fuel: %s");
        this.add("gui.lavainfused.jei.fuel.lava_coal_bonus",
                "Lava-Infused Coal bonus: +25% speed, 10% double output");
        this.add("gui.lavainfused.jei.clickable.smelting", "Show smelting recipes");
        this.add("gui.lavainfused.jei.clickable.fuel", "Show fuels for %s");

        this.add("tooltip.lavainfused.jade.status", "Status: %s");
        this.add("tooltip.lavainfused.jade.status.smelting", "Smelting");
        this.add("tooltip.lavainfused.jade.status.paused", "Paused (fuel stored)");
        this.add("tooltip.lavainfused.jade.status.idle", "Idle");
        this.add("tooltip.lavainfused.jade.speed", "Speed: %s%%");
        this.add("tooltip.lavainfused.jade.fuel_adjustment", "Fuel adjustment: %s");
        this.add("tooltip.lavainfused.jade.on", "On");
        this.add("tooltip.lavainfused.jade.off", "Off");
        this.add("tooltip.lavainfused.jade.progress", "Progress: %s%%");
        this.add("tooltip.lavainfused.jade.items_left", "Items left in fuel: %s");
        this.add("tooltip.lavainfused.jade.fuel", "Fuel: %s / %s");
        this.add("tooltip.lavainfused.jade.lava_coal_bonus",
                "Lava-Infused Coal bonus: +25% speed, 10% double output");
    }
}
