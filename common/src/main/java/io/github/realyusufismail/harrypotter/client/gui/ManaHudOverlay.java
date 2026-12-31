package io.github.realyusufismail.harrypotter.client.gui;

import io.github.realyusufismail.harrypotter.HarryPotterMod;
import io.github.realyusufismail.harrypotter.capabilities.ManaBar;
import io.github.realyusufismail.harrypotter.capabilities.ManaHelper;
import io.github.realyusufismail.harrypotter.items.WandHint;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public class ManaHudOverlay {
    private static final ResourceLocation BAR = texture("mana_bar");
    private static final ResourceLocation FILL = texture("mana_fill");
    private static final ResourceLocation COST = texture("mana_cost");
    private static final int BAR_WIDTH = 61;
    private static final int BAR_HEIGHT = 9;
    private static final int FILL_X = 8;
    private static final int FILL_Y = 2;
    private static final int FILL_HEIGHT = 5;
    private static final int FOOD_LEFT = 10;
    private static final int FOOD_RIGHT = 91;
    private static final int FOOD_TOP = 39;
    private static final int MOST_MOUNT_HEARTS = 30;
    private static final int INK = 0xFFB9D0FF;
    private static final int WARN_INK = 0xFFFF6E6E;
    private static final int OUTLINE = 0xFF1E120E;

    public static void render(GuiGraphics graphics) {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null || mc.options.hideGui || player.isSpectator() || player.isCreative()) {
            return;
        }

        int mana = ManaHelper.getMana(player);
        int cost = WandHint.of(WandHintOverlay.state(mc, player, true))
                .filter(hint -> hint.spell() != null && !hint.putsOut())
                .map(hint -> hint.spell().getManaCost()).orElse(0);
        ManaBar bar = ManaBar.of(mana, ManaHelper.getMaxMana(player), cost);

        int centre = graphics.guiWidth() / 2;
        int x = centre + FOOD_LEFT;
        int y = graphics.guiHeight() - FOOD_TOP - ManaBar.heightAboveFood(mountHearts(player), showsAir(player));
        graphics.blit(BAR, x, y, 0, 0, BAR_WIDTH, BAR_HEIGHT, BAR_WIDTH, BAR_HEIGHT);
        fill(graphics, FILL, x, y, 0, bar.filled() - bar.spent());
        fill(graphics, COST, x, y, bar.filled() - bar.spent(), bar.spent());

        String text = Integer.toString(mana);
        int textX = Math.max(centre + FOOD_RIGHT - mc.font.width(text), x + BAR_WIDTH + 1);
        number(graphics, mc.font, text, textX, y + 1, bar.tooLittleMana() ? WARN_INK : INK);
    }

    private static void fill(GuiGraphics graphics, ResourceLocation texture, int x, int y, int from, int width) {
        if (width > 0) {
            graphics.blit(texture, x + FILL_X + from, y + FILL_Y, from, 0, width, FILL_HEIGHT,
                    ManaBar.WIDTH, FILL_HEIGHT);
        }
    }

    private static void number(GuiGraphics graphics, Font font, String text, int x, int y, int colour) {
        graphics.drawString(font, text, x + 1, y, OUTLINE, false);
        graphics.drawString(font, text, x - 1, y, OUTLINE, false);
        graphics.drawString(font, text, x, y + 1, OUTLINE, false);
        graphics.drawString(font, text, x, y - 1, OUTLINE, false);
        graphics.drawString(font, text, x, y, colour, false);
    }

    private static int mountHearts(Player player) {
        return player.getVehicle() instanceof LivingEntity mount && mount.showVehicleHealth()
                ? Math.min((int) (mount.getMaxHealth() + 0.5F) / 2, MOST_MOUNT_HEARTS) : 0;
    }

    private static boolean showsAir(Player player) {
        return player.isEyeInFluid(FluidTags.WATER) || player.getAirSupply() < player.getMaxAirSupply();
    }

    private static ResourceLocation texture(String name) {
        return ResourceLocation.fromNamespaceAndPath(HarryPotterMod.MODID, "textures/gui/" + name + ".png");
    }
}
