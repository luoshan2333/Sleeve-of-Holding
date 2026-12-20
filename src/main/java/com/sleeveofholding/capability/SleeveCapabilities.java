package com.sleeveofholding.capability;

import java.util.Optional;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;

/**
 * Capability declarations and player lookups for Sleeve of Holding.
 * 袖里乾坤的能力声明与玩家查找辅助。
 */
public final class SleeveCapabilities {
    public static final Capability<PlayerBackpack> PLAYER_BACKPACK = CapabilityManager.get(new CapabilityToken<>() {
    });

    private SleeveCapabilities() {
    }

    /**
     * Registers the capability type with Forge.
     * 向 Forge 注册该能力类型。
     */
    public static void register(RegisterCapabilitiesEvent event) {
        event.register(PlayerBackpack.class);
    }

    /**
     * Returns the player's backpack capability, if it has been attached.
     * 返回玩家的背包能力（如果已经附加）。
     */
    public static Optional<PlayerBackpack> get(Player player) {
        return player.getCapability(PLAYER_BACKPACK).resolve();
    }
}
