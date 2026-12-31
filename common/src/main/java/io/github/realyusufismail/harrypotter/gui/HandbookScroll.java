package io.github.realyusufismail.harrypotter.gui;

import io.github.realyusufismail.harrypotter.HarryPotterMod;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

final class HandbookScroll {
    private static final int WIDTH = 4;
    private static final int SHORTEST = 8;
    private static final int REACH = 2;
    private static final ResourceLocation THUMB = ResourceLocation.fromNamespaceAndPath(HarryPotterMod.MODID,
            "handbook/scroll_thumb");

    private int x;
    private int top;
    private int height;
    private int rows;
    private int first;
    private int max;
    private boolean held;

    void place(int x, int top, int height, int rows, int max) {
        this.x = x;
        this.top = top;
        this.height = height;
        this.rows = rows;
        this.max = max;
        to(first);
    }

    int first() {
        return first;
    }

    void to(int row) {
        first = Mth.clamp(row, 0, max);
    }

    void by(int steps) {
        to(first + steps);
    }

    void reveal(int row, int shown) {
        if (row < first) {
            to(row);
        } else if (row >= first + shown) {
            to(row - shown + 1);
        }
    }

    private int thumb() {
        return Math.max(SHORTEST, height * (rows - max) / Math.max(1, rows));
    }

    void draw(GuiGraphics graphics, int colour) {
        if (max > 0) {
            graphics.fill(x + 1, top, x + WIDTH - 1, top + height, colour);
            graphics.blitSprite(THUMB, x, top + (height - thumb()) * first / max, WIDTH, thumb());
        }
    }

    boolean press(double mouseX, double mouseY) {
        held = max > 0 && mouseX >= x - REACH && mouseX < x + WIDTH + REACH && mouseY >= top && mouseY < top + height;
        drag(mouseY);
        return held;
    }

    boolean drag(double mouseY) {
        if (held) {
            to((int) Math.round((mouseY - top - thumb() / 2.0) * max / Math.max(1, height - thumb())));
        }
        return held;
    }

    void release() {
        held = false;
    }
}
