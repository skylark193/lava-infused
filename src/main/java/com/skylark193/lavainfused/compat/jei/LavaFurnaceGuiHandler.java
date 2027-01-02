package com.skylark193.lavainfused.compat.jei;

import java.util.Collection;
import java.util.List;

import com.skylark193.lavainfused.client.LavaInfusedFurnaceScreen;
import com.skylark193.lavainfused.furnace.FurnaceTier;

import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.gui.handlers.IGuiClickableArea;
import mezz.jei.api.gui.handlers.IGuiContainerHandler;
import mezz.jei.api.recipe.IFocusFactory;
import mezz.jei.api.runtime.IRecipesGui;
import net.minecraft.client.renderer.Rect2i;

public class LavaFurnaceGuiHandler implements IGuiContainerHandler<LavaInfusedFurnaceScreen> {
    private static final int ARROW_X = 78;
    private static final int ARROW_Y = 32;
    private static final int ARROW_WIDTH = 28;
    private static final int ARROW_HEIGHT = 23;
    private static final int FLAME_X = 56;
    private static final int FLAME_Y = 36;
    private static final int FLAME_SIZE = 14;

    @Override
    public List<Rect2i> getGuiExtraAreas(LavaInfusedFurnaceScreen containerScreen) {
        Rect2i flyout = containerScreen.getFlyoutArea();
        return flyout != null ? List.of(flyout) : List.of();
    }

    @Override
    public Collection<IGuiClickableArea> getGuiClickableAreas(LavaInfusedFurnaceScreen containerScreen, double guiMouseX, double guiMouseY) {
        FurnaceTier tier = FurnaceTier.byOrdinal(containerScreen.getMenu().getTierOrdinal());
        IGuiClickableArea fuelArea = new IGuiClickableArea() {
            @Override
            public Rect2i getArea() {
                return new Rect2i(FLAME_X, FLAME_Y, FLAME_SIZE, FLAME_SIZE);
            }

            @Override
            public void onClick(IFocusFactory focusFactory, IRecipesGui recipesGui) {
                recipesGui.showTypes(List.of(LavaInfusedJeiPlugin.fuelType(tier)));
            }
        };
        return List.of(
                IGuiClickableArea.createBasic(ARROW_X, ARROW_Y, ARROW_WIDTH, ARROW_HEIGHT, RecipeTypes.SMELTING),
                fuelArea);
    }
}
