package com.xavierverse.fixer.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.xavierverse.fixer.core.Feature;
import com.xavierverse.fixer.core.FeatureRegistry;
import java.io.IOException;
import java.io.StringReader;
import java.util.LinkedHashMap;
import java.util.Map;

/** 只在讀寫期間持有 JSON 文件。保留未使用的欄位，運行狀態由 FeatureManager 管理。 */
final class ModConfig {
    static final int VERSION = 1;
    private static final Gson GSON = new GsonBuilder()
            .serializeNulls().disableHtmlEscaping().setPrettyPrinting().create();

    private final JsonObject root;
    private final JsonObject features;
    private final Map<String, Boolean> settings;
    private final boolean supplemented;

    static ModConfig defaults(FeatureRegistry registry) throws IOException {
        var root = new JsonObject();
        root.addProperty("configVersion", VERSION);
        root.add("features", new JsonObject());
        return new ModConfig(root, registry);
    }

    static ModConfig parse(String text, FeatureRegistry registry) throws IOException {
        checkLegacySyntax(text);
        try (var reader = new JsonReader(new StringReader(text))) {
            JsonElement root = readValue(reader, 0);
            if (reader.peek() != JsonToken.END_DOCUMENT || !root.isJsonObject()) {
                throw new IOException("Expected a single JSON object");
            }
            return new ModConfig(root.getAsJsonObject(), registry);
        } catch (IllegalStateException | NumberFormatException e) {
            throw new IOException("Invalid JSON configuration", e);
        }
    }

    // Minecraft 1.21.1 的 Gson 2.10.1 即使關閉 lenient 也接受這幾種非標準寫法。
    private static void checkLegacySyntax(String text) throws IOException {
        boolean quoted = false;
        boolean escaped = false;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (quoted && c < 0x20) {
                throw new IOException("Unescaped control character at offset " + i);
            }
            if (escaped) {
                if (c == '\'') {
                    throw new IOException("Invalid JSON escape at offset " + i);
                }
                escaped = false;
            } else if (c == '"') {
                quoted = !quoted;
            } else if (quoted) {
                escaped = c == '\\';
            } else if (c >= 'A' && c <= 'Z') {
                // 科學記數法的 E 可以大寫，true、false、null 必須全小寫。
                if (c != 'E' || i == 0 || !Character.isDigit(text.charAt(i - 1))) {
                    throw new IOException("Invalid JSON literal at offset " + i);
                }
            }
        }
    }

    // Gson 的樹狀解析預設會覆蓋同名鍵。逐一讀取以拒絕重複欄位及不完整文件。
    private static JsonElement readValue(JsonReader reader, int depth) throws IOException {
        if (depth > 128) {
            throw new IOException("JSON nesting exceeds 128 levels");
        }
        return switch (reader.peek()) {
            case BEGIN_OBJECT -> {
                var object = new JsonObject();
                reader.beginObject();
                while (reader.hasNext()) {
                    String key = reader.nextName();
                    if (object.has(key)) {
                        throw new IOException("Duplicate JSON key at " + reader.getPath());
                    }
                    object.add(key, readValue(reader, depth + 1));
                }
                reader.endObject();
                yield object;
            }
            case BEGIN_ARRAY -> {
                var array = new JsonArray();
                reader.beginArray();
                while (reader.hasNext()) {
                    array.add(readValue(reader, depth + 1));
                }
                reader.endArray();
                yield array;
            }
            case BOOLEAN, NULL, NUMBER, STRING -> GSON.getAdapter(JsonElement.class).read(reader);
            default -> throw new IOException("Missing JSON value at " + reader.getPath());
        };
    }

    private ModConfig(JsonObject root, FeatureRegistry registry) throws IOException {
        this.root = root;
        JsonElement version = root.get("configVersion");
        if (version == null || !version.isJsonPrimitive() || !version.getAsJsonPrimitive().isNumber()
                || !Integer.toString(VERSION).equals(version.getAsString())) {
            throw new IOException("Expected integer configVersion " + VERSION);
        }
        features = objectAt(root, "features", "features");
        var values = new LinkedHashMap<String, Boolean>();
        boolean changed = false;
        for (Feature feature : registry.all()) {
            String id = feature.id();
            if (!features.has(id)) {
                features.add(id, new JsonObject());
            }
            JsonObject entry = objectAt(features, id, "features." + id);
            if (!entry.has("enabled")) {
                entry.addProperty("enabled", feature.defaultEnabled());
                changed = true;
            }
            JsonElement enabled = entry.get("enabled");
            if (!enabled.isJsonPrimitive() || !enabled.getAsJsonPrimitive().isBoolean()) {
                throw new IOException("Expected boolean at features." + id + ".enabled");
            }
            values.put(id, enabled.getAsBoolean());
        }
        settings = Map.copyOf(values);
        supplemented = changed;
    }

    private static JsonObject objectAt(JsonObject parent, String key, String path) throws IOException {
        JsonElement value = parent.get(key);
        if (value == null || !value.isJsonObject()) {
            throw new IOException("Expected object at " + path);
        }
        return value.getAsJsonObject();
    }

    Map<String, Boolean> settings() {
        return settings;
    }

    boolean supplemented() {
        return supplemented;
    }

    String encode() {
        return GSON.toJson(root) + "\n";
    }

    String encodeToggle(String id, boolean enabled) {
        features.getAsJsonObject(id).addProperty("enabled", enabled);
        return encode();
    }
}
