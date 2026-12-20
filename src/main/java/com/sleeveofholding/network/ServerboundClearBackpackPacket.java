package com.sleeveofholding.network;

import com.sleeveofholding.capability.SleeveCapabilities;
import com.sleeveofholding.menu.ContainerVolumeIntegration;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

/**
 * Client request to clear the player's volume main inventory. Sent by the creative
 * inventory's destroy-item slot, which otherwise only knows how to send per-slot empty
 * updates and would not clear rows beyond the 27-slot viewport correctly.
 * 客户端请求清空玩家的体积主背包。由创造模式物品栏的“摧毁物品”槽发送；原版只会逐槽发送
 * 清空，无法正确清空 27 槽视窗之外的行。
 */
public record ServerboundClearBackpackPacket() {
    public static void encode(ServerboundClearBackpackPacket packet, FriendlyByteBuf buffer) {
    }

    public static ServerboundClearBackpackPacket decode(FriendlyByteBuf buffer) {
        return new ServerboundClearBackpackPacket();
    }

    public static void handle(ServerboundClearBackpackPacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        ServerPlayer sender = context.getSender();
        if (sender == null) {
            context.setPacketHandled(true);
            return;
        }
        context.enqueueWork(() -> {
            if (!sender.isCreative()) {
                return;
            }
            SleeveCapabilities.get(sender).ifPresent(backpack -> {
                backpack.getInventory().clear();
                ContainerVolumeIntegration.applyInventoryMenuWindowStart(sender, 0);
                BackpackNetwork.sync(sender);
            });
        });
        context.setPacketHandled(true);
    }
}
