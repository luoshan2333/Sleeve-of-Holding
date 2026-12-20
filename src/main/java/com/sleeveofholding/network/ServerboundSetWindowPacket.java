package com.sleeveofholding.network;

import com.sleeveofholding.menu.BackpackMenu;
import com.sleeveofholding.menu.ContainerVolumeIntegration;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

/**
 * Client request to move the visible row window of the custom backpack menu or of the
 * creative inventory tab's volume viewport.
 * 客户端请求移动自定义背包菜单或创造模式物品栏标签体积视窗的可见行窗口。
 *
 * <p>The server validates the sender's current menu and clamps the first-row index to the
 * player's current row count. For creative mode it applies the request to the player's
 * {@code inventoryMenu} and sends the full menu contents back.</p>
 * <p>服务端会检查发送者当前的菜单，并把首行索引限制在当前条目数范围内。创造模式下把请求
 * 应用到玩家的 {@code inventoryMenu}，并回传完整菜单内容。</p>
 */
public record ServerboundSetWindowPacket(int windowStart) {
    public static void encode(ServerboundSetWindowPacket packet, FriendlyByteBuf buffer) {
        buffer.writeVarInt(packet.windowStart);
    }

    public static ServerboundSetWindowPacket decode(FriendlyByteBuf buffer) {
        return new ServerboundSetWindowPacket(buffer.readVarInt());
    }

    public static void handle(ServerboundSetWindowPacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        ServerPlayer sender = context.getSender();
        if (sender == null) {
            context.setPacketHandled(true);
            return;
        }
        context.enqueueWork(() -> {
            if (sender.containerMenu instanceof BackpackMenu menu) {
                menu.applyWindowStart(packet.windowStart);
            } else if (sender.isCreative() && sender.containerMenu == sender.inventoryMenu) {
                ContainerVolumeIntegration.applyInventoryMenuWindowStart(sender, packet.windowStart);
            } else if (ContainerVolumeIntegration.hasVolumeSlots(sender.containerMenu)) {
                ContainerVolumeIntegration.applyContainerWindowStart(sender, packet.windowStart);
            }
        });
        context.setPacketHandled(true);
    }
}
