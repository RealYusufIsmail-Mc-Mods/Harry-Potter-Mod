package io.github.realyusufismail.harrypotter.core.init;

import io.github.realyusufismail.harrypotter.HarryPotterMod;
import io.github.realyusufismail.harrypotter.items.SpellBookItem;
import io.github.realyusufismail.harrypotter.items.WandItem;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class HarryPotterItemsInit {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(HarryPotterMod.MODID);

    // Wands - Different tiers
    public static final DeferredItem<Item> BASIC_WAND = ITEMS.register("basic_wand",
            () -> new WandItem(new Item.Properties(), 1.0f, 100));

    public static final DeferredItem<Item> APPRENTICE_WAND = ITEMS.register("apprentice_wand",
            () -> new WandItem(new Item.Properties(), 1.5f, 250));

    public static final DeferredItem<Item> MASTER_WAND = ITEMS.register("master_wand",
            () -> new WandItem(new Item.Properties(), 2.0f, 500));

    // Spell Books - Used to learn new spells
    public static final DeferredItem<Item> SPELL_BOOK_ACCIO = ITEMS.register("spell_book_accio",
            () -> new SpellBookItem(new Item.Properties().stacksTo(1), "accio"));

    public static final DeferredItem<Item> SPELL_BOOK_STUPEFY = ITEMS.register("spell_book_stupefy",
            () -> new SpellBookItem(new Item.Properties().stacksTo(1), "stupefy"));
}
