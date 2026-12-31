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

        // Spell selector
        add("gui.harrypottermod.wand_light", "Wand light: %s");
        add("gui.harrypottermod.wand_light.smooth", "Smooth");
        add("gui.harrypottermod.wand_light.fast", "Fast");
        add("gui.harrypottermod.wand_light.off", "Off");

        // Handbook
        add("handbook.harrypottermod.title", "The Wizard's Handbook");
        add("handbook.harrypottermod.subtitle", "A guide to wands, mana and magic");
        add("handbook.harrypottermod.turning", "Turn pages with the arrows, the arrow keys or the scroll wheel. Home goes back to the contents.");
        add("handbook.harrypottermod.contents", "Contents");
        add("handbook.harrypottermod.contents_line", "%s. %s");
        add("handbook.harrypottermod.contents_button", "Contents");
        add("handbook.harrypottermod.start.title", "Getting started");
        add("handbook.harrypottermod.start.kit", "You start with a %s, this handbook, and the spells %s and %s.");
        add("handbook.harrypottermod.start.cast", "Hold a wand and press %s to cast your spell.");
        add("handbook.harrypottermod.start.choose", "Hold %s and press %s to choose another spell. Keys 1 to 9 pick one quickly.");
        add("handbook.harrypottermod.start.window", "A window in the top left shows your spell while you hold a wand. The spell list has a button to turn it off.");
        add("handbook.harrypottermod.start.wear", "Each spell has its own cooldown. Casting wears your wand down.");
        add("handbook.harrypottermod.wands.title", "Wands");
        add("handbook.harrypottermod.wands.power", "Wand power changes the damage, healing or time of some spells. Each spell page says if it does.");
        add("handbook.harrypottermod.wands.stats", "Power %s%%, %s uses.");
        add("handbook.harrypottermod.mana.title", "Mana");
        add("handbook.harrypottermod.mana.cost", "Casting a spell costs mana. You can hold %s. The drops above your hotbar show how much you have.");
        add("handbook.harrypottermod.mana.regen", "Mana comes back on its own: %s a second when you stand still. It is slower when you sprint.");
        add("handbook.harrypottermod.mana.food", "With more than %s food points (out of 20) you get %s more a second.");
        add("handbook.harrypottermod.mana.regeneration", "The Regeneration effect gives %s more a second.");
        add("handbook.harrypottermod.mana.death", "You have full mana again when you respawn.");
        add("handbook.harrypottermod.mana.creative", "In Creative mode spells cost no mana.");
        add("handbook.harrypottermod.mana.check", "Type /mana check to see the number.");
        add("handbook.harrypottermod.potions.title", "Mana potions");
        add("handbook.harrypottermod.potions.drink", "Press %s to drink a potion and get mana back at once. You cannot drink one when your mana is full.");
        add("handbook.harrypottermod.potions.restores", "Gives %s mana.");
        add("handbook.harrypottermod.finding.title", "Finding spells");
        add("handbook.harrypottermod.finding.book", "A spell book teaches one spell. Hold it and press %s. The book is used up.");
        add("handbook.harrypottermod.finding.known", "You know %s and %s from the start.");
        add("handbook.harrypottermod.finding.rest", "All other spell books are only in Creative mode for now.");
        add("handbook.harrypottermod.finding.list", "Type /spell list to see the spells you know.");
        add("handbook.harrypottermod.wandmakers.title", "Wandmakers");
        add("handbook.harrypottermod.wandmakers.job", "Place an %s near a villager with no job and it becomes a Wandmaker.");
        add("handbook.harrypottermod.wandmakers.trades", "A Wandmaker sells wands and books for emeralds. Each new level adds two trades, picked at random from that level.");
        add("handbook.harrypottermod.wandmakers.ollivander", "Mr. Ollivander in Diagon Alley starts at level %s, so he only has trades from that level.");
        add("handbook.harrypottermod.wandmakers.pictures", "Point at a picture to see its name.");
        add("handbook.harrypottermod.wandmakers.level", "Level %s: %s");
        add("handbook.harrypottermod.karma.title", "Karma");
        add("handbook.harrypottermod.karma.range", "Karma runs from %s to %s. You start at 0.");
        add("handbook.harrypottermod.karma.sectumsempra", "Each time %s hits, you lose %s karma.");
        add("handbook.harrypottermod.karma.curse", "Each %s costs %s karma and half a heart of your top health for good. You never drop below %s heart.");
        add("handbook.harrypottermod.karma.titles", "At %s or less you are a Dark Wizard. At %s or more you are a Light Wizard. No spell gives karma back yet.");
        add("handbook.harrypottermod.karma.check", "Type /karma get to see yours.");
        add("handbook.harrypottermod.duels.title", "Duels");
        add("handbook.harrypottermod.duels.ask", "Type /duel and a player's name to ask for a duel. They answer with /duel accept or /duel decline.");
        add("handbook.harrypottermod.duels.end", "The duel ends when one of you dies. That player loses, however they died. It is a real death.");
        add("handbook.harrypottermod.duels.forfeit", "Type /duel forfeit to give up. Leaving the game loses too.");
        add("handbook.harrypottermod.duels.titles", "Casting spells and winning duels earns titles. Type /wizardstats to see yours.");
        add("handbook.harrypottermod.duels.title.casts", "%s: %s casts");
        add("handbook.harrypottermod.duels.title.wins", "%s: %s wins, %s casts");
        add("handbook.harrypottermod.pub.title", "The Leaky Cauldron");
        add("handbook.harrypottermod.pub.where", "About half of all villages have this old pub. Look at the ends of the streets for red bricks and a cauldron over the door.");
        add("handbook.harrypottermod.pub.new", "It only appears in villages nobody has visited yet, and never in abandoned ones.");
        add("handbook.harrypottermod.pub.tom", "Tom, the landlord, stands at the bar. Use him to hear a hint. If he dies, he is back after a minute or so.");
        add("handbook.harrypottermod.pub.yard", "The brick wall in the yard hides the way to Diagon Alley. Use a wand on the brick three up and two across from the bin. If you have no wand, use Tom and he will open it.");
        add("handbook.harrypottermod.diagon.title", "Diagon Alley");
        add("handbook.harrypottermod.diagon.where", "A hidden street of shops. Every Leaky Cauldron leads to it, through the wall in the yard. The arch at the end of the street takes you back.");
        add("handbook.harrypottermod.diagon.command", "You can also type /diagonalley to go there.");
        add("handbook.harrypottermod.diagon.ollivander", "Mr. Ollivander waits in his wand shop. The other shops have no shopkeeper yet.");
        add("handbook.harrypottermod.spells.title", "Spells");
        add("handbook.harrypottermod.spell.mana", "Mana: %s");
        add("handbook.harrypottermod.spell.cooldown", "Cooldown: %s s");
        add("handbook.harrypottermod.spell.kind", "Kind: %s");
        add("handbook.harrypottermod.spell.description", "%s.");
        add("handbook.harrypottermod.spell.power", "Wand power: yes");
        add("handbook.harrypottermod.spell.no_power", "Wand power: no");
        add("handbook.harrypottermod.spell.start", "You know it from the start.");
        add("handbook.harrypottermod.spell.lumos", "Cast it again, or cast %s, to put it out. Casting it again is free.");
        add("handbook.harrypottermod.spell.sectumsempra", "Each hit costs %s karma.");
        add("handbook.harrypottermod.spell.avada_kedavra", "Each cast costs %s karma and half a heart for good, and badly wears the wand.");
        add("handbook.harrypottermod.kind.charm", "Charm");
        add("handbook.harrypottermod.kind.jinx", "Jinx");
        add("handbook.harrypottermod.kind.curse", "Curse");
        add("handbook.harrypottermod.kind.transfiguration", "Transfiguration");
        add("handbook.harrypottermod.kind.defensive", "Defensive");
        add("handbook.harrypottermod.kind.healing", "Healing");
        add("handbook.harrypottermod.kind.advanced", "Advanced");
        add("handbook.harrypottermod.kind.unforgivable", "Unforgivable Curse");
        add("handbook.harrypottermod.levels.1", "%s");
        add("handbook.harrypottermod.levels.2", "%s or %s");
        add("handbook.harrypottermod.levels.3", "%s, %s or %s");
        add("handbook.harrypottermod.levels.4", "%s, %s, %s or %s");
        add("handbook.harrypottermod.levels.5", "%s, %s, %s, %s or %s");
        add("handbook.harrypottermod.source.start", "You start with one.");
        add("handbook.harrypottermod.source.sold", "Sold by level %s Wandmakers.");
        add("handbook.harrypottermod.source.sold_for", "Sold by level %s Wandmakers. Price: %s x %s and %s x %s.");
        add("handbook.harrypottermod.source.creative", "Only in Creative mode for now.");
        add("handbook.harrypottermod.recipe.basic_wand", "Craft it with an Ender Pearl above two sticks.");
        add("handbook.harrypottermod.recipe.spell_book_accio", "Craft it with a book, 4 lapis lazuli and a feather.");
        add("handbook.harrypottermod.recipe.spell_book_stupefy", "Craft it with a book, 4 redstone dust and blaze powder.");
        add("handbook.harrypottermod.recipe.spell_book_lumos_maxima", "Craft it with a book and 4 glowstone dust.");
        add("handbook.harrypottermod.recipe.spell_book_lumos_solem", "Craft it with a book, 4 glowstone dust and a sunflower.");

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
        advancement(WizardAdvancement.LUMOS, "A Light Of Your Own",
                "Cast Lumos to light your wand tip");
        advancement(WizardAdvancement.LEAKY_CAULDRON, "A Pub Worth Finding",
                "Step inside a Leaky Cauldron at the end of a village street");
        advancement(WizardAdvancement.TOM, "Meet the Landlord",
                "Talk to Tom at the Leaky Cauldron");
        advancement(WizardAdvancement.OPEN_WALL, "Three Up, Two Across",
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


