package com.ftbultimineunofficialport.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Small JSON helper used by both client and server configs. */
public final class ConfigIO {
    public static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private ConfigIO() {
    }

    public static JsonObject read(Path path) {
        if (!Files.exists(path)) {
            return new JsonObject();
        }
        try {
            JsonElement element = GSON.fromJson(Files.readString(path, StandardCharsets.UTF_8), JsonElement.class);
            return element != null && element.isJsonObject() ? element.getAsJsonObject() : new JsonObject();
        } catch (IOException | RuntimeException e) {
            return new JsonObject();
        }
    }

    public static void write(Path path, JsonObject json) {
        try {
            Files.createDirectories(path.getParent());
            Files.writeString(path, GSON.toJson(json), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new RuntimeException("Failed to write config: " + path, e);
        }
    }

    public static JsonObject child(JsonObject parent, String key) {
        JsonElement e = parent.get(key);
        if (e != null && e.isJsonObject()) {
            return e.getAsJsonObject();
        }
        JsonObject obj = new JsonObject();
        parent.add(key, obj);
        return obj;
    }

    public static int getInt(JsonObject o, String key, int def) {
        JsonElement e = o.get(key);
        return e != null && e.isJsonPrimitive() && e.getAsJsonPrimitive().isNumber() ? e.getAsInt() : def;
    }

    public static long getLong(JsonObject o, String key, long def) {
        JsonElement e = o.get(key);
        return e != null && e.isJsonPrimitive() && e.getAsJsonPrimitive().isNumber() ? e.getAsLong() : def;
    }

    public static double getDouble(JsonObject o, String key, double def) {
        JsonElement e = o.get(key);
        return e != null && e.isJsonPrimitive() && e.getAsJsonPrimitive().isNumber() ? e.getAsDouble() : def;
    }

    public static boolean getBoolean(JsonObject o, String key, boolean def) {
        JsonElement e = o.get(key);
        return e != null && e.isJsonPrimitive() && e.getAsJsonPrimitive().isBoolean() ? e.getAsBoolean() : def;
    }

    public static String getString(JsonObject o, String key, String def) {
        JsonElement e = o.get(key);
        return e != null && e.isJsonPrimitive() ? e.getAsString() : def;
    }

    public static List<String> getStringList(JsonObject o, String key, List<String> def) {
        JsonElement e = o.get(key);
        if (e == null || !e.isJsonArray()) {
            return new ArrayList<>(def);
        }
        List<String> result = new ArrayList<>();
        JsonArray array = e.getAsJsonArray();
        array.forEach(element -> result.add(element.getAsString()));
        return result;
    }
}
