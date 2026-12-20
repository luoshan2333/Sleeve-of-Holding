package com.sleeveofholding.volume;

import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.FishingRodItem;
import net.minecraft.world.item.FlintAndSteelItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.item.ShearsItem;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.item.TridentItem;
import net.minecraftforge.common.Tags;

/**
 * Estimates a volume for items that have no explicit rule or override.
 * 为没有明确规则或覆盖的物品估算体积。
 *
 * <p>The goal is a predictable, vanilla-like safety net rather than perfect physics.
 * Pack authors can override any estimate with a data-pack rule or the global override
 * file.</p>
 * <p>目标是提供一个可预测、贴近原版的安全兜底，而不是精确物理。整合包作者可以用数据包
 * 规则或全局覆盖表修改任何估算结果。</p>
 */
public final class VolumeAutoEstimator {
    /** Blocks, including shulker boxes and modded backpack items represented as blocks. */
    /** 方块，包括潜影盒和以方块物品形式存在的模组背包。 */
    public static final int BLOCK_ML = 500;

    /** Armor, tools, weapons and similar equipment. */
    /** 盔甲、工具、武器等装备。 */
    public static final int EQUIPMENT_ML = 1000;

    /** Other unstackable items, which are usually unique or mechanical items. */
    /** 其他不可堆叠物品，通常是唯一物品或机械类物品。 */
    public static final int UNSTACKABLE_ML = 1000;

    /** Items with a maximum stack size of 16 or less, such as pearls or eggs. */
    /** 最大堆叠数不超过 16 的物品，例如末影珍珠或鸡蛋。 */
    public static final int SMALL_STACK_ML = 250;

    /** Everything else, normally the ordinary 64-stack items. */
    /** 其余物品，通常是普通的 64 堆叠物品。 */
    public static final int DEFAULT_STACK_ML = 10;

    private VolumeAutoEstimator() {
    }

    /**
     * Estimates the unit volume of a stack in milliliters.
     * 估算一个堆叠的单件毫升体积。
     *
     * <p>Order: block items, equipment, other stack-size-1 items, stack size up to 16,
     * then everything else. Volume never changes a stack's maximum size.</p>
     * <p>顺序：方块物品、装备、其他堆叠数为 1 的物品、堆叠数不超过 16 的物品、其余物品。
     * 体积永远不会改变堆叠上限。</p>
     */
    public static int estimateMl(ItemStack stack) {
        if (stack.isEmpty()) {
            return 0;
        }

        Item item = stack.getItem();

        // Block items first: a block is a block even if it can also be worn.
        // 先判断方块物品：能穿戴的方块仍然是方块。
        if (item instanceof BlockItem) {
            return BLOCK_ML;
        }

        // Forge tags cover many modded tools and armor pieces; the class checks are
        // a fallback for vanilla items whose tags are unavailable or incomplete.
        // Forge 标签覆盖很多模组工具和盔甲；类检查则为标签缺失或不完整的原版物品兜底。
        if (isEquipment(item, stack)) {
            return EQUIPMENT_ML;
        }

        int maxStackSize = stack.getMaxStackSize();
        if (maxStackSize <= 1) {
            return UNSTACKABLE_ML;
        }
        if (maxStackSize <= 16) {
            return SMALL_STACK_ML;
        }
        return DEFAULT_STACK_ML;
    }

    /**
     * Checks whether an item is equipment by tag or by known vanilla item classes.
     * 通过标签或已知的原版物品类判断是否为装备。
     */
    private static boolean isEquipment(Item item, ItemStack stack) {
        return stack.is(Tags.Items.TOOLS)
                || stack.is(Tags.Items.ARMORS)
                || item instanceof ArmorItem
                || item instanceof TieredItem
                || item instanceof ShieldItem
                || item instanceof ProjectileWeaponItem
                || item instanceof TridentItem
                || item instanceof ShearsItem
                || item instanceof FishingRodItem
                || item instanceof FlintAndSteelItem;
    }
}
