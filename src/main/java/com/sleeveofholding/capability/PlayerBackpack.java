package com.sleeveofholding.capability;

import com.sleeveofholding.SleeveOfHoldingConfig;
import com.sleeveofholding.item.CapacityModuleItem;
import com.sleeveofholding.volume.VolumeInventory;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;

/**
 * Per-player Sleeve of Holding data: the volume-limited main inventory and the
 * removable capacity modules.
 * 单个玩家的袖里乾坤数据：仅受体积限制的主背包与可拆卸的容量模块。
 *
 * <p>Only the volume inventory holds main-inventory items. The hotbar, armor,
 * offhand and crafting slots stay in the vanilla player inventory. Module items in
 * module slots do not count toward volume; loose modules carried in the main
 * inventory follow the normal item rules.</p>
 * <p>主背包物品只存放在体积背包里。快捷栏、护甲、副手和合成格仍留在原版玩家背包中。
 * 安装在模块槽里的模块不占体积；散放在主背包里的模块按普通物品规则计算。</p>
 *
 * <p>This class is not thread-safe and is expected to be accessed on the logical
 * server thread, except for read-only client UI mirrors.</p>
 * <p>本类不是线程安全的，预期在逻辑服务端线程访问；客户端界面镜像仅作只读用途。</p>
 */
public final class PlayerBackpack {
    /** Hard maximum number of module slots independent of configuration. */
    /** 与配置无关的模块槽硬上限。 */
    public static final int MAX_MODULE_SLOTS = 8;

    private static final int DATA_VERSION = 1;
    private static final String TAG_VERSION = "DataVersion";
    private static final String TAG_ITEMS = "Items";
    private static final String TAG_MODULES = "Modules";
    private static final String TAG_SLOT = "Slot";

    private final VolumeInventory inventory;
    private final NonNullList<ItemStack> modules = NonNullList.withSize(MAX_MODULE_SLOTS, ItemStack.EMPTY);

    public PlayerBackpack() {
        this.inventory = new VolumeInventory(0L);
        refreshCapacity();
    }

    /**
     * The volume-limited main inventory.
     * 仅受体积限制的主背包。
     */
    public VolumeInventory getInventory() {
        return inventory;
    }

    /**
     * Number of module slots currently enabled by config, clamped to 0..8.
     * 当前配置启用的模块槽数量，限制在 0..8。
     */
    public int getActiveModuleSlots() {
        return Math.max(0, Math.min(MAX_MODULE_SLOTS, SleeveOfHoldingConfig.moduleSlots()));
    }

    /**
     * Returns the module stack in a physical slot (empty for unused slots).
     * 返回某个物理槽的模块堆叠；未使用槽返回空堆叠。
     */
    public ItemStack getModule(int slot) {
        if (slot < 0 || slot >= MAX_MODULE_SLOTS) {
            return ItemStack.EMPTY;
        }
        return modules.get(slot);
    }

    /**
     * Whether an item stack is a capacity module.
     * 判断一个物品堆叠是否为容量模块。
     */
    public static boolean isModuleItem(ItemStack stack) {
        return !stack.isEmpty() && stack.getItem() instanceof CapacityModuleItem;
    }

    /**
     * Capacity bonus of one module stack, or zero for a non-module.
     * 单个模块堆叠的容量加成；非模块返回 0。
     */
    public static int getModuleBonusMl(ItemStack stack) {
        return stack.getItem() instanceof CapacityModuleItem module ? module.getCapacityBonusMl() : 0;
    }

    /**
     * Sum of bonuses from active module slots.
     * 当前启用模块槽的加成总和。
     */
    public int getModuleBonusMl() {
        int bonus = 0;
        int active = getActiveModuleSlots();
        for (int slot = 0; slot < active; slot++) {
            bonus += getModuleBonusMl(modules.get(slot));
        }
        return bonus;
    }

    /**
     * Total capacity: base config capacity plus installed module bonuses.
     * 总容量：配置基础容量加已安装模块加成。
     */
    public long computeCapacityMl() {
        return SleeveOfHoldingConfig.baseCapacityMl() + (long) getModuleBonusMl();
    }

    /**
     * Recalculates and applies the capacity after config or module changes.
     * 在配置或模块变化后重新计算并应用容量。
     */
    public void refreshCapacity() {
        inventory.setCapacityMl(computeCapacityMl());
    }

    /**
     * Whether a stack may be placed into an active module slot in principle.
     * Count and module type are validated; capacity is checked separately.
     * 判断堆叠原则上能否放入一个启用中的模块槽。这里检查数量和模块类型；容量另行检查。
     */
    public boolean canPlaceModule(int slot, ItemStack stack) {
        if (slot < 0 || slot >= getActiveModuleSlots()) {
            return false;
        }
        return stack.isEmpty() || (isModuleItem(stack) && stack.getCount() == 1);
    }

    /**
     * Whether the current module at {@code slot} may be removed without dropping
     * capacity below the volume already in use.
     * 判断移除当前模块后容量是否仍不低于已用体积。
     */
    public boolean canRemoveModule(int slot) {
        if (slot < 0 || slot >= getActiveModuleSlots() || modules.get(slot).isEmpty()) {
            return true;
        }
        return inventory.getUsedVolumeMl() <= computeCapacityWithReplacement(slot, ItemStack.EMPTY);
    }

    /**
     * Whether the module slot can be replaced by {@code replacement} without
     * dropping capacity below the volume already in use.
     * 判断把该模块槽替换为给定堆叠后，容量是否仍不低于已用体积。
     */
    public boolean canSetModule(int slot, ItemStack replacement) {
        if (slot < 0 || slot >= getActiveModuleSlots()) {
            return false;
        }
        if (!replacement.isEmpty() && !isModuleItem(replacement)) {
            return false;
        }
        if (replacement.getCount() > 1) {
            return false;
        }
        return inventory.getUsedVolumeMl() <= computeCapacityWithReplacement(slot, replacement);
    }

    /**
     * Sets a module slot after validating slot range, item type and capacity safety.
     * 校验槽位范围、物品类型和容量安全后设置模块槽。
     *
     * @return true when the module slot changed
     *         模块槽发生变化时返回 true
     */
    public boolean setModule(int slot, ItemStack stack) {
        if (!canSetModule(slot, stack)) {
            return false;
        }
        ItemStack stored = stack.isEmpty() ? ItemStack.EMPTY : stack.copy();
        if (stored.getCount() > 1) {
            stored.setCount(1);
        }
        modules.set(slot, stored);
        refreshCapacity();
        return true;
    }

    /**
     * Removes and returns the module in a slot, honoring the capacity safety check.
     * 在满足容量安全检查的前提下移除并返回某个槽的模块。
     */
    public ItemStack removeModule(int slot) {
        if (slot < 0 || slot >= getActiveModuleSlots()) {
            return ItemStack.EMPTY;
        }
        if (!canRemoveModule(slot)) {
            return ItemStack.EMPTY;
        }
        ItemStack removed = modules.get(slot).copy();
        modules.set(slot, ItemStack.EMPTY);
        refreshCapacity();
        return removed;
    }

    /**
     * Removes and returns any modules sitting in slots disabled by the current config.
     * Called when a player joins so lowering {@code moduleSlots} never hides items.
     * 移除并返回超出当前配置启用范围的模块。玩家登录时调用，避免降低 moduleSlots 后物品
     * 被隐藏。
     */
    public List<ItemStack> takeInactiveModules() {
        List<ItemStack> removed = new ArrayList<>();
        int active = getActiveModuleSlots();
        for (int slot = active; slot < MAX_MODULE_SLOTS; slot++) {
            ItemStack stack = modules.get(slot);
            if (!stack.isEmpty()) {
                removed.add(stack.copy());
                modules.set(slot, ItemStack.EMPTY);
            }
        }
        if (!removed.isEmpty()) {
            refreshCapacity();
        }
        return removed;
    }

    /**
     * Clears all backpack contents and modules without touching player config.
     * 清空背包内容和模块，不修改配置。
     */
    public void clear() {
        inventory.clear();
        for (int slot = 0; slot < MAX_MODULE_SLOTS; slot++) {
            modules.set(slot, ItemStack.EMPTY);
        }
        refreshCapacity();
    }

    /**
     * Returns every non-empty module stack for dropping on death.
     * 返回所有非空模块堆叠，用于死亡掉落。
     */
    public List<ItemStack> snapshotModules() {
        List<ItemStack> result = new ArrayList<>();
        for (int slot = 0; slot < MAX_MODULE_SLOTS; slot++) {
            if (!modules.get(slot).isEmpty()) {
                result.add(modules.get(slot).copy());
            }
        }
        return result;
    }

    /**
     * Returns every non-empty main-inventory stack for dropping on death.
     * 返回所有非空主背包堆叠，用于死亡掉落。
     */
    public List<ItemStack> snapshotInventoryStacks() {
        List<ItemStack> result = new ArrayList<>();
        for (ItemStack stack : inventory.getStacks()) {
            if (!stack.isEmpty()) {
                result.add(stack.copy());
            }
        }
        return result;
    }

    /**
     * Serializes this player's data to NBT.
     * 将玩家数据序列化为 NBT。
     */
    public CompoundTag save() {
        CompoundTag root = new CompoundTag();
        root.putInt(TAG_VERSION, DATA_VERSION);

        ListTag itemList = new ListTag();
        List<ItemStack> stacks = inventory.getStacks();
        for (int index = 0; index < stacks.size(); index++) {
            ItemStack stack = stacks.get(index);
            if (stack.isEmpty()) {
                continue;
            }
            CompoundTag entry = new CompoundTag();
            entry.putByte(TAG_SLOT, (byte) index);
            stack.save(entry);
            itemList.add(entry);
        }
        root.put(TAG_ITEMS, itemList);

        ListTag moduleList = new ListTag();
        for (int slot = 0; slot < MAX_MODULE_SLOTS; slot++) {
            ItemStack stack = modules.get(slot);
            if (stack.isEmpty()) {
                continue;
            }
            CompoundTag entry = new CompoundTag();
            entry.putByte(TAG_SLOT, (byte) slot);
            stack.save(entry);
            moduleList.add(entry);
        }
        root.put(TAG_MODULES, moduleList);
        return root;
    }

    /**
     * Deserializes this player's data from NBT. Existing data is cleared first.
     * 从 NBT 反序列化玩家数据，先清空现有数据。
     */
    public void load(CompoundTag root) {
        inventory.clear();
        for (int slot = 0; slot < MAX_MODULE_SLOTS; slot++) {
            modules.set(slot, ItemStack.EMPTY);
        }

        ListTag moduleList = root.getList(TAG_MODULES, Tag.TAG_COMPOUND);
        for (int index = 0; index < moduleList.size(); index++) {
            CompoundTag entry = moduleList.getCompound(index);
            int slot = entry.getByte(TAG_SLOT) & 0xFF;
            if (slot >= MAX_MODULE_SLOTS) {
                continue;
            }
            ItemStack stack = ItemStack.of(entry);
            if (!stack.isEmpty()) {
                modules.set(slot, stack);
            }
        }
        refreshCapacity();

        // Items are stored in display order. Sort by saved slot defensively so a
        // hand-edited or future save never reorders rows unexpectedly.
        // 物品按显示顺序保存。按保存的槽位号防御性排序，避免手改存档或未来格式导致条目
        // 顺序意外变化。
        List<SavedItem> savedItems = new ArrayList<>();
        ListTag itemList = root.getList(TAG_ITEMS, Tag.TAG_COMPOUND);
        for (int index = 0; index < itemList.size(); index++) {
            CompoundTag entry = itemList.getCompound(index);
            int slot = entry.getByte(TAG_SLOT) & 0xFF;
            ItemStack stack = ItemStack.of(entry);
            if (!stack.isEmpty()) {
                savedItems.add(new SavedItem(slot, index, stack));
            }
        }
        savedItems.sort(Comparator.comparingInt(SavedItem::slot).thenComparingInt(SavedItem::originalOrder));
        for (SavedItem saved : savedItems) {
            inventory.addLoadedStack(saved.stack());
        }
    }

    /**
     * Copies another player's backpack data into this one.
     * 把另一个玩家的背包数据复制到当前实例。
     */
    public void copyFrom(PlayerBackpack other) {
        load(other.save());
    }

    /**
     * Computes capacity if a given module slot held {@code replacement}. Other slots
     * are counted only when they are inside the active config range.
     * 计算某个模块槽替换为给定堆叠时的容量。其他槽只在配置启用范围内才计入。
     */
    private long computeCapacityWithReplacement(int slot, ItemStack replacement) {
        long capacity = SleeveOfHoldingConfig.baseCapacityMl();
        int active = getActiveModuleSlots();
        for (int index = 0; index < active; index++) {
            ItemStack stack = index == slot ? replacement : modules.get(index);
            capacity += getModuleBonusMl(stack);
        }
        return capacity;
    }

    private record SavedItem(int slot, int originalOrder, ItemStack stack) {
    }
}
