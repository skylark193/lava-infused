package com.skylark193.lavainfused.compat.jei;

import java.util.Locale;

import com.skylark193.lavainfused.Config;
import com.skylark193.lavainfused.LavaInfused;
import com.skylark193.lavainfused.furnace.FurnaceTier;
import com.skylark193.lavainfused.machine.MachineSupport;
import com.skylark193.lavainfused.registry.ModBlocks;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

public class FurnaceFuelCategory extends AbstractRecipeCategory<FurnaceFuelRecipe> {
    private static final int TEXT_COLOR = 0xFF404040;
    private static final int SLOT_X = 6;
    private static final int SLOT_Y = 12;
    private static final int TEXT_X = 28;

    private final FurnaceTier tier;

    public FurnaceFuelCategory(FurnaceTier tier, IGuiHelper guiHelper) {
        super(
                LavaInfusedJeiPlugin.fuelType(tier),
                Component.translatable("jei.lavainfused.fuel.title", Component.translatable(tier.blockDescriptionId())),
                guiHelper.createDrawableItemStack(new ItemStack(ModBlocks.furnaceItemFor(tier).get())),
                166,
                44);
        this.tier = tier;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, FurnaceFuelRecipe recipe, IFocusGroup focuses) {
        builder.addInputSlot(SLOT_X, SLOT_Y).setStandardSlotBackground().add(recipe.input());
    }

    @Override
    public void draw(FurnaceFuelRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphicsExtractor graphics, double mouseX, double mouseY) {
        boolean lavaCoal = MachineSupport.isLavaInfusedCoal(recipe.input());
        int speed = Config.speedPercent(this.tier) + (lavaCoal ? MachineSupport.LAVA_COAL_SPEED_BONUS : 0);
        boolean adjust = Config.fuelAdjustmentEnabled();
        double effectiveTicks = adjust
                ? recipe.vanillaBurnTicks() * 100.0 / (double) speed
                : recipe.vanillaBurnTicks();
        double seconds = effectiveTicks / 20.0;
        double items = adjust
                ? recipe.vanillaBurnTicks() / 200.0
                : recipe.vanillaBurnTicks() * (double) speed / 20000.0;

        Font font = Minecraft.getInstance().font;
        graphics.text(font, Component.translatable("jei.lavainfused.fuel.speed", speed), TEXT_X, 2, TEXT_COLOR, false);
        graphics.text(font, Component.translatable("jei.lavainfused.fuel.burn_time", String.format(Locale.ROOT, "%.1f", seconds)), TEXT_X, 13, TEXT_COLOR, false);
        graphics.text(font, Component.translatable("jei.lavainfused.fuel.items", String.format(Locale.ROOT, "%.1f", items)), TEXT_X, 24, TEXT_COLOR, false);
        graphics.text(
                font,
                Component.translatable(adjust ? "jei.lavainfused.fuel.adjusted" : "jei.lavainfused.fuel.unadjusted"),
                TEXT_X,
                35,
                TEXT_COLOR,
                false);
    }

    @Override
    public Identifier getIdentifier(FurnaceFuelRecipe recipe) {
        Identifier itemId = BuiltInRegistries.ITEM.getKey(recipe.input().getItem());
        return Identifier.fromNamespaceAndPath(
                LavaInfused.MODID,
                "fuel/" + this.tier.shortName() + "/" + itemId.getNamespace() + "/" + itemId.getPath());
    }
}
