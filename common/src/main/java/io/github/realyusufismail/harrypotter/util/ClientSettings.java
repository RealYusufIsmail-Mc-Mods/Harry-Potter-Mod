package io.github.realyusufismail.harrypotter.util;

import io.github.realyusufismail.harrypotter.HarryPotterMod;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class ClientSettings {
    private static final String WAND_WINDOW = "wandWindow";

    private ClientSettings() {
    }

    public static boolean loadWandWindow(Path file) {
        return !"off".equals(load(file).getProperty(WAND_WINDOW));
    }

    public static void saveWandWindow(Path file, boolean shown) {
        save(file, WAND_WINDOW, shown ? "on" : "off");
    }

    public static Properties load(Path file) {
        Properties properties = new Properties();
        if (Files.exists(file)) {
            try (Reader reader = Files.newBufferedReader(file)) {
                properties.load(reader);
            } catch (IOException | IllegalArgumentException e) {
                HarryPotterMod.LOGGER.warn("Could not read {}", file, e);
                properties.clear();
            }
        }
        return properties;
    }

    public static void save(Path file, String key, String value) {
        Properties properties = load(file);
        properties.setProperty(key, value);
        try {
            Files.createDirectories(file.getParent());
            try (Writer writer = Files.newBufferedWriter(file)) {
                properties.store(writer, "wandLight: smooth, fast or off. wandWindow: on or off");
            }
        } catch (IOException e) {
            HarryPotterMod.LOGGER.warn("Could not save {}", file, e);
        }
    }
}
