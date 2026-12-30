package io.github.realyusufismail.harrypotter.gui;

import io.github.realyusufismail.harrypotter.HarryPotterMod;
import io.github.realyusufismail.harrypotter.items.HandbookPages;
import io.github.realyusufismail.harrypotter.network.OpenHandbookPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

public class HandbookScreen extends Screen {
    private static final int BOOK_WIDTH = 300;
    private static final int BOOK_HEIGHT = 200;
    private static final int BUTTON_HEIGHT = 18;
    private static final int LEFT_TEXT = 20;
    private static final int RIGHT_TEXT = 160;
    private static final int TEXT_TOP = 14;
    private static final int TEXT_WIDTH = 120;
    private static final int TEXT_HEIGHT = 158;
    private static final int LINE_HEIGHT = 10;
    private static final int ITEM_INDENT = 20;
    private static final int ICON_STEP = 20;
    private static final int GAP = 5;
    private static final int ARROW_WIDTH = 18;
    private static final int ARROW_HEIGHT = 12;
    private static final int ARROW_Y = 174;
    private static final int BACK_X = 16;
    private static final int NEXT_X = BOOK_WIDTH - BACK_X - ARROW_WIDTH;
    private static final int INK = 0xFF2C180C;
    private static final int FADED_INK = 0xFF54361E;
    private static final int MANA_INK = 0xFF1E326E;
    private static final ResourceLocation BOOK = sprite("handbook/book");

    private static int lastSpread;

    private final List<List<Placed>> pages = new ArrayList<>();
    private int chapter;
    private int spread;
    private int left;
    private int top;
    private int cursor;
    private double scrolled;

    private HandbookScreen(int chapter) {
        super(Component.translatable("item.harrypottermod.wizards_handbook"));
        this.chapter = chapter;
        this.spread = lastSpread;
    }

    public static void open(int chapter) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player != null) {
            minecraft.setScreen(new HandbookScreen(chapter));
            playTurn(minecraft);
        }
    }

    @Override
    protected void init() {
        left = (width - BOOK_WIDTH) / 2;
        top = Math.max(1, (height - BOOK_HEIGHT - BUTTON_HEIGHT - 2) / 2);
        layout();
        addRenderableWidget(new PaperButton((width - 90) / 2, top + BOOK_HEIGHT + 2, 90, BUTTON_HEIGHT,
                Component.translatable(HandbookPages.CONTENTS_BUTTON), button -> turn(-spread / 2)));
    }

    private void layout() {
        pages.clear();
        pages.add(new ArrayList<>());
        cursor = 0;
        List<Integer> starts = new ArrayList<>();
        for (HandbookPages.Chapter next : HandbookPages.chapters()) {
            newPageIfUsed();
            starts.add(pages.size() - 1);
            List<HandbookPages.Block> blocks = next.blocks();
            for (int i = 0; i < blocks.size(); i++) {
                if (blocks.get(i) instanceof HandbookPages.Text label && i + 1 < blocks.size()
                        && blocks.get(i + 1) instanceof HandbookPages.Icons) {
                    keepTogether(font.split(label.text(), TEXT_WIDTH).size() * LINE_HEIGHT + ICON_STEP);
                }
                flow(blocks.get(i));
            }
        }
        if (chapter != OpenHandbookPacket.LAST_PLACE) {
            spread = starts.get(Mth.clamp(chapter, 0, starts.size() - 1));
            chapter = OpenHandbookPacket.LAST_PLACE;
        }
        show(spread);
    }

    private void flow(HandbookPages.Block block) {
        switch (block) {
            case HandbookPages.Heading heading -> heading(heading.text());
            case HandbookPages.Text text -> {
                List<FormattedCharSequence> lines = font.split(text.text(), TEXT_WIDTH);
                keepTogether(lines.size() * LINE_HEIGHT);
                for (FormattedCharSequence line : lines) {
                    place(LINE_HEIGHT, textLine(line, 0, text.faded() ? FADED_INK : INK));
                }
            }
            case HandbookPages.ItemLine line -> itemLine(line);
            case HandbookPages.Icons icons -> icons(icons.items());
            case HandbookPages.Link link -> link(link);
            case HandbookPages.SpellTitle title -> spellTitle(title);
            case HandbookPages.Gap ignored -> cursor += cursor == 0 ? 0 : GAP;
            case HandbookPages.PageBreak ignored -> newPageIfUsed();
        }
    }

    private void newPageIfUsed() {
        if (!pages.getLast().isEmpty()) {
            pages.add(new ArrayList<>());
        }
        cursor = 0;
    }

    private void keepTogether(int height) {
        if (cursor + height > TEXT_HEIGHT && height <= TEXT_HEIGHT) {
            newPageIfUsed();
        }
    }

    private void place(int height, Element element) {
        keepTogether(height);
        pages.getLast().add(new Placed(cursor, height, element));
        cursor += height;
    }

    private Element textLine(FormattedCharSequence line, int indent, int colour) {
        return (graphics, x, y, hovered) -> graphics.drawString(font, line, x + indent, y, colour, false);
    }

    private void heading(Component text) {
        List<FormattedCharSequence> lines = font.split(text.copy().withStyle(style -> style.withBold(true)), TEXT_WIDTH);
        int height = lines.size() * LINE_HEIGHT + 6;
        place(height, (graphics, x, y, hovered) -> {
            for (int i = 0; i < lines.size(); i++) {
                FormattedCharSequence line = lines.get(i);
                graphics.drawString(font, line, x + (TEXT_WIDTH - font.width(line)) / 2, y + i * LINE_HEIGHT, INK,
                        false);
            }
            graphics.fill(x + 20, y + height - 5, x + TEXT_WIDTH - 20, y + height - 4, FADED_INK);
        });
    }

    private void itemLine(HandbookPages.ItemLine block) {
        List<FormattedCharSequence> name = font.split(block.name(), TEXT_WIDTH - ITEM_INDENT);
        List<FormattedCharSequence> detail = font.split(block.detail(), TEXT_WIDTH - ITEM_INDENT);
        keepTogether(Math.max(ICON_STEP, (name.size() + detail.size()) * LINE_HEIGHT));
        ItemStack stack = new ItemStack(block.item());
        int lines = name.size() + detail.size();
        for (int i = 0; i < lines; i++) {
            boolean first = i == 0;
            FormattedCharSequence line = i < name.size() ? name.get(i) : detail.get(i - name.size());
            Element text = textLine(line, ITEM_INDENT, i < name.size() ? INK : FADED_INK);
            place(LINE_HEIGHT, first ? withIcon(stack, text) : text);
        }
    }

    private Element withIcon(ItemStack stack, Element text) {
        return new Element() {
            @Override
            public void draw(GuiGraphics graphics, int x, int y, boolean hovered) {
                graphics.renderItem(stack, x, y);
                text.draw(graphics, x, y, hovered);
            }

            @Override
            public ItemStack itemAt(int x, int y) {
                return x >= 0 && x < 16 && y >= 0 && y < 16 ? stack : ItemStack.EMPTY;
            }
        };
    }

    private void icons(List<Item> items) {
        int perRow = TEXT_WIDTH / ICON_STEP;
        for (int start = 0; start < items.size(); start += perRow) {
            List<ItemStack> row = items.subList(start, Math.min(start + perRow, items.size())).stream()
                    .map(ItemStack::new).toList();
            int indent = (TEXT_WIDTH - row.size() * ICON_STEP) / 2 + 2;
            place(ICON_STEP, new Element() {
                @Override
                public void draw(GuiGraphics graphics, int x, int y, boolean hovered) {
                    for (int i = 0; i < row.size(); i++) {
                        graphics.renderItem(row.get(i), x + indent + i * ICON_STEP, y + 1);
                    }
                }

                @Override
                public ItemStack itemAt(int x, int y) {
                    int at = Math.floorDiv(x - indent, ICON_STEP);
                    boolean inside = at >= 0 && at < row.size() && x - indent - at * ICON_STEP < 16 && y >= 1 && y < 17;
                    return inside ? row.get(at) : ItemStack.EMPTY;
                }
            });
        }
    }

    private void link(HandbookPages.Link link) {
        int indent = link.spell() == null ? 0 : 11;
        List<FormattedCharSequence> plain = font.split(link.text(), TEXT_WIDTH - indent);
        List<FormattedCharSequence> underlined = font.split(
                link.text().copy().withStyle(style -> style.withUnderlined(true)), TEXT_WIDTH - indent);
        int height = plain.size() * LINE_HEIGHT + 1;
        place(height, new Element() {
            @Override
            public void draw(GuiGraphics graphics, int x, int y, boolean hovered) {
                if (link.spell() != null) {
                    graphics.blitSprite(sprite("spell/" + link.spell()), x, y, 8, 8);
                }
                List<FormattedCharSequence> lines = hovered ? underlined : plain;
                for (int i = 0; i < lines.size(); i++) {
                    graphics.drawString(font, lines.get(i), x + indent, y + i * LINE_HEIGHT,
                            hovered ? MANA_INK : INK, false);
                }
            }

            @Override
            public int link() {
                return link.page();
            }
        });
    }

    private void spellTitle(HandbookPages.SpellTitle title) {
        List<FormattedCharSequence> lines = new ArrayList<>(font.split(
                title.name().copy().withStyle(style -> style.withBold(true)), TEXT_WIDTH - 36));
        int nameLines = lines.size();
        lines.addAll(font.split(title.mana(), TEXT_WIDTH - 36));
        lines.addAll(font.split(title.cooldown(), TEXT_WIDTH - 36));
        place(Math.max(32, lines.size() * LINE_HEIGHT) + 4, (graphics, x, y, hovered) -> {
            graphics.blitSprite(sprite("spell/" + title.spell()), x, y, 32, 32);
            int textTop = y + Math.max(0, 32 - lines.size() * LINE_HEIGHT) / 2 + 1;
            for (int i = 0; i < lines.size(); i++) {
                graphics.drawString(font, lines.get(i), x + 36, textTop + i * LINE_HEIGHT,
                        i < nameLines ? INK : FADED_INK, false);
            }
        });
    }

    private void show(int page) {
        spread = Mth.clamp(page, 0, pages.size() - 1) / 2 * 2;
        lastSpread = spread;
    }

    private void turn(int spreads) {
        int before = spread;
        show(spread + spreads * 2);
        if (spread != before) {
            playTurn(minecraft);
        }
    }

    private static void playTurn(Minecraft minecraft) {
        minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BOOK_PAGE_TURN, 1.0f));
    }

    private boolean hasNext() {
        return spread + 2 < pages.size();
    }

    private boolean overArrow(double mouseX, double mouseY, int x) {
        return mouseX >= left + x && mouseX < left + x + ARROW_WIDTH
                && mouseY >= top + ARROW_Y && mouseY < top + ARROW_Y + ARROW_HEIGHT;
    }

    private Placed placedAt(double mouseX, double mouseY) {
        for (int side = 0; side < 2; side++) {
            double x = mouseX - left - (side == 0 ? LEFT_TEXT : RIGHT_TEXT);
            double y = mouseY - top - TEXT_TOP;
            if (spread + side < pages.size() && x >= 0 && x < TEXT_WIDTH) {
                for (Placed placed : pages.get(spread + side)) {
                    if (y >= placed.y() && y < placed.y() + placed.height()) {
                        return placed;
                    }
                }
            }
        }
        return null;
    }

    private int textX(double mouseX) {
        return left + (mouseX < left + BOOK_WIDTH / 2.0 ? LEFT_TEXT : RIGHT_TEXT);
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, width, height, 0xB0000000);
        graphics.blitSprite(BOOK, left, top, BOOK_WIDTH, BOOK_HEIGHT);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        Placed hovered = placedAt(mouseX, mouseY);
        for (int side = 0; side < 2 && spread + side < pages.size(); side++) {
            int x = left + (side == 0 ? LEFT_TEXT : RIGHT_TEXT);
            for (Placed placed : pages.get(spread + side)) {
                placed.element().draw(graphics, x, top + TEXT_TOP + placed.y(), placed == hovered);
            }
            String number = Integer.toString(spread + side + 1);
            graphics.drawString(font, number, x + (TEXT_WIDTH - font.width(number)) / 2, top + ARROW_Y + 2,
                    FADED_INK, false);
        }
        if (spread > 0) {
            drawArrow(graphics, "back", BACK_X, mouseX, mouseY);
        }
        if (hasNext()) {
            drawArrow(graphics, "next", NEXT_X, mouseX, mouseY);
        }
        if (hovered != null) {
            ItemStack stack = hovered.element().itemAt(mouseX - textX(mouseX), mouseY - top - TEXT_TOP - hovered.y());
            if (!stack.isEmpty()) {
                graphics.renderTooltip(font, stack, mouseX, mouseY);
            }
        }
    }

    private void drawArrow(GuiGraphics graphics, String name, int x, int mouseX, int mouseY) {
        String state = overArrow(mouseX, mouseY, x) ? name + "_hovered" : name;
        graphics.blitSprite(sprite("handbook/" + state), left + x, top + ARROW_Y, ARROW_WIDTH, ARROW_HEIGHT);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            if (spread > 0 && overArrow(mouseX, mouseY, BACK_X)) {
                turn(-1);
                return true;
            }
            if (hasNext() && overArrow(mouseX, mouseY, NEXT_X)) {
                turn(1);
                return true;
            }
            Placed placed = placedAt(mouseX, mouseY);
            if (placed != null && placed.element().link() >= 0) {
                chapter = placed.element().link();
                rebuildWidgets();
                playTurn(minecraft);
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        scrolled += scrollY;
        int steps = (int) scrolled;
        scrolled -= steps;
        turn(-Integer.signum(steps));
        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_LEFT || keyCode == GLFW.GLFW_KEY_PAGE_UP) {
            turn(-1);
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_RIGHT || keyCode == GLFW.GLFW_KEY_PAGE_DOWN) {
            turn(1);
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_HOME) {
            turn(-spread / 2);
            return true;
        }
        if (minecraft.options.keyInventory.matches(keyCode, scanCode)) {
            onClose();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private static ResourceLocation sprite(String path) {
        return ResourceLocation.fromNamespaceAndPath(HarryPotterMod.MODID, path);
    }

    private interface Element {
        void draw(GuiGraphics graphics, int x, int y, boolean hovered);

        default ItemStack itemAt(int x, int y) {
            return ItemStack.EMPTY;
        }

        default int link() {
            return -1;
        }
    }

    private record Placed(int y, int height, Element element) {
    }
}
