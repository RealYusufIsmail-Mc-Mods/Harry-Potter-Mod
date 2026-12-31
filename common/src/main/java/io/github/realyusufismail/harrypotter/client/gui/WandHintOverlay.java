package io.github.realyusufismail.harrypotter.client.gui;

import io.github.realyusufismail.harrypotter.HarryPotterMod;
import io.github.realyusufismail.harrypotter.capabilities.ManaHelper;
import io.github.realyusufismail.harrypotter.capabilities.SelectedSpellHelper;
import io.github.realyusufismail.harrypotter.capabilities.SpellKnowledgeHelper;
import io.github.realyusufismail.harrypotter.items.WandHint;
import io.github.realyusufismail.harrypotter.items.WandItem;
import io.github.realyusufismail.harrypotter.light.LitPlayers;
import io.github.realyusufismail.harrypotter.util.ClientSettings;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.player.Player;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class WandHintOverlay {
    private static final int MARGIN = 4;
    private static final int PADDING = 6;
    private static final int LINE_HEIGHT = 10;
    private static final int MARK_SIZE = 16;
    private static final int MARK_GAP = 4;
    private static final int COST_GAP = 8;
    private static final int INK = 0xFF2C180C;
    private static final int FADED_INK = 0xFF54361E;
    private static final int MANA_INK = 0xFF1E326E;
    private static final int WARN_INK = 0xFF7A0A16;
    private static final ResourceLocation PANEL = sprite("hint/panel");

    private static Boolean shown;

    private WandHintOverlay() {
    }

    public static boolean isShown() {
        if (shown == null) {
            shown = ClientSettings.loadWandWindow(settings());
        }
        return shown;
    }

    public static void toggle() {
        shown = !isShown();
        ClientSettings.saveWandWindow(settings(), shown);
    }

    private static Path settings() {
        return Minecraft.getInstance().gameDirectory.toPath().resolve("config")
                .resolve("harrypottermod-client.properties");
    }

    public static void render(GuiGraphics graphics) {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null) {
            return;
        }
        WandHint.of(state(mc, player, isShown())).ifPresent(hint -> draw(graphics, mc.font, hint));
    }

    static WandHint.State state(Minecraft mc, Player player, boolean enabled) {
        String selected = SelectedSpellHelper.getSelectedSpell(player);
        boolean holdsWand = player.getMainHandItem().getItem() instanceof WandItem
                || player.getOffhandItem().getItem() instanceof WandItem;
        return new WandHint.State(enabled, holdsWand, mc.options.hideGui,
                mc.getDebugOverlay().showDebugScreen(), player.isSpectator(),
                mc.screen != null && !(mc.screen instanceof ChatScreen), selected,
                SpellKnowledgeHelper.knowsSpell(player, selected),
                LitPlayers.get().contains(player.getUUID()), ManaHelper.getMana(player), player.isCreative());
    }

    private static void draw(GuiGraphics graphics, Font font, WandHint hint) {
        Component use = Component.keybind("key.use");
        Component sneak = Component.keybind("key.sneak");
        int limit = graphics.guiWidth() - 2 * (MARGIN + PADDING);

        Component cost = hint.spell() == null ? null
                : Component.translatable("hud.harrypottermod.cost", hint.spell().getManaCost());
        int markWidth = hint.spell() == null ? 0 : MARK_SIZE + MARK_GAP;
        int costWidth = cost == null ? 0 : font.width(cost) + COST_GAP;
        Component title = hint.spell() == null ? Component.translatable("hud.harrypottermod.no_spell")
                : hint.spell().getDisplayName();
        List<FormattedCharSequence> name = font.split(title.copy().withStyle(style -> style.withBold(true)),
                limit - markWidth - costWidth);

        List<Row> rows = new ArrayList<>();
        if (hint.spell() == null) {
            add(rows, font, limit, Component.translatable("hud.harrypottermod.choose", sneak, use), INK);
        } else {
            if (hint.tooLittleMana()) {
                add(rows, font, limit, Component.translatable("hud.harrypottermod.no_mana")
                        .withStyle(style -> style.withBold(true)), WARN_INK);
            }
            add(rows, font, limit, Component.translatable(
                    hint.putsOut() ? "hud.harrypottermod.put_out" : "hud.harrypottermod.cast", use), INK);
            add(rows, font, limit, Component.translatable("hud.harrypottermod.change", sneak, use), FADED_INK);
        }

        int nameWidth = name.stream().mapToInt(font::width).max().orElse(0);
        int width = Math.max(markWidth + nameWidth + costWidth,
                rows.stream().mapToInt(row -> font.width(row.text())).max().orElse(0));
        int headHeight = Math.max(hint.spell() == null ? LINE_HEIGHT : MARK_SIZE, name.size() * LINE_HEIGHT);
        int height = headHeight + 2 + rows.size() * LINE_HEIGHT;
        graphics.blitSprite(PANEL, MARGIN, MARGIN, width + 2 * PADDING, height + 2 * PADDING - 2);

        int x = MARGIN + PADDING;
        int y = MARGIN + PADDING;
        if (hint.spell() != null) {
            graphics.blitSprite(sprite("spell/" + hint.spell().getName()), x, y, MARK_SIZE, MARK_SIZE);
        }
        int nameTop = y + (headHeight - name.size() * LINE_HEIGHT) / 2 + 1;
        for (int i = 0; i < name.size(); i++) {
            graphics.drawString(font, name.get(i), x + markWidth, nameTop + i * LINE_HEIGHT, INK, false);
        }
        if (cost != null) {
            int costX = x + width - font.width(cost);
            graphics.drawString(font, cost, costX, nameTop, hint.tooLittleMana() ? WARN_INK : MANA_INK, false);
            if (hint.tooLittleMana()) {
                graphics.fill(costX - 1, nameTop + 3, costX + font.width(cost) + 1, nameTop + 4, WARN_INK);
            }
        }
        y += headHeight + 2;
        for (Row row : rows) {
            graphics.drawString(font, row.text(), x, y, row.colour(), false);
            y += LINE_HEIGHT;
        }
    }

    private static void add(List<Row> rows, Font font, int limit, Component text, int colour) {
        font.split(text, limit).forEach(line -> rows.add(new Row(line, colour)));
    }

    private static ResourceLocation sprite(String path) {
        return ResourceLocation.fromNamespaceAndPath(HarryPotterMod.MODID, path);
    }

    private record Row(FormattedCharSequence text, int colour) {
    }
}
