package com.sleeveofholding.client;

import com.sleeveofholding.menu.BackpackMenu;
import com.sleeveofholding.network.BackpackNetwork;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;

/**
 * Client-side scroll state for the creative inventory tab's volume viewport.
 * 创造模式物品栏标签中“体积视窗”的客户端滚动状态。
 *
 * <p>The creative screen has no custom scrollbar; the mouse wheel changes the first visible
 * volume row. The server applies the request to the player's {@code inventoryMenu} and sends
 * back the full menu contents.</p>
 * <p>创造模式界面没有自定义滚动条，用鼠标滚轮改变体积视窗的首行。服务端把请求应用到玩家的
 * {@code inventoryMenu}，并回传完整菜单内容。</p>
 */
public final class CreativeVolumeViewport {
    private static int windowStart;
    private static boolean inventoryTabOpen;
    private static CreativeModeInventoryScreen lastScreen;

    private CreativeVolumeViewport() {
    }

    /**
     * Clears the scroll state when the client player changes.
     * 客户端玩家变化时清空滚动状态。
     */
    public static void reset() {
        windowStart = 0;
        inventoryTabOpen = false;
        lastScreen = null;
    }

    /**
     * Called once per client tick. Requests a full viewport sync whenever the creative
     * INVENTORY tab becomes visible, so updates ignored on other tabs cannot leave it stale.
     * 每个客户端 tick 调用一次。当创造模式 INVENTORY 标签变为可见时请求完整视窗同步，避免
     * 在其他标签页被忽略的更新导致数据过期。
     */
    public static void onTick() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.screen instanceof CreativeModeInventoryScreen screen) {
            boolean open = screen.isInventoryOpen();
            if (open && (!inventoryTabOpen || screen != lastScreen)) {
                request(windowStart);
            } else if (open && windowStart > maxStart()) {
                request(maxStart());
            }
            inventoryTabOpen = open;
            lastScreen = screen;
        } else {
            inventoryTabOpen = false;
            lastScreen = null;
        }
    }

    /**
     * Scrolls the creative viewport by wheel input.
     * 用滚轮输入滚动创造模式视窗。
     */
    public static void scroll(double scrollDelta) {
        if (scrollDelta == 0.0D) {
            return;
        }
        request(windowStart + (scrollDelta > 0.0D ? -1 : 1));
    }

    /**
     * Current first visible volume row.
     * 当前首个可见体积条目。
     */
    public static int getWindowStart() {
        return windowStart;
    }

    private static void request(int requestedStart) {
        int clamped = Math.max(0, Math.min(requestedStart, maxStart()));
        windowStart = clamped;
        BackpackNetwork.requestWindowStart(clamped);
    }

    private static int maxStart() {
        return Math.max(0, ClientBackpackState.getTotalRows() - BackpackMenu.VOLUME_ROWS);
    }
}
