package com.sleeveofholding;

import com.mojang.logging.LogUtils;
import com.sleeveofholding.volume.VolumeUnits;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.config.ModConfigEvent;
import org.slf4j.Logger;

/**
 * Common configuration values shared by the logical client and server.
 * 逻辑客户端与服务端共用的通用配置。
 *
 * <p>Player-specific capacity and module contents are stored separately in player data.
 * Volume rules and global item-ID overrides live in data packs and the override file,
 * respectively.</p>
 * <p>玩家个人的容量与模块内容单独保存在玩家数据中。体积规则与全局物品 ID 覆盖分别存放在
 * 数据包和覆盖文件中。</p>
 */
@Mod.EventBusSubscriber(modid = SleeveOfHoldingMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class SleeveOfHoldingConfig {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();

    private static final ForgeConfigSpec.DoubleValue BASE_CAPACITY_LITERS = BUILDER
            .comment("Base main-inventory capacity in liters.",
                    "主背包基础容量，单位升。")
            .defineInRange("baseCapacityLiters", 128.0D, 0.001D, 1_000_000.0D);

    private static final ForgeConfigSpec.IntValue MODULE_SLOTS = BUILDER
            .comment("Number of capacity-module slots (0-8). The default is 2.",
                    "容量模块槽数量（0-8），默认 2 个。")
            .defineInRange("moduleSlots", 2, 0, 8);

    static final ForgeConfigSpec SPEC = BUILDER.build();

    private static long baseCapacityMl = 128_000L;
    private static int moduleSlots = 2;

    private SleeveOfHoldingConfig() {
    }

    /**
     * Main-inventory base capacity in milliliters after the latest config load.
     * 最近一次配置加载后的主背包基础容量，单位毫升。
     */
    public static long baseCapacityMl() {
        return baseCapacityMl;
    }

    /**
     * Configured number of module slots after the latest config load.
     * 最近一次配置加载后的模块槽数量。
     */
    public static int moduleSlots() {
        return moduleSlots;
    }

    @SubscribeEvent
    static void onLoad(final ModConfigEvent event) {
        if (event.getConfig().getSpec() != SPEC) {
            return;
        }
        try {
            baseCapacityMl = VolumeUnits.litersToMilliliters(BASE_CAPACITY_LITERS.get());
            moduleSlots = MODULE_SLOTS.get();
        } catch (RuntimeException exception) {
            LOGGER.error("Invalid Sleeve of Holding config values; keeping previous values", exception);
        }
    }
}
