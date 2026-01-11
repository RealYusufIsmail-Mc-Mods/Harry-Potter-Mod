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
        add(HarryPotterItemsInit.MASTER_WAND.get(), "Elder Wood Wand");
        add(HarryPotterItemsInit.PHOENIX_WAND.get(), "Phoenix Feather Wand");
        add(HarryPotterItemsInit.DRAGON_WAND.get(), "Dragon Heartstring Wand");
        add(HarryPotterItemsInit.UNICORN_WAND.get(), "Unicorn Hair Wand");
        add(HarryPotterItemsInit.ELDER_WAND.get(), "The Elder Wand");

        // Guidebook
        add(HarryPotterItemsInit.WIZARDS_HANDBOOK.get(), "Wizard's Handbook");

        // Spell Books
        add(HarryPotterItemsInit.SPELL_BOOK_ACCIO.get(), "Spell Book: Accio");
        add(HarryPotterItemsInit.SPELL_BOOK_STUPEFY.get(), "Spell Book: Stupefy");
        add(HarryPotterItemsInit.SPELL_BOOK_AVADA_KEDAVRA.get(), "Spell Book: Avada Kedavra");

        // Spells
        add("spell.harrypottermod.lumos", "Lumos");
        add("spell.harrypottermod.lumos.desc", "Creates a magical light in front of you");
        add("spell.harrypottermod.nox", "Nox");
        add("spell.harrypottermod.nox.desc", "Extinguishes the light from Lumos");
        add("spell.harrypottermod.accio", "Accio");
        add("spell.harrypottermod.accio.desc", "Summons nearby items to you");
        add("spell.harrypottermod.stupefy", "Stupefy");
        add("spell.harrypottermod.stupefy.desc", "Stuns and damages enemies");
        add("spell.harrypottermod.avada_kedavra", "Avada Kedavra");
        add("spell.harrypottermod.avada_kedavra.desc", "The Killing Curse - Instantly kills target but permanently removes half a heart from YOU");

        // Karma System
        add("karma.harrypottermod.dark_wizard", "Dark Wizard");
        add("karma.harrypottermod.light_wizard", "Light Wizard");
        add("karma.harrypottermod.neutral", "Neutral");
        add("karma.harrypottermod.warning", "WARNING: Unforgivable curses permanently reduce your max health!");

        // Villager Profession
        add("entity.minecraft.villager.harrypottermod.wandmaker", "Wandmaker (Ollivander)");

        // Structures
        add("structure.harrypottermod.wand_shop", "Gregorovitch's Wand Emporium");

        // Villagers
        add("entity.minecraft.villager.wandmaker", "Wandmaker");
        add("entity.minecraft.villager.harrypottermod.wandmaker", "Grindelwald (Wandmaker)");
    }
}


