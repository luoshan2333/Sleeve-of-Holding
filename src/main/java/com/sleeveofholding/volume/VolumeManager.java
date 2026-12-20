package com.sleeveofholding.volume;

import java.util.OptionalInt;
import net.minecraft.world.item.ItemStack;

/**
 * Central volume resolution for items.
 * 物品体积的统一解析入口。
 */
public final class VolumeManager {
    private static volatile VolumeRuleSet ruleSet = VolumeRuleSet.empty();

    private VolumeManager() {
    }

    /**
     * Replaces the current data-pack rule snapshot. Called by the reload listener.
     * 替换当前数据包规则快照，由重载监听器调用。
     */
    public static void setRuleSet(VolumeRuleSet newRuleSet) {
        ruleSet = newRuleSet;
    }

    /**
     * Returns the current rule snapshot.
     * 返回当前规则快照。
     */
    public static VolumeRuleSet ruleSet() {
        return ruleSet;
    }

    /**
     * Resolves the effective unit volume and its source for a stack.
     * 解析一个堆叠的最终单件体积及其来源。
     *
     * <p>Priority: per-stack override, global item-ID override, exact item rule,
     * tag rules by priority, automatic estimate. Global item-ID overrides deliberately
     * ignore NBT, so all NBT variants of the same registered item share one volume.</p>
     * <p>优先级：单组覆盖、全局物品 ID 覆盖、精确物品规则、按优先级排列的标签规则、
     * 自动估算。全局物品 ID 覆盖刻意忽略 NBT，因此同一个注册物品的所有 NBT 变体共享
     * 同一体积。</p>
     */
    public static VolumeResolution resolve(ItemStack stack) {
        if (stack.isEmpty()) {
            return new VolumeResolution(0, VolumeSource.AUTO_ESTIMATE, "empty");
        }

        OptionalInt stackOverride = StackVolumeOverrides.getMl(stack);
        if (stackOverride.isPresent()) {
            return new VolumeResolution(stackOverride.getAsInt(), VolumeSource.STACK_OVERRIDE, null);
        }

        OptionalInt globalOverride = VolumeOverrides.getGlobalMl(stack.getItem());
        if (globalOverride.isPresent()) {
            return new VolumeResolution(globalOverride.getAsInt(), VolumeSource.GLOBAL_OVERRIDE, null);
        }

        VolumeRuleSet currentRules = ruleSet;
        var exactRule = currentRules.findItemRule(stack.getItem());
        if (exactRule.isPresent()) {
            return new VolumeResolution(exactRule.get().volumeMl(), VolumeSource.ITEM_RULE,
                    exactRule.get().source().toString());
        }

        for (VolumeRuleSet.TagRule tagRule : currentRules.tagRules()) {
            if (stack.is(tagRule.tag())) {
                return new VolumeResolution(tagRule.volumeMl(), VolumeSource.TAG_RULE,
                        tagRule.source().toString());
            }
        }

        return new VolumeResolution(VolumeAutoEstimator.estimateMl(stack),
                VolumeSource.AUTO_ESTIMATE, null);
    }

    /**
     * Convenience accessor for the effective unit volume in milliliters.
     * 便捷方法：返回最终单件体积（毫升）。
     */
    public static int getUnitVolumeMl(ItemStack stack) {
        return resolve(stack).unitVolumeMl();
    }

    /**
     * Returns the total volume of a stack. The result is a long because a large
     * override multiplied by a stack count can exceed the int range.
     * 返回一个堆叠的总体积。使用 long 是因为很大的覆盖值乘以堆叠数量可能超过 int 范围。
     */
    public static long getStackVolumeMl(ItemStack stack) {
        if (stack.isEmpty()) {
            return 0L;
        }
        return (long) getUnitVolumeMl(stack) * (long) stack.getCount();
    }
}
