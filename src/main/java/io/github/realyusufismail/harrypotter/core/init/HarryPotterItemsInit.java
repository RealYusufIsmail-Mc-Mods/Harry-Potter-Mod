package io.github.realyusufismail.harrypotter.core.init;

import io.github.realyusufismail.harrypotter.HarryPotterMod;
import io.github.realyusufismail.harrypotter.items.SpellBookItem;
import io.github.realyusufismail.harrypotter.items.WandItem;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class HarryPotterItemsInit {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(HarryPotterMod.MODID);

    // Basic Wand - Starter wand for all players
    public static final DeferredItem<Item> BASIC_WAND = ITEMS.register("basic_wand",
            () -> new WandItem(new Item.Properties()));

    // Spell Books - Used to learn new spells
    public static final DeferredItem<Item> SPELL_BOOK_ACCIO = ITEMS.register("spell_book_accio",
            () -> new SpellBookItem(new Item.Properties().stacksTo(1), "accio"));

    public static final DeferredItem<Item> SPELL_BOOK_STUPEFY = ITEMS.register("spell_book_stupefy",
            () -> new SpellBookItem(new Item.Properties().stacksTo(1), "stupefy"));
}
