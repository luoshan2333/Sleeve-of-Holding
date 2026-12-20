package com.sleeveofholding.volume;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

/**
 * An immutable snapshot of all volume rules loaded from data packs.
 * 从数据包加载的全部体积规则的不可变快照。
 *
 * <p>Exact item rules are looked up by item. Tag rules are kept in priority order;
 * when two tags match the same item, the higher-priority rule wins. Equal priorities
 * keep the order in which the files and rules were read.</p>
 * <p>精确物品规则按物品查找。标签规则按优先级排序；同一个物品匹配多个标签时，优先级高的
 * 规则生效。优先级相同时保持文件与规则的读取顺序。</p>
 */
public final class VolumeRuleSet {
    /**
     * Exact item rule. The map key is the item itself.
     * 精确物品规则，映射的键就是物品本身。
     *
     * @param volumeMl unit volume in milliliters
     *                 单件体积，单位毫升
     * @param priority larger wins when the same item is declared more than once
     *                 同一物品被多次声明时，数值大的优先
     * @param source   data file and rule index for diagnostics
     *                 数据文件与规则序号，用于诊断
     */
    public record ItemRule(int volumeMl, int priority, ResourceLocation source) {
    }

    /**
     * Tag rule. All matching tag rules are checked in priority order.
     * 标签规则；所有匹配的标签规则按优先级顺序检查。
     *
     * @param tag      item tag to test
     *                 要检测的物品标签
     * @param volumeMl unit volume in milliliters
     *                 单件体积，单位毫升
     * @param priority larger wins when several matching tags disagree
     *                 多个匹配标签给出不同结果时，数值大的优先
     * @param source   data file and rule index for diagnostics
     *                 数据文件与规则序号，用于诊断
     * @param order    deterministic tie-breaker assigned by the loader
     *                 由加载器分配的确定性次序，用来打破平局
     */
    public record TagRule(TagKey<Item> tag, int volumeMl, int priority, ResourceLocation source, int order) {
    }

    private static final VolumeRuleSet EMPTY = new VolumeRuleSet(Map.of(), List.of(), 0);

    private final Map<Item, ItemRule> itemRules;
    private final List<TagRule> tagRules;
    private final int fileCount;

    /**
     * Creates a snapshot and sorts tag rules by priority, then by loader order.
     * 创建快照，并按优先级和加载顺序排序标签规则。
     */
    public VolumeRuleSet(Map<Item, ItemRule> itemRules, List<TagRule> tagRules, int fileCount) {
        this.itemRules = Map.copyOf(itemRules);
        this.tagRules = tagRules.stream()
                .sorted(Comparator.comparingInt(TagRule::priority).reversed()
                        .thenComparingInt(TagRule::order))
                .toList();
        this.fileCount = fileCount;
    }

    /**
     * Empty snapshot used before the first data-pack reload.
     * 首次数据包重载之前使用的空快照。
     */
    public static VolumeRuleSet empty() {
        return EMPTY;
    }

    /**
     * Finds an exact item rule.
     * 查找精确物品规则。
     */
    public Optional<ItemRule> findItemRule(Item item) {
        return Optional.ofNullable(itemRules.get(item));
    }

    /**
     * Returns all tag rules in resolution order.
     * 按解析顺序返回全部标签规则。
     */
    public List<TagRule> tagRules() {
        return tagRules;
    }

    /**
     * Number of rule files that contributed to this snapshot.
     * 生成本快照的规则文件数量。
     */
    public int fileCount() {
        return fileCount;
    }

    /**
     * Number of exact item rules.
     * 精确物品规则数量。
     */
    public int itemRuleCount() {
        return itemRules.size();
    }

    /**
     * Number of tag rules.
     * 标签规则数量。
     */
    public int tagRuleCount() {
        return tagRules.size();
    }
}
