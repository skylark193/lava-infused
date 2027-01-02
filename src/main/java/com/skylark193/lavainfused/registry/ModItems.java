package com.skylark193.lavainfused.registry;

import java.util.List;

import com.skylark193.lavainfused.LavaInfused;

import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ShovelItem;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(LavaInfused.MODID);

    public static final DeferredItem<Item> LAVA_INFUSED_COAL = ITEMS.registerSimpleItem(
            "lava_infused_coal",
            () -> new Item.Properties());
    public static final DeferredItem<Item> LAVA_INFUSED_REDSTONE = ITEMS.registerSimpleItem(
            "lava_infused_redstone",
            () -> new Item.Properties());
    public static final DeferredItem<Item> LAVA_INFUSED_LAPIS_LAZULI = ITEMS.registerSimpleItem(
            "lava_infused_lapis_lazuli",
            () -> new Item.Properties());
    public static final DeferredItem<Item> LAVA_INFUSED_DIAMOND = ITEMS.registerSimpleItem(
            "lava_infused_diamond",
            () -> new Item.Properties());
    public static final DeferredItem<Item> LAVA_INFUSED_IRON_INGOT = ITEMS.registerSimpleItem(
            "lava_infused_iron_ingot",
            () -> new Item.Properties());
    public static final DeferredItem<Item> LAVA_INFUSED_GOLD_INGOT = ITEMS.registerSimpleItem(
            "lava_infused_gold_ingot",
            () -> new Item.Properties());

    // Stone-tier tools. Baselines match vanilla; ModToolMaterials supplies the boosted stats.
    public static final DeferredItem<Item> LAVA_INFUSED_STONE_PICKAXE = ITEMS.registerItem(
            "lava_infused_stone_pickaxe",
            Item::new,
            properties -> properties.pickaxe(ModToolMaterials.STONE, 1.0F, -2.8F));
    public static final DeferredItem<ShovelItem> LAVA_INFUSED_STONE_SHOVEL = ITEMS.registerItem(
            "lava_infused_stone_shovel",
            properties -> new ShovelItem(ModToolMaterials.STONE, 1.5F, -3.0F, properties));
    public static final DeferredItem<AxeItem> LAVA_INFUSED_STONE_AXE = ITEMS.registerItem(
            "lava_infused_stone_axe",
            properties -> new AxeItem(ModToolMaterials.STONE, 7.0F, -3.2F, properties));
    public static final DeferredItem<Item> LAVA_INFUSED_STONE_SWORD = ITEMS.registerItem(
            "lava_infused_stone_sword",
            Item::new,
            properties -> properties.sword(ModToolMaterials.STONE, 3.0F, -2.4F));
    public static final DeferredItem<HoeItem> LAVA_INFUSED_STONE_HOE = ITEMS.registerItem(
            "lava_infused_stone_hoe",
            properties -> new HoeItem(ModToolMaterials.STONE, -1.0F, -2.0F, properties));

    // Iron-tier tools.
    public static final DeferredItem<Item> LAVA_INFUSED_IRON_PICKAXE = ITEMS.registerItem(
            "lava_infused_iron_pickaxe",
            Item::new,
            properties -> properties.pickaxe(ModToolMaterials.IRON, 1.0F, -2.8F));
    public static final DeferredItem<ShovelItem> LAVA_INFUSED_IRON_SHOVEL = ITEMS.registerItem(
            "lava_infused_iron_shovel",
            properties -> new ShovelItem(ModToolMaterials.IRON, 1.5F, -3.0F, properties));
    public static final DeferredItem<AxeItem> LAVA_INFUSED_IRON_AXE = ITEMS.registerItem(
            "lava_infused_iron_axe",
            properties -> new AxeItem(ModToolMaterials.IRON, 6.0F, -3.1F, properties));
    public static final DeferredItem<Item> LAVA_INFUSED_IRON_SWORD = ITEMS.registerItem(
            "lava_infused_iron_sword",
            Item::new,
            properties -> properties.sword(ModToolMaterials.IRON, 3.0F, -2.4F));
    public static final DeferredItem<HoeItem> LAVA_INFUSED_IRON_HOE = ITEMS.registerItem(
            "lava_infused_iron_hoe",
            properties -> new HoeItem(ModToolMaterials.IRON, -2.0F, -1.0F, properties));

    // Gold-tier tools.
    public static final DeferredItem<Item> LAVA_INFUSED_GOLD_PICKAXE = ITEMS.registerItem(
            "lava_infused_gold_pickaxe",
            Item::new,
            properties -> properties.pickaxe(ModToolMaterials.GOLD, 1.0F, -2.8F));
    public static final DeferredItem<ShovelItem> LAVA_INFUSED_GOLD_SHOVEL = ITEMS.registerItem(
            "lava_infused_gold_shovel",
            properties -> new ShovelItem(ModToolMaterials.GOLD, 1.5F, -3.0F, properties));
    public static final DeferredItem<AxeItem> LAVA_INFUSED_GOLD_AXE = ITEMS.registerItem(
            "lava_infused_gold_axe",
            properties -> new AxeItem(ModToolMaterials.GOLD, 6.0F, -3.0F, properties));
    public static final DeferredItem<Item> LAVA_INFUSED_GOLD_SWORD = ITEMS.registerItem(
            "lava_infused_gold_sword",
            Item::new,
            properties -> properties.sword(ModToolMaterials.GOLD, 3.0F, -2.4F));
    public static final DeferredItem<HoeItem> LAVA_INFUSED_GOLD_HOE = ITEMS.registerItem(
            "lava_infused_gold_hoe",
            properties -> new HoeItem(ModToolMaterials.GOLD, 0.0F, -3.0F, properties));

    // Diamond-tier tools.
    public static final DeferredItem<Item> LAVA_INFUSED_DIAMOND_PICKAXE = ITEMS.registerItem(
            "lava_infused_diamond_pickaxe",
            Item::new,
            properties -> properties.pickaxe(ModToolMaterials.DIAMOND, 1.0F, -2.8F));
    public static final DeferredItem<ShovelItem> LAVA_INFUSED_DIAMOND_SHOVEL = ITEMS.registerItem(
            "lava_infused_diamond_shovel",
            properties -> new ShovelItem(ModToolMaterials.DIAMOND, 1.5F, -3.0F, properties));
    public static final DeferredItem<AxeItem> LAVA_INFUSED_DIAMOND_AXE = ITEMS.registerItem(
            "lava_infused_diamond_axe",
            properties -> new AxeItem(ModToolMaterials.DIAMOND, 5.0F, -3.0F, properties));
    public static final DeferredItem<Item> LAVA_INFUSED_DIAMOND_SWORD = ITEMS.registerItem(
            "lava_infused_diamond_sword",
            Item::new,
            properties -> properties.sword(ModToolMaterials.DIAMOND, 3.0F, -2.4F));
    public static final DeferredItem<HoeItem> LAVA_INFUSED_DIAMOND_HOE = ITEMS.registerItem(
            "lava_infused_diamond_hoe",
            properties -> new HoeItem(ModToolMaterials.DIAMOND, -3.0F, 0.0F, properties));

    private ModItems() {
    }

    public static List<DeferredItem<? extends Item>> lavaInfusedTools() {
        return List.of(
                LAVA_INFUSED_STONE_PICKAXE,
                LAVA_INFUSED_STONE_SHOVEL,
                LAVA_INFUSED_STONE_AXE,
                LAVA_INFUSED_STONE_SWORD,
                LAVA_INFUSED_STONE_HOE,
                LAVA_INFUSED_IRON_PICKAXE,
                LAVA_INFUSED_IRON_SHOVEL,
                LAVA_INFUSED_IRON_AXE,
                LAVA_INFUSED_IRON_SWORD,
                LAVA_INFUSED_IRON_HOE,
                LAVA_INFUSED_GOLD_PICKAXE,
                LAVA_INFUSED_GOLD_SHOVEL,
                LAVA_INFUSED_GOLD_AXE,
                LAVA_INFUSED_GOLD_SWORD,
                LAVA_INFUSED_GOLD_HOE,
                LAVA_INFUSED_DIAMOND_PICKAXE,
                LAVA_INFUSED_DIAMOND_SHOVEL,
                LAVA_INFUSED_DIAMOND_AXE,
                LAVA_INFUSED_DIAMOND_SWORD,
                LAVA_INFUSED_DIAMOND_HOE);
    }

    public static void register(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
    }
}
