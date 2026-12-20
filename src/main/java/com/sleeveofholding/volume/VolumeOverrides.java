package com.sleeveofholding.volume;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import com.sleeveofholding.SleeveOfHoldingMod;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.OptionalInt;
import java.util.TreeMap;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.registries.ForgeRegistries;
import org.slf4j.Logger;

/**
 * Persistent global overrides keyed by registered item ID.
 * 按注册物品 ID 保存的持久化全局覆盖表。
 *
 * <p>The file lives at {@code config/sleeveofholding/volume_overrides.json}. It is
 * intentionally item-ID based and ignores NBT: all variants of one registered item
 * share the same override. This is the table written by the {@code volume global}
 * command.</p>
 * <p>文件位于 {@code config/sleeveofholding/volume_overrides.json}。它刻意只按物品 ID
 * 区分并忽略 NBT：同一个注册物品的所有变体共享覆盖值。这正是 {@code volume global}
 * 指令写入的表。</p>
 */
public final class VolumeOverrides {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Gson GSON = new GsonBuilder()
            .setPrettyPrinting()
            .disableHtmlEscaping()
            .create();
    private static final Map<Item, Integer> GLOBAL_OVERRIDES = new LinkedHashMap<>();
    private static boolean loaded;

    private VolumeOverrides() {
    }

    /**
     * Loads the override file from disk. Safe to call more than once.
     * 从磁盘加载覆盖文件，可以重复调用。
     */
    public static synchronized void load() {
        GLOBAL_OVERRIDES.clear();
        Path file = overrideFile();

        try {
            if (!Files.exists(file)) {
                loaded = true;
                return;
            }
            try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
                JsonElement root = JsonParser.parseReader(reader);
                JsonObject map = readOverrideObject(root);
                if (map == null) {
                    LOGGER.warn("Volume override file {} does not contain an 'overrides' object", file);
                    return;
                }
                for (Map.Entry<String, JsonElement> entry : map.entrySet()) {
                    parseOverride(entry.getKey(), entry.getValue(), file);
                }
            }
            LOGGER.info("Loaded {} global volume override(s) from {}", GLOBAL_OVERRIDES.size(), file);
        } catch (Exception exception) {
            LOGGER.error("Failed to load global volume overrides from {}", file, exception);
        } finally {
            loaded = true;
        }
    }

    /**
     * Returns the global override for an item, if one exists.
     * 返回物品的全局覆盖值（如果存在）。
     */
    public static synchronized OptionalInt getGlobalMl(Item item) {
        ensureLoaded();
        Integer value = GLOBAL_OVERRIDES.get(item);
        return value == null ? OptionalInt.empty() : OptionalInt.of(value);
    }

    /**
     * Sets an item-ID override and saves the file immediately.
     * 设置物品 ID 覆盖值，并立即保存文件。
     *
     * @return true when the file was saved successfully
     *         文件保存成功时返回 true
     */
    public static synchronized boolean setGlobalMl(Item item, int volumeMl) {
        if (volumeMl <= 0) {
            throw new IllegalArgumentException("Volume must be positive: " + volumeMl);
        }
        ensureLoaded();
        Integer previous = GLOBAL_OVERRIDES.put(item, volumeMl);
        if (!save()) {
            if (previous == null) {
                GLOBAL_OVERRIDES.remove(item);
            } else {
                GLOBAL_OVERRIDES.put(item, previous);
            }
            return false;
        }
        return true;
    }

    /**
     * Removes an item-ID override and saves the file immediately.
     * 移除物品 ID 覆盖值，并立即保存文件。
     *
     * @return true when the file was saved successfully
     *         文件保存成功时返回 true
     */
    public static synchronized boolean removeGlobalMl(Item item) {
        ensureLoaded();
        Integer previous = GLOBAL_OVERRIDES.remove(item);
        if (previous == null) {
            return true;
        }
        if (!save()) {
            GLOBAL_OVERRIDES.put(item, previous);
            return false;
        }
        return true;
    }

    /**
     * Returns a copy of the current global override table.
     * 返回当前全局覆盖表的副本。
     */
    public static synchronized Map<Item, Integer> snapshot() {
        ensureLoaded();
        return Map.copyOf(GLOBAL_OVERRIDES);
    }

    private static void ensureLoaded() {
        if (!loaded) {
            load();
        }
    }

    private static Path overrideFile() {
        return FMLPaths.CONFIGDIR.get().resolve(SleeveOfHoldingMod.MODID).resolve("volume_overrides.json");
    }

    /**
     * Accepts both {"overrides": {...}} and a bare {id: volume} object.
     * 同时接受 {"overrides": {...}} 与裸 {id: volume} 两种对象格式。
     */
    private static JsonObject readOverrideObject(JsonElement root) {
        if (!root.isJsonObject()) {
            return null;
        }
        JsonObject object = root.getAsJsonObject();
        JsonElement overrides = object.get("overrides");
        if (overrides != null && overrides.isJsonObject()) {
            return overrides.getAsJsonObject();
        }
        return object;
    }

    private static void parseOverride(String itemText, JsonElement volumeElement, Path file) {
        ResourceLocation itemId = ResourceLocation.tryParse(itemText);
        if (itemId == null) {
            LOGGER.warn("Skipping invalid item id '{}' in {}", itemText, file);
            return;
        }
        Item item = ForgeRegistries.ITEMS.getValue(itemId);
        if (item == null) {
            LOGGER.warn("Skipping unknown item '{}' in {}", itemId, file);
            return;
        }
        if (!volumeElement.isJsonPrimitive() || !volumeElement.getAsJsonPrimitive().isNumber()) {
            LOGGER.warn("Skipping non-numeric volume for '{}' in {}", itemId, file);
            return;
        }
        try {
            GLOBAL_OVERRIDES.put(item, VolumeUnits.litersToMilliliters(volumeElement.getAsDouble()));
        } catch (RuntimeException exception) {
            LOGGER.warn("Skipping invalid volume for '{}' in {}: {}", itemId, file, exception.getMessage());
        }
    }

    private static boolean save() {
        Path file = overrideFile();
        Path temp = file.resolveSibling(file.getFileName() + ".tmp");
        try {
            Files.createDirectories(file.getParent());
            JsonObject root = new JsonObject();
            JsonObject overrides = new JsonObject();
            Map<String, Integer> sorted = new TreeMap<>();
            for (Map.Entry<Item, Integer> entry : GLOBAL_OVERRIDES.entrySet()) {
                ResourceLocation id = ForgeRegistries.ITEMS.getKey(entry.getKey());
                if (id != null) {
                    sorted.put(id.toString(), entry.getValue());
                }
            }
            for (Map.Entry<String, Integer> entry : sorted.entrySet()) {
                overrides.addProperty(entry.getKey(), entry.getValue() / 1000.0D);
            }
            root.add("overrides", overrides);

            try (Writer writer = Files.newBufferedWriter(temp, StandardCharsets.UTF_8)) {
                GSON.toJson(root, writer);
            }
            try {
                Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException exception) {
                Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
            }
            return true;
        } catch (IOException exception) {
            LOGGER.error("Failed to save global volume overrides to {}", file, exception);
            try {
                Files.deleteIfExists(temp);
            } catch (IOException ignored) {
                // Best-effort cleanup only. 仅做尽力清理。
            }
            return false;
        }
    }
}
