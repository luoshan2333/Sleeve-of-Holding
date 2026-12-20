package com.sleeveofholding.registry;

import com.sleeveofholding.SleeveOfHoldingMod;
import com.sleeveofholding.item.CapacityModuleItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * Item registry for Sleeve of Holding.
 * 袖里乾坤的物品注册表。
 *
 * <p>The upgrade plugs are four leather bag tiers plus the added
 * {@code reinforced_leather} material. The bag tiers are independently craftable;
 * their bonuses live here and can be rebalanced without touching storage or UI code.</p>
 * <p>升级插件是四档皮包和新增的 {@code reinforced_leather} 材料。四档包独立合成；
 * 数值集中在这里，可以在不改动存储和界面代码的情况下调整。</p>
 */
public final class ModItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, SleeveOfHoldingMod.MODID);

    /** Added crafting material for the higher-tier bags. / 高阶皮包使用的新增合成材料。 */
    public static final RegistryObject<Item> REINFORCED_LEATHER = ITEMS.register("reinforced_leather",
            () -> new Item(new Item.Properties()));

    public static final RegistryObject<Item> SMALL_POUCH = ITEMS.register("small_pouch",
            () -> new CapacityModuleItem(new Item.Properties().stacksTo(1), 16_000));

    public static final RegistryObject<Item> TRAVELER_BAG = ITEMS.register("traveler_bag",
            () -> new CapacityModuleItem(new Item.Properties().stacksTo(1), 32_000));

    public static final RegistryObject<Item> EXPLORER_SATCHEL = ITEMS.register("explorer_satchel",
            () -> new CapacityModuleItem(new Item.Properties().stacksTo(1), 64_000));

    public static final RegistryObject<Item> EXPEDITION_BACKPACK = ITEMS.register("expedition_backpack",
            () -> new CapacityModuleItem(new Item.Properties().stacksTo(1), 128_000));

    private ModItems() {
    }
}
