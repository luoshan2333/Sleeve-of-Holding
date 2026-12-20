package com.sleeveofholding.client;

import com.sleeveofholding.menu.BackpackMenu;
import com.sleeveofholding.menu.VolumeWindowSlot;
import com.sleeveofholding.network.BackpackNetwork;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.Slot;

/**
 * Draws and drives the scrollbar for the volume viewport embedded in ordinary container
 * screens. The viewport uses the 27 main-inventory slots of the container menu, so the
 * scrollbar is positioned from those slots' actual screen positions.
 * 为普通容器界面中嵌入的体积视窗绘制并驱动滚动条。视窗使用容器菜单的 27 个主背包槽，因此
 * 滚动条位置由这些槽位的实际位置计算。
 */
public final class ContainerScrollbarOverlay {
    private static final ResourceLocation SCROLLBAR_SLIDER =
            new ResourceLocation("sleeveofholding", "textures/gui/scrollbar_slider.png");
    private static final int VISIBLE_ROWS = BackpackMenu.VOLUME_ROWS;
    private static final int TRACK_WIDTH = 4;
    private static final int MIN_THUMB = 12;
    private static final int SCROLLBAR_OFFSET = 17;

    private static AbstractContainerScreen<?> activeScreen;
    private static int trackedContainerId = -1;
    private static int scrollbarX;
    private static int scrollbarY;
    private static int trackHeight = 54;
    private static int windowStart;
    private static int lastRequestedStart;
    private static boolean dragging;
    private static double grabOffset;

    private ContainerScrollbarOverlay() {
    }

    /**
     * Clears the active scrollbar state. Called when the client player changes or leaves.
     * 清空当前滚动条状态。客户端玩家变化或离开时调用。
     */
    public static void reset() {
        activeScreen = null;
        trackedContainerId = -1;
        windowStart = 0;
        lastRequestedStart = 0;
        dragging = false;
        grabOffset = 0.0D;
    }

    /**
     * Recomputes the scrollbar geometry for an ordinary container screen (after its slots
     * have been replaced) and associates it with the screen's current menu.
     * 为普通容器界面重新计算滚动条位置（在槽位替换之后），并关联到当前菜单。
     */
    public static void onScreenInit(AbstractContainerScreen<?> screen) {
        if (screen instanceof BackpackScreen || screen instanceof CreativeModeInventoryScreen
                || screen instanceof InventoryScreen) {
            if (activeScreen == screen) {
                reset();
            }
            return;
        }
        int minX = Integer.MAX_VALUE;
        int minY = Integer.MAX_VALUE;
        int maxX = Integer.MIN_VALUE;
        int maxY = Integer.MIN_VALUE;
        int count = 0;
        for (Slot slot : screen.getMenu().slots) {
            if (slot instanceof VolumeWindowSlot) {
                minX = Math.min(minX, slot.x);
                minY = Math.min(minY, slot.y);
                maxX = Math.max(maxX, slot.x);
                maxY = Math.max(maxY, slot.y);
                count++;
            }
        }
        if (count < VISIBLE_ROWS) {
            if (activeScreen == screen) {
                reset();
            }
            return;
        }
        boolean sameMenu = screen == activeScreen
                && trackedContainerId == screen.getMenu().containerId;
        if (!sameMenu) {
            windowStart = 0;
            lastRequestedStart = 0;
        }
        activeScreen = screen;
        trackedContainerId = screen.getMenu().containerId;
        // Foreground rendering happens inside the container screen's (leftPos, topPos) pose
        // translation, so these coordinates are relative to the container GUI origin.
        // 前景层渲染处于容器界面的 (leftPos, topPos) 位移内，因此这里使用相对容器 GUI 原点的坐标。
        scrollbarX = maxX + SCROLLBAR_OFFSET;
        scrollbarY = minY;
        trackHeight = (maxY - minY) + 18;
        dragging = false;
        grabOffset = 0.0D;
    }

    /**
     * Called once per client tick to drop a stale overlay when the screen changes.
     * 每个客户端 tick 调用一次；界面变化时丢掉过期状态。
     */
    public static void onTick() {
        if (activeScreen == null) {
            return;
        }
        if (Minecraft.getInstance().screen != activeScreen) {
            reset();
        }
    }

    /**
     * Applies the server-confirmed window start.
     * 应用服务端确认的首行起点。
     */
    public static void applyServerWindow(int containerId, int newWindowStart) {
        if (activeScreen == null || trackedContainerId != containerId) {
            return;
        }
        windowStart = Math.max(0, newWindowStart);
        lastRequestedStart = windowStart;
    }

    /**
     * Handles a left-button press on the scrollbar.
     * 处理滚动条上的左键按下。
     */
    public static boolean onMousePressed(Screen screen, double mouseX, double mouseY, int button) {
        if (!isActiveFor(screen) || button != 0 || getMaxStart() <= 0 || !isOverTrack(mouseX, mouseY)) {
            return false;
        }
        int thumbHeight = getThumbHeight();
        int thumbTop = activeScreen.getGuiTop() + getThumbTop(thumbHeight);
        dragging = true;
        if (mouseY >= thumbTop && mouseY < thumbTop + thumbHeight) {
            grabOffset = mouseY - thumbTop;
        } else {
            grabOffset = thumbHeight / 2.0D;
            scrollToMouse(mouseY);
        }
        return true;
    }

    /**
     * Handles a mouse drag while the scrollbar is being dragged.
     * 处理拖动滚动条时的鼠标移动。
     */
    public static boolean onMouseDragged(Screen screen, double mouseX, double mouseY, int button) {
        if (!dragging || button != 0) {
            return false;
        }
        if (!isActiveFor(screen)) {
            dragging = false;
            return false;
        }
        scrollToMouse(mouseY);
        return true;
    }

    /**
     * Ends a scrollbar drag when the button is released.
     * 松开按键时结束滚动条拖动。
     */
    public static boolean onMouseReleased(Screen screen, double mouseX, double mouseY, int button) {
        if (!dragging || button != 0) {
            return false;
        }
        dragging = false;
        return isActiveFor(screen);
    }

    /**
     * Draws the scrollbar track and thumb in the container screen's foreground layer.
     * 在容器界面前景层绘制滚动条轨道和滑块。
     */
    public static void draw(AbstractContainerScreen<?> screen, GuiGraphics graphics) {
        if (screen != activeScreen || activeScreen == null) {
            return;
        }
        int x = scrollbarX;
        int y = scrollbarY;
        graphics.fill(x, y, x + TRACK_WIDTH, y + trackHeight, 0xFF373737);
        int thumbHeight = getThumbHeight();
        int thumbTop = getThumbTop(thumbHeight);
        drawThumb(graphics, x, thumbTop, thumbHeight);
    }

    private static boolean isActiveFor(Screen screen) {
        return activeScreen != null && screen == activeScreen
                && screen instanceof AbstractContainerScreen<?> container
                && container.getMenu().containerId == trackedContainerId
                && Minecraft.getInstance().screen == screen;
    }

    private static boolean isOverTrack(double mouseX, double mouseY) {
        if (activeScreen == null) {
            return false;
        }
        double absoluteX = activeScreen.getGuiLeft() + scrollbarX;
        double absoluteY = activeScreen.getGuiTop() + scrollbarY;
        return mouseX >= absoluteX && mouseX < absoluteX + TRACK_WIDTH
                && mouseY >= absoluteY && mouseY < absoluteY + trackHeight;
    }

    private static int getMaxStart() {
        return Math.max(0, ClientBackpackState.getTotalRows() - VISIBLE_ROWS);
    }

    private static int getThumbHeight() {
        int totalRows = Math.max(VISIBLE_ROWS, ClientBackpackState.getTotalRows());
        int height = (int) Math.round((double) trackHeight * VISIBLE_ROWS / totalRows);
        return Math.max(MIN_THUMB, Math.min(trackHeight, height));
    }

    private static int getThumbTop(int thumbHeight) {
        int maxStart = getMaxStart();
        if (maxStart <= 0) {
            return scrollbarY;
        }
        int clampedStart = Mth.clamp(windowStart, 0, maxStart);
        int travel = trackHeight - thumbHeight;
        return scrollbarY + travel * clampedStart / maxStart;
    }

    private static void scrollToMouse(double mouseY) {
        int maxStart = getMaxStart();
        if (maxStart <= 0 || activeScreen == null) {
            return;
        }
        int thumbHeight = getThumbHeight();
        int travel = Math.max(1, trackHeight - thumbHeight);
        double targetThumbTop = mouseY - grabOffset - (activeScreen.getGuiTop() + scrollbarY);
        double fraction = Mth.clamp(targetThumbTop / (double) travel, 0.0D, 1.0D);
        int requested = (int) Math.round(fraction * maxStart);
        if (requested != lastRequestedStart) {
            lastRequestedStart = requested;
            windowStart = requested;
            BackpackNetwork.requestWindowStart(requested);
        }
    }

    private static void drawThumb(GuiGraphics graphics, int x, int y, int height) {
        if (height <= 12) {
            graphics.blit(SCROLLBAR_SLIDER, x, y, 0.0F, 0.0F, 4, height, 4, 12);
            return;
        }
        graphics.blit(SCROLLBAR_SLIDER, x, y, 0.0F, 0.0F, 4, 3, 4, 12);
        for (int offset = 3; offset < height - 3; offset += 6) {
            int partHeight = Math.min(6, height - 3 - offset);
            graphics.blit(SCROLLBAR_SLIDER, x, y + offset, 0.0F, 3.0F, 4, partHeight, 4, 12);
        }
        graphics.blit(SCROLLBAR_SLIDER, x, y + height - 3, 0.0F, 9.0F, 4, 3, 4, 12);
    }
}
