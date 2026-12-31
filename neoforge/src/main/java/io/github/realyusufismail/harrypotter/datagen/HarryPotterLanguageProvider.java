package io.github.realyusufismail.harrypotter.datagen;

import io.github.realyusufismail.harrypotter.HarryPotterMod;
import io.github.realyusufismail.harrypotter.advancements.WizardAdvancement;
import io.github.realyusufismail.harrypotter.advancements.WizardProgress;
import io.github.realyusufismail.harrypotter.core.init.HarryPotterItemsInit;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.LanguageProvider;

public class HarryPotterLanguageProvider extends LanguageProvider {
    public HarryPotterLanguageProvider(PackOutput output) {
        super(output, HarryPotterMod.MODID, "en_us");
    }

    @Override
    protected void addTranslations() {
        add("itemGroup.harrypottermod.harry_potter_tab", "Harry Potter Magic");

        // Wands
        add(HarryPotterItemsInit.BASIC_WAND.get(), "Basic Wand");
        add(HarryPotterItemsInit.APPRENTICE_WAND.get(), "Vine Wand");
        add(HarryPotterItemsInit.MASTER_WAND.get(), "Master Wand");
        add(HarryPotterItemsInit.PHOENIX_WAND.get(), "Phoenix Feather Wand");
        add(HarryPotterItemsInit.DRAGON_WAND.get(), "Dragon Heartstring Wand");
        add(HarryPotterItemsInit.UNICORN_WAND.get(), "Unicorn Hair Wand");
        add(HarryPotterItemsInit.ELDER_WAND.get(), "The Elder Wand");

        // Guidebook
        add(HarryPotterItemsInit.WIZARDS_HANDBOOK.get(), "Wizard's Handbook");

        // Spell Books - Basic/Utility
        add(HarryPotterItemsInit.SPELL_BOOK_ACCIO.get(), "Spell Book: Accio");
        add(HarryPotterItemsInit.SPELL_BOOK_ALOHOMORA.get(), "Spell Book: Alohomora");
        add(HarryPotterItemsInit.SPELL_BOOK_REPARO.get(), "Spell Book: Reparo");
        add(HarryPotterItemsInit.SPELL_BOOK_AGUAMENTI.get(), "Spell Book: Aguamenti");
        add(HarryPotterItemsInit.SPELL_BOOK_APARECIUM.get(), "Spell Book: Aparecium");
        add(HarryPotterItemsInit.SPELL_BOOK_WINGARDIUM_LEVIOSA.get(), "Spell Book: Wingardium Leviosa");
        add(HarryPotterItemsInit.SPELL_BOOK_LUMOS_MAXIMA.get(), "Spell Book: Lumos Maxima");
        add(HarryPotterItemsInit.SPELL_BOOK_LUMOS_SOLEM.get(), "Spell Book: Lumos Solem");

        // Spell Books - Combat
        add(HarryPotterItemsInit.SPELL_BOOK_STUPEFY.get(), "Spell Book: Stupefy");
        add(HarryPotterItemsInit.SPELL_BOOK_EXPELLIARMUS.get(), "Spell Book: Expelliarmus");
        add(HarryPotterItemsInit.SPELL_BOOK_PETRIFICUS_TOTALUS.get(), "Spell Book: Petrificus Totalus");
        add(HarryPotterItemsInit.SPELL_BOOK_INCENDIO.get(), "Spell Book: Incendio");
        add(HarryPotterItemsInit.SPELL_BOOK_OBLIVIATE.get(), "Spell Book: Obliviate");

        // Spell Books - Defensive
        add(HarryPotterItemsInit.SPELL_BOOK_PROTEGO.get(), "Spell Book: Protego");

        // Spell Books - Healing
        add(HarryPotterItemsInit.SPELL_BOOK_EPISKEY.get(), "Spell Book: Episkey");

        // Spell Books - Dark Curses
        add(HarryPotterItemsInit.SPELL_BOOK_REDUCTO.get(), "Spell Book: Reducto");
        add(HarryPotterItemsInit.SPELL_BOOK_SECTUMSEMPRA.get(), "Spell Book: Sectumsempra");

        // Spell Books - Unforgivable
        add(HarryPotterItemsInit.SPELL_BOOK_AVADA_KEDAVRA.get(), "Spell Book: Avada Kedavra");

        // Mana Potions
        add(HarryPotterItemsInit.MINOR_MANA_POTION.get(), "Minor Mana Potion");
        add(HarryPotterItemsInit.MANA_POTION.get(), "Mana Potion");
        add(HarryPotterItemsInit.GREATER_MANA_POTION.get(), "Greater Mana Potion");

        // ========== SPELL NAMES AND DESCRIPTIONS ==========

        // Basic Spells
        add("spell.harrypottermod.lumos", "Lumos");
        add("spell.harrypottermod.lumos.desc", "Lights up the dark from your wand tip");
        add("spell.harrypottermod.nox", "Nox");
        add("spell.harrypottermod.nox.desc", "Extinguishes the light from Lumos");
        add("spell.harrypottermod.lumos_maxima", "Lumos Maxima");
        add("spell.harrypottermod.lumos_maxima.desc", "Sends a ball of light where you look");
        add("spell.harrypottermod.lumos_solem", "Lumos Solem");
        add("spell.harrypottermod.lumos_solem.desc", "A burst of sunlight that sets nearby undead on fire");
        add("spell.harrypottermod.accio", "Accio");
        add("spell.harrypottermod.accio.desc", "Summons nearby items to you");
        add("spell.harrypottermod.alohomora", "Alohomora");
        add("spell.harrypottermod.alohomora.desc", "The Unlocking Charm - Opens doors, gates, and trapdoors");
        add("spell.harrypottermod.reparo", "Reparo");
        add("spell.harrypottermod.reparo.desc", "The Mending Charm - Repairs your held item, cracked bricks and anvils");
        add("spell.harrypottermod.aguamenti", "Aguamenti");
        add("spell.harrypottermod.aguamenti.desc", "The Water-Making Spell - Creates water and extinguishes fires");
        add("spell.harrypottermod.aparecium", "Aparecium");
        add("spell.harrypottermod.aparecium.desc", "The Revealing Charm - Grants night vision, but makes you glow");
        add("spell.harrypottermod.wingardium_leviosa", "Wingardium Leviosa");
        add("spell.harrypottermod.wingardium_leviosa.desc", "The Levitation Charm - Levitates the targeted entity or item into the air");

        // Combat Spells
        add("spell.harrypottermod.stupefy", "Stupefy");
        add("spell.harrypottermod.stupefy.desc", "The Stunning Spell - Stuns and damages enemies");
        add("spell.harrypottermod.expelliarmus", "Expelliarmus");
        add("spell.harrypottermod.expelliarmus.desc", "The Disarming Charm - Forces target to drop their held item and knocks them back");
        add("spell.harrypottermod.petrificus_totalus", "Petrificus Totalus");
        add("spell.harrypottermod.petrificus_totalus.desc", "The Full Body-Bind Curse - Stops the target walking and weakens it");
        add("spell.harrypottermod.incendio", "Incendio");
        add("spell.harrypottermod.incendio.desc", "The Fire-Making Spell - Creates fire and sets entities ablaze");
        add("spell.harrypottermod.obliviate", "Obliviate");
        add("spell.harrypottermod.obliviate.desc", "The Memory Charm - Confuses and disorients the target");

        // Defensive Spells
        add("spell.harrypottermod.protego", "Protego");
        add("spell.harrypottermod.protego.desc", "The Shield Charm - Creates a protective barrier that reduces damage for a short time");

        // Healing Spells
        add("spell.harrypottermod.episkey", "Episkey");
        add("spell.harrypottermod.episkey.desc", "The Minor Healing Spell - Heals you and grants brief regeneration");

        // Dark Curses
        add("spell.harrypottermod.reducto", "Reducto");
        add("spell.harrypottermod.reducto.desc", "The Reductor Curse - Blasts objects apart with explosive force");
        add("spell.harrypottermod.sectumsempra", "Sectumsempra");
        add("spell.harrypottermod.sectumsempra.desc", "The Slashing Curse - Causes severe wounds with bleeding (Dark Magic)");

        // Unforgivable Curses
        add("spell.harrypottermod.avada_kedavra", "Avada Kedavra");
        add("spell.harrypottermod.avada_kedavra.desc", "The Killing Curse - Instantly kills target but permanently removes half a heart from YOU");

        // Karma System
        add("karma.harrypottermod.dark_wizard", "Dark Wizard");
        add("karma.harrypottermod.light_wizard", "Light Wizard");
        add("karma.harrypottermod.neutral", "Neutral");
        add("karma.harrypottermod.warning", "WARNING: Unforgivable curses permanently reduce your max health!");

        // Villager Profession
        add("entity.minecraft.villager.harrypottermod.wandmaker", "Wandmaker");
        add("entity.harrypottermod.tom", "Tom");
        add("entity.harrypottermod.wizard", "Witch or Wizard");
        add("entity.harrypottermod.wizard.potages_cauldrons", "Potage's Cauldrons shopkeeper");
        add("entity.harrypottermod.wizard.eeylops_owls", "Eeylops Owls shopkeeper");
        add("entity.harrypottermod.wizard.flourish_and_blotts", "Flourish & Blotts shopkeeper");
        add("entity.harrypottermod.wizard.madam_malkins", "Madam Malkin");
        add("entity.harrypottermod.wizard.quality_quidditch", "Quality Quidditch shopkeeper");
        add("entity.harrypottermod.wizard.slug_and_jiggers", "Slug & Jiggers shopkeeper");
        add("entity.harrypottermod.wizard.scribbulus", "Scribbulus shopkeeper");
        add("entity.harrypottermod.wizard.owl_post", "Owl Post shopkeeper");
        add("entity.harrypottermod.wizard.apothecary", "Apothecary shopkeeper");
        add("entity.harrypottermod.wizard.gambol_and_japes", "Gambol & Japes shopkeeper");
        add("entity.harrypottermod.wizard.twilfitts", "Twilfitt's shopkeeper");
        add("entity.harrypottermod.wizard.fortescues_ices", "Florean Fortescue");
        add("entity.harrypottermod.wizard.wiseacres", "Wiseacre's shopkeeper");
        add("entity.harrypottermod.wizard.magical_menagerie", "Magical Menagerie shopkeeper");
        add("entity.harrypottermod.wizard.obscurus_books", "Obscurus Books shopkeeper");
        add("dialogue.harrypottermod.tom.says", "%s: \"%s\"");
        add("dialogue.harrypottermod.tom.welcome", "Come in, come in. Mind the step, it has had more falls than I have.");
        add("dialogue.harrypottermod.tom.welcome_back", "Back again? Good. The soup is still hot, more or less.");
        add("dialogue.harrypottermod.tom.wall", "Diagon Alley is behind my yard wall. Find the bin, count three bricks up and two across, and tap that one with your wand.");
        add("dialogue.harrypottermod.tom.open", "No wand yet? Then come out to the yard. I'll open the wall for you.");
        add("dialogue.harrypottermod.tom.broken", "Someone has broken my yard wall. I'm afraid it won't open any more.");
        add("dialogue.harrypottermod.tom.no_wand", "No wand? Two sticks under an ender pearl make a simple one. A wandmaker sells them too.");
        add("dialogue.harrypottermod.tom.no_spells", "A wand wants more than a light on its tip. Find a spell book. A wandmaker sells a few.");
        add("dialogue.harrypottermod.tom.spells", "You know a trick or two. Sneak and use your wand to pick the right one before you need it.");

        // Structures
        add("structure.harrypottermod.diagon_alley", "Diagon Alley");
        add("block.harrypottermod.arch_bricks", "Bricks");
        add("block.harrypottermod.shop_board", "Shop Name Board");
        add("block.harrypottermod.shop_sign", "Shop Sign");

        add("biome.harrypottermod.diagon_alley", "Diagon Alley");
        add("command.harrypottermod.diagonalley.welcome", "Welcome to Diagon Alley!");
        add("command.harrypottermod.diagonalley.already", "You are already in Diagon Alley.");
        add("command.harrypottermod.diagonalley.missing", "Diagon Alley cannot be reached right now.");
        add("command.harrypottermod.diagonalley.players_only", "Only players can use this command.");
        add("message.harrypottermod.diagonalley.protected", "Magic protects Diagon Alley. You can't change it.");
        add("message.harrypottermod.old_client",
                "Your Harry Potter Mod is too old for this server. Update it to 0.3.0 or newer");

        // Spell selector
        add("gui.harrypottermod.wand_light", "Wand light: %s");
        add("gui.harrypottermod.wand_light.smooth", "Smooth");
        add("gui.harrypottermod.wand_light.fast", "Fast");
        add("gui.harrypottermod.wand_light.off", "Off");

        // Handbook
        add("handbook.harrypottermod.tab.start", "Start here");
        add("handbook.harrypottermod.tab.spells", "Spells");
        add("handbook.harrypottermod.tab.wands", "Wands");
        add("handbook.harrypottermod.tab.potions", "Potions");
        add("handbook.harrypottermod.tab.places", "Places");
        add("handbook.harrypottermod.tab.duels", "Duels and karma");
        add("handbook.harrypottermod.next.title", "Next steps");
        add("handbook.harrypottermod.next.tabs", "The tabs on the side hold the rest.");
        add("handbook.harrypottermod.next.all_done", "You have done every step. Well done!");
        add("handbook.harrypottermod.cast.title", "Casting a spell");
        add("handbook.harrypottermod.cast.kit", "You start with a wand, this book and two spells.");
        add("handbook.harrypottermod.cast.press", "Hold a wand and press %s");
        add("handbook.harrypottermod.cast.cooldown", "Each spell has its own cooldown.");
        add("handbook.harrypottermod.cast.wear", "Casting wears your wand down.");
        add("handbook.harrypottermod.cast.window", "While you hold a wand, your spell shows top left.");
        add("handbook.harrypottermod.cast.window_off", "The spell list can turn that window off.");
        add("handbook.harrypottermod.choose.title", "Choosing a spell");
        add("handbook.harrypottermod.choose.press", "Hold %s and press %s");
        add("handbook.harrypottermod.choose.numbers", "Keys 1 to 9");
        add("handbook.harrypottermod.choose.window", "The window top left shows the spell you chose.");
        add("handbook.harrypottermod.mana.title", "Mana");
        add("handbook.harrypottermod.mana.cost", "Casting a spell costs mana.");
        add("handbook.harrypottermod.mana.bar", "The bar above your food shows how much is left.");
        add("handbook.harrypottermod.mana.amount", "%s mana");
        add("handbook.harrypottermod.mana.per_second", "%s a second");
        add("handbook.harrypottermod.mana.slower", "Comes back slower");
        add("handbook.harrypottermod.mana.food", "Above %s of 20 food points you get %s more a second.");
        add("handbook.harrypottermod.mana.extra", "%s more a second");
        add("handbook.harrypottermod.mana.full", "Full mana again");
        add("handbook.harrypottermod.mana.free", "Spells cost nothing");
        add("handbook.harrypottermod.learning.title", "Learning spells");
        add("handbook.harrypottermod.learning.book", "A spell book teaches one spell and is used up.");
        add("handbook.harrypottermod.learning.press", "Hold it and press %s");
        add("handbook.harrypottermod.learning.starters", "You know these from the start:");
        add("handbook.harrypottermod.learning.books", "Spell books you can get:");
        add("handbook.harrypottermod.learning.rest", "Other books are only in Creative mode for now.");
        add("handbook.harrypottermod.commands.title", "Commands");
        add("handbook.harrypottermod.command.book", "Open this book");
        add("handbook.harrypottermod.command.spells", "Your spells");
        add("handbook.harrypottermod.command.mana", "Your mana");
        add("handbook.harrypottermod.command.karma", "Your karma");
        add("handbook.harrypottermod.command.stats", "Titles and duels");
        add("handbook.harrypottermod.command.duel", "Ask for a duel");
        add("handbook.harrypottermod.command.diagon", "Go to the Alley");
        add("handbook.harrypottermod.about.lumos", "Lights up the dark from your wand tip.");
        add("handbook.harrypottermod.about.nox", "Puts out the light from Lumos.");
        add("handbook.harrypottermod.about.lumos_maxima", "Sends a ball of light where you look.");
        add("handbook.harrypottermod.about.lumos_solem", "A burst of sunlight. It sets the undead on fire.");
        add("handbook.harrypottermod.about.accio", "Pulls nearby items to you.");
        add("handbook.harrypottermod.about.wingardium_leviosa", "The Levitation Charm. Lifts a creature or item.");
        add("handbook.harrypottermod.about.alohomora", "The Unlocking Charm. Opens doors, gates and hatches.");
        add("handbook.harrypottermod.about.reparo", "The Mending Charm. Mends your item, bricks and anvils.");
        add("handbook.harrypottermod.about.aguamenti", "The Water-Making Spell. Makes water and puts out fire.");
        add("handbook.harrypottermod.about.aparecium", "The Revealing Charm. You see in the dark, but glow.");
        add("handbook.harrypottermod.about.stupefy", "The Stunning Spell. It stuns and hurts enemies.");
        add("handbook.harrypottermod.about.expelliarmus", "The Disarming Charm. Knocks them back, unarmed.");
        add("handbook.harrypottermod.about.petrificus_totalus", "The Body-Bind Curse. Stops and weakens a target.");
        add("handbook.harrypottermod.about.incendio", "The Fire-Making Spell. Sets things on fire.");
        add("handbook.harrypottermod.about.obliviate", "The Memory Charm. Leaves the target confused.");
        add("handbook.harrypottermod.about.protego", "The Shield Charm. You take less damage for a while.");
        add("handbook.harrypottermod.about.episkey", "Heals you, with a little Regeneration after.");
        add("handbook.harrypottermod.about.reducto", "The Reductor Curse. Blasts objects apart.");
        add("handbook.harrypottermod.about.sectumsempra", "The Slashing Curse. Deep wounds that bleed. Dark magic.");
        add("handbook.harrypottermod.about.avada_kedavra", "The Killing Curse. It kills, and costs you dearly.");
        add("handbook.harrypottermod.fact.known", "Known:");
        add("handbook.harrypottermod.fact.type", "Type:");
        add("handbook.harrypottermod.fact.mana", "Mana:");
        add("handbook.harrypottermod.fact.cooldown", "Cooldown:");
        add("handbook.harrypottermod.fact.power", "Wand power:");
        add("handbook.harrypottermod.fact.karma", "Karma:");
        add("handbook.harrypottermod.fact.health", "Health:");
        add("handbook.harrypottermod.fact.wand", "Your wand:");
        add("handbook.harrypottermod.fact.get", "Get it from:");
        add("handbook.harrypottermod.fact.craft", "Craft with:");
        add("handbook.harrypottermod.fact.sold", "Sold by:");
        add("handbook.harrypottermod.fact.price", "Price:");
        add("handbook.harrypottermod.fact.look", "Look for:");
        add("handbook.harrypottermod.fact.open", "To open:");
        add("handbook.harrypottermod.fact.brick", "Which brick:");
        add("handbook.harrypottermod.fact.no_wand", "No wand:");
        add("handbook.harrypottermod.fact.way_in", "Way in:");
        add("handbook.harrypottermod.fact.way_back", "Way back:");
        add("handbook.harrypottermod.fact.command", "Or type:");
        add("handbook.harrypottermod.fact.cast", "Cast:");
        add("handbook.harrypottermod.fact.open_list", "Spell list:");
        add("handbook.harrypottermod.fact.quick", "Pick quickly:");
        add("handbook.harrypottermod.fact.hold", "You hold:");
        add("handbook.harrypottermod.fact.still", "Standing still:");
        add("handbook.harrypottermod.fact.sprinting", "Sprinting:");
        add("handbook.harrypottermod.fact.regeneration", "Regeneration:");
        add("handbook.harrypottermod.fact.respawn", "Respawning:");
        add("handbook.harrypottermod.fact.creative", "Creative mode:");
        add("handbook.harrypottermod.fact.check", "See yours:");
        add("handbook.harrypottermod.fact.read", "To learn it:");
        add("handbook.harrypottermod.fact.known_list", "See yours:");
        add("handbook.harrypottermod.fact.strength", "Power:");
        add("handbook.harrypottermod.fact.uses", "Uses:");
        add("handbook.harrypottermod.fact.restores", "Gives:");
        add("handbook.harrypottermod.fact.drink", "Drink:");
        add("handbook.harrypottermod.fact.ask", "Ask:");
        add("handbook.harrypottermod.fact.answer", "Answer:");
        add("handbook.harrypottermod.fact.give_up", "Give up:");
        add("handbook.harrypottermod.fact.yours", "See yours:");
        add("handbook.harrypottermod.fact.range", "Range:");
        add("handbook.harrypottermod.fact.start_at", "You start at:");
        add("handbook.harrypottermod.fact.dark_wizard", "Dark Wizard:");
        add("handbook.harrypottermod.fact.light_wizard", "Light Wizard:");
        add("handbook.harrypottermod.fact.lowest", "Never below:");
        add("handbook.harrypottermod.known.yes", "Yes");
        add("handbook.harrypottermod.known.no", "Not yet");
        add("handbook.harrypottermod.kind.charm", "Charm");
        add("handbook.harrypottermod.kind.jinx", "Jinx");
        add("handbook.harrypottermod.kind.curse", "Curse");
        add("handbook.harrypottermod.kind.transfiguration", "Transfiguration");
        add("handbook.harrypottermod.kind.defensive", "Defensive");
        add("handbook.harrypottermod.kind.healing", "Healing");
        add("handbook.harrypottermod.kind.advanced", "Advanced");
        add("handbook.harrypottermod.kind.unforgivable", "Unforgivable Curse");
        add("handbook.harrypottermod.seconds", "%s s");
        add("handbook.harrypottermod.percent", "%s%%");
        add("handbook.harrypottermod.power.matters", "Changes it");
        add("handbook.harrypottermod.power.no_difference", "Makes no change");
        add("handbook.harrypottermod.lumos.again", "Cast it again to put it out. That costs nothing.");
        add("handbook.harrypottermod.dark.hit", "You lose %s each hit");
        add("handbook.harrypottermod.dark.cast", "You lose %s each cast");
        add("handbook.harrypottermod.dark.health", "Half a heart, for good");
        add("handbook.harrypottermod.dark.wand", "Wears it badly");
        add("handbook.harrypottermod.dark.hearts", "%s heart");
        add("handbook.harrypottermod.source.start", "You start with one");
        add("handbook.harrypottermod.source.start_spell", "You know it from the start");
        add("handbook.harrypottermod.source.sold", "Level %s Wandmakers");
        add("handbook.harrypottermod.source.creative", "Creative mode only, for now");
        add("handbook.harrypottermod.levels.1", "%s");
        add("handbook.harrypottermod.levels.2", "%s or %s");
        add("handbook.harrypottermod.levels.3", "%s, %s or %s");
        add("handbook.harrypottermod.levels.4", "%s, %s, %s or %s");
        add("handbook.harrypottermod.levels.5", "%s, %s, %s, %s or %s");
        add("handbook.harrypottermod.recipe.basic_wand", "An Ender Pearl above two sticks");
        add("handbook.harrypottermod.recipe.spell_book_accio", "A book, 4 lapis lazuli and a feather");
        add("handbook.harrypottermod.recipe.spell_book_stupefy", "A book, 4 redstone dust and blaze powder");
        add("handbook.harrypottermod.recipe.spell_book_lumos_maxima", "A book and 4 glowstone dust");
        add("handbook.harrypottermod.recipe.spell_book_lumos_solem", "A book, 4 glowstone dust and a sunflower");
        add("handbook.harrypottermod.price.emerald", "1 emerald");
        add("handbook.harrypottermod.price.emeralds", "%s emeralds");
        add("handbook.harrypottermod.price.range", "%s to %s emeralds");
        add("handbook.harrypottermod.price.both", "%s x %s and %s x %s");
        add("handbook.harrypottermod.wands.title", "About wands");
        add("handbook.harrypottermod.wands.power", "Wand power changes how strong some spells are.");
        add("handbook.harrypottermod.wands.says", "Each spell says whether it does.");
        add("handbook.harrypottermod.wandmakers.title", "Wandmakers");
        add("handbook.harrypottermod.wandmakers.job", "Put an %s near a villager with no job.");
        add("handbook.harrypottermod.wandmakers.sells", "A Wandmaker sells wands and books for emeralds.");
        add("handbook.harrypottermod.wandmakers.levels", "Each level adds two trades, picked at random.");
        add("handbook.harrypottermod.wandmakers.ollivander", "Mr. Ollivander only has level %s trades.");
        add("handbook.harrypottermod.wandmakers.level", "Level %s: %s");
        add("handbook.harrypottermod.potions.drink", "Gives mana back at once.");
        add("handbook.harrypottermod.potions.press", "Press %s");
        add("handbook.harrypottermod.potions.full", "You can't drink it when your mana is full.");
        add("handbook.harrypottermod.pub.title", "The Leaky Cauldron");
        add("handbook.harrypottermod.pub.where", "About half of all villages have this old pub.");
        add("handbook.harrypottermod.pub.look", "Red bricks and a cauldron over the door");
        add("handbook.harrypottermod.pub.street", "Look at the ends of village streets.");
        add("handbook.harrypottermod.pub.new", "Only in villages nobody has visited, and not abandoned ones.");
        add("handbook.harrypottermod.pub.tom", "Tom, the landlord, stands at the bar. Use him for a hint.");
        add("handbook.harrypottermod.pub.tom_dies", "If he dies, he is back after a minute or so.");
        add("handbook.harrypottermod.wall.title", "The brick wall");
        add("handbook.harrypottermod.wall.hides", "The wall in the pub's yard hides the way.");
        add("handbook.harrypottermod.wall.open", "Use a wand on the right brick");
        add("handbook.harrypottermod.wall.brick", "Three up and two across from the bin");
        add("handbook.harrypottermod.wall.no_wand", "Use Tom and he opens it");
        add("handbook.harrypottermod.diagon.title", "Diagon Alley");
        add("handbook.harrypottermod.diagon.where", "A hidden street of shops.");
        add("handbook.harrypottermod.diagon.way_in", "A Leaky Cauldron's wall");
        add("handbook.harrypottermod.diagon.way_back", "The arch at the end of the street");
        add("handbook.harrypottermod.diagon.keepers", "Every shop has someone behind the counter.");
        add("handbook.harrypottermod.diagon.protected", "Magic protects it, so you can't change it.");
        add("handbook.harrypottermod.ollivander.sells", "Mr. Ollivander sells wands and spell books.");
        add("handbook.harrypottermod.ollivander.level", "He has two of these level %s trades, picked at random.");
        add("handbook.harrypottermod.shop.pays", "The shopkeeper takes emeralds.");
        add("handbook.harrypottermod.shop.restock", "Sold out things come back up to twice a day.");
        add("handbook.harrypottermod.shop.potages_cauldrons", "Potage's Cauldrons");
        add("handbook.harrypottermod.shop.eeylops_owls", "Eeylops Owls");
        add("handbook.harrypottermod.shop.flourish_and_blotts", "Flourish & Blotts");
        add("handbook.harrypottermod.shop.madam_malkins", "Madam Malkin's");
        add("handbook.harrypottermod.shop.ollivanders", "Ollivanders");
        add("handbook.harrypottermod.shop.quality_quidditch", "Quality Quidditch");
        add("handbook.harrypottermod.shop.slug_and_jiggers", "Slug & Jiggers");
        add("handbook.harrypottermod.shop.scribbulus", "Scribbulus");
        add("handbook.harrypottermod.shop.owl_post", "Owl Post");
        add("handbook.harrypottermod.shop.apothecary", "Apothecary");
        add("handbook.harrypottermod.shop.gambol_and_japes", "Gambol & Japes");
        add("handbook.harrypottermod.shop.twilfitts", "Twilfitt's");
        add("handbook.harrypottermod.shop.fortescues_ices", "Fortescue's Ices");
        add("handbook.harrypottermod.shop.wiseacres", "Wiseacre's");
        add("handbook.harrypottermod.shop.magical_menagerie", "Magical Menagerie");
        add("handbook.harrypottermod.shop.obscurus_books", "Obscurus Books");
        add("handbook.harrypottermod.goods.count", "%s x %s");
        add("handbook.harrypottermod.goods.colour", "%s (%s)");
        add("handbook.harrypottermod.duel.title", "Duelling");
        add("handbook.harrypottermod.duel.answer", "/duel accept or /duel decline");
        add("handbook.harrypottermod.duel.end", "The duel ends when one of you dies.");
        add("handbook.harrypottermod.duel.real", "That player loses, however it happened. The death is real.");
        add("handbook.harrypottermod.duel.leaving", "Leaving the game loses too.");
        add("handbook.harrypottermod.titles.title", "Wizard titles");
        add("handbook.harrypottermod.titles.earn", "Casting spells and winning duels earns titles.");
        add("handbook.harrypottermod.titles.name", "%s:");
        add("handbook.harrypottermod.titles.wins", "%s wins, %s casts");
        add("handbook.harrypottermod.titles.casts", "%s casts");
        add("handbook.harrypottermod.karma.title", "Karma");
        add("handbook.harrypottermod.karma.to", "%s to %s");
        add("handbook.harrypottermod.karma.or_less", "%s or less");
        add("handbook.harrypottermod.karma.or_more", "%s or more");
        add("handbook.harrypottermod.karma.no_way_back", "No spell gives karma back yet.");
        add("handbook.harrypottermod.dark.title", "Dark magic");

        // Wand window
        add("gui.harrypottermod.wand_window", "Wand window: %s");
        add("gui.harrypottermod.wand_window.short", "Hint: %s");
        add("gui.harrypottermod.wand_window.on", "On");
        add("gui.harrypottermod.wand_window.off", "Off");
        add("hud.harrypottermod.cost", "%s ✦");
        add("hud.harrypottermod.cast", "[%s] Cast");
        add("hud.harrypottermod.put_out", "[%s] Put out");
        add("hud.harrypottermod.change", "[%s] + [%s] Change spell");
        add("hud.harrypottermod.no_spell", "No spell chosen");
        add("hud.harrypottermod.choose", "[%s] + [%s] Choose a spell");
        add("hud.harrypottermod.no_mana", "Not enough mana");

        // Sound Subtitles
        add("spell.harrypottermod.lumos.cast", "Lumos spell cast");
        add("spell.harrypottermod.nox.cast", "Nox spell cast");
        add("spell.harrypottermod.lumos_maxima.cast", "Lumos Maxima spell cast");
        add("spell.harrypottermod.lumos_solem.cast", "Lumos Solem spell cast");
        add("spell.harrypottermod.accio.cast", "Accio spell cast");
        add("spell.harrypottermod.stupefy.cast", "Stupefy spell cast");
        add("spell.harrypottermod.avada_kedavra.cast", "Avada Kedavra spell cast");
        add("spell.harrypottermod.avada_kedavra.hit", "Avada Kedavra impact");
        add("spell.harrypottermod.expelliarmus.cast", "Expelliarmus spell cast");
        add("spell.harrypottermod.protego.cast", "Protego spell cast");
        add("spell.harrypottermod.wingardium_leviosa.cast", "Wingardium Leviosa spell cast");
        add("item.harrypottermod.wand.whoosh", "Wand swoosh");
        add("spell.harrypottermod.impact", "Spell impact");

        // Advancements
        advancement(WizardAdvancement.ROOT, "Your Wizarding World",
                "Keep your Wizard's Handbook with you");
        advancement(WizardAdvancement.FIRST_SPELL, "Sparks at Last",
                "Cast any spell with a wand");
        advancement(WizardAdvancement.LUMOS, "A Light of Your Own",
                "Cast Lumos to light your wand tip");
        advancement(WizardAdvancement.LEAKY_CAULDRON, "A Pub Worth Finding",
                "Step inside a Leaky Cauldron at the end of a village street");
        advancement(WizardAdvancement.TOM, "Meet the Landlord",
                "Talk to Tom at the Leaky Cauldron");
        advancement(WizardAdvancement.OPEN_WALL, "Tap the Right Brick",
                "Tap the yard wall with a wand, or have Tom open it");
        advancement(WizardAdvancement.DIAGON_ALLEY, "The Hidden Street",
                "Go to Diagon Alley through the wall or with /diagonalley");
        advancement(WizardAdvancement.SPELL_BOOK, "Read All About It",
                "Learn a spell from a spell book");
        advancement(WizardAdvancement.SECOND_WAND, "A Spare Wand",
                "Get any wand other than the Basic Wand");
        advancement(WizardAdvancement.OLLIVANDER, "A Wandmaker's Customer",
                "Buy something from Mr. Ollivander");
        advancement(WizardAdvancement.ACCIO, "Come Here, You",
                "Use Accio to pull a dropped item to you");
        advancement(WizardAdvancement.STUPEFY, "Out Cold",
                "Stun a creature with Stupefy");
        advancement(WizardAdvancement.LUMOS_SOLEM, "Sunshine on Demand",
                "Set an undead creature alight with Lumos Solem");
        advancement(WizardAdvancement.DUEL, "Last Wizard Standing",
                "Win a duel against another player with /duel");
        advancement(WizardAdvancement.STRONG_WAND, "Serious Woodwork",
                "Get a wand with " + Math.round(WizardProgress.STRONG_WAND_POWER * 100) + "% power or more");
        advancement(WizardAdvancement.FIVE_SPELLS, "Quick Study",
                "Know " + WizardProgress.SPELLS_TO_KNOW + " spells");
        advancement(WizardAdvancement.FIVE_SHOPS, "Out Shopping",
                "Buy something in " + WizardProgress.SHOPS_IN_A_SPREE + " different shops");
        advancement(WizardAdvancement.EVERY_SHOP, "Every Last Shop",
                "Buy something in every shop, Ollivanders too");
        advancement(WizardAdvancement.KILLING_CURSE, "A Line Crossed",
                "Cast Avada Kedavra, and pay what it costs");

        // Wizard Titles
        add("title.harrypottermod.apprentice_wizard", "Apprentice Wizard");
        add("title.harrypottermod.novice_wizard", "Novice Wizard");
        add("title.harrypottermod.journeyman_wizard", "Journeyman Wizard");
        add("title.harrypottermod.skilled_wizard", "Skilled Wizard");
        add("title.harrypottermod.expert_wizard", "Expert Wizard");
        add("title.harrypottermod.master_wizard", "Master Wizard");
        add("title.harrypottermod.legendary_wizard", "Legendary Wizard");
    }

    private void advancement(WizardAdvancement advancement, String title, String description) {
        add(advancement.titleKey(), title);
        add(advancement.descriptionKey(), description);
    }
}


