package com.sleeveofholding.client;

import com.sleeveofholding.menu.BackpackMenu;
import com.sleeveofholding.network.BackpackNetwork;
import com.sleeveofholding.volume.VolumeUnits;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.gui.screens.recipebook.RecipeUpdateListener;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;

/**
 * The custom 199×166 backpack screen with the single-base layout and the vanilla recipe
 * book. The left 23px panel holds the expansion-bag slots; the capacity/row text sits under
 * the 2×2 crafting grid; the scrollbar is inside the main window at (192, 83).
 * 使用单底板布局和原版配方书的自定义 199×166 背包界面。左侧 23px 面板放升级包槽；容量/行数
 * 文字在 2×2 合成格下方；滚动条在主窗口内的 (192, 83)。
 */
public final class BackpackScreen extends AbstractContainerScreen<BackpackMenu> implements RecipeUpdateListener {
    private static final ResourceLocation BACKPACK_BASE =
            new ResourceLocation("sleeveofholding", "textures/gui/backpack_base.png");
    private static final ResourceLocation MODULE_SLOT =
            new ResourceLocation("sleeveofholding", "textures/gui/module_slot.png");
    private static final ResourceLocation SCROLLBAR_SLIDER =
            new ResourceLocation("sleeveofholding", "textures/gui/scrollbar_slider.png");
    private static final ResourceLocation RECIPE_BUTTON_LOCATION =
            new ResourceLocation("textures/gui/recipe_button.png");

    private static final int TEXT = 0x404040;
    private static final int TEXT_MUTED = 0x606060;
    private static final int SCROLLBAR_X = 192;
    private static final int SCROLLBAR_Y = 83;
    private static final int SCROLLBAR_WIDTH = 4;
    private static final int SCROLLBAR_HEIGHT = 54;
    private static final int MIN_SCROLL_THUMB = 12;
    private static final int CAPACITY_X = 121;
    private static final int CAPACITY_Y = 56;
    private static final int CAPACITY_WIDTH = 54;
    private static final int RECIPE_BUTTON_X = 176;
    private static final int RECIPE_BUTTON_Y = 58;

    private final RecipeBookComponent recipeBookComponent = new RecipeBookComponent();
    private ImageButton recipeButton;
    private boolean widthTooNarrow;
    private boolean buttonClicked;
    private boolean scrolling;
    private double scrollGrabOffset;
    private int lastRequestedWindowStart;

    public BackpackScreen(BackpackMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = menu.getImageWidth();
        this.imageHeight = BackpackMenu.HEIGHT;
        this.inventoryLabelY = this.imageHeight - 94;
    }

    @Override
    protected void init() {
        super.init();
        this.widthTooNarrow = this.width < 379;
        this.recipeBookComponent.init(this.width, this.height, this.minecraft, this.widthTooNarrow, this.menu);
        this.leftPos = this.recipeBookScreenX();
        this.topPos = (this.height - this.imageHeight) / 2;
        this.recipeButton = new ImageButton(this.leftPos + RECIPE_BUTTON_X, this.topPos + RECIPE_BUTTON_Y,
                20, 18, 0, 0, 19, RECIPE_BUTTON_LOCATION, button -> {
                    this.recipeBookComponent.toggleVisibility();
                    this.leftPos = this.recipeBookScreenX();
                    button.setPosition(this.leftPos + RECIPE_BUTTON_X, this.topPos + RECIPE_BUTTON_Y);
                    this.buttonClicked = true;
                });
        this.addRenderableWidget(this.recipeButton);
        this.addWidget(this.recipeBookComponent);
        this.setInitialFocus(this.recipeBookComponent);
        this.scrolling = false;
        this.lastRequestedWindowStart = this.menu.getWindowStart();
    }

    /**
     * Keeps the 199-wide screen to the right of the vanilla 147-wide recipe book instead of
     * using the vanilla 176-wide centering formula.
     * 让 199 宽的界面位于原版 147 宽配方书右侧，而不是继续使用原版 176 宽的居中公式。
     */
    private int recipeBookScreenX() {
        if (this.recipeBookComponent.isVisible() && !this.widthTooNarrow) {
            return (this.width - 23) / 2;
        }
        return (this.width - this.imageWidth) / 2;
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        this.recipeBookComponent.tick();
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics);
        if (this.recipeBookComponent.isVisible() && this.widthTooNarrow) {
            this.renderBg(graphics, partialTick, mouseX, mouseY);
            this.recipeBookComponent.render(graphics, mouseX, mouseY, partialTick);
        } else {
            this.recipeBookComponent.render(graphics, mouseX, mouseY, partialTick);
            super.render(graphics, mouseX, mouseY, partialTick);
            this.recipeBookComponent.renderGhostRecipe(graphics, this.leftPos, this.topPos, false, partialTick);
        }
        this.renderTooltip(graphics, mouseX, mouseY);
        this.recipeBookComponent.renderTooltip(graphics, this.leftPos, this.topPos, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int left = this.leftPos;
        int top = this.topPos;

        graphics.blit(BACKPACK_BASE, left, top, 0.0F, 0.0F,
                this.imageWidth, this.imageHeight, this.imageWidth, this.imageHeight);

        // Module-slot frames target the 18×18 visual positions; items are drawn one pixel in.
        // 模块槽框画在 18×18 的视觉位置；物品图标向内缩 1 像素。
        for (int module = 0; module < this.menu.getActiveModuleSlots(); module++) {
            graphics.blit(MODULE_SLOT, left + BackpackMenu.moduleSlotX(module) - 1,
                    top + BackpackMenu.moduleSlotY(module) - 1, 0.0F, 0.0F, 18, 18, 18, 18);
        }

        drawScrollbarThumb(graphics);

        if (this.minecraft != null && this.minecraft.player != null) {
            InventoryScreen.renderEntityInInventoryFollowsMouse(graphics,
                    left + 73, top + 75, 30,
                    (float) (left + 73) - mouseX,
                    (float) (top + 75 - 50) - mouseY,
                    this.minecraft.player);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(this.font, Component.translatable("container.crafting"), 120, 6, TEXT, false);

        String capacityText = VolumeUnits.formatLiters(ClientBackpackState.getUsedMl())
                + "/" + VolumeUnits.formatLiters(ClientBackpackState.getCapacityMl()) + " L";
        drawCenteredScaledString(graphics, capacityText, CAPACITY_X + CAPACITY_WIDTH / 2,
                CAPACITY_Y + 2, TEXT, CAPACITY_WIDTH - 4, 1.0F);

        int totalRows = ClientBackpackState.getTotalRows();
        String range;
        if (totalRows <= 0) {
            range = "0/0";
        } else {
            int maxStart = Math.max(0, totalRows - BackpackMenu.VOLUME_ROWS);
            int start = Math.min(Math.max(0, this.menu.getWindowStart()), maxStart) + 1;
            int end = Math.min(start + BackpackMenu.VOLUME_ROWS - 1, totalRows);
            range = start + "-" + end + "/" + totalRows;
        }
        drawCenteredScaledString(graphics, range, CAPACITY_X + CAPACITY_WIDTH / 2,
                CAPACITY_Y + 12, TEXT_MUTED, CAPACITY_WIDTH - 4, 1.0F);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (this.recipeBookComponent.mouseClicked(mouseX, mouseY, button)) {
            this.setFocused(this.recipeBookComponent);
            return true;
        }
        if (this.widthTooNarrow && this.recipeBookComponent.isVisible()) {
            return false;
        }
        if (button == 0 && isOverScrollbar(mouseX, mouseY) && getMaxWindowStart() > 0) {
            this.lastRequestedWindowStart = this.menu.getWindowStart();
            int thumbHeight = getScrollThumbHeight();
            int thumbTop = getScrollThumbTop(thumbHeight);
            if (mouseY >= thumbTop && mouseY < thumbTop + thumbHeight) {
                this.scrollGrabOffset = mouseY - thumbTop;
            } else {
                this.scrollGrabOffset = thumbHeight / 2.0D;
                scrollToMouse(mouseY);
            }
            this.scrolling = true;
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (this.buttonClicked) {
            this.buttonClicked = false;
            return true;
        }
        if (this.scrolling && button == 0) {
            this.scrolling = false;
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (this.scrolling && button == 0) {
            scrollToMouse(mouseY);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    protected void slotClicked(Slot slot, int slotId, int mouseButton, ClickType type) {
        super.slotClicked(slot, slotId, mouseButton, type);
        this.recipeBookComponent.slotClicked(slot);
    }

    @Override
    public void recipesUpdated() {
        this.recipeBookComponent.recipesUpdated();
    }

    @Override
    public RecipeBookComponent getRecipeBookComponent() {
        return this.recipeBookComponent;
    }

    @Override
    protected boolean isHovering(int x, int y, int width, int height, double mouseX, double mouseY) {
        return (!this.widthTooNarrow || !this.recipeBookComponent.isVisible())
                && super.isHovering(x, y, width, height, mouseX, mouseY);
    }

    @Override
    protected boolean hasClickedOutside(double mouseX, double mouseY, int guiLeft, int guiTop, int mouseButton) {
        boolean outside = mouseX < guiLeft || mouseY < guiTop
                || mouseX >= guiLeft + this.imageWidth || mouseY >= guiTop + this.imageHeight;
        return this.recipeBookComponent.hasClickedOutside(mouseX, mouseY, this.leftPos, this.topPos,
                this.imageWidth, this.imageHeight, mouseButton) && outside;
    }

    private void drawScrollbarThumb(GuiGraphics graphics) {
        int x = this.leftPos + SCROLLBAR_X;
        int thumbHeight = getScrollThumbHeight();
        int thumbTop = getScrollThumbTop(thumbHeight);
        if (thumbHeight == 12) {
            graphics.blit(SCROLLBAR_SLIDER, x, thumbTop, 0.0F, 0.0F, 4, 12, 4, 12);
            return;
        }
        graphics.blit(SCROLLBAR_SLIDER, x, thumbTop, 0.0F, 0.0F, 4, 3, 4, 12);
        for (int offset = 3; offset < thumbHeight - 3; offset += 6) {
            int height = Math.min(6, thumbHeight - 3 - offset);
            graphics.blit(SCROLLBAR_SLIDER, x, thumbTop + offset, 0.0F, 3.0F, 4, height, 4, 12);
        }
        graphics.blit(SCROLLBAR_SLIDER, x, thumbTop + thumbHeight - 3, 0.0F, 9.0F, 4, 3, 4, 12);
    }

    private boolean isOverScrollbar(double mouseX, double mouseY) {
        int x = this.leftPos + SCROLLBAR_X;
        int y = this.topPos + SCROLLBAR_Y;
        return mouseX >= x && mouseX < x + SCROLLBAR_WIDTH
                && mouseY >= y && mouseY < y + SCROLLBAR_HEIGHT;
    }

    private int getMaxWindowStart() {
        return Math.max(0, ClientBackpackState.getTotalRows() - BackpackMenu.VOLUME_ROWS);
    }

    private int getScrollThumbHeight() {
        int totalRows = Math.max(BackpackMenu.VOLUME_ROWS, ClientBackpackState.getTotalRows());
        int height = (int) Math.round((double) SCROLLBAR_HEIGHT * BackpackMenu.VOLUME_ROWS / totalRows);
        return Math.max(MIN_SCROLL_THUMB, Math.min(SCROLLBAR_HEIGHT, height));
    }

    private int getScrollThumbTop(int thumbHeight) {
        int maxWindowStart = getMaxWindowStart();
        if (maxWindowStart <= 0) {
            return this.topPos + SCROLLBAR_Y;
        }
        int windowStart = Mth.clamp(this.menu.getWindowStart(), 0, maxWindowStart);
        int travel = SCROLLBAR_HEIGHT - thumbHeight;
        return this.topPos + SCROLLBAR_Y + travel * windowStart / maxWindowStart;
    }

    private void scrollToMouse(double mouseY) {
        int maxWindowStart = getMaxWindowStart();
        int travel = SCROLLBAR_HEIGHT - getScrollThumbHeight();
        if (maxWindowStart <= 0 || travel <= 0) {
            return;
        }
        double targetThumbTop = mouseY - this.scrollGrabOffset - (this.topPos + SCROLLBAR_Y);
        double fraction = Mth.clamp(targetThumbTop / (double) travel, 0.0D, 1.0D);
        int requested = (int) Math.round(fraction * maxWindowStart);
        if (requested != this.lastRequestedWindowStart) {
            this.lastRequestedWindowStart = requested;
            BackpackNetwork.requestWindowStart(requested);
        }
    }

    private void drawCenteredScaledString(GuiGraphics graphics, String text, int centerX, int y, int color,
            float maxWidth, float maxScale) {
        int textWidth = this.font.width(text);
        if (textWidth <= 0) {
            return;
        }
        float scale = Math.min(maxScale, maxWidth / (float) textWidth);
        graphics.pose().pushPose();
        graphics.pose().translate((float) centerX - textWidth * scale / 2.0F, y, 0.0F);
        graphics.pose().scale(scale, scale, 1.0F);
        graphics.drawString(this.font, text, 0, 0, color, false);
        graphics.pose().popPose();
    }
}
