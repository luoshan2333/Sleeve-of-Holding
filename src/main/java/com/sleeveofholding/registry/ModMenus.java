package com.sleeveofholding.registry;

import com.sleeveofholding.SleeveOfHoldingMod;
import com.sleeveofholding.menu.BackpackMenu;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

/**
 * Menu type registry for Sleeve of Holding.
 * 袖里乾坤的菜单类型注册表。
 */
public final class ModMenus {
    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(Registries.MENU, SleeveOfHoldingMod.MODID);

    public static final RegistryObject<MenuType<BackpackMenu>> BACKPACK = MENUS.register("backpack",
            () -> IForgeMenuType.<BackpackMenu>create((windowId, inventory, data) ->
                    new BackpackMenu(windowId, inventory, inventory.player)));

    private ModMenus() {
    }
}
