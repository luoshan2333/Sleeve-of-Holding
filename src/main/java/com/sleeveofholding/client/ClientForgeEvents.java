package com.sleeveofholding.client;

import com.sleeveofholding.SleeveOfHoldingMod;
import com.sleeveofholding.menu.ContainerVolumeIntegration;
import com.sleeveofholding.network.BackpackNetwork;
import com.sleeveofholding.volume.VolumeManager;
import com.sleeveofholding.volume.VolumeResolution;
import com.sleeveofholding.volume.VolumeUnits;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.ContainerScreenEvent;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Client-only screen routing, creative viewport scrolling and cache cleanup.
 * 仅客户端使用的界面路由、创造模式视窗滚动与缓存清理。
 */
@Mod.EventBusSubscriber(modid = SleeveOfHoldingMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class ClientForgeEvents {
    private ClientForgeEvents() {
    }

    /**
     * Replaces the player's main-inventory slots in every ordinary container screen with
     * volume viewport slots. The custom E-screen, creative picker and the vanilla player
     * inventory screen are excluded so their specialized layouts keep working.
     * 把每个普通容器界面中玩家的主背包槽替换为体积视窗槽。自定义 E 键界面、创造模式选物品
     * 界面和原版玩家背包界面除外，以保留各自的专门布局。
     */
    @SubscribeEvent
    public static void onScreenInit(ScreenEvent.Init.Post event) {
        if (!(event.getScreen() instanceof AbstractContainerScreen<?> screen)) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.player.isSpectator()) {
            return;
        }
        if (screen instanceof BackpackScreen || screen instanceof CreativeModeInventoryScreen
                || screen instanceof InventoryScreen) {
            return;
        }
        ContainerVolumeIntegration.replacePlayerMainSlots(screen.getMenu(), minecraft.player);
        ContainerScrollbarOverlay.onScreenInit(screen);
    }

    /**
     * Draws the container-viewport scrollbar in the container screen's foreground layer,
     * above the slots/labels but below tooltips and the dragged stack.
     * 在容器界面的前景层绘制体积视窗滚动条；位于槽位/文字之上，提示框和拖动中的物品之下。
     */
    @SubscribeEvent
    public static void onContainerRenderForeground(ContainerScreenEvent.Render.Foreground event) {
        ContainerScrollbarOverlay.draw(event.getContainerScreen(), event.getGuiGraphics());
    }

    /**
     * Handles screen opening: the survival inventory is replaced by the custom backpack
     * screen; the creative inventory screen keeps its vanilla layout but gets the volume
     * viewport in the player inventory tab.
     * 处理界面打开：生存背包替换为自定义背包界面；创造模式物品栏保持原版布局，但玩家物品栏
     * 标签使用体积视窗。
     */
    @SubscribeEvent
    public static void onScreenOpening(ScreenEvent.Opening event) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null) {
            return;
        }
        if (event.getNewScreen() instanceof CreativeModeInventoryScreen) {
            // Make sure the client inventory menu already uses volume slots before the
            // creative screen's INVENTORY tab wraps them. Also initialize the listener's
            // "last slots" so the first broadcast does not echo stale values back.
            // 确保客户端物品栏菜单在创造模式 INVENTORY 标签包装槽位之前已使用体积槽；
            // 同时初始化监听器的“上次槽位”，避免首次广播把旧值回传给服务端。
            ContainerVolumeIntegration.ensureInventoryMenuViewport(player);
            player.inventoryMenu.broadcastChanges();
            return;
        }
        if (!(event.getNewScreen() instanceof InventoryScreen)) {
            return;
        }
        if (player.isCreative() || player.isSpectator()) {
            return;
        }
        event.setCanceled(true);
        BackpackNetwork.requestOpenBackpack();
    }

    /**
     * Replaces the creative destroy-item slot's vanilla per-slot clearing with a full clear
     * of the volume inventory. Without this, the per-slot empty packets only remove rows
     * inside the visible 27-slot viewport and leave later rows untouched.
     * 把创造模式“摧毁物品”槽的原版逐槽清空替换为清空整个体积背包。否则逐槽清空只会删除
     * 可见 27 槽视窗内的行，后面的行会残留。
     */
    @SubscribeEvent
    public static void onMouseButtonPressed(ScreenEvent.MouseButtonPressed.Pre event) {
        if (!(event.getScreen() instanceof CreativeModeInventoryScreen screen)) {
            return;
        }
        if (event.getButton() != 0 || !screen.isInventoryOpen() || !Screen.hasShiftDown()) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.gameMode == null) {
            return;
        }
        int x = screen.getGuiLeft() + 173;
        int y = screen.getGuiTop() + 112;
        double mouseX = event.getMouseX();
        double mouseY = event.getMouseY();
        if (mouseX < x || mouseX >= x + 16 || mouseY < y || mouseY >= y + 16) {
            return;
        }
        // Clear every non-volume slot the creative destroy slot normally clears.
        // 清空创造模式“摧毁物品”槽通常会清空的非体积槽位。
        for (int slot = 1; slot <= 45; slot++) {
            if (slot >= 9 && slot <= 35) {
                continue;
            }
            minecraft.gameMode.handleCreativeModeItemAdd(ItemStack.EMPTY, slot);
        }
        BackpackNetwork.requestClearBackpack();
        event.setCanceled(true);
    }

    /**
     * Handles mouse-wheel scrolling in the creative inventory tab's volume viewport.
     * 处理创造模式物品栏标签体积视窗的鼠标滚轮滚动。
     */
    @SubscribeEvent
    public static void onMouseScrolled(ScreenEvent.MouseScrolled.Pre event) {
        if (event.getScreen() instanceof CreativeModeInventoryScreen screen && screen.isInventoryOpen()) {
            CreativeVolumeViewport.scroll(event.getScrollDelta());
            event.setCanceled(true);
        }
    }

    /**
     * Polls the creative INVENTORY tab visibility so a newly shown tab requests a full
     * viewport sync from the server.
     * 轮询创造模式 INVENTORY 标签的可见性，在标签重新显示时向服务端请求完整视窗同步。
     */
    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            CreativeVolumeViewport.onTick();
            ContainerScrollbarOverlay.onTick();
        }
    }

    /**
     * Starts a container-viewport scrollbar drag and swallows the click so the container
     * screen does not treat it as a slot interaction.
     * 开始拖动容器视窗滚动条，并吞掉点击，避免容器界面把它当成槽位交互。
     */
    @SubscribeEvent
    public static void onContainerScrollbarPressed(ScreenEvent.MouseButtonPressed.Pre event) {
        if (ContainerScrollbarOverlay.onMousePressed(event.getScreen(), event.getMouseX(), event.getMouseY(),
                event.getButton())) {
            event.setCanceled(true);
        }
    }

    /**
     * Continues a container-viewport scrollbar drag.
     * 继续拖动容器视窗滚动条。
     */
    @SubscribeEvent
    public static void onContainerScrollbarDragged(ScreenEvent.MouseDragged.Pre event) {
        if (ContainerScrollbarOverlay.onMouseDragged(event.getScreen(), event.getMouseX(), event.getMouseY(),
                event.getMouseButton())) {
            event.setCanceled(true);
        }
    }

    /**
     * Ends a container-viewport scrollbar drag.
     * 结束拖动容器视窗滚动条。
     */
    @SubscribeEvent
    public static void onContainerScrollbarReleased(ScreenEvent.MouseButtonReleased.Pre event) {
        if (ContainerScrollbarOverlay.onMouseReleased(event.getScreen(), event.getMouseX(), event.getMouseY(),
                event.getButton())) {
            event.setCanceled(true);
        }
    }

    /**
     * Installs the client-side inventory menu viewport when joining a world.
     * 加入世界时安装客户端物品栏菜单的体积视窗。
     */
    @SubscribeEvent
    public static void onLoggingIn(ClientPlayerNetworkEvent.LoggingIn event) {
        LocalPlayer player = event.getPlayer();
        if (player != null) {
            ContainerVolumeIntegration.ensureInventoryMenuViewport(player);
            CreativeVolumeViewport.reset();
            ContainerScrollbarOverlay.reset();
        }
    }

    /**
     * Installs the client-side inventory menu viewport on the new player after respawn.
     * 重生后给新玩家安装客户端物品栏菜单的体积视窗。
     */
    @SubscribeEvent
    public static void onClone(ClientPlayerNetworkEvent.Clone event) {
        LocalPlayer player = event.getNewPlayer();
        if (player != null) {
            ContainerVolumeIntegration.ensureInventoryMenuViewport(player);
            CreativeVolumeViewport.reset();
            ContainerScrollbarOverlay.reset();
        }
    }

    /**
     * Adds the effective unit volume (and stack total) to item tooltips when advanced
     * tooltips are enabled with F3+H. The player check skips the null-player tooltip pass
     * used while the client builds its search trees at startup.
     * 在 F3+H 打开高级提示框时，把最终单件体积（以及本组总体积）加到物品提示框里。
     * 玩家判空用于跳过客户端启动时构建搜索树所用的空玩家提示框扫描。
     */
    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
        if (!event.getFlags().isAdvanced() || event.getEntity() == null) {
            return;
        }
        ItemStack stack = event.getItemStack();
        if (stack.isEmpty()) {
            return;
        }
        VolumeResolution resolution = VolumeManager.resolve(stack);
        event.getToolTip().add(Component.translatable("tooltip.sleeveofholding.volume",
                VolumeUnits.formatLiters(resolution.unitVolumeMl()),
                Component.translatable(resolution.source().translationKey())).withStyle(ChatFormatting.GRAY));
        if (stack.getCount() > 1) {
            event.getToolTip().add(Component.translatable("tooltip.sleeveofholding.stack_volume",
                    VolumeUnits.formatLiters(VolumeManager.getStackVolumeMl(stack))).withStyle(ChatFormatting.GRAY));
        }
    }

    /**
     * Clears client mirrors when leaving a world.
     * 离开世界时清空客户端镜像。
     */
    @SubscribeEvent
    public static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        ClientBackpackState.clear();
        CreativeVolumeViewport.reset();
        ContainerScrollbarOverlay.reset();
    }
}
