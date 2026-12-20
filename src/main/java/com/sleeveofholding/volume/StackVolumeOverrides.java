package com.sleeveofholding.volume;

import java.util.OptionalInt;
import net.minecraft.world.item.ItemStack;

/**
 * Reads and writes the per-stack volume override stored in item NBT.
 * 读写存放在物品 NBT 中的单组体积覆盖。
 *
 * <p>This is an explicit administrator override, not a cache of the computed volume.
 * It travels with the stack, is copied when the stack is copied, and is never written
 * by ordinary inventory operations.</p>
 * <p>这是管理员显式设置的覆盖值，不是计算体积的缓存。它随堆叠移动，复制堆叠时也会
 * 复制，普通背包操作不会写入它。</p>
 */
public final class StackVolumeOverrides {
    /**
     * NBT key. Keep this stable after release because existing items will carry it.
     * NBT 键名。发布后应保持稳定，因为已有物品会携带它。
     */
    public static final String NBT_KEY = "sleeveofholding:volume_ml";

    private StackVolumeOverrides() {
    }

    /**
     * Returns the stack override, if present and valid.
     * 返回该堆叠的单组覆盖；不存在或无效时返回空。
     */
    public static OptionalInt getMl(ItemStack stack) {
        if (stack.isEmpty() || !stack.hasTag() || stack.getTag() == null) {
            return OptionalInt.empty();
        }
        if (!stack.getTag().contains(NBT_KEY, net.minecraft.nbt.Tag.TAG_INT)) {
            return OptionalInt.empty();
        }
        int value = stack.getTag().getInt(NBT_KEY);
        return value > 0 ? OptionalInt.of(value) : OptionalInt.empty();
    }

    /**
     * Sets the stack override. The whole stack shares this per-item volume.
     * 设置单组覆盖；这一整组物品共享该单件体积。
     */
    public static void setMl(ItemStack stack, int volumeMl) {
        if (stack.isEmpty()) {
            throw new IllegalArgumentException("Cannot set a volume override on an empty stack");
        }
        if (volumeMl <= 0) {
            throw new IllegalArgumentException("Volume must be positive: " + volumeMl);
        }
        stack.getOrCreateTag().putInt(NBT_KEY, volumeMl);
    }

    /**
     * Removes the stack override and falls back to lower-priority rules.
     * 移除单组覆盖，回退到更低优先级的规则。
     *
     * @return true when an override was present and removed
     *         原本存在覆盖并已移除时返回 true
     */
    public static boolean clear(ItemStack stack) {
        if (stack.isEmpty() || !stack.hasTag() || stack.getTag() == null) {
            return false;
        }
        if (!stack.getTag().contains(NBT_KEY)) {
            return false;
        }
        stack.getTag().remove(NBT_KEY);
        return true;
    }
}
