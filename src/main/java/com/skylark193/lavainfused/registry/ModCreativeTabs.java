package com.skylark193.lavainfused.registry;

import java.util.function.Supplier;

import com.skylark193.lavainfused.LavaInfused;
import com.skylark193.lavainfused.crusher.CrusherTier;
import com.skylark193.lavainfused.dust.DynamicDusts;
import com.skylark193.lavainfused.furnace.FurnaceTier;
import com.skylark193.lavainfused.infuser.InfuserTier;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, LavaInfused.MODID);

    public static final Supplier<CreativeModeTab> LAVA_INFUSED = CREATIVE_TABS.register("main", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.lavainfused"))
            .icon(() -> new ItemStack(ModBlocks.LAVA_INFUSED_STONE_ITEM.get()))
            .displayItems((parameters, output) -> {
                output.accept(ModBlocks.LAVA_INFUSED_STONE_ITEM.get());
                output.accept(ModBlocks.LAVA_INFUSED_COBBLESTONE_ITEM.get());
                output.accept(ModBlocks.LAVA_INFUSED_DEEPSLATE_ITEM.get());
                output.accept(ModBlocks.LAVA_INFUSED_COBBLED_DEEPSLATE_ITEM.get());
                output.accept(ModBlocks.LAVA_INFUSED_SMOOTH_STONE_ITEM.get());
                for (FurnaceTier tier : FurnaceTier.values()) {
                    output.accept(ModBlocks.furnaceItemFor(tier).get());
                }
                for (CrusherTier tier : CrusherTier.values()) {
                    output.accept(ModBlocks.crusherItemFor(tier).get());
                }
                for (InfuserTier tier : InfuserTier.values()) {
                    output.accept(ModBlocks.infuserItemFor(tier).get());
                }
                output.accept(ModBlocks.LAVA_INFUSED_COAL_ORE_ITEM.get());
                output.accept(ModBlocks.LAVA_INFUSED_REDSTONE_ORE_ITEM.get());
                output.accept(ModBlocks.LAVA_INFUSED_LAPIS_ORE_ITEM.get());
                output.accept(ModBlocks.LAVA_INFUSED_DIAMOND_ORE_ITEM.get());
                output.accept(ModBlocks.LAVA_INFUSED_IRON_ORE_ITEM.get());
                output.accept(ModBlocks.LAVA_INFUSED_GOLD_ORE_ITEM.get());
                output.accept(ModBlocks.LAVA_INFUSED_COAL_BLOCK_ITEM.get());
                output.accept(ModBlocks.LAVA_INFUSED_REDSTONE_BLOCK_ITEM.get());
                output.accept(ModBlocks.LAVA_INFUSED_LAPIS_BLOCK_ITEM.get());
                output.accept(ModBlocks.LAVA_INFUSED_DIAMOND_BLOCK_ITEM.get());
                output.accept(ModBlocks.LAVA_INFUSED_IRON_BLOCK_ITEM.get());
                output.accept(ModBlocks.LAVA_INFUSED_GOLD_BLOCK_ITEM.get());
                output.accept(ModItems.LAVA_INFUSED_COAL.get());
                output.accept(ModItems.LAVA_INFUSED_REDSTONE.get());
                output.accept(ModItems.LAVA_INFUSED_LAPIS_LAZULI.get());
                output.accept(ModItems.LAVA_INFUSED_DIAMOND.get());
                output.accept(ModItems.LAVA_INFUSED_IRON_INGOT.get());
                output.accept(ModItems.LAVA_INFUSED_GOLD_INGOT.get());
                for (DeferredItem<? extends Item> tool : ModItems.lavaInfusedTools()) {
                    output.accept(tool.get());
                }
                for (ItemStack dust : DynamicDusts.generatedDustStacks()) {
                    output.accept(dust);
                }
            })
            .withTabsBefore(CreativeModeTabs.BUILDING_BLOCKS)
            .build());

    private ModCreativeTabs() {
    }

    public static void register(IEventBus modEventBus) {
        CREATIVE_TABS.register(modEventBus);
    }
}
