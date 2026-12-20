package com.sleeveofholding;

import com.mojang.logging.LogUtils;
import com.sleeveofholding.capability.SleeveCapabilities;
import com.sleeveofholding.command.VolumeCommands;
import com.sleeveofholding.network.BackpackNetwork;
import com.sleeveofholding.registry.ModItems;
import com.sleeveofholding.registry.ModMenus;
import com.sleeveofholding.volume.VolumeOverrides;
import com.sleeveofholding.volume.VolumeRuleLoader;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

/**
 * Sleeve of Holding / 袖里乾坤.
 * 袖里乾坤 / Sleeve of Holding 模组主类。
 *
 * <p>Step 1 provides the project foundation: data-driven volume rules, a volume-limited
 * inventory model and administrative commands. Player and menu integration is added
 * in the following steps.</p>
 * <p>第 1 步提供工程基础：数据驱动的体积规则、仅受体积限制的背包模型与管理指令。玩家与菜单
 * 接入将在后续步骤中加入。</p>
 */
@Mod(SleeveOfHoldingMod.MODID)
public final class SleeveOfHoldingMod {
    public static final String MODID = "sleeveofholding";
    public static final Logger LOGGER = LogUtils.getLogger();

    public SleeveOfHoldingMod(FMLJavaModLoadingContext context) {
        IEventBus modEventBus = context.getModEventBus();
        modEventBus.addListener(this::commonSetup);
        modEventBus.addListener(this::addCreative);
        modEventBus.addListener(SleeveCapabilities::register);
        ModItems.ITEMS.register(modEventBus);
        ModMenus.MENUS.register(modEventBus);
        context.registerConfig(ModConfig.Type.COMMON, SleeveOfHoldingConfig.SPEC);

        // Network channel and game-bus listeners.
        // 网络通道与游戏总线监听器。
        BackpackNetwork.register();
        MinecraftForge.EVENT_BUS.addListener(VolumeRuleLoader::onAddReloadListener);
        MinecraftForge.EVENT_BUS.addListener(VolumeCommands::register);
    }

    /**
     * Adds the upgrade bags and reinforced leather to the vanilla Tools & Utilities tab.
     * 把升级包与加固皮革加入原版“工具与实用物品”标签页。
     */
    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(ModItems.REINFORCED_LEATHER);
            event.accept(ModItems.SMALL_POUCH);
            event.accept(ModItems.TRAVELER_BAG);
            event.accept(ModItems.EXPLORER_SATCHEL);
            event.accept(ModItems.EXPEDITION_BACKPACK);
        }
    }

    /**
     * Loads the persistent global override table after FML has prepared config paths.
     * 在 FML 准备好配置路径后加载持久化全局覆盖表。
     */
    private void commonSetup(final FMLCommonSetupEvent event) {
        VolumeOverrides.load();
        LOGGER.info("Sleeve of Holding: base capacity {} L, module slots {}",
                com.sleeveofholding.volume.VolumeUnits.formatLiters(SleeveOfHoldingConfig.baseCapacityMl()),
                SleeveOfHoldingConfig.moduleSlots());
    }
}
