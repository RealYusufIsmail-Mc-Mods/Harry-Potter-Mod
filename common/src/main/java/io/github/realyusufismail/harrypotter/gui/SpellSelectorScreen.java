package io.github.realyusufismail.harrypotter.gui;

import io.github.realyusufismail.harrypotter.HarryPotterMod;
import io.github.realyusufismail.harrypotter.capabilities.SpellKnowledgeHelper;
import io.github.realyusufismail.yusufcore.client.light.ClientLights;
import io.github.realyusufismail.harrypotter.client.gui.WandHintOverlay;
import io.github.realyusufismail.harrypotter.spells.Spell;
import io.github.realyusufismail.harrypotter.spells.SpellRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Spell selection screen shown when shift+right-clicking a wand.
 * Displays all known spells in a vertical list and allows selection.
 */
public class SpellSelectorScreen extends Screen {

    private static final int SPELL_SLOT_WIDTH = 200;
    private static final int SPELL_SLOT_HEIGHT = 30;
    private static final int SPELL_SLOT_PADDING = 5;
    private static final int LIST_TOP = 36;
    private static final int LIST_BOTTOM_MARGIN = 36;
    private static final int PANEL_MARGIN = 8;
    private static final int TITLE_HEIGHT = 16;
    private static final int PANEL_PADDING = 10;
    private static final int HINT_GAP = 6;
    private static final int MARK_SIZE = 16;
    private static final int INK = 0xFF2C180C;
    private static final int FADED_INK = 0xFF54361E;
    private static final int MANA_INK = 0xFF1E326E;
    private static final ResourceLocation PANEL = sprite("selector/panel");
    private static final ResourceLocation SLOT = sprite("selector/slot");
    private static final ResourceLocation SLOT_HOVERED = sprite("selector/slot_hovered");
    private static final ResourceLocation SLOT_SELECTED = sprite("selector/slot_selected");

    private final Player player;
    private final List<SpellSlot> spellSlots = new ArrayList<>();
    private int selectedIndex = -1;
    private int hoveredIndex = -1;
    private int scroll;
    private int maxScroll;
    private int listStart;
    private int shownHeight;

    public SpellSelectorScreen(Player player) {
        super(Component.literal("Select Spell"));
        this.player = player;
    }

    private static ResourceLocation sprite(String path) {
        return ResourceLocation.fromNamespaceAndPath(HarryPotterMod.MODID, path);
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        // Render a clean dark overlay without blur
        graphics.fill(0, 0, this.width, this.height, 0xD0000000);
        int top = listStart - TITLE_HEIGHT - PANEL_PADDING;
        graphics.blitSprite(PANEL, (this.width - SPELL_SLOT_WIDTH) / 2 - PANEL_MARGIN, top,
                SPELL_SLOT_WIDTH + 2 * PANEL_MARGIN, hintY() + this.font.lineHeight + PANEL_PADDING / 2 - top);
    }

    @Override
    protected void init() {
        super.init();
        spellSlots.clear();

        // Get all known spells
        Set<String> knownSpells = SpellKnowledgeHelper.getSpellKnowledge(player).getKnownSpells();
        List<String> spellList = new ArrayList<>(knownSpells);
        spellList.sort(String::compareTo); // Alphabetical order

        // Get currently selected spell
        String currentlySelected = io.github.realyusufismail.harrypotter.capabilities.SelectedSpellHelper.getSelectedSpell(player);

        // Calculate vertical list layout (centered)
        int totalHeight = spellList.size() * (SPELL_SLOT_HEIGHT + SPELL_SLOT_PADDING) - SPELL_SLOT_PADDING;
        int startX = (this.width - SPELL_SLOT_WIDTH) / 2;
        int startY = LIST_TOP + Math.max(0, listHeight() - totalHeight) / 2;
        maxScroll = Math.max(0, totalHeight - listHeight());
        listStart = startY;
        shownHeight = Math.max(0, Math.min(totalHeight, listHeight()));

        // Create spell slots in vertical list
        for (int i = 0; i < spellList.size(); i++) {
            String spellId = spellList.get(i);
            Spell spell = SpellRegistry.getSpell(spellId).orElse(null);

            int x = startX;
            int y = startY + (i * (SPELL_SLOT_HEIGHT + SPELL_SLOT_PADDING));

            spellSlots.add(new SpellSlot(spellId, spell, x, y, i));

            // Mark currently selected spell
            if (spellId.equals(currentlySelected)) {
                selectedIndex = i;
            }
        }

        if (selectedIndex >= 0) {
            scroll = selectedIndex * (SPELL_SLOT_HEIGHT + SPELL_SLOT_PADDING) - (listHeight() - SPELL_SLOT_HEIGHT) / 2;
        }
        scrollBy(0);

        int buttonWidth = Math.min((this.width - SPELL_SLOT_WIDTH) / 2 - PANEL_MARGIN - 4, 110);
        Button wandLight = new PaperButton(this.width - buttonWidth - 4, this.height - 24, buttonWidth, 20,
                Component.empty(), button -> {
            ClientLights.cycleMode();
            labelWandLight(button);
        });
        labelWandLight(wandLight);
        addRenderableWidget(wandLight);

        Button wandWindow = new PaperButton(this.width - buttonWidth - 4, this.height - 48, buttonWidth, 20,
                Component.empty(), button -> {
            WandHintOverlay.toggle();
            labelWandWindow(button);
        });
        labelWandWindow(wandWindow);
        addRenderableWidget(wandWindow);
    }

    private int listHeight() {
        return this.height - LIST_TOP - LIST_BOTTOM_MARGIN;
    }

    private void scrollBy(int pixels) {
        scroll = Mth.clamp(scroll + pixels, 0, maxScroll);
    }

    private int slotAt(double mouseX, double mouseY) {
        if (mouseY < LIST_TOP || mouseY >= LIST_TOP + listHeight()) {
            return -1;
        }
        for (int i = 0; i < spellSlots.size(); i++) {
            if (spellSlots.get(i).isMouseOver((int) mouseX, (int) mouseY + scroll)) {
                return i;
            }
        }
        return -1;
    }

    private void renderScrollBar(GuiGraphics graphics) {
        int x = (this.width + SPELL_SLOT_WIDTH) / 2 + 4;
        int length = Math.max(10, listHeight() * listHeight() / (listHeight() + maxScroll));
        int y = LIST_TOP + (listHeight() - length) * scroll / maxScroll;
        graphics.fill(x, LIST_TOP, x + 3, LIST_TOP + listHeight(), 0xFFA5865A);
        graphics.fill(x, y, x + 3, y + length, INK);
    }

    private void labelWandLight(Button button) {
        Component mode = Component.translatable("gui.harrypottermod.wand_light." + ClientLights.mode().id());
        Component label = Component.translatable("gui.harrypottermod.wand_light", mode);
        button.setMessage(this.font.width(label) + 8 <= button.getWidth() ? label : mode);
        button.setTooltip(Tooltip.create(label));
    }

    private void labelWandWindow(Button button) {
        Component state = Component.translatable(
                "gui.harrypottermod.wand_window." + (WandHintOverlay.isShown() ? "on" : "off"));
        Component label = Component.translatable("gui.harrypottermod.wand_window", state);
        button.setMessage(this.font.width(label) + 8 <= button.getWidth() ? label
                : Component.translatable("gui.harrypottermod.wand_window.short", state));
        button.setTooltip(Tooltip.create(label));
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);

        drawCentred(graphics, Component.literal("SELECT SPELL").withStyle(style -> style.withBold(true)),
                listStart - TITLE_HEIGHT);

        // Check which slot is hovered
        hoveredIndex = slotAt(mouseX, mouseY);

        // Render spell slots
        graphics.enableScissor(0, LIST_TOP, this.width, LIST_TOP + listHeight());
        graphics.pose().pushPose();
        graphics.pose().translate(0, -scroll, 0);
        for (int i = 0; i < spellSlots.size(); i++) {
            SpellSlot slot = spellSlots.get(i);
            boolean isHovered = i == hoveredIndex;
            boolean isSelected = i == selectedIndex;
            slot.render(graphics, this.font, isHovered, isSelected);
        }
        graphics.pose().popPose();
        graphics.disableScissor();
        if (maxScroll > 0) {
            renderScrollBar(graphics);
        }

        // Render tooltip if hovering over a spell
        if (hoveredIndex >= 0 && hoveredIndex < spellSlots.size()) {
            SpellSlot hoveredSlot = spellSlots.get(hoveredIndex);
            graphics.renderComponentTooltip(this.font, hoveredSlot.getTooltip(), mouseX, mouseY);
        }

        drawCentred(graphics, Component.literal("Click to select spell • ESC to close"), hintY());
    }

    private int hintY() {
        return listStart + shownHeight + HINT_GAP;
    }

    private void drawCentred(GuiGraphics graphics, Component text, int y) {
        graphics.drawString(this.font, text, (this.width - this.font.width(text)) / 2, y, INK, false);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) { // Left click
            // Check if clicked on a spell slot
            int clicked = slotAt(mouseX, mouseY);
            if (clicked >= 0) {
                selectedIndex = clicked;
                onSpellSelected(spellSlots.get(clicked).spellId);
                return true;
            }
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        scrollBy((int) Math.round(-scrollY * (SPELL_SLOT_HEIGHT + SPELL_SLOT_PADDING)));
        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        // Close on ESC
        if (keyCode == 256) { // ESC key
            this.onClose();
            return true;
        }

        // Number keys 1-9 for quick selection
        if (keyCode >= 49 && keyCode <= 57) { // Keys 1-9
            int index = keyCode - 49; // Convert to 0-8
            if (index < spellSlots.size()) {
                selectedIndex = index;
                onSpellSelected(spellSlots.get(index).spellId);
                return true;
            }
        }

        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    private void onSpellSelected(String spellId) {
        // Send packet to server to set selected spell
        io.github.realyusufismail.harrypotter.network.PacketHandler.sendToServer(
                new io.github.realyusufismail.harrypotter.network.SelectSpellPacket(spellId)
        );

        // Show confirmation message
        if (minecraft != null && minecraft.player != null) {
            minecraft.player.displayClientMessage(
                    Component.literal("§aSelected spell: ")
                            .append(SpellRegistry.getDisplayName(spellId).copy().withStyle(ChatFormatting.YELLOW)),
                    true
            );
        }

        // Close the screen
        this.onClose();
    }

    @Override
    public boolean isPauseScreen() {
        return false; // Don't pause the game
    }

    /**
     * Represents a single spell slot in the selection grid.
     */
    private static class SpellSlot {
        private final String spellId;
        private final Spell spell;
        private final int x, y;
        private final int index;

        public SpellSlot(String spellId, Spell spell, int x, int y, int index) {
            this.spellId = spellId;
            this.spell = spell;
            this.x = x;
            this.y = y;
            this.index = index;
        }

        public boolean isMouseOver(int mouseX, int mouseY) {
            return mouseX >= x && mouseX < x + SPELL_SLOT_WIDTH &&
                   mouseY >= y && mouseY < y + SPELL_SLOT_HEIGHT;
        }

        public void render(GuiGraphics graphics, net.minecraft.client.gui.Font font, boolean hovered, boolean selected) {
            ResourceLocation background = selected ? SLOT_SELECTED : hovered ? SLOT_HOVERED : SLOT;
            graphics.blitSprite(background, x, y, SPELL_SLOT_WIDTH, SPELL_SLOT_HEIGHT);

            int textY = y + (SPELL_SLOT_HEIGHT - font.lineHeight) / 2;

            // Show number for quick selection (1-9) on the left
            if (index < 9) {
                graphics.drawString(font, "[" + (index + 1) + "]", x + 8, textY, FADED_INK, false);
            }

            if (spell != null) {
                graphics.blitSprite(SpellSelectorScreen.sprite("spell/" + spellId), x + 24,
                        y + (SPELL_SLOT_HEIGHT - MARK_SIZE) / 2, MARK_SIZE, MARK_SIZE);
            }

            Component spellName = Component.translatable("spell.harrypottermod." + spellId)
                    .withStyle(style -> style.withBold(selected));
            graphics.drawString(font, spellName, x + 46, textY, INK, false);

            // Show mana cost on the right
            if (spell != null) {
                String manaCost = spell.getManaCost() + " ✦";
                int costX = x + SPELL_SLOT_WIDTH - font.width(manaCost) - 10;
                graphics.drawString(font, manaCost, costX, textY, MANA_INK, false);
            }
        }

        private List<String> splitText(String text, net.minecraft.client.gui.Font font, int maxWidth) {
            List<String> lines = new ArrayList<>();
            String[] words = text.split(" ");
            StringBuilder currentLine = new StringBuilder();

            for (String word : words) {
                String testLine = currentLine.length() == 0 ? word : currentLine + " " + word;
                if (font.width(testLine) <= maxWidth) {
                    currentLine = new StringBuilder(testLine);
                } else {
                    if (currentLine.length() > 0) {
                        lines.add(currentLine.toString());
                    }
                    currentLine = new StringBuilder(word);
                }
            }

            if (currentLine.length() > 0) {
                lines.add(currentLine.toString());
            }

            return lines.isEmpty() ? List.of(text) : lines;
        }

        public List<Component> getTooltip() {
            List<Component> tooltip = new ArrayList<>();

            if (spell != null) {
                tooltip.add(spell.getDisplayName().copy().withStyle(ChatFormatting.GOLD));
                tooltip.add(Component.literal(""));
                tooltip.add(Component.literal("§7Mana Cost: §b" + spell.getManaCost()));
                tooltip.add(Component.literal("§7Cooldown: §b" + (spell.getCooldownTicks() / 20.0) + "s"));
                tooltip.add(Component.literal("§7Type: §e" + spell.getType().name()));
                tooltip.add(Component.literal(""));
                tooltip.add(spell.getDescription());
                tooltip.add(Component.literal(""));
                tooltip.add(Component.literal("§eClick to select this spell"));
            } else {
                tooltip.add(Component.literal("§6" + spellId.toUpperCase()));
                tooltip.add(Component.literal("§7Unknown spell"));
            }

            return tooltip;
        }
    }
}

