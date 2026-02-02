package io.github.realyusufismail.harrypotter.client.gui;

import io.github.realyusufismail.harrypotter.HarryPotterMod;
import io.github.realyusufismail.harrypotter.capabilities.ManaHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

/**
 * Renders the mana bar HUD overlay above the hotbar.
 * <p>
 * Displays mana droplets similar to Minecraft's hunger bar,
 * showing the player's current mana level out of their maximum.
 * </p>
 *
 * @author RealYusufIsmail
 * @since 0.0.5
 */
@EventBusSubscriber(modid = HarryPotterMod.MODID, value = Dist.CLIENT)
public class ManaHudOverlay {

    // Texture locations for mana droplets
    private static final ResourceLocation MANA_FULL = ResourceLocation.fromNamespaceAndPath(
            HarryPotterMod.MODID, "textures/gui/mana_full.png");
    private static final ResourceLocation MANA_EMPTY = ResourceLocation.fromNamespaceAndPath(
            HarryPotterMod.MODID, "textures/gui/mana_empty.png");
    private static final ResourceLocation MANA_HALF = ResourceLocation.fromNamespaceAndPath(
            HarryPotterMod.MODID, "textures/gui/mana_half.png");

    // Each droplet represents 10 mana (max 100 = 10 droplets)
    private static final int MANA_PER_DROPLET = 10;
    private static final int DROPLET_SIZE = 9; // 9x9 pixels
    private static final int DROPLET_SPACING = 8; // Space between droplets

    @SubscribeEvent
    public static void onRenderGui(RenderGuiLayerEvent.Post event) {
        // Only render after the hotbar layer
        if (!event.getName().equals(VanillaGuiLayers.HOTBAR)) {
            return;
        }

        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;

        if (player == null || mc.options.hideGui || player.isSpectator()) {
            return;
        }

        // Only show mana bar in survival mode (not creative)
        if (player.isCreative()) {
            return;
        }

        int currentMana = ManaHelper.getMana(player);
        int maxMana = ManaHelper.getMaxMana(player);

        renderManaBar(event.getGuiGraphics(), mc, currentMana, maxMana);
    }

    /**
     * Renders the mana bar on the screen.
     *
     * @param graphics   the GUI graphics context
     * @param mc         the Minecraft instance
     * @param currentMana the player's current mana
     * @param maxMana    the player's maximum mana
     */
    private static void renderManaBar(GuiGraphics graphics, Minecraft mc, int currentMana, int maxMana) {
        int screenWidth = mc.getWindow().getGuiScaledWidth();
        int screenHeight = mc.getWindow().getGuiScaledHeight();

        // Position: Above the hotbar, on the right side (opposite to XP bar)
        // Similar position to where hunger bar is on vanilla
        int totalDroplets = maxMana / MANA_PER_DROPLET;
        int barWidth = totalDroplets * DROPLET_SPACING;

        // Position on the left side above hotbar (mirroring hunger bar position)
        int startX = screenWidth / 2 - 91; // Left side of hotbar
        int startY = screenHeight - 49;    // Above hotbar

        // Calculate full and partial droplets
        int fullDroplets = currentMana / MANA_PER_DROPLET;
        int remainder = currentMana % MANA_PER_DROPLET;
        boolean hasHalfDroplet = remainder >= (MANA_PER_DROPLET / 2);

        // Render each droplet position
        for (int i = 0; i < totalDroplets; i++) {
            int x = startX + (i * DROPLET_SPACING);
            int y = startY;

            if (i < fullDroplets) {
                // Full droplet
                graphics.blit(MANA_FULL, x, y, 0, 0, DROPLET_SIZE, DROPLET_SIZE, DROPLET_SIZE, DROPLET_SIZE);
            } else if (i == fullDroplets && hasHalfDroplet) {
                // Half droplet
                graphics.blit(MANA_HALF, x, y, 0, 0, DROPLET_SIZE, DROPLET_SIZE, DROPLET_SIZE, DROPLET_SIZE);
            } else {
                // Empty droplet
                graphics.blit(MANA_EMPTY, x, y, 0, 0, DROPLET_SIZE, DROPLET_SIZE, DROPLET_SIZE, DROPLET_SIZE);
            }
        }

        // Optional: Render mana text (current/max)
        // Uncomment if you want to show the numbers
        // String manaText = currentMana + "/" + maxMana;
        // graphics.drawString(mc.font, manaText, startX, startY - 10, 0x55FFFF, true);
    }
}
