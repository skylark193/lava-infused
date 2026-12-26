package com.skylark193.lavainfused.client.screen;

import java.util.List;

import com.skylark193.lavainfused.furnace.LavaFurnaceMath;
import com.skylark193.lavainfused.inventory.LavaFurnaceMenu;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractFurnaceScreen;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.gui.screens.recipebook.SearchRecipeBookCategory;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeBookCategories;

/**
 * Client screen for all four Lava-Infused furnace tiers.
 *
 * <p>Reuses the vanilla furnace texture and recipe-book layout, adds an info
 * button in the top-right corner, and draws a fly-out panel to the right of
 * the GUI with live speed, fuel, progress, and config values.</p>
 */
public class LavaFurnaceScreen extends AbstractFurnaceScreen<LavaFurnaceMenu> {
    private static final Identifier LIT_PROGRESS_SPRITE =
            Identifier.withDefaultNamespace("container/furnace/lit_progress");
    private static final Identifier BURN_PROGRESS_SPRITE =
            Identifier.withDefaultNamespace("container/furnace/burn_progress");
    private static final Identifier SLOT_SPRITE =
            Identifier.withDefaultNamespace("container/slot");
    private static final Identifier TEXTURE =
            Identifier.withDefaultNamespace("textures/gui/container/furnace.png");
    private static final Component FILTER_NAME =
            Component.translatable("gui.recipebook.toggleRecipes.smeltable");
    private static final List<RecipeBookComponent.TabInfo> TABS = List.of(
            new RecipeBookComponent.TabInfo(SearchRecipeBookCategory.FURNACE),
            new RecipeBookComponent.TabInfo(Items.PORKCHOP, RecipeBookCategories.FURNACE_FOOD),
            new RecipeBookComponent.TabInfo(Items.STONE, RecipeBookCategories.FURNACE_BLOCKS),
            new RecipeBookComponent.TabInfo(Items.LAVA_BUCKET, Items.EMERALD, RecipeBookCategories.FURNACE_MISC));

    /** Width of the info fly-out panel in GUI pixels. */
    public static final int INFO_PANEL_WIDTH = 146;

    /** Height of the info fly-out panel in GUI pixels. */
    public static final int INFO_PANEL_HEIGHT = 116;

    /** Gap between the furnace GUI and the fly-out panel. */
    public static final int INFO_PANEL_GAP = 4;

    private static final int INFO_BUTTON_SIZE = 18;
    private static final int INFO_BUTTON_MARGIN = 4;

    private static final int PANEL_BACKGROUND_COLOR = 0xD0100B08;
    private static final int PANEL_BORDER_COLOR = 0xFFB8642A;
    private static final int PANEL_TITLE_COLOR = 0xFFFFA040;
    private static final int PANEL_TEXT_COLOR = 0xFFE8E0D0;
    private static final int LINE_HEIGHT = 11;

    private Button infoButton;
    private boolean infoPanelOpen;

    public LavaFurnaceScreen(LavaFurnaceMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, FILTER_NAME, TEXTURE, LIT_PROGRESS_SPRITE, BURN_PROGRESS_SPRITE, TABS);
    }

    @Override
    public void init() {
        super.init();
        this.infoButton = Button.builder(Component.translatable("gui.lavainfused.furnace.info_button"),
                        button -> this.infoPanelOpen = !this.infoPanelOpen)
                .bounds(getInfoButtonX(), getInfoButtonY(), INFO_BUTTON_SIZE, INFO_BUTTON_SIZE)
                .tooltip(Tooltip.create(Component.translatable("gui.lavainfused.furnace.info_button.tooltip")))
                .build();
        this.addRenderableWidget(this.infoButton);
    }

    @Override
    protected void onRecipeBookButtonClick() {
        super.onRecipeBookButtonClick();
        updateInfoButtonPosition();
    }

    @Override
    public void containerTick() {
        super.containerTick();
        updateInfoButtonPosition();
    }

    private void updateInfoButtonPosition() {
        if (this.infoButton != null) {
            this.infoButton.setX(getInfoButtonX());
            this.infoButton.setY(getInfoButtonY());
        }
    }

    private int getInfoButtonX() {
        return this.leftPos + this.imageWidth - INFO_BUTTON_SIZE - INFO_BUTTON_MARGIN;
    }

    private int getInfoButtonY() {
        return this.topPos + INFO_BUTTON_MARGIN;
    }

    /** Screen-space X of the info panel's left edge. */
    public int getInfoPanelX() {
        int preferred = this.leftPos + this.imageWidth + INFO_PANEL_GAP;
        // Keep the fly-out visible at high GUI scales on narrow windows.
        return Math.max(0, Math.min(preferred, this.width - INFO_PANEL_WIDTH));
    }

    /** Screen-space Y of the info panel's top edge. */
    public int getInfoPanelY() {
        int preferred = this.topPos + INFO_BUTTON_MARGIN;
        return Math.max(0, Math.min(preferred, this.height - INFO_PANEL_HEIGHT));
    }

    /** Whether the info fly-out panel is currently open. */
    public boolean isInfoPanelOpen() {
        return this.infoPanelOpen;
    }

    /** Returns whether screen-space coordinates fall inside the open info panel. */
    public boolean isPointInInfoPanel(double x, double y) {
        int panelX = getInfoPanelX();
        int panelY = getInfoPanelY();
        return x >= panelX && x < panelX + INFO_PANEL_WIDTH
                && y >= panelY && y < panelY + INFO_PANEL_HEIGHT;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        super.extractBackground(graphics, mouseX, mouseY, a);
        graphics.blitSprite(
                RenderPipelines.GUI_TEXTURED,
                SLOT_SPRITE,
                this.leftPos + LavaFurnaceMenu.BONUS_SLOT_X - 1,
                this.topPos + LavaFurnaceMenu.BONUS_SLOT_Y - 1,
                18,
                18);
        if (this.infoPanelOpen) {
            drawInfoPanel(graphics);
        }
    }

    private void drawInfoPanel(GuiGraphicsExtractor graphics) {
        int x = getInfoPanelX();
        int y = getInfoPanelY();
        int right = x + INFO_PANEL_WIDTH;
        int bottom = y + INFO_PANEL_HEIGHT;

        graphics.fill(x, y, right, bottom, PANEL_BACKGROUND_COLOR);
        graphics.fill(x, y, right, y + 1, PANEL_BORDER_COLOR);
        graphics.fill(x, bottom - 1, right, bottom, PANEL_BORDER_COLOR);
        graphics.fill(x, y, x + 1, bottom, PANEL_BORDER_COLOR);
        graphics.fill(right - 1, y, right, bottom, PANEL_BORDER_COLOR);

        int textX = x + 6;
        int textY = y + 6;

        graphics.text(this.font, Component.translatable(this.menu.getTier().translationKey()),
                textX, textY, PANEL_TITLE_COLOR, false);
        textY += LINE_HEIGHT + 1;

        graphics.text(this.font, Component.translatable("gui.lavainfused.furnace.info.status", statusComponent()),
                textX, textY, PANEL_TEXT_COLOR, false);
        textY += LINE_HEIGHT;

        graphics.text(this.font, Component.translatable("gui.lavainfused.furnace.info.speed", this.menu.getSpeedPercent()),
                textX, textY, PANEL_TEXT_COLOR, false);
        textY += LINE_HEIGHT;

        Component lavaCoalBonus = Component.translatable(this.menu.isLavaCoalBonusActive()
                ? "gui.lavainfused.furnace.on"
                : "gui.lavainfused.furnace.off");
        graphics.text(this.font, Component.translatable("gui.lavainfused.furnace.info.lava_coal_bonus", lavaCoalBonus),
                textX, textY, PANEL_TEXT_COLOR, false);
        textY += LINE_HEIGHT;

        Component adjustment = Component.translatable(this.menu.isFuelAdjustmentEnabled()
                ? "gui.lavainfused.furnace.on"
                : "gui.lavainfused.furnace.off");
        graphics.text(this.font, Component.translatable("gui.lavainfused.furnace.info.fuel_adjustment", adjustment),
                textX, textY, PANEL_TEXT_COLOR, false);
        textY += LINE_HEIGHT;

        int progressPercent = Math.round(this.menu.getBurnProgress() * 100.0F);
        graphics.text(this.font, Component.translatable("gui.lavainfused.furnace.info.progress", progressPercent),
                textX, textY, PANEL_TEXT_COLOR, false);
        textY += LINE_HEIGHT;

        long timePerItemTenths = LavaFurnaceMath.timePerItemTenthsSeconds(
                this.menu.getCookingTotalTimeTicks(), this.menu.getSpeedPercent());
        graphics.text(this.font, Component.translatable("gui.lavainfused.furnace.info.time_per_item",
                        LavaFurnaceMath.formatTenthsSeconds(timePerItemTenths)),
                textX, textY, PANEL_TEXT_COLOR, false);
        textY += LINE_HEIGHT;

        graphics.text(this.font, Component.translatable("gui.lavainfused.furnace.info.items_left",
                        LavaFurnaceMath.formatTenths(this.menu.getItemsLeftTenths())),
                textX, textY, PANEL_TEXT_COLOR, false);
        textY += LINE_HEIGHT;

        graphics.text(this.font, Component.translatable("gui.lavainfused.furnace.info.fuel",
                        LavaFurnaceMath.formatTenthsSeconds(this.menu.getFuelRemainingTenthsSeconds()),
                        LavaFurnaceMath.formatTenthsSeconds(this.menu.getFuelTotalTenthsSeconds())),
                textX, textY, PANEL_TEXT_COLOR, false);
    }

    private Component statusComponent() {
        if (this.menu.isActivelySmelting()) {
            return Component.translatable("gui.lavainfused.furnace.status.smelting");
        }
        if (this.menu.getFuelRemainingTenthsSeconds() > 0) {
            return Component.translatable("gui.lavainfused.furnace.status.paused");
        }
        return Component.translatable("gui.lavainfused.furnace.status.idle");
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (this.infoPanelOpen && isPointInInfoPanel(event.x(), event.y())) {
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    protected boolean hasClickedOutside(double mx, double my, int xo, int yo) {
        if (this.infoPanelOpen && isPointInInfoPanel(mx, my)) {
            return false;
        }
        return super.hasClickedOutside(mx, my, xo, yo);
    }
}
