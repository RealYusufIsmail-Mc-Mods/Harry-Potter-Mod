package io.github.realyusufismail.harrypotter.datagen;

import io.github.realyusufismail.harrypotter.HarryPotterMod;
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
        add(HarryPotterItemsInit.BASIC_WAND.get(), "Basic Oak Wand");
        add(HarryPotterItemsInit.APPRENTICE_WAND.get(), "Vine Wand");
        add(HarryPotterItemsInit.MASTER_WAND.get(), "The Sensi Wand");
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

        // Structures
        add("structure.harrypottermod.diagon_alley", "Diagon Alley");

        // Spell selector
        add("gui.harrypottermod.wand_light", "Wand light: %s");
        add("gui.harrypottermod.wand_light.smooth", "Smooth");
        add("gui.harrypottermod.wand_light.fast", "Fast");
        add("gui.harrypottermod.wand_light.off", "Off");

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

        // Wizard Titles
        add("title.harrypottermod.apprentice_wizard", "Apprentice Wizard");
        add("title.harrypottermod.novice_wizard", "Novice Wizard");
        add("title.harrypottermod.journeyman_wizard", "Journeyman Wizard");
        add("title.harrypottermod.skilled_wizard", "Skilled Wizard");
        add("title.harrypottermod.expert_wizard", "Expert Wizard");
        add("title.harrypottermod.master_wizard", "Master Wizard");
        add("title.harrypottermod.legendary_wizard", "Legendary Wizard");
    }
}


