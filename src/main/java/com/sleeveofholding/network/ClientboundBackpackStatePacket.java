package com.sleeveofholding.network;

import com.sleeveofholding.client.ClientBackpackState;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

/**
 * Server-to-client header update for the player's volume backpack.
 * 服务端发往客户端的体积背包头部更新包。
 *
 * <p>Contains capacity, used volume, total row count and active module stacks. It
 * does not contain the full item list; visible rows are synchronized by the menu
 * layer when a screen is open.</p>
 * <p>包含容量、已用体积、总条目数和启用的模块堆叠，不含完整物品列表；界面打开时可见的
 * 条目由菜单层同步。</p>
 */
public record ClientboundBackpackStatePacket(long capacityMl, long usedMl, int totalRows,
        int activeModuleSlots, List<ItemStack> modules) {
    public ClientboundBackpackStatePacket {
        modules = List.copyOf(modules);
    }

    /**
     * Encodes this packet.
     * 编码该数据包。
     */
    public static void encode(ClientboundBackpackStatePacket packet, FriendlyByteBuf buffer) {
        buffer.writeLong(packet.capacityMl);
        buffer.writeLong(packet.usedMl);
        buffer.writeVarInt(packet.totalRows);
        buffer.writeVarInt(packet.activeModuleSlots);
        buffer.writeVarInt(packet.modules.size());
        for (ItemStack stack : packet.modules) {
            buffer.writeItem(stack);
        }
    }

    /**
     * Decodes this packet.
     * 解码该数据包。
     */
    public static ClientboundBackpackStatePacket decode(FriendlyByteBuf buffer) {
        long capacityMl = buffer.readLong();
        long usedMl = buffer.readLong();
        int totalRows = buffer.readVarInt();
        int activeModuleSlots = buffer.readVarInt();
        int moduleCount = buffer.readVarInt();
        // Guard against malformed packets causing an excessive allocation.
        // 防止畸形数据包造成过大的内存分配。
        if (moduleCount < 0 || moduleCount > 64) {
            throw new IllegalArgumentException("Invalid module count: " + moduleCount);
        }
        List<ItemStack> modules = new ArrayList<>(moduleCount);
        for (int index = 0; index < moduleCount; index++) {
            modules.add(buffer.readItem());
        }
        return new ClientboundBackpackStatePacket(capacityMl, usedMl, totalRows, activeModuleSlots, modules);
    }

    /**
     * Handles the packet on the client thread.
     * 在客户端线程处理该数据包。
     */
    public static void handle(ClientboundBackpackStatePacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> ClientBackpackState.apply(packet)));
        context.setPacketHandled(true);
    }
}
