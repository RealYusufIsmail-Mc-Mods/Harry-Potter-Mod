package io.github.realyusufismail.harrypotter.gui;

import io.github.realyusufismail.harrypotter.capabilities.SpellKnowledgeHelper;
import io.github.realyusufismail.harrypotter.client.WandLight;
import io.github.realyusufismail.harrypotter.spells.Spell;
import io.github.realyusufismail.harrypotter.spells.SpellRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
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

    private final Player player;
    private final List<SpellSlot> spellSlots = new ArrayList<>();
    private int selectedIndex = -1;
    private int hoveredIndex = -1;

    public SpellSelectorScreen(Player player) {
        super(Component.literal("Select Spell"));
        this.player = player;
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        // Render a clean dark overlay without blur
        graphics.fill(0, 0, this.width, this.height, 0xD0000000);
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
        int startY = (this.height - totalHeight) / 2;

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

        int buttonWidth = Math.min((this.width - SPELL_SLOT_WIDTH) / 2 - 8, 110);
        Button wandLight = Button.builder(Component.empty(), button -> {
            WandLight.cycleMode();
            labelWandLight(button);
        }).bounds(this.width - buttonWidth - 4, this.height - 24, buttonWidth, 20).build();
        labelWandLight(wandLight);
        addRenderableWidget(wandLight);
    }

    private void labelWandLight(Button button) {
        Component mode = Component.translatable("gui.harrypottermod.wand_light." + WandLight.mode().id());
        Component label = Component.translatable("gui.harrypottermod.wand_light", mode);
        button.setMessage(this.font.width(label) + 8 <= button.getWidth() ? label : mode);
        button.setTooltip(Tooltip.create(label));
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        // Dark background overlay
        this.renderBackground(graphics, mouseX, mouseY, partialTick);

        // Title (use larger font for better visibility)
        graphics.drawCenteredString(this.font,
                Component.literal("SELECT SPELL").withStyle(style -> style.withBold(true)),
                this.width / 2, 20, 0xFFD700);

        // Check which slot is hovered
        hoveredIndex = -1;
        for (int i = 0; i < spellSlots.size(); i++) {
            SpellSlot slot = spellSlots.get(i);
            if (slot.isMouseOver(mouseX, mouseY)) {
                hoveredIndex = i;
                break;
            }
        }

        // Render spell slots
        for (int i = 0; i < spellSlots.size(); i++) {
            SpellSlot slot = spellSlots.get(i);
            boolean isHovered = i == hoveredIndex;
            boolean isSelected = i == selectedIndex;
            slot.render(graphics, this.font, isHovered, isSelected);
        }

        // Render tooltip if hovering over a spell
        if (hoveredIndex >= 0 && hoveredIndex < spellSlots.size()) {
            SpellSlot hoveredSlot = spellSlots.get(hoveredIndex);
            graphics.renderComponentTooltip(this.font, hoveredSlot.getTooltip(), mouseX, mouseY);
        }

        // Instructions at bottom
        graphics.drawCenteredString(this.font, "§7Click to select spell • ESC to close",
                this.width / 2, this.height - 30, 0xAAAAAA);

        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) { // Left click
            // Check if clicked on a spell slot
            for (int i = 0; i < spellSlots.size(); i++) {
                SpellSlot slot = spellSlots.get(i);
                if (slot.isMouseOver((int) mouseX, (int) mouseY)) {
                    selectedIndex = i;
                    onSpellSelected(slot.spellId);
                    return true;
                }
            }
        }

        return super.mouseClicked(mouseX, mouseY, button);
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
            // Background color
            int bgColor;
            if (selected) {
                bgColor = 0xFF4CAF50; // Green for selected
            } else if (hovered) {
                bgColor = 0xFF2196F3; // Blue for hovered
            } else {
                bgColor = 0xFF424242; // Gray default
            }

            // Draw slot background (rectangular for list)
            graphics.fill(x, y, x + SPELL_SLOT_WIDTH, y + SPELL_SLOT_HEIGHT, bgColor);

            // Draw border
            int borderColor = selected ? 0xFFFFEB3B : (hovered ? 0xFF64B5F6 : 0xFF757575);
            // Top border
            graphics.fill(x, y, x + SPELL_SLOT_WIDTH, y + 2, borderColor);
            // Bottom border
            graphics.fill(x, y + SPELL_SLOT_HEIGHT - 2, x + SPELL_SLOT_WIDTH, y + SPELL_SLOT_HEIGHT, borderColor);
            // Left border
            graphics.fill(x, y, x + 2, y + SPELL_SLOT_HEIGHT, borderColor);
            // Right border
            graphics.fill(x + SPELL_SLOT_WIDTH - 2, y, x + SPELL_SLOT_WIDTH, y + SPELL_SLOT_HEIGHT, borderColor);

            // Get translated spell name
            String translationKey = "spell.harrypottermod." + spellId;
            Component spellName = Component.translatable(translationKey);
            String displayName = spellName.getString();

            int textColor = selected ? 0xFFFFEB3B : 0xFFFFFFFF;

            // Show number for quick selection (1-9) on the left
            int textStartX = x + 10;
            if (index < 9) {
                String number = "§8[" + (index + 1) + "]";
                graphics.drawString(font, number, x + 4, y + (SPELL_SLOT_HEIGHT - font.lineHeight) / 2, 0xFFFFFFFF);
                // Move text start to the right to make room for number
                textStartX = x + 30;
            }

            // Draw spell name (left-aligned after the number)
            int textY = y + (SPELL_SLOT_HEIGHT - font.lineHeight) / 2;
            graphics.drawString(font, displayName, textStartX, textY, textColor);

            // Show mana cost on the right
            if (spell != null) {
                String manaCost = "§b" + spell.getManaCost() + " ✦";
                int costX = x + SPELL_SLOT_WIDTH - font.width(manaCost) - 10;
                graphics.drawString(font, manaCost, costX, textY, 0xFFFFFFFF);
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

