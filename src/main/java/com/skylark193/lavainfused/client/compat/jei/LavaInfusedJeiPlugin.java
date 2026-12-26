package com.skylark193.lavainfused.client.compat.jei;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;

import com.skylark193.lavainfused.LavaInfused;
import com.skylark193.lavainfused.block.ModBlocks;
import com.skylark193.lavainfused.client.screen.LavaFurnaceScreen;
import com.skylark193.lavainfused.furnace.LavaFurnaceTier;
import com.skylark193.lavainfused.inventory.LavaFurnaceMenu;
import com.skylark193.lavainfused.item.ModItems;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.gui.handlers.IGuiClickableArea;
import mezz.jei.api.gui.handlers.IGuiContainerHandler;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusFactory;
import mezz.jei.api.recipe.types.IRecipeType;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.runtime.IIngredientManager;
import mezz.jei.api.runtime.IRecipesGui;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.ItemLike;

/**
 * JEI integration for Lava-Infused furnaces.
 *
 * <p>All four furnaces are catalysts for the vanilla smelting category and
 * each has its own live-updating fuel category. The furnace GUI's progress
 * arrow and fire icon are clickable, and the open info fly-out is reported as
 * extra GUI area so JEI moves its recipe overlay out of the way.</p>
 */
@JeiPlugin
public final class LavaInfusedJeiPlugin implements IModPlugin {
    private static final Identifier PLUGIN_UID = Identifier.fromNamespaceAndPath(LavaInfused.MODID, "jei_plugin");

    @Override
    public Identifier getPluginUid() {
        return PLUGIN_UID;
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        IGuiHelper guiHelper = registration.getJeiHelpers().getGuiHelper();
        for (LavaFurnaceTier tier : LavaFurnaceTier.values()) {
            registration.addRecipeCategories(new LavaFurnaceFuelCategory(tier, guiHelper));
        }
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) {
            return;
        }

        IIngredientManager ingredientManager = registration.getIngredientManager();
        List<FuelEntry> fuels = new ArrayList<>();
        for (ItemStack stack : ingredientManager.getAllItemStacks()) {
            int burnTicks = stack.getBurnTime(RecipeType.SMELTING, minecraft.level.fuelValues());
            if (burnTicks > 0) {
                fuels.add(new FuelEntry(stack, burnTicks));
            }
        }
        fuels.sort(Comparator.comparingInt(FuelEntry::burnTicks));

        for (LavaFurnaceTier tier : LavaFurnaceTier.values()) {
            List<LavaFurnaceFuelRecipe> recipes = fuels.stream()
                    .map(entry -> new LavaFurnaceFuelRecipe(tier, List.of(entry.stack()), entry.burnTicks()))
                    .toList();
            registration.addRecipes(LavaFurnaceFuelTypes.typeFor(tier), recipes);
        }
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        ItemLike[] furnaceItems = new ItemLike[LavaFurnaceTier.values().length];
        for (LavaFurnaceTier tier : LavaFurnaceTier.values()) {
            furnaceItems[tier.ordinal()] = ModBlocks.furnace(tier).get();
        }
        registration.addCraftingStation(RecipeTypes.SMELTING, furnaceItems);

        for (LavaFurnaceTier tier : LavaFurnaceTier.values()) {
            registration.addCraftingStation(
                    LavaFurnaceFuelTypes.typeFor(tier),
                    ModItems.furnace(tier).get());
        }
    }

    @Override
    public void registerGuiHandlers(IGuiHandlerRegistration registration) {
        registration.addGuiContainerHandler(LavaFurnaceScreen.class, new LavaFurnaceGuiHandler());
    }

    private record FuelEntry(ItemStack stack, int burnTicks) {}

    private static final class LavaFurnaceGuiHandler implements IGuiContainerHandler<LavaFurnaceScreen> {
        @Override
        public List<Rect2i> getGuiExtraAreas(LavaFurnaceScreen screen) {
            if (!screen.isInfoPanelOpen()) {
                return List.of();
            }
            return List.of(new Rect2i(
                    screen.getInfoPanelX(),
                    screen.getInfoPanelY(),
                    LavaFurnaceScreen.INFO_PANEL_WIDTH,
                    LavaFurnaceScreen.INFO_PANEL_HEIGHT));
        }

        @Override
        public Collection<IGuiClickableArea> getGuiClickableAreas(
                LavaFurnaceScreen screen, double guiMouseX, double guiMouseY) {
            LavaFurnaceMenu menu = screen.getMenu();
            LavaFurnaceTier tier = menu.getTier();

            IGuiClickableArea smeltingArea = clickableArea(
                    new Rect2i(78, 32, 28, 23),
                    List.of(RecipeTypes.SMELTING),
                    Component.translatable("gui.lavainfused.jei.clickable.smelting"));

            IGuiClickableArea fuelArea = clickableArea(
                    new Rect2i(56, 36, 14, 14),
                    List.of(LavaFurnaceFuelTypes.typeFor(tier)),
                    Component.translatable("gui.lavainfused.jei.clickable.fuel",
                            Component.translatable(tier.translationKey())));

            return List.of(smeltingArea, fuelArea);
        }

        private static IGuiClickableArea clickableArea(
                Rect2i area, List<IRecipeType<?>> recipeTypes, Component tooltipText) {
            return new IGuiClickableArea() {
                @Override
                public Rect2i getArea() {
                    return area;
                }

                @Override
                public void getTooltip(ITooltipBuilder tooltip) {
                    tooltip.add(tooltipText);
                }

                @Override
                public void onClick(IFocusFactory focusFactory, IRecipesGui recipesGui) {
                    recipesGui.showTypes(recipeTypes);
                }
            };
        }
    }
}
