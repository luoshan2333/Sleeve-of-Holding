package com.sleeveofholding.network;

import com.sleeveofholding.menu.BackpackMenu;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

/**
 * Client request to open the player's custom backpack menu.
 * 客户端请求打开玩家自定义背包菜单。
 *
 * <p>The actual screen opening is performed server-side through Forge's screen
 * networking, so menu ids and the server-side menu remain in sync.</p>
 * <p>真正打开界面由服务端通过 Forge 的界联网完成，从而保证菜单 id 与服务端菜单同步。</p>
 */
public record ServerboundOpenBackpackPacket() {
    public static void encode(ServerboundOpenBackpackPacket packet, FriendlyByteBuf buffer) {
    }

    public static ServerboundOpenBackpackPacket decode(FriendlyByteBuf buffer) {
        return new ServerboundOpenBackpackPacket();
    }

    public static void handle(ServerboundOpenBackpackPacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        ServerPlayer sender = context.getSender();
        if (sender == null) {
            context.setPacketHandled(true);
            return;
        }
        context.enqueueWork(() -> {
            if (sender.isAlive() && !sender.isSpectator()) {
                BackpackMenu.openFor(sender);
            }
        });
        context.setPacketHandled(true);
    }
}
