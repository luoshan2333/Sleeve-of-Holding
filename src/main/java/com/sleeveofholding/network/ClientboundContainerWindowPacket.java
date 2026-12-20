package com.sleeveofholding.network;

import com.sleeveofholding.client.ContainerScrollbarOverlay;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

/**
 * Server-to-client confirmation of the visible window start for the volume viewport of an
 * ordinary container menu. The client uses it to position the container scrollbar thumb.
 * 服务端发往客户端，确认普通容器菜单体积视窗的首行起点。客户端用它定位容器滚动条滑块。
 */
public record ClientboundContainerWindowPacket(int containerId, int windowStart) {
    public static void encode(ClientboundContainerWindowPacket packet, FriendlyByteBuf buffer) {
        buffer.writeVarInt(packet.containerId);
        buffer.writeVarInt(packet.windowStart);
    }

    public static ClientboundContainerWindowPacket decode(FriendlyByteBuf buffer) {
        return new ClientboundContainerWindowPacket(buffer.readVarInt(), buffer.readVarInt());
    }

    public static void handle(ClientboundContainerWindowPacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> ContainerScrollbarOverlay.applyServerWindow(packet.containerId, packet.windowStart)));
        context.setPacketHandled(true);
    }
}
