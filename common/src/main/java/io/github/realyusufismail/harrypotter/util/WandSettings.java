package io.github.realyusufismail.harrypotter.util;

import io.github.realyusufismail.yusufcore.client.ClientSettings;
import io.github.realyusufismail.yusufcore.light.LightMode;

import java.nio.file.Path;
import java.util.Arrays;
import java.util.Optional;

public final class WandSettings {
    private static final String WAND_WINDOW = "wandWindow";
    private static final String OLD_WAND_LIGHT = "wandLight";

    private WandSettings() {
    }

    public static boolean loadWandWindow(Path file) {
        return !"off".equals(ClientSettings.get(file, WAND_WINDOW).orElse(null));
    }

    public static void saveWandWindow(Path file, boolean shown) {
        ClientSettings.save(file, WAND_WINDOW, shown ? "on" : "off");
    }

    // the light setting of 0.2.0 and before, which the core now keeps for every mod
    public static Optional<LightMode> oldLightMode(Path file) {
        String saved = ClientSettings.get(file, OLD_WAND_LIGHT).orElse(null);
        return Arrays.stream(LightMode.values()).filter(mode -> mode.id().equals(saved)).findFirst();
    }
}
