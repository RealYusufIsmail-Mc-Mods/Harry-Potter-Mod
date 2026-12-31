package io.github.realyusufismail.harrypotter.gui;

import io.github.realyusufismail.harrypotter.HarryPotterMod;
import io.github.realyusufismail.harrypotter.advancements.WizardAdvancement;
import io.github.realyusufismail.harrypotter.capabilities.SpellKnowledgeHelper;
import io.github.realyusufismail.harrypotter.handbook.HandbookContent;
import io.github.realyusufismail.harrypotter.handbook.HandbookEntry;
import io.github.realyusufismail.harrypotter.handbook.HandbookLayout;
import io.github.realyusufismail.harrypotter.handbook.HandbookTab;
import io.github.realyusufismail.harrypotter.network.OpenHandbookPacket;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementNode;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientAdvancements;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class HandbookScreen extends Screen implements ClientAdvancements.Listener {
    static final int INK = 0xFF2C180C;
    static final int FADED_INK = 0xFF54361E;
    static final int MANA_INK = 0xFF1E326E;
    static final int DONE_INK = 0xFF1F4A14;
    private static final int CHOSEN_ROW = 0x50785020;
    private static final int HOVERED_ROW = 0x28785020;
    private static final int TRACK = 0x4054361E;
    private static final int BOOK_WIDTH = 300;
    private static final int BOOK_HEIGHT = 200;
    private static final int TAB_SIZE = 24;
    private static final int TAB_STEP = 26;
    private static final int TAB_REACH = 14;
    private static final int CHOSEN_REACH = 18;
    private static final int LIST_TOP = HandbookLayout.TEXT_TOP + 16;
    private static final int ROW = 16;
    private static final int ROWS = (HandbookLayout.TEXT_TOP + HandbookLayout.TEXT_HEIGHT - LIST_TOP) / ROW;
    private static final int NAME_LEFT = 19;
    private static final int NAME_WIDTH = HandbookLayout.TEXT_WIDTH - NAME_LEFT;
    private static final String ELLIPSIS = "...";
    private static final ResourceLocation BOOK = sprite("handbook/book");

    private static HandbookTab openTab = HandbookTab.START;
    private static final Map<HandbookTab, String> CHOSEN = new EnumMap<>(HandbookTab.class);

    private final Set<WizardAdvancement> done = EnumSet.noneOf(WizardAdvancement.class);
    private final Map<String, HandbookEntry> entries = new LinkedHashMap<>();
    private final HandbookScroll listScroll = new HandbookScroll();
    private final HandbookScroll entryScroll = new HandbookScroll();
    private List<HandbookEntry> list = List.of();
    private List<FormattedCharSequence> heading = List.of();
    private HandbookEntry entry;
    private HandbookEntryView view;
    private int page;
    private int left;
    private int top;
    private int bodyTop;
    private double wheel;

    private HandbookScreen(int page) {
        super(Component.translatable("item.harrypottermod.wizards_handbook"));
        this.page = page;
    }

    public static void open(int page) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player != null) {
            minecraft.setScreen(new HandbookScreen(page));
            playTurn(minecraft);
        }
    }

    @Override
    protected void init() {
        left = (width - BOOK_WIDTH + CHOSEN_REACH) / 2;
        top = (height - BOOK_HEIGHT) / 2;
        entries.clear();
        HandbookContent.entries().forEach(each -> entries.put(each.id(), each));
        if (page != OpenHandbookPacket.LAST_PLACE) {
            List<HandbookEntry> all = List.copyOf(entries.values());
            HandbookEntry asked = all.get(Mth.clamp(page, 0, all.size() - 1));
            openTab = asked.tab();
            CHOSEN.put(openTab, asked.id());
            page = OpenHandbookPacket.LAST_PLACE;
        }
        view = null;
        done.clear();
        minecraft.player.connection.getAdvancements().setListener(this);
        show();
    }

    @Override
    public void removed() {
        minecraft.player.connection.getAdvancements().setListener(null);
    }

    private boolean knows(String spell) {
        return SpellKnowledgeHelper.knowsSpell(minecraft.player, spell);
    }

    private void show() {
        String before = entry == null ? null : entry.id();
        int row = entryScroll.first();
        List<HandbookEntry> tab = new ArrayList<>(entries.values().stream()
                .filter(each -> each.tab() == openTab)
                .toList());
        if (openTab == HandbookTab.SPELLS) {
            tab.sort(Comparator.comparing(each -> !knows(each.spell())));
        }
        list = tab;
        if (entry != null && entry.tab() != openTab) {
            listScroll.to(0);
        }
        entry = entries.get(CHOSEN.get(openTab));
        if (entry == null) {
            entry = list.getFirst();
            CHOSEN.put(openTab, entry.id());
        }
        listScroll.place(left + HandbookLayout.LEFT_TEXT + HandbookLayout.TEXT_WIDTH + 1, top + LIST_TOP,
                ROWS * ROW, list.size(), Math.max(0, list.size() - ROWS));
        listScroll.reveal(list.indexOf(entry), ROWS);
        heading = font.split(entry.title().copy().withStyle(style -> style.withBold(true)),
                HandbookLayout.TEXT_WIDTH - HandbookLayout.TITLE_INDENT);
        bodyTop = HandbookLayout.TEXT_TOP + Math.max(ROW, heading.size() * 10) + 6;
        build();
        if (entry.id().equals(before)) {
            entryScroll.to(row);
            return;
        }
        entryScroll.to(0);
        if (view.visible(0, bodyHeight()).size() <= view.revealed()) {
            entryScroll.to(view.revealed() - 1);
        }
    }

    private void build() {
        view = new HandbookEntryView(font, entry, entries, done, this::knows);
        entryScroll.place(left + HandbookLayout.RIGHT_TEXT + HandbookLayout.TEXT_WIDTH + 1, top + bodyTop,
                bodyHeight(), view.size(), view.last(bodyHeight()));
    }

    private int bodyHeight() {
        return HandbookLayout.TEXT_TOP + HandbookLayout.TEXT_HEIGHT - bodyTop;
    }

    private void go(String id) {
        HandbookEntry to = entries.get(id);
        if (to != null && to != entry) {
            openTab = to.tab();
            CHOSEN.put(openTab, id);
            changed();
        }
    }

    private void turnTo(HandbookTab tab) {
        if (tab != openTab) {
            openTab = tab;
            changed();
        }
    }

    private void changed() {
        show();
        playTurn(minecraft);
        triggerImmediateNarration(false);
    }

    private void step(int by) {
        go(list.get(Mth.clamp(list.indexOf(entry) + by, 0, list.size() - 1)).id());
        listScroll.reveal(list.indexOf(entry), ROWS);
    }

    private static void playTurn(Minecraft minecraft) {
        minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BOOK_PAGE_TURN, 1.0f));
    }

    @Override
    public Component getNarrationMessage() {
        return CommonComponents.joinForNarration(title, openTab.title(), entry.title());
    }

    private int tabX(HandbookTab tab) {
        return left - (tab == openTab ? CHOSEN_REACH : TAB_REACH);
    }

    private int tabY(HandbookTab tab) {
        return top + HandbookLayout.TEXT_TOP + tab.ordinal() * TAB_STEP;
    }

    private @Nullable HandbookTab tabAt(double mouseX, double mouseY) {
        for (HandbookTab tab : HandbookTab.values()) {
            if (mouseX >= tabX(tab) && mouseX < left + 6 && mouseY >= tabY(tab) && mouseY < tabY(tab) + TAB_SIZE) {
                return tab;
            }
        }
        return null;
    }

    private @Nullable HandbookEntry listedAt(double mouseX, double mouseY) {
        double x = mouseX - left - HandbookLayout.LEFT_TEXT;
        double y = mouseY - top - LIST_TOP;
        if (x < -2 || x >= HandbookLayout.TEXT_WIDTH || y < 0 || y >= ROWS * ROW) {
            return null;
        }
        int at = listScroll.first() + (int) y / ROW;
        return at < list.size() ? list.get(at) : null;
    }

    private @Nullable HandbookEntryView.Placed rowAt(double mouseX, double mouseY) {
        double x = mouseX - left - HandbookLayout.RIGHT_TEXT;
        double y = mouseY - top - bodyTop;
        if (x < 0 || x >= HandbookLayout.TEXT_WIDTH) {
            return null;
        }
        return view.visible(entryScroll.first(), bodyHeight()).stream()
                .filter(placed -> y >= placed.y() && y < placed.y() + placed.row().height())
                .findFirst()
                .orElse(null);
    }

    private int bodyX(double mouseX) {
        return (int) mouseX - left - HandbookLayout.RIGHT_TEXT;
    }

    private int bodyY(double mouseY, HandbookEntryView.Placed placed) {
        return (int) mouseY - top - bodyTop - placed.y();
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, width, height, 0xB0000000);
        graphics.blitSprite(BOOK, left, top, BOOK_WIDTH, BOOK_HEIGHT);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        drawTabs(graphics);
        drawList(graphics, mouseX, mouseY);
        drawEntry(graphics, mouseX, mouseY);
        drawTooltip(graphics, mouseX, mouseY);
    }

    private void drawTabs(GuiGraphics graphics) {
        for (HandbookTab tab : HandbookTab.values()) {
            graphics.blitSprite(sprite(tab == openTab ? "handbook/tab_chosen" : "handbook/tab"), tabX(tab),
                    tabY(tab), TAB_SIZE, TAB_SIZE);
            graphics.renderItem(tab.icon(), tabX(tab) + 3, tabY(tab) + 4);
        }
    }

    private void drawList(GuiGraphics graphics, int mouseX, int mouseY) {
        int x = left + HandbookLayout.LEFT_TEXT;
        Component name = openTab.title().copy().withStyle(style -> style.withBold(true));
        graphics.drawString(font, name, x + (HandbookLayout.TEXT_WIDTH - font.width(name)) / 2,
                top + HandbookLayout.TEXT_TOP, INK, false);
        rule(graphics, x, top + HandbookLayout.TEXT_TOP + 11);
        HandbookEntry hovered = listedAt(mouseX, mouseY);
        for (int i = listScroll.first(); i < Math.min(list.size(), listScroll.first() + ROWS); i++) {
            HandbookEntry listed = list.get(i);
            int y = top + LIST_TOP + (i - listScroll.first()) * ROW;
            if (listed == entry || listed == hovered) {
                graphics.fill(x - 2, y, x + HandbookLayout.TEXT_WIDTH, y + ROW,
                        listed == entry ? CHOSEN_ROW : HOVERED_ROW);
            }
            drawIcon(graphics, listed, x, y, 12);
            boolean unknown = listed.spell() != null && !knows(listed.spell());
            graphics.drawString(font, shortened(listed.title()), x + NAME_LEFT, y + 4, unknown ? FADED_INK : INK,
                    false);
        }
        listScroll.draw(graphics, TRACK);
    }

    private String shortened(Component name) {
        String full = name.getString();
        if (font.width(full) <= NAME_WIDTH) {
            return full;
        }
        return font.plainSubstrByWidth(full, NAME_WIDTH - font.width(ELLIPSIS)).stripTrailing() + ELLIPSIS;
    }

    private static void drawIcon(GuiGraphics graphics, HandbookEntry entry, int x, int y, int mark) {
        if (entry.spell() != null) {
            int inset = (ROW - mark) / 2;
            graphics.blitSprite(HandbookEntryView.spellMark(entry.spell()), x + inset, y + inset, mark, mark);
        } else {
            graphics.renderItem(entry.icon(), x, y);
        }
    }

    private void drawEntry(GuiGraphics graphics, int mouseX, int mouseY) {
        int x = left + HandbookLayout.RIGHT_TEXT;
        int y = top + HandbookLayout.TEXT_TOP;
        drawIcon(graphics, entry, x, y, ROW);
        int down = heading.size() == 1 ? 4 : 0;
        for (FormattedCharSequence line : heading) {
            graphics.drawString(font, line, x + HandbookLayout.TITLE_INDENT, y + down, INK, false);
            down += 10;
        }
        rule(graphics, x, top + bodyTop - 4);
        HandbookEntryView.Placed hovered = rowAt(mouseX, mouseY);
        for (HandbookEntryView.Placed placed : view.visible(entryScroll.first(), bodyHeight())) {
            int at = top + bodyTop + placed.y();
            boolean over = placed.equals(hovered);
            if (over && placed.row().target().at(bodyX(mouseX), bodyY(mouseY, placed)) != null) {
                graphics.fill(x - 2, at - 1, x + HandbookLayout.TEXT_WIDTH, at + placed.row().height(), HOVERED_ROW);
            }
            placed.row().drawing().draw(graphics, x, at, over);
        }
        entryScroll.draw(graphics, TRACK);
    }

    private static void rule(GuiGraphics graphics, int x, int y) {
        graphics.fill(x + 10, y, x + HandbookLayout.TEXT_WIDTH - 10, y + 1, FADED_INK);
    }

    private void drawTooltip(GuiGraphics graphics, int mouseX, int mouseY) {
        HandbookTab tab = tabAt(mouseX, mouseY);
        HandbookEntry listed = listedAt(mouseX, mouseY);
        HandbookEntryView.Placed placed = rowAt(mouseX, mouseY);
        if (tab != null) {
            graphics.renderTooltip(font, tab.title(), mouseX, mouseY);
        } else if (listed != null && font.width(listed.title()) > NAME_WIDTH) {
            graphics.renderTooltip(font, listed.title(), mouseX, mouseY);
        } else if (placed != null) {
            ItemStack stack = placed.row().stack().at(bodyX(mouseX), bodyY(mouseY, placed));
            if (!stack.isEmpty()) {
                graphics.renderTooltip(font, stack, mouseX, mouseY);
            }
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            return super.mouseClicked(mouseX, mouseY, button);
        }
        HandbookTab tab = tabAt(mouseX, mouseY);
        HandbookEntry listed = listedAt(mouseX, mouseY);
        HandbookEntryView.Placed placed = rowAt(mouseX, mouseY);
        if (tab != null) {
            turnTo(tab);
        } else if (listScroll.press(mouseX, mouseY) || entryScroll.press(mouseX, mouseY)) {
            return true;
        } else if (listed != null) {
            go(listed.id());
        } else if (placed != null) {
            String target = placed.row().target().at(bodyX(mouseX), bodyY(mouseY, placed));
            if (target != null) {
                go(target);
            }
        }
        return true;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        return listScroll.drag(mouseY) || entryScroll.drag(mouseY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        listScroll.release();
        entryScroll.release();
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        wheel += scrollY;
        int steps = (int) wheel;
        wheel -= steps;
        if (mouseX < left + BOOK_WIDTH / 2.0) {
            listScroll.by(-steps);
        } else {
            entryScroll.by(-steps * 2);
        }
        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        switch (keyCode) {
            case GLFW.GLFW_KEY_UP -> step(-1);
            case GLFW.GLFW_KEY_DOWN -> step(1);
            case GLFW.GLFW_KEY_LEFT -> turnTo(HandbookTab.values()[Math.max(0, openTab.ordinal() - 1)]);
            case GLFW.GLFW_KEY_RIGHT -> turnTo(HandbookTab.values()[Math.min(HandbookTab.values().length - 1,
                    openTab.ordinal() + 1)]);
            case GLFW.GLFW_KEY_PAGE_UP -> entryScroll.by(-4);
            case GLFW.GLFW_KEY_PAGE_DOWN -> entryScroll.by(4);
            case GLFW.GLFW_KEY_HOME -> {
                CHOSEN.put(HandbookTab.START, HandbookContent.NEXT_STEPS);
                openTab = HandbookTab.START;
                changed();
            }
            default -> {
                if (!minecraft.options.keyInventory.matches(keyCode, scanCode)) {
                    return super.keyPressed(keyCode, scanCode, modifiers);
                }
                onClose();
            }
        }
        return true;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void onUpdateAdvancementProgress(AdvancementNode node, AdvancementProgress progress) {
        for (WizardAdvancement step : WizardAdvancement.values()) {
            if (step.id().equals(node.holder().id()) && (progress.isDone() ? done.add(step) : done.remove(step))
                    && view != null) {
                build();
            }
        }
    }

    @Override
    public void onAdvancementsCleared() {
        done.clear();
        if (view != null) {
            build();
        }
    }

    private void forget(AdvancementNode node) {
        if (done.removeIf(step -> step.id().equals(node.holder().id())) && view != null) {
            build();
        }
    }

    @Override
    public void onSelectedTabChanged(@Nullable AdvancementHolder advancement) {
    }

    @Override
    public void onAddAdvancementRoot(AdvancementNode node) {
    }

    @Override
    public void onRemoveAdvancementRoot(AdvancementNode node) {
        forget(node);
    }

    @Override
    public void onAddAdvancementTask(AdvancementNode node) {
    }

    @Override
    public void onRemoveAdvancementTask(AdvancementNode node) {
        forget(node);
    }

    private static ResourceLocation sprite(String path) {
        return ResourceLocation.fromNamespaceAndPath(HarryPotterMod.MODID, path);
    }
}
