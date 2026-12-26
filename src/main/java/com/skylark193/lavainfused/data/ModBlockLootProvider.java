package com.skylark193.lavainfused.data;

import java.util.Set;

import com.skylark193.lavainfused.block.ModBlocks;
import com.skylark193.lavainfused.item.ModItems;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer;
import net.minecraft.world.level.storage.loot.functions.ApplyBonusCount;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;

/**
 * Block loot tables for Lava-Infused blocks.
 *
 * <p>Lava-Infused Stone and Deepslate drop their cobbled counterparts unless
 * mined with Silk Touch, mirroring vanilla stone and deepslate. Lava-Infused
 * ores mirror their vanilla counterparts, dropping the matching Lava-Infused
 * item with the same Fortune and explosion-decay behaviour unless mined with
 * Silk Touch.</p>
 */
public final class ModBlockLootProvider extends BlockLootSubProvider {
    public ModBlockLootProvider(HolderLookup.Provider registries) {
        super(Set.of(), FeatureFlags.VANILLA_SET, registries);
    }

    @Override
    protected void generate() {
        this.add(ModBlocks.LAVA_INFUSED_STONE.get(),
                this.createSingleItemTableWithSilkTouch(
                        ModBlocks.LAVA_INFUSED_STONE.get(),
                        ModBlocks.LAVA_INFUSED_COBBLESTONE.get()));
        this.add(ModBlocks.LAVA_INFUSED_DEEPSLATE.get(),
                this.createSingleItemTableWithSilkTouch(
                        ModBlocks.LAVA_INFUSED_DEEPSLATE.get(),
                        ModBlocks.LAVA_INFUSED_COBBLED_DEEPSLATE.get()));
        this.add(ModBlocks.LAVA_INFUSED_COBBLESTONE.get(),
                this.createSingleItemTable(ModBlocks.LAVA_INFUSED_COBBLESTONE.get()));
        this.add(ModBlocks.LAVA_INFUSED_COBBLED_DEEPSLATE.get(),
                this.createSingleItemTable(ModBlocks.LAVA_INFUSED_COBBLED_DEEPSLATE.get()));
        this.add(ModBlocks.LAVA_INFUSED_COAL_ORE.get(),
                this.createOreDrop(
                        ModBlocks.LAVA_INFUSED_COAL_ORE.get(),
                        ModItems.LAVA_INFUSED_COAL.get()));
        this.add(ModBlocks.LAVA_INFUSED_REDSTONE_ORE.get(),
                this.createLavaRedstoneOreDrops(ModBlocks.LAVA_INFUSED_REDSTONE_ORE.get()));
        this.add(ModBlocks.LAVA_INFUSED_LAPIS_ORE.get(),
                this.createLavaLapisOreDrops(ModBlocks.LAVA_INFUSED_LAPIS_ORE.get()));
        this.add(ModBlocks.LAVA_INFUSED_DIAMOND_ORE.get(),
                this.createOreDrop(
                        ModBlocks.LAVA_INFUSED_DIAMOND_ORE.get(),
                        ModItems.LAVA_INFUSED_DIAMOND.get()));
        this.add(ModBlocks.LAVA_INFUSED_COAL_BLOCK.get(),
                this.createSingleItemTable(ModBlocks.LAVA_INFUSED_COAL_BLOCK.get()));
        this.add(ModBlocks.LAVA_INFUSED_REDSTONE_BLOCK.get(),
                this.createSingleItemTable(ModBlocks.LAVA_INFUSED_REDSTONE_BLOCK.get()));
        this.add(ModBlocks.LAVA_INFUSED_LAPIS_BLOCK.get(),
                this.createSingleItemTable(ModBlocks.LAVA_INFUSED_LAPIS_BLOCK.get()));
        this.add(ModBlocks.LAVA_INFUSED_DIAMOND_BLOCK.get(),
                this.createSingleItemTable(ModBlocks.LAVA_INFUSED_DIAMOND_BLOCK.get()));
        this.add(ModBlocks.LAVA_INFUSED_FURNACE.get(),
                this.createSingleItemTable(ModBlocks.LAVA_INFUSED_FURNACE.get()));
        this.add(ModBlocks.IRON_LAVA_INFUSED_FURNACE.get(),
                this.createSingleItemTable(ModBlocks.IRON_LAVA_INFUSED_FURNACE.get()));
        this.add(ModBlocks.GOLD_LAVA_INFUSED_FURNACE.get(),
                this.createSingleItemTable(ModBlocks.GOLD_LAVA_INFUSED_FURNACE.get()));
        this.add(ModBlocks.DIAMOND_LAVA_INFUSED_FURNACE.get(),
                this.createSingleItemTable(ModBlocks.DIAMOND_LAVA_INFUSED_FURNACE.get()));
        this.add(ModBlocks.LAVA_INFUSED_CRUSHER.get(),
                this.createSingleItemTable(ModBlocks.LAVA_INFUSED_CRUSHER.get()));
        this.add(ModBlocks.IRON_LAVA_INFUSED_CRUSHER.get(),
                this.createSingleItemTable(ModBlocks.IRON_LAVA_INFUSED_CRUSHER.get()));
        this.add(ModBlocks.GOLD_LAVA_INFUSED_CRUSHER.get(),
                this.createSingleItemTable(ModBlocks.GOLD_LAVA_INFUSED_CRUSHER.get()));
        this.add(ModBlocks.DIAMOND_LAVA_INFUSED_CRUSHER.get(),
                this.createSingleItemTable(ModBlocks.DIAMOND_LAVA_INFUSED_CRUSHER.get()));
    }

    /**
     * Mirrors vanilla lapis ore: 4-9 items with Fortune ore drops and explosion
     * decay, or the ore block itself with Silk Touch.
     */
    private LootTable.Builder createLavaLapisOreDrops(Block block) {
        HolderLookup.RegistryLookup<Enchantment> enchantments =
                this.registries.lookupOrThrow(Registries.ENCHANTMENT);
        return this.createSilkTouchDispatchTable(
                block,
                (LootPoolEntryContainer.Builder<?>) this.applyExplosionDecay(
                        block,
                        LootItem.lootTableItem(ModItems.LAVA_INFUSED_LAPIS_LAZULI.get())
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(4.0F, 9.0F)))
                                .apply(ApplyBonusCount.addOreBonusCount(
                                        enchantments.getOrThrow(Enchantments.FORTUNE)))));
    }

    /**
     * Mirrors vanilla redstone ore: 4-5 items with Fortune uniform bonus and
     * explosion decay, or the ore block itself with Silk Touch.
     */
    private LootTable.Builder createLavaRedstoneOreDrops(Block block) {
        HolderLookup.RegistryLookup<Enchantment> enchantments =
                this.registries.lookupOrThrow(Registries.ENCHANTMENT);
        return this.createSilkTouchDispatchTable(
                block,
                (LootPoolEntryContainer.Builder<?>) this.applyExplosionDecay(
                        block,
                        LootItem.lootTableItem(ModItems.LAVA_INFUSED_REDSTONE.get())
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(4.0F, 5.0F)))
                                .apply(ApplyBonusCount.addUniformBonusCount(
                                        enchantments.getOrThrow(Enchantments.FORTUNE)))));
    }

    /**
     * Restricts generation to this mod's blocks so vanilla tables are not
     * reported as missing.
     */
    @Override
    protected Iterable<Block> getKnownBlocks() {
        return ModBlocks.BLOCKS.getEntries().stream()
                .map(holder -> (Block) holder.get())
                .toList();
    }
}
