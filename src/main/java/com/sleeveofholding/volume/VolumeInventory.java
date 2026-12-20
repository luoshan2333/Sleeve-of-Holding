package com.sleeveofholding.volume;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import net.minecraft.world.item.ItemStack;

/**
 * The volume-limited main inventory model. It intentionally has no fixed slot count:
 * rows are stack entries and the capacity is checked by volume.
 * 仅受体积限制的主背包模型。它刻意不设固定槽位数：每一行是一个堆叠条目，容量按体积检查。
 *
 * <p>Stack rules:</p>
 * <ul>
 *   <li>Maximum stack sizes and merge eligibility follow vanilla rules.</li>
 *   <li>Insertion first fills compatible existing partial stacks, then appends new rows.</li>
 *   <li>Extraction changes only the selected row. It never merges or shifts later rows while
 *       the row still contains items.</li>
 *   <li>When a row becomes empty it is removed immediately and later rows shift forward.</li>
 * </ul>
 * <p>堆叠规则：</p>
 * <ul>
 *   <li>最大堆叠数与合并条件遵循原版。</li>
 *   <li>放入时先填充已有的可合并未满堆叠，再在末尾追加新条目。</li>
 *   <li>取出时只修改选中的条目；只要该条目还有物品，就绝不自动合并或前移后面的条目。</li>
 *   <li>条目被取空时立即删除，后面的条目随即前移。</li>
 * </ul>
 *
 * <p>This class is not thread-safe. It is expected to be owned by one player on the
 * server thread; synchronization is added by the menu/network layer.</p>
 * <p>本类不是线程安全的。它预期由服务端线程上的单个玩家持有；同步由菜单/网络层负责。</p>
 */
public final class VolumeInventory {
    private final List<ItemStack> stacks = new ArrayList<>();
    private long capacityMl;

    public VolumeInventory(long capacityMl) {
        if (capacityMl < 0L) {
            throw new IllegalArgumentException("Capacity cannot be negative: " + capacityMl);
        }
        this.capacityMl = capacityMl;
    }

    /**
     * Current total capacity in milliliters.
     * 当前总容量，单位毫升。
     */
    public long getCapacityMl() {
        return capacityMl;
    }

    /**
     * Changes capacity without deleting or reordering existing items.
     * 修改容量，不删除或重排现有物品。
     *
     * <p>If the new capacity is below the used volume, the inventory becomes
     * temporarily over capacity. Callers must then reject new insertions until enough
     * items are removed.</p>
     * <p>如果新容量低于已用体积，背包会暂时超载。调用方此时应拒绝继续放入，直到取出足够
     * 物品为止。</p>
     */
    public void setCapacityMl(long capacityMl) {
        if (capacityMl < 0L) {
            throw new IllegalArgumentException("Capacity cannot be negative: " + capacityMl);
        }
        this.capacityMl = capacityMl;
    }

    /**
     * Total volume currently used by all rows.
     * 所有条目当前占用的总体积。
     */
    public long getUsedVolumeMl() {
        long used = 0L;
        for (ItemStack stack : stacks) {
            used += VolumeManager.getStackVolumeMl(stack);
        }
        return used;
    }

    /**
     * Remaining volume, never negative. A negative value means temporary over-capacity.
     * 剩余体积，最小为 0；结果为负表示暂时超载。
     */
    public long getRemainingVolumeMl() {
        return Math.max(0L, capacityMl - getUsedVolumeMl());
    }

    /**
     * Number of stack rows. This can grow beyond any UI page size.
     * 堆叠条目数量，可以超过任何界面单页显示数量。
     */
    public int size() {
        return stacks.size();
    }

    /**
     * Whether the inventory has no rows.
     * 是否没有任何条目。
     */
    public boolean isEmpty() {
        return stacks.isEmpty();
    }

    /**
     * Returns the live stack in a row. Do not structurally modify it directly; use the
     * methods on this class so capacity and compaction rules stay intact.
     * 返回某一行的实际堆叠。不要直接对它做结构性修改；请使用本类的方法，以保持容量和补位规则。
     */
    public ItemStack getStack(int index) {
        return stacks.get(index);
    }

    /**
     * Read-only list view of all rows, in display order.
     * 按显示顺序返回所有条目的只读列表视图。
     */
    public List<ItemStack> getStacks() {
        return Collections.unmodifiableList(stacks);
    }

    /**
     * Calculates how many items from the supplied stack would fit by volume alone.
     * 仅按体积计算给定堆叠中最多能放入多少物品。
     *
     * <p>This is used for simulation and command output; it does not consider stack
     * merging because merging never changes the result.</p>
     * <p>用于模拟和命令输出；不需要考虑堆叠合并，因为合并不会改变结果。</p>
     */
    public int getInsertableCount(ItemStack source) {
        if (source.isEmpty()) {
            return 0;
        }
        int unitVolumeMl = VolumeManager.getUnitVolumeMl(source);
        if (unitVolumeMl <= 0) {
            return 0;
        }
        long available = capacityMl - getUsedVolumeMl();
        if (available <= 0L) {
            return 0;
        }
        long maxByVolume = available / unitVolumeMl;
        return (int) Math.min(source.getCount(), Math.min(maxByVolume, Integer.MAX_VALUE));
    }

    /**
     * Inserts as many items as possible from a source stack.
     * 尽可能插入来源堆叠中的物品。
     *
     * <p>The source stack is never modified. The caller should shrink its own copy by
     * the returned count, or replace it with the remainder.</p>
     * <p>来源堆叠不会被修改。调用方应根据返回值减少自己的副本，或者用剩余数量替换它。</p>
     *
     * @param source   stack to insert from
     *                 要插入的来源堆叠
     * @param simulate true to calculate without changing this inventory
     *                 为 true 时只计算，不修改背包
     * @return number of items that were inserted (or would be inserted when simulating)
     *         实际插入的数量（模拟时表示将会插入的数量）
     */
    public int insert(ItemStack source, boolean simulate) {
        Objects.requireNonNull(source, "source");
        int allowed = getInsertableCount(source);
        if (allowed <= 0) {
            return 0;
        }
        if (simulate) {
            return allowed;
        }

        int remaining = allowed;

        // Vanilla-style merging first. It is allowed to fill an earlier partial row even if
        // the new items came from a later interaction; it never changes row ordering.
        // 先按原版方式合并。即使新物品来自较晚的交互，也允许填入较早的未满条目；这不会改变条目顺序。
        for (int index = 0; index < stacks.size() && remaining > 0; index++) {
            ItemStack existing = stacks.get(index);
            if (!canMerge(existing, source)) {
                continue;
            }
            int space = existing.getMaxStackSize() - existing.getCount();
            if (space <= 0) {
                continue;
            }
            int moved = Math.min(space, remaining);
            existing.grow(moved);
            remaining -= moved;
        }

        // New rows always go to the end of the list.
        // 新条目总是追加到列表末尾。
        while (remaining > 0) {
            int maxStackSize = Math.max(1, source.getMaxStackSize());
            int count = Math.min(maxStackSize, remaining);
            ItemStack added = source.copy();
            added.setCount(count);
            stacks.add(added);
            remaining -= count;
        }
        return allowed - remaining;
    }

    /**
     * Removes up to {@code amount} items from one row.
     * 从指定条目中取出最多 {@code amount} 个物品。
     *
     * <p>Partial extraction leaves the row in place. If the row becomes empty it is
     * removed immediately and all later rows shift forward by one.</p>
     * <p>部分取出会保留该条目。条目被取空时立即删除，后面的所有条目前移一位。</p>
     *
     * @param index    zero-based row index
     *                 从 0 开始的行索引
     * @param amount   requested item count
     *                 请求取出的数量
     * @param simulate true to calculate without changing this inventory
     *                 为 true 时只计算，不修改背包
     * @return a new stack containing the removed items, or an empty stack
     *         包含被取出物品的新堆叠；没有可取出物品时为空堆叠
     */
    public ItemStack extract(int index, int amount, boolean simulate) {
        if (index < 0 || index >= stacks.size()) {
            throw new IndexOutOfBoundsException("Row index " + index + " out of bounds for size " + stacks.size());
        }
        if (amount <= 0) {
            return ItemStack.EMPTY;
        }

        ItemStack existing = stacks.get(index);
        int taken = Math.min(amount, existing.getCount());
        if (taken <= 0) {
            return ItemStack.EMPTY;
        }

        ItemStack result = existing.copy();
        result.setCount(taken);
        if (!simulate) {
            if (taken >= existing.getCount()) {
                stacks.remove(index);
            } else {
                existing.setCount(existing.getCount() - taken);
            }
        }
        return result;
    }

    /**
     * Appends a non-empty stack while loading from disk, without capacity checks or merging.
     * Used by player-data deserialization so an over-capacity save is never partially lost.
     * 从磁盘加载时直接追加非空堆叠，不检查容量、不合并。用于玩家数据反序列化，确保超载存档
     * 不会被部分丢弃。
     */
    public void addLoadedStack(ItemStack stack) {
        if (!stack.isEmpty()) {
            stacks.add(stack.copy());
        }
    }

    /**
     * Replaces one row with a controlled stack. This is a low-level menu/lifecycle helper:
     * it does not validate capacity and must be called by code that already enforces it.
     * 用一个受控堆叠替换某一行。这是菜单/生命周期使用的底层辅助方法：它不校验容量，调用方
     * 必须已经完成容量检查。
     *
     * <p>An empty stack removes the row. Setting index {@code size()} appends. Empty rows are
     * never retained.</p>
     * <p>空堆叠会移除该行。传入 {@code size()} 表示追加。空行不会被保留。</p>
     */
    public void setStack(int index, ItemStack stack) {
        Objects.requireNonNull(stack, "stack");
        if (index < 0 || index > stacks.size()) {
            throw new IndexOutOfBoundsException("Row index " + index + " out of bounds for size " + stacks.size());
        }
        if (stack.isEmpty()) {
            if (index < stacks.size()) {
                stacks.remove(index);
            }
            removeEmptyRows();
            return;
        }
        ItemStack copy = stack.copy();
        if (index == stacks.size()) {
            stacks.add(copy);
        } else {
            stacks.set(index, copy);
        }
        removeEmptyRows();
    }

    /**
     * Removes every row. Capacity is unchanged.
     * 移除所有条目，容量不变。
     */
    public void clear() {
        stacks.clear();
    }

    /**
     * Removes empty rows while keeping the relative order of remaining rows.
     * 删除空条目，同时保持其余条目的相对顺序。
     */
    public void removeEmptyRows() {
        stacks.removeIf(ItemStack::isEmpty);
    }

    private static boolean canMerge(ItemStack existing, ItemStack incoming) {
        return !existing.isEmpty()
                && ItemStack.isSameItemSameTags(existing, incoming)
                && VolumeManager.getUnitVolumeMl(existing) == VolumeManager.getUnitVolumeMl(incoming)
                && existing.getCount() < existing.getMaxStackSize();
    }
}
