package io.github.realyusufismail.harrypotter.datagen;

import io.github.realyusufismail.harrypotter.HarryPotterMod;
import io.github.realyusufismail.harrypotter.core.init.HarryPotterItemsInit;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public class HarryPotterItemModelProvider extends ItemModelProvider {
    public HarryPotterItemModelProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, HarryPotterMod.MODID, existingFileHelper);
    }

    @Override
    protected void registerModels() {
        // Guide Book
        simpleItem(HarryPotterItemsInit.WIZARDS_HANDBOOK.get());

        // Wands - handheld models (each has unique texture)
        handheldModItem(HarryPotterItemsInit.BASIC_WAND.get());
        handheldModItem(HarryPotterItemsInit.APPRENTICE_WAND.get());
        handheldModItem(HarryPotterItemsInit.MASTER_WAND.get());
        handheldModItem(HarryPotterItemsInit.DRAGON_WAND.get());
        handheldModItem(HarryPotterItemsInit.UNICORN_WAND.get());
        handheldModItem(HarryPotterItemsInit.ELDER_WAND.get());

        // Spell Books - ALL use spell_book.png (no duplication needed!)
        // Utility/Charm Spells
        spellBookItem(HarryPotterItemsInit.SPELL_BOOK_ACCIO.get());
        spellBookItem(HarryPotterItemsInit.SPELL_BOOK_ALOHOMORA.get());
        spellBookItem(HarryPotterItemsInit.SPELL_BOOK_REPARO.get());
        spellBookItem(HarryPotterItemsInit.SPELL_BOOK_AGUAMENTI.get());
        spellBookItem(HarryPotterItemsInit.SPELL_BOOK_APARECIUM.get());
        spellBookItem(HarryPotterItemsInit.SPELL_BOOK_WINGARDIUM_LEVIOSA.get());
        spellBookItem(HarryPotterItemsInit.SPELL_BOOK_LUMOS_MAXIMA.get());
        spellBookItem(HarryPotterItemsInit.SPELL_BOOK_LUMOS_SOLEM.get());

        // Combat Spells
        spellBookItem(HarryPotterItemsInit.SPELL_BOOK_STUPEFY.get());
        spellBookItem(HarryPotterItemsInit.SPELL_BOOK_EXPELLIARMUS.get());
        spellBookItem(HarryPotterItemsInit.SPELL_BOOK_PETRIFICUS_TOTALUS.get());
        spellBookItem(HarryPotterItemsInit.SPELL_BOOK_INCENDIO.get());
        spellBookItem(HarryPotterItemsInit.SPELL_BOOK_OBLIVIATE.get());

        // Defensive Spells
        spellBookItem(HarryPotterItemsInit.SPELL_BOOK_PROTEGO.get());

        // Healing Spells
        spellBookItem(HarryPotterItemsInit.SPELL_BOOK_EPISKEY.get());

        // Dark Curses
        spellBookItem(HarryPotterItemsInit.SPELL_BOOK_REDUCTO.get());
        spellBookItem(HarryPotterItemsInit.SPELL_BOOK_SECTUMSEMPRA.get());

        // Unforgivable Curses
        spellBookItem(HarryPotterItemsInit.SPELL_BOOK_AVADA_KEDAVRA.get());

        // Mana Potions
        simpleItem(HarryPotterItemsInit.MINOR_MANA_POTION.get());
        simpleItem(HarryPotterItemsInit.MANA_POTION.get());
        simpleItem(HarryPotterItemsInit.GREATER_MANA_POTION.get());
    }

    private void simpleItem(Item item) {
        String name = BuiltInRegistries.ITEM.getKey(item).getPath();
        withExistingParent(name, "item/generated")
                .texture("layer0", ResourceLocation.fromNamespaceAndPath(HarryPotterMod.MODID, "item/" + name));
    }

    private void handheldModItem(Item item) {
        String name = BuiltInRegistries.ITEM.getKey(item).getPath();
        withExistingParent(name, "item/handheld")
                .texture("layer0", ResourceLocation.fromNamespaceAndPath(HarryPotterMod.MODID, "item/" + name));
    }

    /**
     * Creates a spell book model that uses the shared spell_book.png texture.
     * All spell books use the same base texture - visual differences come from the foil effect.
     */
    private void spellBookItem(Item item) {
        String name = BuiltInRegistries.ITEM.getKey(item).getPath();
        withExistingParent(name, "item/generated")
                .texture("layer0", ResourceLocation.fromNamespaceAndPath(HarryPotterMod.MODID, "item/spell_book"));
    }
}

