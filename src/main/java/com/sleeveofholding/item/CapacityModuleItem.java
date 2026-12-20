package com.sleeveofholding.item;

import com.sleeveofholding.volume.VolumeUnits;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/**
 * A removable capacity module. It only adds volume capacity; it does not occupy
 * any volume itself while installed in a module slot.
 * 可拆卸的容量模块。它只增加容量；安装在模块槽中时不占用体积。
 *
 * <p>Modules are intentionally stack size 1. Duplicate modules of the same tier can
 * be installed in different slots if the player has room.</p>
 * <p>模块故意设为不可堆叠。同一种模块只要还有空槽就可以重复安装。</p>
 */
public class CapacityModuleItem extends Item {
    private final int capacityBonusMl;

    public CapacityModuleItem(Properties properties, int capacityBonusMl) {
        super(properties);
        if (capacityBonusMl <= 0) {
            throw new IllegalArgumentException("Capacity bonus must be positive: " + capacityBonusMl);
        }
        this.capacityBonusMl = capacityBonusMl;
    }

    /**
     * Capacity added while this module is installed, in milliliters.
     * 安装该模块时增加的容量，单位毫升。
     */
    public int getCapacityBonusMl() {
        return capacityBonusMl;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.sleeveofholding.capacity_bonus",
                VolumeUnits.formatLiters(capacityBonusMl)).withStyle(ChatFormatting.GRAY));
    }
}
