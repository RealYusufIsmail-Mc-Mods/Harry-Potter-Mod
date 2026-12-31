package io.github.realyusufismail.harrypotter.client.gui;

import net.minecraft.client.gui.GuiGraphics;

public final class HudOverlays {
    private HudOverlays() {
    }

    public static void render(GuiGraphics graphics) {
        ManaHudOverlay.render(graphics);
        WandHintOverlay.render(graphics);
    }
}
