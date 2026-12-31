package io.github.realyusufismail.harrypotter.gui;

import com.mojang.math.Axis;
import io.github.realyusufismail.harrypotter.HarryPotterMod;
import io.github.realyusufismail.harrypotter.advancements.WizardAdvancement;
import io.github.realyusufismail.harrypotter.handbook.HandbookEntry;
import io.github.realyusufismail.harrypotter.handbook.HandbookLayout;
import io.github.realyusufismail.harrypotter.handbook.NextSteps;
import net.minecraft.Util;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;

final class HandbookEntryView {
    private static final int LINE = 10;
    private static final int GAP = 4;
    private static final int ICON = 16;
    private static final int TURN_MILLIS = 9000;
    private static final int HIGHLIGHT = 0x38785020;
    private static final Vector3f ALONG_THE_WAND = new Vector3f(1, -1, 0).normalize();

    private final Font font;
    private final Map<String, HandbookEntry> entries;
    private final List<Row> rows = new ArrayList<>();
    private int revealed;

    HandbookEntryView(Font font, HandbookEntry entry, Map<String, HandbookEntry> entries,
                      Set<WizardAdvancement> done, Predicate<String> known) {
        this.font = font;
        this.entries = entries;
        for (HandbookEntry.Block block : entry.blocks()) {
            switch (block) {
                case HandbookEntry.Block.Text text -> paragraph(text.text());
                case HandbookEntry.Block.Fact fact -> fact(fact.label(), fact.value(), fact.target());
                case HandbookEntry.Block.Link link -> link(link);
                case HandbookEntry.Block.Known spell -> fact(text("fact.known"),
                        text(known.test(spell.spell()) ? "known.yes" : "known.no"), null);
                case HandbookEntry.Block.Showcase showcase -> showcase(showcase.stack());
                case HandbookEntry.Block.Pictures pictures -> pictures(pictures);
                case HandbookEntry.Block.Goods goods -> goods(goods);
                case HandbookEntry.Block.Step step -> step(step, done);
            }
        }
    }

    int size() {
        return rows.size();
    }

    int revealed() {
        return revealed;
    }

    int last(int height) {
        int first = rows.size();
        int used = 0;
        while (first > 0 && used + rows.get(first - 1).height() <= height) {
            used += rows.get(--first).height();
            if (first > 0) {
                used += rows.get(first).space();
            }
        }
        return first;
    }

    List<Placed> visible(int first, int height) {
        List<Placed> placed = new ArrayList<>();
        int y = 0;
        for (int i = first; i < rows.size(); i++) {
            Row row = rows.get(i);
            y += i == first ? 0 : row.space();
            if (y + row.height() > height) {
                break;
            }
            placed.add(new Placed(y, row));
            y += row.height();
        }
        return placed;
    }

    private void add(int space, int height, Drawing drawing, @Nullable String target) {
        rows.add(new Row(space, height, drawing, (x, y) -> target, (x, y) -> ItemStack.EMPTY));
    }

    private void lines(Component text, int indent, int colour, int space, @Nullable String target) {
        List<FormattedCharSequence> lines = font.split(text, HandbookLayout.TEXT_WIDTH - indent);
        for (int i = 0; i < lines.size(); i++) {
            FormattedCharSequence line = lines.get(i);
            add(i == 0 ? space : 0, LINE, (graphics, x, y, hovered) ->
                    graphics.drawString(font, line, x + indent, y, colour, false), target);
        }
    }

    private void paragraph(Component text) {
        lines(text, 0, HandbookScreen.INK, GAP, null);
    }

    private void fact(Component label, Component value, @Nullable String target) {
        Component shown = target == null ? value : underlined(value);
        int colour = target == null ? HandbookScreen.INK : HandbookScreen.MANA_INK;
        int used = font.width(label) + font.width(" ");
        if (used + font.width(shown) <= HandbookLayout.TEXT_WIDTH) {
            add(GAP, LINE, (graphics, x, y, hovered) -> {
                graphics.drawString(font, label, x, y, HandbookScreen.FADED_INK, false);
                graphics.drawString(font, shown, x + used, y, colour, false);
            }, target);
        } else {
            lines(label, 0, HandbookScreen.FADED_INK, GAP, target);
            lines(shown, HandbookLayout.FACT_INDENT, colour, 0, target);
        }
    }

    private void link(HandbookEntry.Block.Link link) {
        HandbookEntry to = entries.get(link.target());
        List<FormattedCharSequence> lines = font.split(underlined(link.name()),
                HandbookLayout.TEXT_WIDTH - HandbookLayout.LINK_INDENT);
        for (int i = 0; i < lines.size(); i++) {
            FormattedCharSequence line = lines.get(i);
            boolean marked = i == 0;
            add(marked ? 2 : 0, LINE + 1, (graphics, x, y, hovered) -> {
                if (marked) {
                    mark(graphics, to, x, y - 1);
                }
                graphics.drawString(font, line, x + HandbookLayout.LINK_INDENT, y + 1, HandbookScreen.MANA_INK, false);
            }, link.target());
        }
    }

    private static void mark(GuiGraphics graphics, HandbookEntry entry, int x, int y) {
        if (entry.spell() != null) {
            graphics.blitSprite(spellMark(entry.spell()), x, y, 10, 10);
            return;
        }
        graphics.pose().pushPose();
        graphics.pose().translate(x, y, 0);
        graphics.pose().scale(0.625f, 0.625f, 1);
        graphics.renderItem(entry.icon(), 0, 0);
        graphics.pose().popPose();
    }

    private void showcase(ItemStack stack) {
        add(0, 36, (graphics, x, y, hovered) -> {
            float turn = Util.getMillis() % TURN_MILLIS * 360.0f / TURN_MILLIS;
            graphics.pose().pushPose();
            graphics.pose().translate(x + HandbookLayout.TEXT_WIDTH / 2.0f, y + 17, 150);
            graphics.pose().scale(2, 2, 2);
            graphics.pose().mulPose(Axis.of(ALONG_THE_WAND).rotationDegrees(turn));
            graphics.pose().translate(0, 0, -150);
            graphics.renderItem(stack, -ICON / 2, -ICON / 2);
            graphics.pose().popPose();
        }, null);
    }

    private void pictures(HandbookEntry.Block.Pictures block) {
        paragraph(block.label());
        List<HandbookEntry.Picture> pictures = block.pictures();
        int step = HandbookLayout.PICTURE_STEP;
        int across = HandbookLayout.TEXT_WIDTH / step;
        for (int start = 0; start < pictures.size(); start += across) {
            List<HandbookEntry.Picture> row = pictures.subList(start, Math.min(start + across, pictures.size()));
            rows.add(new Row(1, ICON, (graphics, x, y, hovered) -> {
                for (int i = 0; i < row.size(); i++) {
                    graphics.renderItem(row.get(i).stack(), x + i * step, y);
                }
            }, (x, y) -> x >= 0 && x / step < row.size() ? row.get(x / step).target() : null,
                    (x, y) -> x >= 0 && x / step < row.size() && x % step < ICON
                            ? row.get(x / step).stack() : ItemStack.EMPTY));
        }
    }

    private void goods(HandbookEntry.Block.Goods goods) {
        int width = HandbookLayout.TEXT_WIDTH - HandbookLayout.GOODS_INDENT;
        boolean linked = goods.target() != null;
        List<FormattedCharSequence> name = font.split(linked ? underlined(goods.name()) : goods.name(), width);
        List<FormattedCharSequence> price = font.split(goods.price(), width);
        int height = Math.max(ICON, (name.size() + price.size()) * LINE - 1);
        rows.add(new Row(GAP, height, (graphics, x, y, hovered) -> {
            graphics.renderItem(goods.stack(), x, y);
            int at = y;
            for (FormattedCharSequence line : name) {
                graphics.drawString(font, line, x + HandbookLayout.GOODS_INDENT, at,
                        linked ? HandbookScreen.MANA_INK : HandbookScreen.INK, false);
                at += LINE;
            }
            for (FormattedCharSequence line : price) {
                graphics.drawString(font, line, x + HandbookLayout.GOODS_INDENT, at, HandbookScreen.FADED_INK, false);
                at += LINE;
            }
        }, (x, y) -> goods.target(),
                (x, y) -> x >= 0 && x < ICON && y < ICON ? goods.stack() : ItemStack.EMPTY));
    }

    private void step(HandbookEntry.Block.Step block, Set<WizardAdvancement> done) {
        WizardAdvancement step = block.advancement();
        if (step == WizardAdvancement.ROOT && NextSteps.next(done) == null) {
            paragraph(text("next.all_done"));
        }
        if (!NextSteps.shown(done).contains(step)) {
            return;
        }
        boolean ticked = done.contains(step);
        boolean next = step == NextSteps.next(done);
        int width = HandbookLayout.TEXT_WIDTH - HandbookLayout.STEP_INDENT;
        MutableComponent title = Component.translatable(step.titleKey());
        List<FormattedCharSequence> name = font.split(next ? title.withStyle(style -> style.withBold(true)) : title,
                width);
        List<FormattedCharSequence> about = next
                ? font.split(Component.translatable(step.descriptionKey()), width) : List.of();
        if (next) {
            revealed = rows.size();
        }
        int height = (name.size() + about.size()) * LINE + (next ? 4 : 0);
        add(2, height, (graphics, x, y, hovered) -> {
            if (next) {
                graphics.fill(x - 2, y, x + HandbookLayout.TEXT_WIDTH, y + height, HIGHLIGHT);
            }
            int at = y + (next ? 2 : 0);
            box(graphics, x, at, ticked);
            for (FormattedCharSequence line : name) {
                graphics.drawString(font, line, x + HandbookLayout.STEP_INDENT, at,
                        ticked ? HandbookScreen.FADED_INK : HandbookScreen.INK, false);
                at += LINE;
            }
            for (FormattedCharSequence line : about) {
                graphics.drawString(font, line, x + HandbookLayout.STEP_INDENT, at, HandbookScreen.FADED_INK, false);
                at += LINE;
            }
        }, block.target());
    }

    private static void box(GuiGraphics graphics, int x, int y, boolean ticked) {
        graphics.renderOutline(x, y, 8, 8, HandbookScreen.FADED_INK);
        if (ticked) {
            int[] rise = {4, 5, 6, 5, 4, 3, 2, 1};
            for (int i = 0; i < rise.length; i++) {
                graphics.fill(x + 1 + i, y + rise[i] - 2, x + 2 + i, y + rise[i], HandbookScreen.DONE_INK);
            }
        }
    }

    private static Component underlined(Component text) {
        return text.copy().withStyle(style -> style.withUnderlined(true));
    }

    private static Component text(String key) {
        return Component.translatable("handbook." + HarryPotterMod.MODID + "." + key);
    }

    static ResourceLocation spellMark(String spell) {
        return ResourceLocation.fromNamespaceAndPath(HarryPotterMod.MODID, "spell/" + spell);
    }

    interface Drawing {
        void draw(GuiGraphics graphics, int x, int y, boolean hovered);
    }

    interface At<T> {
        T at(int x, int y);
    }

    record Row(int space, int height, Drawing drawing, At<String> target, At<ItemStack> stack) {
    }

    record Placed(int y, Row row) {
    }
}
