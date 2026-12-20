package com.sleeveofholding.volume;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.mojang.logging.LogUtils;

import com.sleeveofholding.volume.VolumeRuleSet.ItemRule;
import com.sleeveofholding.volume.VolumeRuleSet.TagRule;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.tags.TagKey;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.Item;
import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.registries.ForgeRegistries;
import org.slf4j.Logger;

/**
 * Loads {@code data/<namespace>/volume_rules/*.json} from data packs.
 * 从数据包加载 {@code data/<namespace>/volume_rules/*.json}。
 *
 * <p>Every rule file contains either an array of rule objects or an object with a
 * {@code rules} array. A rule has exactly one matcher ({@code item} or {@code tag}),
 * a positive {@code volume_l} in liters, and an optional integer {@code priority}.
 * Invalid rules are logged and skipped instead of breaking the whole reload.</p>
 * <p>每个规则文件可以是一个规则对象数组，也可以是带有 {@code rules} 数组的对象。每条规则
 * 必须且只能有一个匹配条件（{@code item} 或 {@code tag}），一个正数 {@code volume_l}
 * （单位升），以及可选的整数 {@code priority}。无效规则会记录日志并跳过，不会导致整个
 * 重载失败。</p>
 */
public final class VolumeRuleLoader extends SimpleJsonResourceReloadListener {
    public static final String DIRECTORY = "volume_rules";
    private static final Gson GSON = new Gson();
    private static final Logger LOGGER = LogUtils.getLogger();

    public VolumeRuleLoader() {
        super(GSON, DIRECTORY);
    }

    /**
     * Registers a fresh listener for the next resource reload.
     * 为下一次资源重载注册一个新的监听器。
     */
    public static void onAddReloadListener(AddReloadListenerEvent event) {
        event.addListener(new VolumeRuleLoader());
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> resources, ResourceManager resourceManager,
            ProfilerFiller profiler) {
        Map<Item, ItemRule> itemRules = new HashMap<>();
        List<TagRule> tagRules = new ArrayList<>();
        int order = 0;
        int filesRead = 0;

        // Sorted resource IDs make tie-breaking deterministic across runs and operating systems.
        // 按资源 ID 排序，保证不同运行、不同操作系统下的平局结果一致。
        List<Map.Entry<ResourceLocation, JsonElement>> entries = new ArrayList<>(resources.entrySet());
        entries.sort(Comparator.comparing(entry -> entry.getKey().toString()));

        for (Map.Entry<ResourceLocation, JsonElement> entry : entries) {
            ResourceLocation fileId = entry.getKey();
            filesRead++;
            JsonArray rules = readRules(fileId, entry.getValue());
            if (rules == null) {
                continue;
            }

            for (int index = 0; index < rules.size(); index++) {
                order++;
                JsonElement element = rules.get(index);
                if (!element.isJsonObject()) {
                    LOGGER.warn("Skipping volume rule {}.{}: expected an object", fileId, index);
                    continue;
                }
                ResourceLocation ruleSource = ResourceLocation.fromNamespaceAndPath(
                        fileId.getNamespace(), fileId.getPath() + "/" + index);
                parseRule(element.getAsJsonObject(), ruleSource, order, itemRules, tagRules);
            }
        }

        VolumeRuleSet snapshot = new VolumeRuleSet(itemRules, tagRules, filesRead);
        VolumeManager.setRuleSet(snapshot);
        LOGGER.info("Loaded {} volume rule(s) from {} file(s): {} item rule(s), {} tag rule(s)",
                snapshot.itemRuleCount() + snapshot.tagRuleCount(), filesRead,
                snapshot.itemRuleCount(), snapshot.tagRuleCount());
    }

    /**
     * Reads the rule array from either a bare array or an object with a {@code rules} field.
     * 从裸数组或带 {@code rules} 字段的对象中读取规则数组。
     */
    private static JsonArray readRules(ResourceLocation fileId, JsonElement root) {
        if (root.isJsonArray()) {
            return root.getAsJsonArray();
        }
        if (root.isJsonObject()) {
            JsonElement rules = root.getAsJsonObject().get("rules");
            if (rules != null && rules.isJsonArray()) {
                return rules.getAsJsonArray();
            }
            LOGGER.warn("Skipping volume rule file {}: missing a 'rules' array", fileId);
            return null;
        }
        LOGGER.warn("Skipping volume rule file {}: expected an object or an array", fileId);
        return null;
    }

    /**
     * Parses one rule object and adds it to the correct rule collection.
     * 解析单个规则对象，并加入对应的规则集合。
     */
    private static void parseRule(JsonObject object, ResourceLocation source, int order,
            Map<Item, ItemRule> itemRules, List<TagRule> tagRules) {
        String itemText = optionalString(object, "item", source);
        String tagText = optionalString(object, "tag", source);
        if ((itemText == null) == (tagText == null)) {
            LOGGER.warn("Skipping volume rule {}: exactly one of 'item' or 'tag' is required", source);
            return;
        }

        int volumeMl;
        try {
            JsonElement volumeElement = object.get("volume_l");
            if (volumeElement == null || !volumeElement.isJsonPrimitive()
                    || !volumeElement.getAsJsonPrimitive().isNumber()) {
                LOGGER.warn("Skipping volume rule {}: 'volume_l' must be a number", source);
                return;
            }
            volumeMl = VolumeUnits.litersToMilliliters(volumeElement.getAsDouble());
        } catch (RuntimeException exception) {
            LOGGER.warn("Skipping volume rule {}: invalid 'volume_l' ({})", source, exception.getMessage());
            return;
        }

        int priority = 0;
        JsonElement priorityElement = object.get("priority");
        if (priorityElement != null) {
            if (!priorityElement.isJsonPrimitive() || !priorityElement.getAsJsonPrimitive().isNumber()) {
                LOGGER.warn("Skipping volume rule {}: 'priority' must be an integer", source);
                return;
            }
            priority = priorityElement.getAsInt();
        }

        if (itemText != null) {
            ResourceLocation itemId = ResourceLocation.tryParse(itemText);
            if (itemId == null) {
                LOGGER.warn("Skipping volume rule {}: invalid item id '{}'", source, itemText);
                return;
            }
            Item item = ForgeRegistries.ITEMS.getValue(itemId);
            if (item == null) {
                LOGGER.warn("Skipping volume rule {}: unknown item '{}'", source, itemId);
                return;
            }
            ItemRule candidate = new ItemRule(volumeMl, priority, source);
            ItemRule existing = itemRules.get(item);
            if (existing == null || candidate.priority() > existing.priority()) {
                itemRules.put(item, candidate);
            } else if (candidate.priority() == existing.priority()
                    && candidate.volumeMl() != existing.volumeMl()) {
                LOGGER.warn("Conflicting item volume rules for {} at equal priority: keeping {} from {} and ignoring {} from {}",
                        itemId, existing.volumeMl(), existing.source(), candidate.volumeMl(), candidate.source());
            }
            return;
        }

        ResourceLocation tagId = ResourceLocation.tryParse(tagText);
        if (tagId == null) {
            LOGGER.warn("Skipping volume rule {}: invalid tag id '{}'", source, tagText);
            return;
        }
        TagKey<Item> tag = TagKey.create(Registries.ITEM, tagId);
        tagRules.add(new TagRule(tag, volumeMl, priority, source, order));
    }

    /**
     * Reads an optional string field, returning null when it is absent or not a string.
     * 读取可选字符串字段；缺失或不是字符串时返回 null。
     */
    private static String optionalString(JsonObject object, String key, ResourceLocation source) {
        JsonElement element = object.get(key);
        if (element == null) {
            return null;
        }
        if (!element.isJsonPrimitive() || !((JsonPrimitive) element).isString()) {
            LOGGER.warn("Ignoring non-string '{}' in volume rule {}", key, source);
            return null;
        }
        return element.getAsString();
    }
}
