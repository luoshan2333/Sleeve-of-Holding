package com.sleeveofholding.volume;

import javax.annotation.Nullable;

/**
 * The resolved unit volume of one item stack.
 * 单个物品堆叠解析后的单件体积。
 *
 * @param unitVolumeMl volume of a single item in milliliters
 *                     单件物品的毫升体积
 * @param source       which layer supplied the value
 *                     该数值来自哪一层规则
 * @param detail       optional rule source for diagnostics, not shown directly in UI
 *                     可选规则来源，用于诊断，不直接显示在界面中
 */
public record VolumeResolution(int unitVolumeMl, VolumeSource source, @Nullable String detail) {
}
