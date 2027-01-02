package com.skylark193.lavainfused.client;

import java.util.List;

import com.skylark193.lavainfused.furnace.LavaInfusedFurnaceMenu;
import com.skylark193.lavainfused.machine.MachineSupport;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractFurnaceScreen;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.gui.screens.recipebook.SearchRecipeBookCategory;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeBookCategories;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.jspecify.annotations.Nullable;

/**
 * Shared furnace-style machine screen with an info button and right-side fly-out displaying the
 * synced speed/fuel/progress data. Subclasses supply the menu type and the fly-out title/tooltip.
 */
@OnlyIn(Dist.CLIENT)
public abstract class AbstractLavaInfusedMachineScreen<T extends LavaInfusedFurnaceMenu> extends AbstractFurnaceScreen<T> {
    private static final Identifier LIT_PROGRESS_SPRITE = Identifier.withDefaultNamespace("container/furnace/lit_progress");
    private static final Identifier BURN_PROGRESS_SPRITE = Identifier.withDefaultNamespace("container/furnace/burn_progress");
    private static final Identifier TEXTURE = Identifier.withDefaultNamespace("textures/gui/container/furnace.png");
    private static final Component FILTER_NAME = Component.translatable("gui.recipebook.toggleRecipes.smeltable");
    private static final List<RecipeBookComponent.TabInfo> TABS = List.of(
            new RecipeBookComponent.TabInfo(SearchRecipeBookCategory.FURNACE),
            new RecipeBookComponent.TabInfo(Items.PORKCHOP, RecipeBookCategories.FURNACE_FOOD),
            new RecipeBookComponent.TabInfo(Items.STONE, RecipeBookCategories.FURNACE_BLOCKS),
            new RecipeBookComponent.TabInfo(Items.LAVA_BUCKET, Items.EMERALD, RecipeBookCategories.FURNACE_MISC));

    public static final int FLYOUT_WIDTH = 128;
    public static final int FLYOUT_HEIGHT = 104;
    private static final int FLYOUT_BACKGROUND = 0xFFC6C6C6;
    private static final int FLYOUT_BORDER = 0xFF373737;
    private static final int FLYOUT_TEXT = 0xFF404040;
    private static final int INFO_BUTTON_SIZE = 16;

    private boolean flyoutOpen = false;
    private @Nullable Button infoButton;

    protected AbstractLavaInfusedMachineScreen(T menu, Inventory inventory, Component title) {
        super(menu, inventory, title, FILTER_NAME, TEXTURE, LIT_PROGRESS_SPRITE, BURN_PROGRESS_SPRITE, TABS);
    }

    /** Title shown at the top of the info fly-out. */
    protected abstract Component getInfoTitle();

    /** Tooltip shown when hovering the info button. */
    protected abstract Component getInfoTooltip();

    /** Status line shown while the machine is actively processing. */
    protected Component getActiveStateText() {
        return Component.translatable("gui.lavainfused.furnace.state.active");
    }

    /** Status line shown while the machine is idle. */
    protected Component getIdleStateText() {
        return Component.translatable("gui.lavainfused.furnace.state.idle");
    }

    @Override
    public void init() {
        super.init();
        this.infoButton = this.addRenderableWidget(Button.builder(Component.literal("i"), button -> this.flyoutOpen = !this.flyoutOpen)
                .bounds(this.leftPos + this.imageWidth - 20, this.topPos + 4, INFO_BUTTON_SIZE, INFO_BUTTON_SIZE)
                .tooltip(Tooltip.create(this.getInfoTooltip()))
                .build());
        this.positionInfoButton();
    }

    @Override
    protected void onRecipeBookButtonClick() {
        super.onRecipeBookButtonClick();
        this.positionInfoButton();
    }

    private void positionInfoButton() {
        if (this.infoButton != null) {
            this.infoButton.setPosition(this.leftPos + this.imageWidth - 20, this.topPos + 4);
        }
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        super.extractBackground(graphics, mouseX, mouseY, a);
        graphics.blit(
                RenderPipelines.GUI_TEXTURED,
                TEXTURE,
                this.leftPos + MachineSupport.BONUS_SLOT_X - 1,
                this.topPos + MachineSupport.BONUS_SLOT_Y - 1,
                55.0F,
                16.0F,
                18,
                18,
                256,
                256);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        super.extractRenderState(graphics, mouseX, mouseY, a);
        this.extractFlyout(graphics);
    }

    private void extractFlyout(GuiGraphicsExtractor graphics) {
        if (!this.flyoutOpen) {
            return;
        }
        int x0 = this.leftPos + this.imageWidth;
        int y0 = this.topPos;
        graphics.fill(x0, y0, x0 + FLYOUT_WIDTH, y0 + FLYOUT_HEIGHT, FLYOUT_BACKGROUND);
        graphics.outline(x0, y0, FLYOUT_WIDTH, FLYOUT_HEIGHT, FLYOUT_BORDER);

        int x = x0 + 6;
        int y = y0 + 6;
        graphics.text(this.font, this.getInfoTitle(), x, y, FLYOUT_TEXT, false);
        y += 12;

        graphics.text(this.font, Component.translatable("gui.lavainfused.furnace.speed", this.menu.getSpeedPercent()), x, y, FLYOUT_TEXT, false);
        y += 11;

        graphics.text(this.font, Component.translatable("gui.lavainfused.furnace.items_left", this.menu.getItemsLeft()), x, y, FLYOUT_TEXT, false);
        y += 11;

        graphics.text(
                this.font,
                Component.translatable(
                        "gui.lavainfused.furnace.fuel_remaining",
                        this.menu.getLitTimeRemaining() / 20,
                        this.menu.getLitTotalTime() / 20),
                x,
                y,
                FLYOUT_TEXT,
                false);
        y += 11;

        graphics.text(this.font, Component.translatable("gui.lavainfused.furnace.progress", this.menu.getProgressPercent()), x, y, FLYOUT_TEXT, false);
        y += 11;

        graphics.text(
                this.font,
                Component.translatable(this.menu.isFuelAdjusted()
                        ? "gui.lavainfused.furnace.fuel_adjust.on"
                        : "gui.lavainfused.furnace.fuel_adjust.off"),
                x,
                y,
                FLYOUT_TEXT,
                false);
        y += 11;

        graphics.text(
                this.font,
                this.menu.isProcessing() ? this.getActiveStateText() : this.getIdleStateText(),
                x,
                y,
                FLYOUT_TEXT,
                false);
    }

    public boolean isFlyoutOpen() {
        return this.flyoutOpen;
    }

    public @Nullable Rect2i getFlyoutArea() {
        if (!this.flyoutOpen) {
            return null;
        }
        return new Rect2i(this.leftPos + this.imageWidth, this.topPos, FLYOUT_WIDTH, FLYOUT_HEIGHT);
    }
}
