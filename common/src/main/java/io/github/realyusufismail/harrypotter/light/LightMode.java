package io.github.realyusufismail.harrypotter.light;

import io.github.realyusufismail.harrypotter.util.ClientSettings;

import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Properties;
import java.util.function.Predicate;

public enum LightMode {
    SMOOTH, FAST, OFF;

    private static final String KEY = "wandLight";
    private static final List<String> OTHER_RENDERERS =
            List.of("sodium", "embeddium", "rubidium", "iris", "oculus", "canvas", "vulkanmod");

    public LightMode next() {
        return values()[(ordinal() + 1) % values().length];
    }

    public boolean colours(Predicate<String> isModLoaded) {
        return this != OFF && OTHER_RENDERERS.stream().noneMatch(isModLoaded);
    }

    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    public static LightMode load(Path file) {
        Properties properties = ClientSettings.load(file);
        for (LightMode mode : values()) {
            if (mode.id().equals(properties.getProperty(KEY))) {
                return mode;
            }
        }
        return SMOOTH;
    }

    public static void save(Path file, LightMode mode) {
        ClientSettings.save(file, KEY, mode.id());
    }
}
