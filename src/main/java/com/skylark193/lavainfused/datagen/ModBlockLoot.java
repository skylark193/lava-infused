package com.skylark193.lavainfused.datagen;

import java.util.List;
import java.util.Set;

import com.skylark193.lavainfused.registry.ModBlocks;
import com.skylark193.lavainfused.registry.ModItems;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer;
import net.minecraft.world.level.storage.loot.functions.ApplyBonusCount;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;

public class ModBlockLoot extends BlockLootSubProvider {
    private static final List<Block> KNOWN_BLOCKS = List.of(
            ModBlocks.LAVA_INFUSED_STONE.get(),
            ModBlocks.LAVA_INFUSED_COBBLESTONE.get(),
            ModBlocks.LAVA_INFUSED_DEEPSLATE.get(),
            ModBlocks.LAVA_INFUSED_COBBLED_DEEPSLATE.get(),
            ModBlocks.LAVA_INFUSED_COAL_ORE.get(),
            ModBlocks.LAVA_INFUSED_REDSTONE_ORE.get(),
            ModBlocks.LAVA_INFUSED_LAPIS_ORE.get(),
            ModBlocks.LAVA_INFUSED_DIAMOND_ORE.get(),
            ModBlocks.LAVA_INFUSED_IRON_ORE.get(),
            ModBlocks.LAVA_INFUSED_GOLD_ORE.get(),
            ModBlocks.LAVA_INFUSED_COAL_BLOCK.get(),
            ModBlocks.LAVA_INFUSED_REDSTONE_BLOCK.get(),
            ModBlocks.LAVA_INFUSED_LAPIS_BLOCK.get(),
            ModBlocks.LAVA_INFUSED_DIAMOND_BLOCK.get(),
            ModBlocks.LAVA_INFUSED_IRON_BLOCK.get(),
            ModBlocks.LAVA_INFUSED_GOLD_BLOCK.get(),
            ModBlocks.LAVA_INFUSED_FURNACE.get(),
            ModBlocks.IRON_LAVA_INFUSED_FURNACE.get(),
            ModBlocks.GOLD_LAVA_INFUSED_FURNACE.get(),
            ModBlocks.DIAMOND_LAVA_INFUSED_FURNACE.get(),
            ModBlocks.LAVA_INFUSED_CRUSHER.get(),
            ModBlocks.IRON_LAVA_INFUSED_CRUSHER.get(),
            ModBlocks.GOLD_LAVA_INFUSED_CRUSHER.get(),
            ModBlocks.DIAMOND_LAVA_INFUSED_CRUSHER.get(),
            ModBlocks.LAVA_INFUSED_SMOOTH_STONE.get(),
            ModBlocks.LAVA_INFUSER.get(),
            ModBlocks.IRON_LAVA_INFUSER.get(),
            ModBlocks.GOLD_LAVA_INFUSER.get(),
            ModBlocks.DIAMOND_LAVA_INFUSER.get());

    public ModBlockLoot(HolderLookup.Provider registries) {
        super(Set.of(), FeatureFlags.REGISTRY.allFlags(), registries);
    }

    @Override
    protected void generate() {
        Block stone = ModBlocks.LAVA_INFUSED_STONE.get();
        Block cobblestone = ModBlocks.LAVA_INFUSED_COBBLESTONE.get();
        Block deepslate = ModBlocks.LAVA_INFUSED_DEEPSLATE.get();
        Block cobbledDeepslate = ModBlocks.LAVA_INFUSED_COBBLED_DEEPSLATE.get();

        this.add(stone, this.createSingleItemTableWithSilkTouch(stone, cobblestone));
        this.dropSelf(cobblestone);
        this.add(deepslate, this.createSingleItemTableWithSilkTouch(deepslate, cobbledDeepslate));
        this.dropSelf(cobbledDeepslate);

        Block coalOre = ModBlocks.LAVA_INFUSED_COAL_ORE.get();
        Block redstoneOre = ModBlocks.LAVA_INFUSED_REDSTONE_ORE.get();
        Block lapisOre = ModBlocks.LAVA_INFUSED_LAPIS_ORE.get();
        Block diamondOre = ModBlocks.LAVA_INFUSED_DIAMOND_ORE.get();

        this.add(coalOre, block -> this.createOreDrop(block, ModItems.LAVA_INFUSED_COAL.get()));
        this.add(redstoneOre, this::createLavaRedstoneOreDrops);
        this.add(lapisOre, this::createLavaLapisOreDrops);
        this.add(diamondOre, block -> this.createOreDrop(block, ModItems.LAVA_INFUSED_DIAMOND.get()));
        this.add(ModBlocks.LAVA_INFUSED_IRON_ORE.get(), block -> this.createOreDrop(block, ModItems.LAVA_INFUSED_IRON_INGOT.get()));
        this.add(ModBlocks.LAVA_INFUSED_GOLD_ORE.get(), block -> this.createOreDrop(block, ModItems.LAVA_INFUSED_GOLD_INGOT.get()));

        this.dropSelf(ModBlocks.LAVA_INFUSED_COAL_BLOCK.get());
        this.dropSelf(ModBlocks.LAVA_INFUSED_REDSTONE_BLOCK.get());
        this.dropSelf(ModBlocks.LAVA_INFUSED_LAPIS_BLOCK.get());
        this.dropSelf(ModBlocks.LAVA_INFUSED_DIAMOND_BLOCK.get());
        this.dropSelf(ModBlocks.LAVA_INFUSED_IRON_BLOCK.get());
        this.dropSelf(ModBlocks.LAVA_INFUSED_GOLD_BLOCK.get());

        Block furnace = ModBlocks.LAVA_INFUSED_FURNACE.get();
        Block ironFurnace = ModBlocks.IRON_LAVA_INFUSED_FURNACE.get();
        Block goldFurnace = ModBlocks.GOLD_LAVA_INFUSED_FURNACE.get();
        Block diamondFurnace = ModBlocks.DIAMOND_LAVA_INFUSED_FURNACE.get();

        this.add(furnace, this::createNameableBlockEntityTable);
        this.add(ironFurnace, this::createNameableBlockEntityTable);
        this.add(goldFurnace, this::createNameableBlockEntityTable);
        this.add(diamondFurnace, this::createNameableBlockEntityTable);

        Block crusher = ModBlocks.LAVA_INFUSED_CRUSHER.get();
        Block ironCrusher = ModBlocks.IRON_LAVA_INFUSED_CRUSHER.get();
        Block goldCrusher = ModBlocks.GOLD_LAVA_INFUSED_CRUSHER.get();
        Block diamondCrusher = ModBlocks.DIAMOND_LAVA_INFUSED_CRUSHER.get();

        this.add(crusher, this::createNameableBlockEntityTable);
        this.add(ironCrusher, this::createNameableBlockEntityTable);
        this.add(goldCrusher, this::createNameableBlockEntityTable);
        this.add(diamondCrusher, this::createNameableBlockEntityTable);

        this.dropSelf(ModBlocks.LAVA_INFUSED_SMOOTH_STONE.get());
        this.add(ModBlocks.LAVA_INFUSER.get(), this::createNameableBlockEntityTable);
        this.add(ModBlocks.IRON_LAVA_INFUSER.get(), this::createNameableBlockEntityTable);
        this.add(ModBlocks.GOLD_LAVA_INFUSER.get(), this::createNameableBlockEntityTable);
        this.add(ModBlocks.DIAMOND_LAVA_INFUSER.get(), this::createNameableBlockEntityTable);
    }

    private LootTable.Builder createLavaRedstoneOreDrops(Block block) {
        Holder<Enchantment> fortune = this.registries.lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.FORTUNE);
        return this.createSilkTouchDispatchTable(
                block,
                (LootPoolEntryContainer.Builder<?>) this.applyExplosionDecay(
                        block,
                        LootItem.lootTableItem(ModItems.LAVA_INFUSED_REDSTONE.get())
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(4.0F, 5.0F)))
                                .apply(ApplyBonusCount.addUniformBonusCount(fortune, 1))));
    }

    private LootTable.Builder createLavaLapisOreDrops(Block block) {
        Holder<Enchantment> fortune = this.registries.lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.FORTUNE);
        return this.createSilkTouchDispatchTable(
                block,
                (LootPoolEntryContainer.Builder<?>) this.applyExplosionDecay(
                        block,
                        LootItem.lootTableItem(ModItems.LAVA_INFUSED_LAPIS_LAZULI.get())
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(4.0F, 9.0F)))
                                .apply(ApplyBonusCount.addOreBonusCount(fortune))));
    }

    @Override
    protected Iterable<Block> getKnownBlocks() {
        return KNOWN_BLOCKS;
    }
}
