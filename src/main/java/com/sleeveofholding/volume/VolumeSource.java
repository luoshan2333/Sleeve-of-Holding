package com.sleeveofholding.volume;

/**
 * Where an item's effective volume came from.
 * 一个物品最终体积的来源。
 *
 * <p>The enum order is also the resolution order: a held-stack override beats a
 * global item-ID override, which beats data-pack rules, which beat the automatic
 * estimator.</p>
 * <p>枚举顺序同时也是优先级：单组覆盖高于全局物品 ID 覆盖，高于数据包规则，高于
 * 自动估算。</p>
 */
public enum VolumeSource {
    STACK_OVERRIDE("commands.sleeveofholding.source.stack_override"),
    GLOBAL_OVERRIDE("commands.sleeveofholding.source.global_override"),
    ITEM_RULE("commands.sleeveofholding.source.item_rule"),
    TAG_RULE("commands.sleeveofholding.source.tag_rule"),
    AUTO_ESTIMATE("commands.sleeveofholding.source.auto_estimate");

    private final String translationKey;

    VolumeSource(String translationKey) {
        this.translationKey = translationKey;
    }

    /**
     * Translation key used to explain this source in command output.
     * 命令输出中解释该来源所用的翻译键。
     */
    public String translationKey() {
        return translationKey;
    }
}
