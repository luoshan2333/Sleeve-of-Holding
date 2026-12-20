package com.sleeveofholding.volume;

import java.math.BigDecimal;

/**
 * Unit conversion helpers for item volumes.
 * 物品体积的单位换算工具。
 *
 * <p>All gameplay calculations use integer milliliters, so repeated additions and
 * subtractions can never accumulate floating-point error. Liters are only used at
 * the edges: data files, configuration, commands and UI text.</p>
 * <p>游戏内所有计算都使用整数毫升，避免反复加减产生浮点误差。升只出现在数据文件、
 * 配置、命令和界面显示这些边界位置。</p>
 */
public final class VolumeUnits {
    public static final int MILLILITERS_PER_LITER = 1000;

    /**
     * 1,000,000 L. This still fits into a signed 32-bit integer when expressed in
     * milliliters and keeps command input bounded.
     * 100 万升；换算成毫升后仍在 32 位整数范围内，同时给命令输入一个明确上限。
     */
    public static final int MAX_VOLUME_ML = 1_000_000_000;

    private VolumeUnits() {
    }

    /**
     * Converts a liter value from JSON, configuration or a command to milliliters.
     * 将 JSON、配置或命令里的升数换算为毫升。
     *
     * @param liters liters, must be finite, positive and representable in milliliters
     *               升数，必须是有限正数，且换算后可以表示为整数毫升
     * @return rounded milliliters, always at least 1
     *         四舍五入后的毫升数，至少为 1
     * @throws IllegalArgumentException when the value is invalid
     *                                  数值无效时抛出
     */
    public static int litersToMilliliters(double liters) {
        if (!Double.isFinite(liters) || liters <= 0.0D) {
            throw new IllegalArgumentException("Volume must be a finite positive number of liters: " + liters);
        }
        double raw = liters * MILLILITERS_PER_LITER;
        if (raw > MAX_VOLUME_ML) {
            throw new IllegalArgumentException("Volume is too large: " + liters + " L");
        }
        int milliliters = (int) Math.round(raw);
        if (milliliters <= 0) {
            throw new IllegalArgumentException("Volume is too small to represent: " + liters + " L");
        }
        return milliliters;
    }

    /**
     * Formats milliliters as a compact number of liters without trailing zeros.
     * 把毫升格式化为不含多余尾零的紧凑升数。
     *
     * <p>For example 10 becomes "0.01", 250 becomes "0.25" and 128000 becomes "128".</p>
     * <p>例如 10 变成 "0.01"，250 变成 "0.25"，128000 变成 "128"。</p>
     */
    public static String formatLiters(long milliliters) {
        if (milliliters < 0L) {
            throw new IllegalArgumentException("Volume cannot be negative: " + milliliters);
        }
        return BigDecimal.valueOf(milliliters).movePointLeft(3).stripTrailingZeros().toPlainString();
    }
}
