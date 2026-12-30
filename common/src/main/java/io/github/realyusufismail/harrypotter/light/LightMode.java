package io.github.realyusufismail.harrypotter.light;

import io.github.realyusufismail.harrypotter.HarryPotterMod;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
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
        Properties properties = new Properties();
        if (Files.exists(file)) {
            try (Reader reader = Files.newBufferedReader(file)) {
                properties.load(reader);
            } catch (IOException | IllegalArgumentException e) {
                HarryPotterMod.LOGGER.warn("Could not read {}", file, e);
            }
        }
        for (LightMode mode : values()) {
            if (mode.id().equals(properties.getProperty(KEY))) {
                return mode;
            }
        }
        return SMOOTH;
    }

    public static void save(Path file, LightMode mode) {
        Properties properties = new Properties();
        properties.setProperty(KEY, mode.id());
        try {
            Files.createDirectories(file.getParent());
            try (Writer writer = Files.newBufferedWriter(file)) {
                properties.store(writer, "Wand light: smooth, fast or off");
            }
        } catch (IOException e) {
            HarryPotterMod.LOGGER.warn("Could not save {}", file, e);
        }
    }
}
