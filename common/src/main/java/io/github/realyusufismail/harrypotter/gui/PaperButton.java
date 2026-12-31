package io.github.realyusufismail.harrypotter.gui;

import io.github.realyusufismail.harrypotter.HarryPotterMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

class PaperButton extends Button {
    private static final int INK = 0xFF2C180C;
    private static final ResourceLocation PAPER = sprite("selector/slot");
    private static final ResourceLocation PAPER_HOVERED = sprite("selector/slot_hovered");

    PaperButton(int x, int y, int width, int height, Component label, OnPress onPress) {
        super(x, y, width, height, label, onPress, DEFAULT_NARRATION);
    }

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.blitSprite(isHoveredOrFocused() ? PAPER_HOVERED : PAPER, getX(), getY(), getWidth(), getHeight());
        Font font = Minecraft.getInstance().font;
        graphics.drawString(font, getMessage(), getX() + (getWidth() - font.width(getMessage())) / 2,
                getY() + (getHeight() - font.lineHeight) / 2 + 1, INK, false);
    }

    private static ResourceLocation sprite(String path) {
        return ResourceLocation.fromNamespaceAndPath(HarryPotterMod.MODID, path);
    }
}
