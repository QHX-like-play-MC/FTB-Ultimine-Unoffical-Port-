package com.ftbultimineunofficialport.config;

/**
 * Minimal replacement for FTB Library's SNBT config values.
 * Keeps the familiar {@code get()}/{@code set()} API used by the rest of the mod.
 */
public final class ConfigValue<T> {
    private final T defaultValue;
    private T value;

    public ConfigValue(T defaultValue) {
        this.defaultValue = defaultValue;
        this.value = defaultValue;
    }

    public T get() {
        return value;
    }

    public void set(T value) {
        this.value = value;
    }

    public T defaultValue() {
        return defaultValue;
    }
}
