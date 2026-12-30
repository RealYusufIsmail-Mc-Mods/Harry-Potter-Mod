package io.github.realyusufismail.harrypotter.items;

import io.github.realyusufismail.harrypotter.HarryPotterMod;
import io.github.realyusufismail.harrypotter.capabilities.KarmaCapability;
import io.github.realyusufismail.harrypotter.capabilities.KarmaHelper;
import io.github.realyusufismail.harrypotter.capabilities.ManaCapability;
import io.github.realyusufismail.harrypotter.capabilities.WizardStatsCapability;
import io.github.realyusufismail.harrypotter.core.init.HarryPotterItemsInit;
import io.github.realyusufismail.harrypotter.core.init.HarryPotterVillagers;
import io.github.realyusufismail.harrypotter.events.ManaRegenHandler;
import io.github.realyusufismail.harrypotter.events.PlayerJoinHandler;
import io.github.realyusufismail.harrypotter.events.VillagerTradeHandler;
import io.github.realyusufismail.harrypotter.platform.registry.RegistryObject;
import io.github.realyusufismail.harrypotter.spells.Spell;
import io.github.realyusufismail.harrypotter.spells.SpellRegistry;
import io.github.realyusufismail.harrypotter.spells.SpellType;
import io.github.realyusufismail.harrypotter.spells.impl.SectumsempraSpell;
import io.github.realyusufismail.harrypotter.worldgen.structures.DiagonAlleyStructure;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.block.Blocks;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public final class HandbookPages {
    public static final int SPELL_INDEX_PAGE = 11;
    private static final String PREFIX = "handbook." + HarryPotterMod.MODID + ".";
    public static final String CONTENTS_BUTTON = PREFIX + "contents_button";
    private static final int HIGHEST_LEVEL = 5;
    private static final Set<String> CRAFTABLE = Set.of("basic_wand", "spell_book_accio", "spell_book_stupefy",
            "spell_book_lumos_maxima", "spell_book_lumos_solem");

    public sealed interface Block {
    }

    public record Heading(Component text) implements Block {
    }

    public record Text(Component text, boolean faded) implements Block {
    }

    public record ItemLine(Item item, Component name, Component detail) implements Block {
    }

    public record Icons(List<Item> items) implements Block {
    }

    public record Link(Component text, int page, String spell) implements Block {
    }

    public record SpellTitle(String spell, Component name, Component mana, Component cooldown) implements Block {
    }

    public record Gap() implements Block {
    }

    public record PageBreak() implements Block {
    }

    public record Chapter(List<Block> blocks) {
    }

    private record Offer(int level, MerchantOffer offer) {
    }

    private HandbookPages() {
    }

    public static int lastPage() {
        return SPELL_INDEX_PAGE + SpellRegistry.getAllSpells().size();
    }

    public static List<Chapter> chapters() {
        List<Offer> offers = offers();
        List<Chapter> chapters = new ArrayList<>();
        chapters.add(front());
        chapters.add(gettingStarted());
        chapters.add(wands(offers));
        chapters.add(mana());
        chapters.add(potions(offers));
        chapters.add(findingSpells(offers));
        chapters.add(wandmakers(offers));
        chapters.add(karma());
        chapters.add(duels());
        chapters.add(leakyCauldron());
        chapters.add(diagonAlley());
        chapters.add(spellIndex());
        SpellRegistry.getAllSpells().values().forEach(spell -> chapters.add(spell(spell, offers)));
        return chapters;
    }

    public static boolean craftable(Item item) {
        return CRAFTABLE.contains(BuiltInRegistries.ITEM.getKey(item).getPath());
    }

    private static Chapter front() {
        List<Block> blocks = new ArrayList<>();
        blocks.add(new Gap());
        blocks.add(new Heading(text("title")));
        blocks.add(new Text(text("subtitle"), true));
        blocks.add(new Gap());
        blocks.add(new Icons(List.of(HarryPotterItemsInit.BASIC_WAND.get(),
                HarryPotterItemsInit.SPELL_BOOK_STUPEFY.get(), HarryPotterItemsInit.MANA_POTION.get())));
        blocks.add(new Gap());
        blocks.add(new Text(text("turning"), true));
        blocks.add(new PageBreak());
        blocks.add(new Heading(text("contents")));
        List<String> titles = List.of("start", "wands", "mana", "potions", "finding", "wandmakers", "karma", "duels",
                "pub", "diagon", "spells");
        for (int i = 0; i < titles.size(); i++) {
            blocks.add(new Link(text("contents_line", i + 1, text(titles.get(i) + ".title")), i + 1, null));
        }
        return new Chapter(blocks);
    }

    private static Chapter gettingStarted() {
        List<Block> blocks = chapter("start");
        Component use = Component.keybind("key.use");
        Component sneak = Component.keybind("key.sneak");
        List<String> spells = PlayerJoinHandler.STARTER_SPELLS;
        paragraph(blocks, text("start.kit", PlayerJoinHandler.STARTER_WAND.get().getDescription(),
                SpellRegistry.getDisplayName(spells.get(0)), SpellRegistry.getDisplayName(spells.get(1))));
        paragraph(blocks, text("start.cast", use));
        paragraph(blocks, text("start.choose", sneak, use));
        paragraph(blocks, text("start.window"));
        paragraph(blocks, text("start.wear"));
        return new Chapter(blocks);
    }

    private static Chapter wands(List<Offer> offers) {
        List<Block> blocks = chapter("wands");
        paragraph(blocks, text("wands.power"));
        items().filter(item -> item instanceof WandItem)
                .sorted(Comparator.comparingDouble((Item item) -> ((WandItem) item).getPowerMultiplier())
                        .thenComparingInt(item -> new ItemStack(item).getMaxDamage()))
                .forEach(item -> {
                    int power = Math.round(((WandItem) item).getPowerMultiplier() * 100);
                    blocks.add(new ItemLine(item, item.getDescription(), Component.empty()
                            .append(text("wands.stats", power, new ItemStack(item).getMaxDamage()))
                            .append(" ")
                            .append(source(item, offers))));
                    blocks.add(new Gap());
                });
        return new Chapter(blocks);
    }

    private static Chapter mana() {
        List<Block> blocks = chapter("mana");
        paragraph(blocks, text("mana.cost", ManaCapability.DEFAULT_MAX_MANA));
        paragraph(blocks, text("mana.regen",
                perSecond(ManaRegenHandler.BASE_REGEN_RATE + ManaRegenHandler.STANDING_BONUS)));
        paragraph(blocks, text("mana.food", ManaRegenHandler.WELL_FED_FOOD_LEVEL,
                perSecond(ManaRegenHandler.WELL_FED_BONUS)));
        paragraph(blocks, text("mana.regeneration", perSecond(ManaRegenHandler.REGEN_POTION_BONUS)));
        paragraph(blocks, text("mana.death"));
        paragraph(blocks, text("mana.creative"));
        paragraph(blocks, text("mana.check"));
        return new Chapter(blocks);
    }

    private static Chapter potions(List<Offer> offers) {
        List<Block> blocks = chapter("potions");
        paragraph(blocks, text("potions.drink", Component.keybind("key.use")));
        items().filter(item -> item instanceof ManaPotionItem)
                .sorted(Comparator.comparingInt(item -> ((ManaPotionItem) item).getManaRestored()))
                .forEach(item -> {
                    blocks.add(new ItemLine(item, item.getDescription(), Component.empty()
                            .append(text("potions.restores", ((ManaPotionItem) item).getManaRestored()))
                            .append(" ")
                            .append(source(item, offers))));
                    blocks.add(new Gap());
                });
        return new Chapter(blocks);
    }

    private static Chapter findingSpells(List<Offer> offers) {
        List<Block> blocks = chapter("finding");
        paragraph(blocks, text("finding.book", Component.keybind("key.use")));
        paragraph(blocks, text("finding.known",
                SpellRegistry.getDisplayName(PlayerJoinHandler.STARTER_SPELLS.get(0)),
                SpellRegistry.getDisplayName(PlayerJoinHandler.STARTER_SPELLS.get(1))));
        items().filter(item -> item instanceof SpellBookItem)
                .filter(item -> craftable(item) || !sellLevels(item, offers).isEmpty())
                .forEach(item -> {
                    blocks.add(new ItemLine(item, item.getDescription(), source(item, offers)));
                    blocks.add(new Gap());
                });
        paragraph(blocks, text("finding.rest"));
        paragraph(blocks, text("finding.list"));
        return new Chapter(blocks);
    }

    private static Chapter wandmakers(List<Offer> offers) {
        List<Block> blocks = chapter("wandmakers");
        paragraph(blocks, text("wandmakers.job", Blocks.ENCHANTING_TABLE.getName()));
        paragraph(blocks, text("wandmakers.trades"));
        paragraph(blocks, text("wandmakers.ollivander", DiagonAlleyStructure.OLLIVANDER_LEVEL));
        paragraph(blocks, text("wandmakers.pictures"));
        for (int level = 1; level <= HIGHEST_LEVEL; level++) {
            int at = level;
            Set<Item> sold = new LinkedHashSet<>();
            offers.stream().filter(offer -> offer.level() == at)
                    .forEach(offer -> sold.add(offer.offer().getResult().getItem()));
            blocks.add(new Text(text("wandmakers.level", level, Component.translatable("merchant.level." + level)),
                    false));
            blocks.add(new Icons(List.copyOf(sold)));
        }
        return new Chapter(blocks);
    }

    private static Chapter karma() {
        List<Block> blocks = chapter("karma");
        paragraph(blocks, text("karma.range", KarmaCapability.MIN_KARMA, KarmaCapability.MAX_KARMA));
        paragraph(blocks, text("karma.sectumsempra", SpellRegistry.SECTUMSEMPRA.getDisplayName(),
                -SectumsempraSpell.KARMA_PENALTY));
        paragraph(blocks, text("karma.curse", SpellRegistry.AVADA_KEDAVRA.getDisplayName(),
                -KarmaHelper.UNFORGIVABLE_KARMA_CHANGE, Math.round(KarmaHelper.MIN_MAX_HEALTH / 2)));
        paragraph(blocks, text("karma.titles", KarmaCapability.DARK_WIZARD_THRESHOLD,
                KarmaCapability.LIGHT_WIZARD_THRESHOLD));
        paragraph(blocks, text("karma.check"));
        return new Chapter(blocks);
    }

    private static Chapter duels() {
        List<Block> blocks = chapter("duels");
        paragraph(blocks, text("duels.ask"));
        paragraph(blocks, text("duels.end"));
        paragraph(blocks, text("duels.forfeit"));
        paragraph(blocks, text("duels.titles"));
        for (int i = WizardStatsCapability.TITLES.size() - 1; i >= 0; i--) {
            WizardStatsCapability.Title title = WizardStatsCapability.TITLES.get(i);
            Component name = Component.translatable("title." + HarryPotterMod.MODID + "."
                    + title.name().toLowerCase(Locale.ROOT).replace(' ', '_'));
            Component line = title.duelsWon() > 0
                    ? text("duels.title.wins", name, title.duelsWon(), title.spellsCast())
                    : text("duels.title.casts", name, title.spellsCast());
            blocks.add(new Text(line, false));
        }
        return new Chapter(blocks);
    }

    private static Chapter leakyCauldron() {
        List<Block> blocks = chapter("pub");
        paragraph(blocks, text("pub.where"));
        paragraph(blocks, text("pub.new"));
        paragraph(blocks, text("pub.tom"));
        paragraph(blocks, text("pub.yard"));
        return new Chapter(blocks);
    }

    private static Chapter diagonAlley() {
        List<Block> blocks = chapter("diagon");
        paragraph(blocks, text("diagon.where"));
        paragraph(blocks, text("diagon.command"));
        paragraph(blocks, text("diagon.ollivander"));
        return new Chapter(blocks);
    }

    private static Chapter spellIndex() {
        List<Block> blocks = chapter("spells");
        int page = SPELL_INDEX_PAGE;
        for (Spell spell : SpellRegistry.getAllSpells().values()) {
            blocks.add(new Link(spell.getDisplayName(), ++page, spell.getName()));
        }
        return new Chapter(blocks);
    }

    private static Chapter spell(Spell spell, List<Offer> offers) {
        List<Block> blocks = new ArrayList<>();
        blocks.add(new SpellTitle(spell.getName(), spell.getDisplayName(),
                text("spell.mana", spell.getManaCost()),
                text("spell.cooldown", seconds(spell.getCooldownTicks()))));
        blocks.add(new Text(text("spell.kind", kind(spell.getType())), false));
        blocks.add(new Text(text(spell.usesWandPower() ? "spell.power" : "spell.no_power"), true));
        blocks.add(new Gap());
        paragraph(blocks, text("spell.description", spell.getDescription()));
        if (spell == SpellRegistry.LUMOS) {
            paragraph(blocks, text("spell.lumos", SpellRegistry.NOX.getDisplayName()));
        } else if (spell == SpellRegistry.SECTUMSEMPRA) {
            paragraph(blocks, text("spell.sectumsempra", -SectumsempraSpell.KARMA_PENALTY));
        } else if (spell == SpellRegistry.AVADA_KEDAVRA) {
            paragraph(blocks, text("spell.avada_kedavra", -KarmaHelper.UNFORGIVABLE_KARMA_CHANGE));
        }
        if (PlayerJoinHandler.STARTER_SPELLS.contains(spell.getName())) {
            paragraph(blocks, text("spell.start"));
        }
        items().filter(item -> item instanceof SpellBookItem book && book.getSpellId().equals(spell.getName()))
                .forEach(item -> blocks.add(new ItemLine(item, Component.empty(), source(item, offers))));
        return new Chapter(blocks);
    }

    private static List<Block> chapter(String name) {
        List<Block> blocks = new ArrayList<>();
        blocks.add(new Heading(text(name + ".title")));
        return blocks;
    }

    private static void paragraph(List<Block> blocks, Component text) {
        blocks.add(new Text(text, false));
        blocks.add(new Gap());
    }

    private static MutableComponent text(String key, Object... args) {
        return Component.translatable(PREFIX + key, args);
    }

    private static java.util.stream.Stream<Item> items() {
        return HarryPotterItemsInit.ITEMS.getEntries().stream().map(RegistryObject::get);
    }

    private static List<Offer> offers() {
        Int2ObjectMap<List<VillagerTrades.ItemListing>> trades = new Int2ObjectOpenHashMap<>();
        for (int level = 1; level <= HIGHEST_LEVEL; level++) {
            trades.put(level, new ArrayList<>());
        }
        VillagerTradeHandler.addTrades(HarryPotterVillagers.WANDMAKER.get(), trades);
        List<Offer> offers = new ArrayList<>();
        RandomSource random = RandomSource.create(0);
        for (int level = 1; level <= HIGHEST_LEVEL; level++) {
            for (VillagerTrades.ItemListing listing : trades.get(level)) {
                offers.add(new Offer(level, listing.getOffer(null, random)));
            }
        }
        return offers;
    }

    private static List<Integer> sellLevels(Item item, List<Offer> offers) {
        return offers.stream().filter(offer -> offer.offer().getResult().is(item))
                .map(Offer::level).distinct().sorted().toList();
    }

    public static List<Integer> sellLevels(Item item) {
        return sellLevels(item, offers());
    }

    private static Component source(Item item, List<Offer> offers) {
        List<Component> parts = new ArrayList<>();
        if (item == PlayerJoinHandler.STARTER_WAND.get()) {
            parts.add(text("source.start"));
        }
        if (craftable(item)) {
            parts.add(text("recipe." + BuiltInRegistries.ITEM.getKey(item).getPath()));
        }
        List<Integer> levels = sellLevels(item, offers);
        if (!levels.isEmpty()) {
            MerchantOffer dear = offers.stream().map(Offer::offer)
                    .filter(offer -> offer.getResult().is(item) && !offer.getCostB().isEmpty())
                    .findFirst().orElse(null);
            if (dear == null) {
                parts.add(text("source.sold", levelList(levels)));
            } else {
                parts.add(text("source.sold_for", levelList(levels), dear.getBaseCostA().getCount(),
                        Items.EMERALD.getDescription(), dear.getCostB().getCount(),
                        dear.getCostB().getItem().getDescription()));
            }
        }
        if (parts.isEmpty()) {
            parts.add(text("source.creative"));
        }
        MutableComponent all = Component.empty();
        for (int i = 0; i < parts.size(); i++) {
            all.append(i == 0 ? "" : " ").append(parts.get(i));
        }
        return all;
    }

    private static Component levelList(List<Integer> levels) {
        return text("levels." + levels.size(), levels.toArray());
    }

    private static Component kind(SpellType type) {
        return text("kind." + type.name().toLowerCase(Locale.ROOT));
    }

    private static Object seconds(int ticks) {
        if (ticks % 20 == 0) {
            return ticks / 20;
        }
        return ticks / 20.0f;
    }

    private static int perSecond(float rate) {
        return Math.round(rate * 20 / ManaRegenHandler.REGEN_FREQUENCY);
    }
}
