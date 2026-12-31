package io.github.realyusufismail.harrypotter.handbook;

import io.github.realyusufismail.harrypotter.HarryPotterMod;
import io.github.realyusufismail.harrypotter.advancements.WizardAdvancement;
import io.github.realyusufismail.harrypotter.capabilities.KarmaCapability;
import io.github.realyusufismail.harrypotter.capabilities.KarmaHelper;
import io.github.realyusufismail.harrypotter.capabilities.ManaCapability;
import io.github.realyusufismail.harrypotter.capabilities.WizardStatsCapability;
import io.github.realyusufismail.harrypotter.core.init.HarryPotterItemsInit;
import io.github.realyusufismail.harrypotter.events.ManaRegenHandler;
import io.github.realyusufismail.harrypotter.events.PlayerJoinHandler;
import io.github.realyusufismail.harrypotter.handbook.HandbookEntry.Block;
import io.github.realyusufismail.harrypotter.items.ManaPotionItem;
import io.github.realyusufismail.harrypotter.items.SpellBookItem;
import io.github.realyusufismail.harrypotter.items.WandItem;
import io.github.realyusufismail.harrypotter.spells.Spell;
import io.github.realyusufismail.harrypotter.spells.SpellRegistry;
import io.github.realyusufismail.harrypotter.spells.impl.SectumsempraSpell;
import io.github.realyusufismail.harrypotter.worldgen.structures.DiagonAlleyStructure;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import static io.github.realyusufismail.harrypotter.handbook.HandbookText.fact;
import static io.github.realyusufismail.harrypotter.handbook.HandbookText.of;
import static io.github.realyusufismail.harrypotter.handbook.HandbookText.text;

public final class HandbookContent {
    public static final String NEXT_STEPS = "start/next";

    private HandbookContent() {
    }

    public static List<HandbookEntry> entries() {
        HandbookStock stock = new HandbookStock();
        List<HandbookEntry> entries = new ArrayList<>();
        start(entries, stock);
        SpellRegistry.getAllSpells().values().forEach(spell -> entries.add(spell(spell, stock)));
        wands(entries, stock);
        potions(entries, stock);
        HandbookPlaces.add(entries, stock);
        duels(entries);
        return entries;
    }

    private static void start(List<HandbookEntry> entries, HandbookStock stock) {
        Component use = Component.keybind("key.use");
        Component sneak = Component.keybind("key.sneak");
        List<String> starters = PlayerJoinHandler.STARTER_SPELLS;
        Item wand = PlayerJoinHandler.STARTER_WAND.get();

        List<Block> next = new ArrayList<>();
        for (WizardAdvancement step : WizardAdvancement.values()) {
            next.add(new Block.Step(step, stepTarget(step)));
        }
        next.add(text("next.tabs"));
        entries.add(start(NEXT_STEPS, "next", Items.WRITABLE_BOOK, next));

        List<Block> cast = new ArrayList<>();
        cast.add(text("cast.kit"));
        cast.add(new Block.Link(wand.getDescription(), HandbookStock.target(wand)));
        starters.forEach(spell -> cast.add(spellLink(spell)));
        cast.add(fact("cast", of("cast.press", use)));
        cast.add(text("cast.cooldown"));
        cast.add(text("cast.wear"));
        cast.add(text("cast.window"));
        cast.add(text("cast.window_off"));
        entries.add(start("start/cast", "cast", wand, cast));

        entries.add(start("start/choose", "choose", Items.COMPASS, List.of(
                fact("open_list", of("choose.press", sneak, use)),
                fact("quick", of("choose.numbers")),
                text("choose.window"))));

        entries.add(start("start/mana", "mana", HarryPotterItemsInit.MINOR_MANA_POTION.get(), List.of(
                text("mana.cost"),
                text("mana.drops"),
                fact("hold", of("mana.amount", ManaCapability.DEFAULT_MAX_MANA)),
                fact("still", of("mana.per_second",
                        perSecond(ManaRegenHandler.BASE_REGEN_RATE + ManaRegenHandler.STANDING_BONUS))),
                fact("sprinting", of("mana.slower")),
                text("mana.food", ManaRegenHandler.WELL_FED_FOOD_LEVEL,
                        perSecond(ManaRegenHandler.WELL_FED_BONUS)),
                fact("regeneration", of("mana.extra", perSecond(ManaRegenHandler.REGEN_POTION_BONUS))),
                fact("respawn", of("mana.full")),
                fact("creative", of("mana.free")),
                fact("check", Component.literal("/mana check")))));

        List<Block> learning = new ArrayList<>();
        learning.add(text("learning.book"));
        learning.add(fact("read", of("learning.press", use)));
        learning.add(text("learning.starters"));
        starters.forEach(spell -> learning.add(spellLink(spell)));
        learning.add(text("learning.books"));
        HandbookStock.items()
                .filter(item -> item instanceof SpellBookItem)
                .filter(item -> HandbookStock.craftable(item) || stock.offers().stream()
                        .anyMatch(offer -> offer.offer().getResult().is(item)))
                .forEach(item -> learning.add(spellLink(((SpellBookItem) item).getSpellId())));
        learning.add(text("learning.rest"));
        learning.add(fact("known_list", Component.literal("/spell list")));
        entries.add(start("start/learning", "learning", HarryPotterItemsInit.SPELL_BOOK_ACCIO.get(), learning));

        entries.add(start("start/commands", "commands", Items.PAPER, List.of(
                command("/handbook", "book"),
                command("/spell list", "spells"),
                command("/mana check", "mana"),
                command("/karma get", "karma"),
                command("/wizardstats", "stats"),
                command("/duel", "duel"),
                command("/diagonalley", "diagon"))));
    }

    private static @Nullable String stepTarget(WizardAdvancement step) {
        return switch (step) {
            case ROOT -> null;
            case FIRST_SPELL -> "start/cast";
            case LUMOS -> "spell/lumos";
            case LEAKY_CAULDRON, TOM -> "place/pub";
            case OPEN_WALL -> "place/wall";
            case DIAGON_ALLEY, FIVE_SHOPS, EVERY_SHOP -> "place/diagon";
            case SPELL_BOOK, FIVE_SPELLS -> "start/learning";
            case SECOND_WAND, STRONG_WAND -> "wands/about";
            case OLLIVANDER -> "shop/ollivanders";
            case ACCIO -> "spell/accio";
            case STUPEFY -> "spell/stupefy";
            case LUMOS_SOLEM -> "spell/lumos_solem";
            case DUEL -> "duels/duel";
            case KILLING_CURSE -> "spell/avada_kedavra";
        };
    }

    private static HandbookEntry start(String id, String key, Item icon, List<Block> blocks) {
        return new HandbookEntry(HandbookTab.START, id, of(key + ".title"), new ItemStack(icon), null, blocks);
    }

    private static Block command(String command, String key) {
        return new Block.Fact(Component.literal(command), of("command." + key), null);
    }

    private static Block spellLink(String spell) {
        return new Block.Link(SpellRegistry.getDisplayName(spell), "spell/" + spell);
    }

    private static HandbookEntry spell(Spell spell, HandbookStock stock) {
        String name = spell.getName();
        List<Block> blocks = new ArrayList<>();
        blocks.add(text("about." + name));
        blocks.add(new Block.Known(name));
        blocks.add(fact("type", of("kind." + spell.getType().name().toLowerCase(Locale.ROOT))));
        blocks.add(fact("mana", Component.literal(Integer.toString(spell.getManaCost()))));
        blocks.add(fact("cooldown", of("seconds", seconds(spell.getCooldownTicks()))));
        blocks.add(fact("power", of(spell.usesWandPower() ? "power.matters" : "power.no_difference")));
        if (spell == SpellRegistry.LUMOS) {
            blocks.add(text("lumos.again"));
            blocks.add(spellLink(SpellRegistry.NOX.getName()));
        } else if (spell == SpellRegistry.NOX) {
            blocks.add(spellLink(SpellRegistry.LUMOS.getName()));
        } else if (spell == SpellRegistry.SECTUMSEMPRA) {
            blocks.add(fact("karma", of("dark.hit", -SectumsempraSpell.KARMA_PENALTY)));
        } else if (spell == SpellRegistry.AVADA_KEDAVRA) {
            blocks.add(fact("karma", of("dark.cast", -KarmaHelper.UNFORGIVABLE_KARMA_CHANGE)));
            blocks.add(fact("health", of("dark.health")));
            blocks.add(fact("wand", of("dark.wand")));
        }
        Item book = HandbookStock.items()
                .filter(item -> item instanceof SpellBookItem known && known.getSpellId().equals(name))
                .findFirst().orElse(null);
        if (PlayerJoinHandler.STARTER_SPELLS.contains(name)) {
            blocks.add(fact("get", of("source.start_spell")));
        } else if (book != null) {
            blocks.addAll(stock.sources(book));
        }
        ItemStack icon = new ItemStack(book == null ? PlayerJoinHandler.STARTER_WAND.get() : book);
        return new HandbookEntry(HandbookTab.SPELLS, "spell/" + name, spell.getDisplayName(), icon, name, blocks);
    }

    private static void wands(List<HandbookEntry> entries, HandbookStock stock) {
        entries.add(new HandbookEntry(HandbookTab.WANDS, "wands/about", of("wands.title"),
                new ItemStack(PlayerJoinHandler.STARTER_WAND.get()), null,
                List.of(text("wands.power"), text("wands.says"), text("cast.wear"),
                        new Block.Link(of("wandmakers.title"), HandbookStock.WANDMAKERS))));
        entries.add(wandmakers(stock));
        HandbookStock.items()
                .filter(item -> item instanceof WandItem)
                .sorted(Comparator.comparingDouble((Item item) -> ((WandItem) item).getPowerMultiplier())
                        .thenComparingInt(item -> new ItemStack(item).getMaxDamage()))
                .forEach(item -> {
                    List<Block> blocks = new ArrayList<>();
                    blocks.add(new Block.Showcase(new ItemStack(item)));
                    blocks.add(fact("strength", of("percent",
                            Math.round(((WandItem) item).getPowerMultiplier() * 100))));
                    blocks.add(fact("uses", Component.literal(Integer.toString(new ItemStack(item).getMaxDamage()))));
                    blocks.addAll(stock.sources(item));
                    entries.add(item(HandbookTab.WANDS, item, blocks));
                });
    }

    private static HandbookEntry wandmakers(HandbookStock stock) {
        List<Block> blocks = new ArrayList<>();
        blocks.add(text("wandmakers.job", Blocks.ENCHANTING_TABLE.getName()));
        blocks.add(text("wandmakers.sells"));
        blocks.add(text("wandmakers.levels"));
        blocks.add(text("wandmakers.ollivander", DiagonAlleyStructure.OLLIVANDER_LEVEL));
        blocks.add(new Block.Link(of("shop.ollivanders"), "shop/ollivanders"));
        for (int level = 1; level <= HandbookStock.HIGHEST_LEVEL; level++) {
            int at = level;
            Set<Item> sold = new LinkedHashSet<>();
            stock.offers().stream().filter(offer -> offer.level() == at)
                    .forEach(offer -> sold.add(offer.offer().getResult().getItem()));
            blocks.add(new Block.Pictures(
                    of("wandmakers.level", level, Component.translatable("merchant.level." + level)),
                    sold.stream().map(item -> new HandbookEntry.Picture(new ItemStack(item),
                            HandbookStock.target(item))).toList()));
        }
        return new HandbookEntry(HandbookTab.WANDS, HandbookStock.WANDMAKERS, of("wandmakers.title"),
                new ItemStack(Blocks.ENCHANTING_TABLE), null, blocks);
    }

    private static void potions(List<HandbookEntry> entries, HandbookStock stock) {
        HandbookStock.items()
                .filter(item -> item instanceof ManaPotionItem)
                .sorted(Comparator.comparingInt(item -> ((ManaPotionItem) item).getManaRestored()))
                .forEach(item -> {
                    List<Block> blocks = new ArrayList<>();
                    blocks.add(text("potions.drink"));
                    blocks.add(fact("restores", of("mana.amount", ((ManaPotionItem) item).getManaRestored())));
                    blocks.add(fact("drink", of("potions.press", Component.keybind("key.use"))));
                    blocks.add(text("potions.full"));
                    blocks.addAll(stock.sources(item));
                    entries.add(item(HandbookTab.POTIONS, item, blocks));
                });
    }

    private static HandbookEntry item(HandbookTab tab, Item item, List<Block> blocks) {
        return new HandbookEntry(tab, HandbookStock.target(item), item.getDescription(), new ItemStack(item), null,
                blocks);
    }

    private static void duels(List<HandbookEntry> entries) {
        entries.add(duel("duels/duel", "duel", Items.IRON_SWORD, List.of(
                fact("ask", Component.literal("/duel <player>")),
                fact("answer", of("duel.answer")),
                fact("give_up", Component.literal("/duel forfeit")),
                text("duel.end"),
                text("duel.real"),
                text("duel.leaving"))));

        List<Block> titles = new ArrayList<>();
        titles.add(text("titles.earn"));
        titles.add(fact("yours", Component.literal("/wizardstats")));
        for (int i = WizardStatsCapability.TITLES.size() - 1; i >= 0; i--) {
            WizardStatsCapability.Title title = WizardStatsCapability.TITLES.get(i);
            Component name = Component.translatable("title." + HarryPotterMod.MODID + "."
                    + title.name().toLowerCase(Locale.ROOT).replace(' ', '_'));
            titles.add(new Block.Fact(of("titles.name", name), title.duelsWon() > 0
                    ? of("titles.wins", title.duelsWon(), title.spellsCast())
                    : of("titles.casts", title.spellsCast()), null));
        }
        entries.add(duel("duels/titles", "titles", Items.NAME_TAG, titles));

        entries.add(duel("duels/karma", "karma", Items.SOUL_LANTERN, List.of(
                fact("range", of("karma.to", KarmaCapability.MIN_KARMA, KarmaCapability.MAX_KARMA)),
                fact("start_at", Component.literal("0")),
                fact("dark_wizard", of("karma.or_less", KarmaCapability.DARK_WIZARD_THRESHOLD)),
                fact("light_wizard", of("karma.or_more", KarmaCapability.LIGHT_WIZARD_THRESHOLD)),
                text("karma.no_way_back"),
                fact("yours", Component.literal("/karma get")),
                new Block.Link(of("dark.title"), "duels/dark"))));

        entries.add(duel("duels/dark", "dark", HarryPotterItemsInit.SPELL_BOOK_AVADA_KEDAVRA.get(), List.of(
                spellLink(SpellRegistry.SECTUMSEMPRA.getName()),
                fact("karma", of("dark.hit", -SectumsempraSpell.KARMA_PENALTY)),
                spellLink(SpellRegistry.AVADA_KEDAVRA.getName()),
                fact("karma", of("dark.cast", -KarmaHelper.UNFORGIVABLE_KARMA_CHANGE)),
                fact("health", of("dark.health")),
                fact("lowest", of("dark.hearts", Math.round(KarmaHelper.MIN_MAX_HEALTH / 2))))));
    }

    private static HandbookEntry duel(String id, String key, Item icon, List<Block> blocks) {
        return new HandbookEntry(HandbookTab.DUELS, id, of(key + ".title"), new ItemStack(icon), null, blocks);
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
