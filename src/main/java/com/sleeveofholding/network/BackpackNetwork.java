package com.sleeveofholding.network;

import com.sleeveofholding.SleeveOfHoldingMod;
import com.sleeveofholding.capability.PlayerBackpack;
import com.sleeveofholding.capability.SleeveCapabilities;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

/**
 * Network channel and server-side synchronization helpers.
 * 网络通道与服务端同步辅助。
 */
public final class BackpackNetwork {
    private static final String PROTOCOL_VERSION = "3";
    private static final ResourceLocation CHANNEL_NAME =
            ResourceLocation.fromNamespaceAndPath(SleeveOfHoldingMod.MODID, "main");

    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            CHANNEL_NAME,
            () -> PROTOCOL_VERSION,
            PROTOCOL_VERSION::equals,
            PROTOCOL_VERSION::equals);

    private static boolean registered;
    private static final Map<UUID, HeaderSnapshot> LAST_SENT = new HashMap<>();

    private BackpackNetwork() {
    }

    /**
     * Small immutable header snapshot used to avoid sending unchanged state every tick.
     * 用于避免每 tick 发送未变化状态的小型不可变头部快照。
     */
    private record HeaderSnapshot(long capacityMl, long usedMl, int totalRows, int activeModuleSlots,
            List<ItemStack> modules) {
        boolean matches(HeaderSnapshot other) {
            if (other == null || capacityMl != other.capacityMl || usedMl != other.usedMl
                    || totalRows != other.totalRows || activeModuleSlots != other.activeModuleSlots
                    || modules.size() != other.modules.size()) {
                return false;
            }
            for (int index = 0; index < modules.size(); index++) {
                if (!ItemStack.matches(modules.get(index), other.modules.get(index))) {
                    return false;
                }
            }
            return true;
        }
    }

    /**
     * Registers the packet handlers. Safe to call more than once.
     * 注册数据包处理器，可以重复调用。
     */
    public static void register() {
        if (registered) {
            return;
        }
        registered = true;
        CHANNEL.registerMessage(0, ClientboundBackpackStatePacket.class,
                ClientboundBackpackStatePacket::encode,
                ClientboundBackpackStatePacket::decode,
                ClientboundBackpackStatePacket::handle);
        CHANNEL.registerMessage(1, ServerboundOpenBackpackPacket.class,
                ServerboundOpenBackpackPacket::encode,
                ServerboundOpenBackpackPacket::decode,
                ServerboundOpenBackpackPacket::handle);
        CHANNEL.registerMessage(2, ServerboundSetWindowPacket.class,
                ServerboundSetWindowPacket::encode,
                ServerboundSetWindowPacket::decode,
                ServerboundSetWindowPacket::handle);
        CHANNEL.registerMessage(3, ServerboundClearBackpackPacket.class,
                ServerboundClearBackpackPacket::encode,
                ServerboundClearBackpackPacket::decode,
                ServerboundClearBackpackPacket::handle);
        CHANNEL.registerMessage(4, ClientboundContainerWindowPacket.class,
                ClientboundContainerWindowPacket::encode,
                ClientboundContainerWindowPacket::decode,
                ClientboundContainerWindowPacket::handle);
    }

    /**
     * Client-side request to open the custom backpack screen.
     * 客户端请求打开自定义背包界面。
     */
    public static void requestOpenBackpack() {
        CHANNEL.sendToServer(new ServerboundOpenBackpackPacket());
    }

    /**
     * Client-side request to move the visible window while the custom menu is open.
     * 自定义菜单打开时，客户端请求移动可见窗口。
     */
    public static void requestWindowStart(int windowStart) {
        CHANNEL.sendToServer(new ServerboundSetWindowPacket(windowStart));
    }

    /**
     * Client-side request to clear the volume main inventory (creative destroy slot).
     * 客户端请求清空体积主背包（创造模式“摧毁物品”槽）。
     */
    public static void requestClearBackpack() {
        CHANNEL.sendToServer(new ServerboundClearBackpackPacket());
    }

    /**
     * Sends the confirmed window start for an ordinary container menu's volume viewport.
     * 发送普通容器菜单体积视窗确认后的首行起点。
     */
    public static void sendContainerWindow(ServerPlayer player, int containerId, int windowStart) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player),
                new ClientboundContainerWindowPacket(containerId, windowStart));
    }

    /**
     * Sends the current header data to one player's client.
     * 把当前头部数据发送给某个玩家的客户端。
     */
    public static void sync(ServerPlayer player) {
        HeaderSnapshot snapshot = snapshot(player);
        if (snapshot == null) {
            return;
        }
        send(player, snapshot);
    }

    /**
     * Sends header data only when capacity, usage, row count or modules changed.
     * 仅在容量、已用体积、条目数或模块发生变化时发送头部数据。
     */
    public static void syncIfChanged(ServerPlayer player) {
        HeaderSnapshot snapshot = snapshot(player);
        if (snapshot == null) {
            return;
        }
        if (snapshot.matches(LAST_SENT.get(player.getUUID()))) {
            return;
        }
        send(player, snapshot);
    }

    /**
     * Forgets cached state when a player logs out.
     * 玩家登出时清理缓存状态。
     */
    public static void forget(UUID playerId) {
        LAST_SENT.remove(playerId);
    }

    private static HeaderSnapshot snapshot(ServerPlayer player) {
        Optional<PlayerBackpack> optional = SleeveCapabilities.get(player);
        if (optional.isEmpty()) {
            return null;
        }
        PlayerBackpack backpack = optional.get();
        int active = backpack.getActiveModuleSlots();
        List<ItemStack> modules = new ArrayList<>(active);
        for (int slot = 0; slot < active; slot++) {
            modules.add(backpack.getModule(slot).copy());
        }
        return new HeaderSnapshot(backpack.getInventory().getCapacityMl(),
                backpack.getInventory().getUsedVolumeMl(),
                backpack.getInventory().size(),
                active,
                modules);
    }

    private static void send(ServerPlayer player, HeaderSnapshot snapshot) {
        LAST_SENT.put(player.getUUID(), snapshot);
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new ClientboundBackpackStatePacket(
                snapshot.capacityMl, snapshot.usedMl, snapshot.totalRows, snapshot.activeModuleSlots,
                snapshot.modules));
    }
}
