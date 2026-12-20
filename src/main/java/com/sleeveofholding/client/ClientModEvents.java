package com.sleeveofholding.client;

import com.sleeveofholding.SleeveOfHoldingMod;
import com.sleeveofholding.registry.ModMenus;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

/**
 * Client mod-bus initialization.
 * 客户端模组总线初始化。
 */
@Mod.EventBusSubscriber(modid = SleeveOfHoldingMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientModEvents {
    private ClientModEvents() {
    }

    /**
     * Registers the custom backpack screen factory.
     * 注册自定义背包界面工厂。
     */
    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> MenuScreens.register(ModMenus.BACKPACK.get(), BackpackScreen::new));
    }
}
