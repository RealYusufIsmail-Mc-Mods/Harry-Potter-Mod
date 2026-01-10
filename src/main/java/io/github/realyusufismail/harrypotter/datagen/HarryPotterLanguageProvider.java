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
        add(HarryPotterItemsInit.BASIC_WAND.get(), "Basic Wand");
        add(HarryPotterItemsInit.APPRENTICE_WAND.get(), "Apprentice Wand");
        add(HarryPotterItemsInit.MASTER_WAND.get(), "Master Wand");

        // Spell Books
        add(HarryPotterItemsInit.SPELL_BOOK_ACCIO.get(), "Spell Book: Accio");
        add(HarryPotterItemsInit.SPELL_BOOK_STUPEFY.get(), "Spell Book: Stupefy");

        // Spells
        add("spell.harrypottermod.lumos", "Lumos");
        add("spell.harrypottermod.lumos.desc", "Creates a temporary light source");
        add("spell.harrypottermod.accio", "Accio");
        add("spell.harrypottermod.accio.desc", "Summons nearby items to you");
        add("spell.harrypottermod.stupefy", "Stupefy");
        add("spell.harrypottermod.stupefy.desc", "Stuns and damages enemies");

        // Villager Profession
        add("entity.minecraft.villager.harrypottermod.wandmaker", "Wandmaker");
    }
}


