package com.sleeveofholding.menu;

import com.sleeveofholding.capability.PlayerBackpack;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * Dedicated slot for a removable capacity module.
 * 可拆卸容量模块的专用槽位。
 *
 * <p>Only capacity modules are accepted. Removing a module is refused when the resulting
 * capacity would be lower than the volume already in use.</p>
 * <p>只接受容量模块。如果移除后容量低于已用体积，则拒绝移除。</p>
 */
public final class ModuleSlot extends Slot {
    private final Player player;
    private final PlayerBackpack backpack;
    private final int moduleIndex;

    public ModuleSlot(Player player, PlayerBackpack backpack, int moduleIndex, int x, int y) {
        super(player.getInventory(), moduleIndex, x, y);
        this.player = player;
        this.backpack = backpack;
        this.moduleIndex = moduleIndex;
    }

    @Override
    public ItemStack getItem() {
        return backpack.getModule(moduleIndex);
    }

    @Override
    public void set(ItemStack stack) {
        backpack.setModule(moduleIndex, stack);
    }

    @Override
    public ItemStack remove(int amount) {
        if (amount <= 0) {
            return ItemStack.EMPTY;
        }
        return backpack.removeModule(moduleIndex);
    }

    @Override
    public boolean mayPlace(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        if (player.level().isClientSide) {
            return backpack.canPlaceModule(moduleIndex, stack);
        }
        return backpack.canSetModule(moduleIndex, stack);
    }

    @Override
    public boolean mayPickup(Player player) {
        if (player.level().isClientSide) {
            return true;
        }
        return backpack.canRemoveModule(moduleIndex);
    }

    @Override
    public int getMaxStackSize() {
        return 1;
    }

    @Override
    public boolean isSameInventory(Slot other) {
        return other instanceof ModuleSlot slot
                && slot.backpack == this.backpack
                && slot.moduleIndex == this.moduleIndex;
    }

    /**
     * Avoid colliding with hotbar container indices 0–8.
     * 避免与快捷栏的容器索引 0–8 冲突。
     */
    @Override
    public int getContainerSlot() {
        return 2000 + moduleIndex;
    }

    @Override
    public void setChanged() {
        player.getInventory().setChanged();
    }
}
