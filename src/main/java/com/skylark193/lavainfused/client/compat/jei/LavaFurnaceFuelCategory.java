package com.skylark193.lavainfused.client.compat.jei;

import com.skylark193.lavainfused.config.LavaInfusedConfig;
import com.skylark193.lavainfused.fuel.LavaCoalBonus;
import com.skylark193.lavainfused.furnace.LavaFurnaceMath;
import com.skylark193.lavainfused.furnace.LavaFurnaceTier;
import com.skylark193.lavainfused.item.ModItems;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

/**
 * JEI category listing every valid furnace fuel for one Lava-Infused furnace
 * tier.
 *
 * <p>Duration and smelted-item counts are computed live in {@link #draw} and
 * {@link #getTooltip} so edits to the speed or fuel-adjustment config are
 * reflected immediately.</p>
 */
public class LavaFurnaceFuelCategory extends AbstractRecipeCategory<LavaFurnaceFuelRecipe> {
    private static final int ARROW_X = 24;
    private static final int ARROW_Y = 10;
    private static final int TEXT_X = 42;
    private static final int TEXT_COLOR_PRIMARY = 0xFF404040;
    private static final int TEXT_COLOR_SECONDARY = 0xFF5A5A5A;

    private final LavaFurnaceTier tier;

    public LavaFurnaceFuelCategory(LavaFurnaceTier tier, IGuiHelper guiHelper) {
        super(
                LavaFurnaceFuelTypes.typeFor(tier),
                Component.translatable("gui.lavainfused.jei.fuel_category", Component.translatable(tier.translationKey())),
                guiHelper.createDrawableItemLike(ModItems.furnace(tier).get()),
                182,
                34);
        this.tier = tier;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, LavaFurnaceFuelRecipe recipe, IFocusGroup focuses) {
        builder.addInputSlot(2, 8)
                .setStandardSlotBackground()
                .addItemStacks(recipe.inputs());
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder builder, LavaFurnaceFuelRecipe recipe, IFocusGroup focuses) {
        int burnTicks = LavaCoalBonus.machineBurnTicks(recipe.burnTicks(), isLavaCoal(recipe));
        builder.addAnimatedRecipeFlameWidget(Math.max(1, burnTicks))
                .setPosition(ARROW_X, ARROW_Y);
    }

    @Override
    public void draw(
            LavaFurnaceFuelRecipe recipe,
            IRecipeSlotsView recipeSlotsView,
            GuiGraphicsExtractor graphics,
            double mouseX,
            double mouseY) {
        boolean lavaCoal = isLavaCoal(recipe);
        int configuredSpeed = LavaInfusedConfig.getFurnaceSpeedPercent(tier);
        int speed = LavaCoalBonus.effectiveSpeedPercent(configuredSpeed, lavaCoal);
        boolean adjust = LavaInfusedConfig.isFurnaceFuelAdjustmentEnabled();
        int burnTicks = LavaCoalBonus.machineBurnTicks(recipe.burnTicks(), lavaCoal);
        long fuelUnits = LavaFurnaceMath.fuelUnits(burnTicks, configuredSpeed, adjust);
        long durationTenths = LavaFurnaceMath.fuelDurationTenthsSeconds(fuelUnits, speed);
        long itemsTenths = LavaFurnaceMath.itemsLeftTenths(fuelUnits, LavaFurnaceMath.DEFAULT_COOK_TIME_TICKS);

        Font font = Minecraft.getInstance().font;
        graphics.text(font, Component.translatable("gui.lavainfused.jei.fuel.duration",
                        LavaFurnaceMath.formatTenthsSeconds(durationTenths)),
                TEXT_X, 6, TEXT_COLOR_PRIMARY, false);
        graphics.text(font, Component.translatable("gui.lavainfused.jei.fuel.smelt_count",
                        speed, LavaFurnaceMath.formatTenths(itemsTenths)),
                TEXT_X, 18, TEXT_COLOR_SECONDARY, false);
    }

    @Override
    public void getTooltip(
            ITooltipBuilder tooltip,
            LavaFurnaceFuelRecipe recipe,
            IRecipeSlotsView recipeSlotsView,
            double mouseX,
            double mouseY) {
        boolean lavaCoal = isLavaCoal(recipe);
        int configuredSpeed = LavaInfusedConfig.getFurnaceSpeedPercent(tier);
        int speed = LavaCoalBonus.effectiveSpeedPercent(configuredSpeed, lavaCoal);
        boolean adjust = LavaInfusedConfig.isFurnaceFuelAdjustmentEnabled();
        int burnTicks = LavaCoalBonus.machineBurnTicks(recipe.burnTicks(), lavaCoal);
        long fuelUnits = LavaFurnaceMath.fuelUnits(burnTicks, configuredSpeed, adjust);
        long durationTenths = LavaFurnaceMath.fuelDurationTenthsSeconds(fuelUnits, speed);
        long itemsTenths = LavaFurnaceMath.itemsLeftTenths(fuelUnits, LavaFurnaceMath.DEFAULT_COOK_TIME_TICKS);

        tooltip.add(Component.translatable("gui.lavainfused.jei.fuel.tooltip.duration",
                LavaFurnaceMath.formatTenthsSeconds(durationTenths)));
        tooltip.add(Component.translatable("gui.lavainfused.jei.fuel.smelt_count",
                speed, LavaFurnaceMath.formatTenths(itemsTenths)));
        if (lavaCoal) {
            tooltip.add(Component.translatable("gui.lavainfused.jei.fuel.lava_coal_bonus"));
        }
        Component adjustment = Component.translatable(adjust
                ? "gui.lavainfused.furnace.on"
                : "gui.lavainfused.furnace.off");
        tooltip.add(Component.translatable("gui.lavainfused.jei.fuel.tooltip.adjustment", adjustment));
    }

    private static boolean isLavaCoal(LavaFurnaceFuelRecipe recipe) {
        return recipe.inputs().stream().anyMatch(stack -> stack.is(ModItems.LAVA_INFUSED_COAL.get()));
    }
}
