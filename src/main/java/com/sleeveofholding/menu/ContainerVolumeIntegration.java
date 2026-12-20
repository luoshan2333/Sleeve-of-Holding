package com.sleeveofholding.menu;

import com.sleeveofholding.capability.PlayerBackpack;
import com.sleeveofholding.capability.SleeveCapabilities;
import com.sleeveofholding.network.BackpackNetwork;
import java.util.Optional;
import net.minecraft.core.NonNullList;
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * Replaces the player's 27 vanilla main-inventory slots with volume viewport slots,
 * without adding module wings. This is used for ordinary container menus and for the
 * player's own {@code inventoryMenu} (which backs the creative inventory tab).
 * 把玩家 27 个原版主背包槽替换为体积视窗槽，不增加模块翼。用于普通容器菜单以及玩家自己的
 * {@code inventoryMenu}（创造模式物品栏标签用它显示主背包）。
 *
 * <p>The replacement preserves menu slot indices, so vanilla and modded click handling
 * keeps addressing the same menu positions. It is applied on the server when a container
 * opens and on the client when the matching screen initializes. The player's hotbar,
 * armor, offhand, container slots and result slots are untouched.</p>
 * <p>替换会保留菜单槽位索引，因此原版和模组的点击处理继续指向相同的菜单位置。容器在服务端
 * 打开时执行一次，对应界面在客户端初始化时再执行一次。快捷栏、护甲、副手、容器槽和结果槽
 * 都不受影响。</p>
 */
public final class ContainerVolumeIntegration {
    private ContainerVolumeIntegration() {
    }

    /**
     * Replaces qualifying main-inventory slots in-place.
     * 原地替换符合条件的主背包槽。
     *
     * @param menu     the open menu
     *                 已打开的菜单
     * @param player   the player viewing the menu
     *                 正在查看菜单的玩家
     */
    public static void replacePlayerMainSlots(AbstractContainerMenu menu, Player player) {
        if (menu instanceof BackpackMenu) {
            return;
        }
        Optional<PlayerBackpack> optional = SleeveCapabilities.get(player);
        if (optional.isEmpty()) {
            return;
        }
        PlayerBackpack backpack = optional.get();
        NonNullList<ItemStack> clientWindow = NonNullList.withSize(BackpackMenu.VOLUME_ROWS, ItemStack.EMPTY);

        for (int menuIndex = 0; menuIndex < menu.slots.size(); menuIndex++) {
            Slot oldSlot = menu.slots.get(menuIndex);
            if (oldSlot instanceof VolumeWindowSlot || oldSlot.container != player.getInventory()) {
                continue;
            }
            int playerInventorySlot = oldSlot.getContainerSlot();
            if (playerInventorySlot < 9 || playerInventorySlot > 35) {
                continue;
            }

            VolumeWindowSlot replacement = new VolumeWindowSlot(player, backpack, clientWindow,
                    playerInventorySlot - 9, 0, oldSlot.x, oldSlot.y);
            replacement.index = menuIndex;
            menu.slots.set(menuIndex, replacement);
        }
    }

    /**
     * Ensures the player's own inventory menu shows the volume viewport. Called when the
     * player joins, respawns or changes dimension.
     * 确保玩家自己的物品栏菜单显示体积视窗。玩家加入、重生或切换维度时调用。
     */
    public static void ensureInventoryMenuViewport(Player player) {
        replacePlayerMainSlots(player.inventoryMenu, player);
    }

    /**
     * Whether a menu currently contains any volume viewport slot.
     * 菜单当前是否包含体积视窗槽。
     */
    public static boolean hasVolumeSlots(AbstractContainerMenu menu) {
        if (menu == null) {
            return false;
        }
        for (Slot slot : menu.slots) {
            if (slot instanceof VolumeWindowSlot) {
                return true;
            }
        }
        return false;
    }

    /**
     * Applies a new visible-row start to the volume viewport slots of the player's current
     * ordinary container menu. Slot updates are sent for every volume slot so the client's
     * window mirror refreshes, then the clamped start is confirmed with a small packet.
     * 给玩家当前普通容器菜单的体积视窗槽应用新的首行起点。每个体积槽都会发送槽位更新，
     * 让客户端的窗口镜像刷新，然后用一个小数据包确认限制后的起点。
     *
     * @return the clamped window start
     *         限制后的窗口起点
     */
    public static int applyContainerWindowStart(ServerPlayer player, int requestedStart) {
        AbstractContainerMenu menu = player.containerMenu;
        if (menu == null || !hasVolumeSlots(menu)) {
            return 0;
        }
        Optional<PlayerBackpack> optional = SleeveCapabilities.get(player);
        if (optional.isEmpty()) {
            return 0;
        }
        PlayerBackpack backpack = optional.get();
        int maxStart = Math.max(0, backpack.getInventory().size() - BackpackMenu.VOLUME_ROWS);
        int clamped = Math.max(0, Math.min(requestedStart, maxStart));
        for (Slot slot : menu.slots) {
            if (slot instanceof VolumeWindowSlot volumeSlot) {
                volumeSlot.setWindowStart(clamped);
            }
        }
        for (int menuIndex = 0; menuIndex < menu.slots.size(); menuIndex++) {
            Slot slot = menu.slots.get(menuIndex);
            if (slot instanceof VolumeWindowSlot) {
                player.connection.send(new ClientboundContainerSetSlotPacket(
                        menu.containerId, menu.incrementStateId(), menuIndex, slot.getItem().copy()));
            }
        }
        BackpackNetwork.sendContainerWindow(player, menu.containerId, clamped);
        return clamped;
    }

    /**
     * Applies a new visible-row start to the volume slots of the player's inventory menu and
     * force-sends the full menu to the client. Used by the creative inventory tab.
     * 给玩家物品栏菜单的体积槽应用新的首行起点，并把完整菜单强制同步到客户端。供创造模式
     * 物品栏标签使用。
     *
     * @return the clamped window start
     *         限制后的窗口起点
     */
    public static int applyInventoryMenuWindowStart(ServerPlayer player, int requestedStart) {
        Optional<PlayerBackpack> optional = SleeveCapabilities.get(player);
        if (optional.isEmpty()) {
            return 0;
        }
        ensureInventoryMenuViewport(player);
        PlayerBackpack backpack = optional.get();
        int maxStart = Math.max(0, backpack.getInventory().size() - BackpackMenu.VOLUME_ROWS);
        int clamped = Math.max(0, Math.min(requestedStart, maxStart));
        for (Slot slot : player.inventoryMenu.slots) {
            if (slot instanceof VolumeWindowSlot volumeSlot) {
                volumeSlot.setWindowStart(clamped);
            }
        }
        // Send only the volume slot updates. Sending the full menu content would overwrite
        // the creative client's carried item, which is client-authoritative in creative mode.
        // 只发送体积槽更新。发送完整菜单内容会覆盖创造模式客户端手上的物品，而创造模式中
        // 该物品由客户端主导。
        for (int menuIndex = 0; menuIndex < player.inventoryMenu.slots.size(); menuIndex++) {
            Slot slot = player.inventoryMenu.slots.get(menuIndex);
            if (slot instanceof VolumeWindowSlot) {
                player.connection.send(new ClientboundContainerSetSlotPacket(
                        player.inventoryMenu.containerId, player.inventoryMenu.incrementStateId(),
                        menuIndex, slot.getItem().copy()));
            }
        }
        return clamped;
    }
}
