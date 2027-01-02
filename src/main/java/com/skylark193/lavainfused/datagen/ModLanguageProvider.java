package com.skylark193.lavainfused.datagen;

import com.skylark193.lavainfused.LavaInfused;
import com.skylark193.lavainfused.registry.ModBlocks;
import com.skylark193.lavainfused.registry.ModItems;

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
        addBlock(ModBlocks.LAVA_INFUSED_COAL_ORE, "Lava-Infused Coal Ore");
        addBlock(ModBlocks.LAVA_INFUSED_REDSTONE_ORE, "Lava-Infused Redstone Ore");
        addBlock(ModBlocks.LAVA_INFUSED_LAPIS_ORE, "Lava-Infused Lapis Lazuli Ore");
        addBlock(ModBlocks.LAVA_INFUSED_DIAMOND_ORE, "Lava-Infused Diamond Ore");
        addBlock(ModBlocks.LAVA_INFUSED_IRON_ORE, "Lava-Infused Iron Ore");
        addBlock(ModBlocks.LAVA_INFUSED_GOLD_ORE, "Lava-Infused Gold Ore");
        addBlock(ModBlocks.LAVA_INFUSED_COAL_BLOCK, "Lava-Infused Block of Coal");
        addBlock(ModBlocks.LAVA_INFUSED_REDSTONE_BLOCK, "Lava-Infused Block of Redstone");
        addBlock(ModBlocks.LAVA_INFUSED_LAPIS_BLOCK, "Lava-Infused Block of Lapis");
        addBlock(ModBlocks.LAVA_INFUSED_DIAMOND_BLOCK, "Lava-Infused Block of Diamond");
        addBlock(ModBlocks.LAVA_INFUSED_IRON_BLOCK, "Lava-Infused Block of Iron");
        addBlock(ModBlocks.LAVA_INFUSED_GOLD_BLOCK, "Lava-Infused Block of Gold");

        addItem(ModItems.LAVA_INFUSED_COAL, "Lava-Infused Coal");
        addItem(ModItems.LAVA_INFUSED_REDSTONE, "Lava-Infused Redstone");
        addItem(ModItems.LAVA_INFUSED_LAPIS_LAZULI, "Lava-Infused Lapis Lazuli");
        addItem(ModItems.LAVA_INFUSED_DIAMOND, "Lava-Infused Diamond");
        addItem(ModItems.LAVA_INFUSED_IRON_INGOT, "Lava-Infused Iron Ingot");
        addItem(ModItems.LAVA_INFUSED_GOLD_INGOT, "Lava-Infused Gold Ingot");

        addItem(ModItems.LAVA_INFUSED_STONE_PICKAXE, "Lava-Infused Stone Pickaxe");
        addItem(ModItems.LAVA_INFUSED_STONE_SHOVEL, "Lava-Infused Stone Shovel");
        addItem(ModItems.LAVA_INFUSED_STONE_AXE, "Lava-Infused Stone Axe");
        addItem(ModItems.LAVA_INFUSED_STONE_SWORD, "Lava-Infused Stone Sword");
        addItem(ModItems.LAVA_INFUSED_STONE_HOE, "Lava-Infused Stone Hoe");
        addItem(ModItems.LAVA_INFUSED_IRON_PICKAXE, "Lava-Infused Iron Pickaxe");
        addItem(ModItems.LAVA_INFUSED_IRON_SHOVEL, "Lava-Infused Iron Shovel");
        addItem(ModItems.LAVA_INFUSED_IRON_AXE, "Lava-Infused Iron Axe");
        addItem(ModItems.LAVA_INFUSED_IRON_SWORD, "Lava-Infused Iron Sword");
        addItem(ModItems.LAVA_INFUSED_IRON_HOE, "Lava-Infused Iron Hoe");
        addItem(ModItems.LAVA_INFUSED_GOLD_PICKAXE, "Lava-Infused Gold Pickaxe");
        addItem(ModItems.LAVA_INFUSED_GOLD_SHOVEL, "Lava-Infused Gold Shovel");
        addItem(ModItems.LAVA_INFUSED_GOLD_AXE, "Lava-Infused Gold Axe");
        addItem(ModItems.LAVA_INFUSED_GOLD_SWORD, "Lava-Infused Gold Sword");
        addItem(ModItems.LAVA_INFUSED_GOLD_HOE, "Lava-Infused Gold Hoe");
        addItem(ModItems.LAVA_INFUSED_DIAMOND_PICKAXE, "Lava-Infused Diamond Pickaxe");
        addItem(ModItems.LAVA_INFUSED_DIAMOND_SHOVEL, "Lava-Infused Diamond Shovel");
        addItem(ModItems.LAVA_INFUSED_DIAMOND_AXE, "Lava-Infused Diamond Axe");
        addItem(ModItems.LAVA_INFUSED_DIAMOND_SWORD, "Lava-Infused Diamond Sword");
        addItem(ModItems.LAVA_INFUSED_DIAMOND_HOE, "Lava-Infused Diamond Hoe");

        addBlock(ModBlocks.LAVA_INFUSED_FURNACE, "Lava-Infused Furnace");
        addBlock(ModBlocks.IRON_LAVA_INFUSED_FURNACE, "Iron Lava-Infused Furnace");
        addBlock(ModBlocks.GOLD_LAVA_INFUSED_FURNACE, "Gold Lava-Infused Furnace");
        addBlock(ModBlocks.DIAMOND_LAVA_INFUSED_FURNACE, "Diamond Lava-Infused Furnace");
        addBlock(ModBlocks.LAVA_INFUSED_CRUSHER, "Lava-Infused Crusher");
        addBlock(ModBlocks.IRON_LAVA_INFUSED_CRUSHER, "Iron Lava-Infused Crusher");
        addBlock(ModBlocks.GOLD_LAVA_INFUSED_CRUSHER, "Gold Lava-Infused Crusher");
        addBlock(ModBlocks.DIAMOND_LAVA_INFUSED_CRUSHER, "Diamond Lava-Infused Crusher");
        addBlock(ModBlocks.LAVA_INFUSED_SMOOTH_STONE, "Lava-Infused Smooth Stone");
        addBlock(ModBlocks.LAVA_INFUSER, "Lava-Infuser");
        addBlock(ModBlocks.IRON_LAVA_INFUSER, "Iron Lava-Infuser");
        addBlock(ModBlocks.GOLD_LAVA_INFUSER, "Gold Lava-Infuser");
        addBlock(ModBlocks.DIAMOND_LAVA_INFUSER, "Diamond Lava-Infuser");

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

        add("lavainfused.configuration.lavaFurnaceBaseSpeed", "Base Furnace/Crusher Speed (%)");
        add("lavainfused.configuration.lavaFurnaceBaseSpeed.tooltip",
                "Smelting/crushing speed of the Base Lava-Infused Furnace/Crusher as a percentage of vanilla (100-400, default 150).");
        add("lavainfused.configuration.lavaFurnaceIronSpeed", "Iron Furnace/Crusher Speed (%)");
        add("lavainfused.configuration.lavaFurnaceIronSpeed.tooltip",
                "Smelting/crushing speed of the Iron Lava-Infused Furnace/Crusher as a percentage of vanilla (100-400, default 175).");
        add("lavainfused.configuration.lavaFurnaceGoldSpeed", "Gold Furnace/Crusher Speed (%)");
        add("lavainfused.configuration.lavaFurnaceGoldSpeed.tooltip",
                "Smelting/crushing speed of the Gold Lava-Infused Furnace/Crusher as a percentage of vanilla (100-400, default 200).");
        add("lavainfused.configuration.lavaFurnaceDiamondSpeed", "Diamond Furnace/Crusher Speed (%)");
        add("lavainfused.configuration.lavaFurnaceDiamondSpeed.tooltip",
                "Smelting/crushing speed of the Diamond Lava-Infused Furnace/Crusher as a percentage of vanilla (100-400, default 225).");
        add("lavainfused.configuration.lavaFurnaceFuelAdjustment", "Adjust Fuel Burn Time");
        add("lavainfused.configuration.lavaFurnaceFuelAdjustment.tooltip",
                "When enabled, fuel burn time scales with machine speed so every Furnace/Crusher tier processes the same number of items per fuel. "
                        + "Disable to let faster tiers process more items per fuel.");

        add("gui.lavainfused.furnace.info", "Furnace Info");
        add("gui.lavainfused.furnace.info_title", "Furnace Info");
        add("gui.lavainfused.furnace.speed", "Speed: %s%%");
        add("gui.lavainfused.furnace.items_left", "Items left: %s");
        add("gui.lavainfused.furnace.fuel_remaining", "Fuel: %ss / %ss");
        add("gui.lavainfused.furnace.progress", "Progress: %s%%");
        add("gui.lavainfused.furnace.fuel_adjust.on", "Fuel adjusted: ON");
        add("gui.lavainfused.furnace.fuel_adjust.off", "Fuel adjusted: OFF");
        add("gui.lavainfused.furnace.state.active", "Status: Smelting");
        add("gui.lavainfused.furnace.state.idle", "Status: Idle");

        add("jei.lavainfused.fuel.title", "%s Fuels");
        add("jei.lavainfused.fuel.speed", "Speed: %s%%");
        add("jei.lavainfused.fuel.burn_time", "Burn time: %s s");
        add("jei.lavainfused.fuel.items", "Smelts: %s items");
        add("jei.lavainfused.fuel.adjusted", "Fuel adjusted: ON");
        add("jei.lavainfused.fuel.unadjusted", "Fuel adjusted: OFF");

        add("jade.lavainfused.speed", "Speed: %s%%");
        add("jade.lavainfused.items_left", "Items left to burn: %s");
        add("jade.lavainfused.fuel", "Fuel remaining: %ss / %ss");
        add("jade.lavainfused.progress", "Progress: %s%%");
        add("jade.lavainfused.fuel_adjust.on", "Fuel adjusted: ON");
        add("jade.lavainfused.fuel_adjust.off", "Fuel adjusted: OFF");
        add("jade.lavainfused.state.active", "Status: Smelting");
        add("jade.lavainfused.state.idle", "Status: Idle");

        add("item.lavainfused.dust_format", "%s Dust");
        add("pack.lavainfused.dynamic", "Lava-Infused Dynamic Resources");
        add("pack.lavainfused.dynamic.description", "Runtime-generated dust items, tags and models for raw-ore materials.");
        add("gui.lavainfused.crusher.info", "Crusher Info");
        add("gui.lavainfused.crusher.info_title", "Crusher Info");
        add("gui.lavainfused.crusher.state.active", "Status: Crushing");
        add("gui.lavainfused.crusher.state.idle", "Status: Idle");
        add("gui.lavainfused.infuser.info_title", "Infuser Info");
        add("gui.lavainfused.infuser.info", "Infuser Info");
        add("gui.lavainfused.infuser.state.active", "Status: Infusing");
        add("gui.lavainfused.infuser.state.idle", "Status: Idle");
    }
}
