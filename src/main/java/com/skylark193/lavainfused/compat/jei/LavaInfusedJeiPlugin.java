package com.skylark193.lavainfused.compat.jei;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import com.skylark193.lavainfused.LavaInfused;
import com.skylark193.lavainfused.client.LavaInfusedFurnaceScreen;
import com.skylark193.lavainfused.furnace.FurnaceTier;
import com.skylark193.lavainfused.furnace.LavaInfusedFurnaceMenu;
import com.skylark193.lavainfused.registry.ModBlocks;
import com.skylark193.lavainfused.registry.ModMenus;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.types.IRecipeType;
import mezz.jei.api.registration.IAdvancedRegistration;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeTransferRegistration;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.ItemLike;

@JeiPlugin
public final class LavaInfusedJeiPlugin implements IModPlugin {
    private static final Identifier PLUGIN_UID = Identifier.fromNamespaceAndPath(LavaInfused.MODID, "jei_plugin");
    private static final Map<FurnaceTier, IRecipeType<FurnaceFuelRecipe>> FUEL_RECIPE_TYPES = createFuelRecipeTypes();

    private static Map<FurnaceTier, IRecipeType<FurnaceFuelRecipe>> createFuelRecipeTypes() {
        EnumMap<FurnaceTier, IRecipeType<FurnaceFuelRecipe>> map = new EnumMap<>(FurnaceTier.class);
        for (FurnaceTier tier : FurnaceTier.values()) {
            map.put(tier, IRecipeType.create(
                    Identifier.fromNamespaceAndPath(LavaInfused.MODID, tier.fuelCategoryId()),
                    FurnaceFuelRecipe.class));
        }
        return map;
    }

    public static IRecipeType<FurnaceFuelRecipe> fuelType(FurnaceTier tier) {
        return FUEL_RECIPE_TYPES.get(tier);
    }

    public LavaInfusedJeiPlugin() {
    }

    @Override
    public Identifier getPluginUid() {
        return PLUGIN_UID;
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        IGuiHelper guiHelper = registration.getJeiHelpers().getGuiHelper();
        for (FurnaceTier tier : FurnaceTier.values()) {
            registration.addRecipeCategories(new FurnaceFuelCategory(tier, guiHelper));
        }
    }

    @Override
    public void registerAdvanced(IAdvancedRegistration registration) {
        for (FurnaceTier tier : FurnaceTier.values()) {
            registration.addSimpleRecipeManagerPlugin(
                    fuelType(tier),
                    new FurnaceFuelRecipePlugin(tier, registration.getJeiHelpers().getIngredientManager()));
        }
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        List<ItemLike> furnaceItems = new ArrayList<>();
        for (FurnaceTier tier : FurnaceTier.values()) {
            furnaceItems.add(ModBlocks.furnaceItemFor(tier).get());
            registration.addCraftingStation(fuelType(tier), ModBlocks.furnaceBlockFor(tier).get());
        }
        registration.addCraftingStation(RecipeTypes.SMELTING, furnaceItems.toArray(ItemLike[]::new));
    }

    @Override
    public void registerGuiHandlers(IGuiHandlerRegistration registration) {
        registration.addGuiContainerHandler(LavaInfusedFurnaceScreen.class, new LavaFurnaceGuiHandler());
    }

    @Override
    public void registerRecipeTransferHandlers(IRecipeTransferRegistration registration) {
        registration.addRecipeTransferHandler(
                LavaInfusedFurnaceMenu.class,
                ModMenus.LAVA_INFUSED_FURNACE_MENU.get(),
                RecipeTypes.SMELTING,
                0,
                1,
                3,
                36);
        for (FurnaceTier tier : FurnaceTier.values()) {
            registration.addRecipeTransferHandler(
                    LavaInfusedFurnaceMenu.class,
                    ModMenus.LAVA_INFUSED_FURNACE_MENU.get(),
                    fuelType(tier),
                    1,
                    1,
                    3,
                    36);
        }
    }
}
