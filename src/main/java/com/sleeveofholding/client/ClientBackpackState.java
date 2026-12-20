package com.sleeveofholding.client;

import com.sleeveofholding.network.ClientboundBackpackStatePacket;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.item.ItemStack;

/**
 * Client-side mirror of the header data sent by the server.
 * 客户端保存的服务端头部数据镜像。
 *
 * <p>This is not authoritative gameplay state. It exists only so screens and HUDs
 * can display capacity, usage, row count and installed modules without reaching into
 * server-only objects. Item rows are synced separately by the menu layer.</p>
 * <p>这不是权威游戏状态，只供界面和 HUD 在不访问服务端对象的情况下显示容量、已用体积、
 * 条目数和已安装模块。物品条目由菜单层另行同步。</p>
 */
public final class ClientBackpackState {
    private static volatile long capacityMl;
    private static volatile long usedMl;
    private static volatile int totalRows;
    private static volatile int activeModuleSlots;
    private static volatile List<ItemStack> modules = List.of();

    private ClientBackpackState() {
    }

    /**
     * Applies a state packet from the server. Runs on the client thread.
     * 应用来自服务端的状态包，在客户端线程执行。
     */
    public static void apply(ClientboundBackpackStatePacket packet) {
        capacityMl = packet.capacityMl();
        usedMl = packet.usedMl();
        totalRows = packet.totalRows();
        activeModuleSlots = packet.activeModuleSlots();
        List<ItemStack> copied = new ArrayList<>(packet.modules().size());
        for (ItemStack stack : packet.modules()) {
            copied.add(stack.copy());
        }
        modules = List.copyOf(copied);
    }

    public static long getCapacityMl() {
        return capacityMl;
    }

    public static long getUsedMl() {
        return usedMl;
    }

    public static int getTotalRows() {
        return totalRows;
    }

    public static int getActiveModuleSlots() {
        return activeModuleSlots;
    }

    /**
     * Returns a copy of the active module stacks, empty slots included.
     * 返回启用模块槽的堆叠副本，包含空槽。
     */
    public static List<ItemStack> getModules() {
        List<ItemStack> copied = new ArrayList<>(modules.size());
        for (ItemStack stack : modules) {
            copied.add(stack.copy());
        }
        return copied;
    }

    /**
     * Clears the mirror when leaving a world or receiving no sync.
     * 离开世界或尚未收到同步时清空镜像。
     */
    public static void clear() {
        capacityMl = 0L;
        usedMl = 0L;
        totalRows = 0;
        activeModuleSlots = 0;
        modules = List.of();
    }
}
