package com.sleeveofholding.menu;

import com.sleeveofholding.capability.PlayerBackpack;
import com.sleeveofholding.volume.VolumeInventory;
import com.sleeveofholding.volume.VolumeManager;
import java.util.List;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * A real menu slot that maps one visible row of the player's volume inventory.
 * 映射体积背包可见条目的真实菜单槽位。
 *
 * <p>Rows are compacted by {@link VolumeInventory}; a slot always refers to the entry at
 * {@code windowStart + rowIndex} at the moment it is read. The server checks volume
 * capacity before placing a full stack. The client keeps a local mirror of the visible
 * window so vanilla click prediction works; the server remains authoritative.</p>
 * <p>条目由 {@link VolumeInventory} 压缩维护；槽位在每次读取时都指向当时的
 * {@code windowStart + rowIndex}。服务端在放入整组物品前检查体积容量。客户端保存可见
 * 窗口的本地镜像，以便原版的点击预测正常工作；服务端仍然是权威。</p>
 */
public final class VolumeWindowSlot extends Slot {
    private final Player player;
    private final PlayerBackpack backpack;
    private final int rowIndex;
    private final List<ItemStack> clientWindow;
    private int windowStart;

    /**
     * @param clientWindow fixed 27-row client display list; ignored on the server
     *                     客户端固定 27 行显示列表；服务端忽略
     */
    public VolumeWindowSlot(Player player, PlayerBackpack backpack, List<ItemStack> clientWindow,
            int rowIndex, int windowStart, int x, int y) {
        super(player.getInventory(), rowIndex, x, y);
        this.player = player;
        this.backpack = backpack;
        this.clientWindow = clientWindow;
        this.rowIndex = rowIndex;
        this.windowStart = Math.max(0, windowStart);
    }

    /**
     * Updates the first row displayed by this slot. Used later by the scrollbar.
     * 更新该槽位对应的首个条目，后续供滚动条使用。
     */
    public void setWindowStart(int windowStart) {
        this.windowStart = Math.max(0, windowStart);
    }

    @Override
    public ItemStack getItem() {
        if (player.level().isClientSide) {
            return clientWindow.get(rowIndex);
        }
        VolumeInventory inventory = backpack.getInventory();
        int index = windowStart + rowIndex;
        return index >= 0 && index < inventory.size() ? inventory.getStack(index) : ItemStack.EMPTY;
    }

    @Override
    public boolean hasItem() {
        return !getItem().isEmpty();
    }

    @Override
    public void set(ItemStack stack) {
        if (player.level().isClientSide) {
            // Client rows are a fixed mirror of the currently visible server window.
            // 客户端行是当前可见服务端窗口的固定镜像。
            clientWindow.set(rowIndex, stack.isEmpty() ? ItemStack.EMPTY : stack.copy());
            return;
        }

        VolumeInventory inventory = backpack.getInventory();
        int index = windowStart + rowIndex;
        if (stack.isEmpty()) {
            if (index < inventory.size()) {
                inventory.extract(index, inventory.getStack(index).getCount(), false);
            }
            return;
        }

        long newVolume = VolumeManager.getStackVolumeMl(stack);
        long currentUsed = inventory.getUsedVolumeMl();
        long capacity = inventory.getCapacityMl();
        if (index < inventory.size()) {
            long oldVolume = VolumeManager.getStackVolumeMl(inventory.getStack(index));
            if (currentUsed - oldVolume + newVolume > capacity) {
                return;
            }
            inventory.setStack(index, stack);
            return;
        }

        // Empty visible rows past the list end all act as an append/merge target. Insertion
        // follows the volume rules (fill partial stacks, then append new rows); it must not
        // be a direct write to a row index past the list end, which would drop the items.
        // 列表末尾之后的空可见行都作为追加/合并目标。插入遵循体积规则（先填未满堆叠，再追加新行），
        // 不能直接写入超出列表末尾的行索引，否则会吞掉物品。
        if (currentUsed + newVolume > capacity) {
            return;
        }
        inventory.insert(stack, false);
    }

    @Override
    public ItemStack remove(int amount) {
        if (amount <= 0) {
            return ItemStack.EMPTY;
        }
        if (player.level().isClientSide) {
            ItemStack existing = clientWindow.get(rowIndex);
            if (existing.isEmpty()) {
                return ItemStack.EMPTY;
            }
            int taken = Math.min(amount, existing.getCount());
            ItemStack result = existing.copy();
            result.setCount(taken);
            if (taken >= existing.getCount()) {
                clientWindow.set(rowIndex, ItemStack.EMPTY);
            } else {
                existing.setCount(existing.getCount() - taken);
            }
            return result;
        }
        return backpack.getInventory().extract(windowStart + rowIndex, amount, false);
    }

    @Override
    public boolean mayPlace(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        if (player.level().isClientSide) {
            return true;
        }
        return backpack.getInventory().getInsertableCount(stack) >= stack.getCount();
    }

    @Override
    public boolean mayPickup(Player player) {
        return true;
    }

    @Override
    public int getMaxStackSize() {
        return 64;
    }

    @Override
    public boolean isSameInventory(Slot other) {
        return other instanceof VolumeWindowSlot slot
                && slot.backpack == this.backpack
                && slot.player == this.player;
    }

    /**
     * Container-local index must not collide with hotbar indices 0–8, because the slot
     * reports the player inventory as its backing container for legacy APIs.
     * 这个槽位为了兼容旧 API 把玩家背包报告为底层容器，因此容器内索引不能和快捷栏
     * 0–8 冲突。
     */
    @Override
    public int getContainerSlot() {
        return 1000 + windowStart + rowIndex;
    }

    @Override
    public void setChanged() {
        player.getInventory().setChanged();
    }
}
