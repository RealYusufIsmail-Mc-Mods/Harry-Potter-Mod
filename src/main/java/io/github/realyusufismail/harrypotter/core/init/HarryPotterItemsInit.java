package io.github.realyusufismail.harrypotter.core.init;

import io.github.realyusufismail.harrypotter.HarryPotterMod;
import io.github.realyusufismail.harrypotter.items.ManaPotionItem;
import io.github.realyusufismail.harrypotter.items.SpellBookItem;
import io.github.realyusufismail.harrypotter.items.WandItem;
import io.github.realyusufismail.harrypotter.items.WizardsHandbookItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class HarryPotterItemsInit {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(HarryPotterMod.MODID);

    // Wands - Different tiers and cores
    // Starter wand (weak, given to new players)
    public static final DeferredItem<Item> BASIC_WAND = ITEMS.register("basic_wand",
            () -> new WandItem(new Item.Properties(), 0.5f, 100, "Oak"));

    // Phoenix Feather Core - Balanced, versatile (from Ollivander)
    public static final DeferredItem<Item> PHOENIX_WAND = ITEMS.register("phoenix_wand",
            () -> new WandItem(new Item.Properties(), 1.5f, 300, "Phoenix Feather"));

    // Dragon Heartstring Core - High power, lower durability (from Ollivander)
    public static final DeferredItem<Item> DRAGON_WAND = ITEMS.register("dragon_wand",
            () -> new WandItem(new Item.Properties(), 2.0f, 200, "Dragon Heartstring"));

    // Unicorn Hair Core - Lower power, high durability (from Ollivander)
    public static final DeferredItem<Item> UNICORN_WAND = ITEMS.register("unicorn_wand",
            () -> new WandItem(new Item.Properties(), 1.3f, 500, "Unicorn Hair"));

    // Elder Wand - Legendary tier (future quest reward)
    public static final DeferredItem<Item> ELDER_WAND = ITEMS.register("elder_wand",
            () -> new WandItem(new Item.Properties(), 3.0f, 1000, "Thestral Tail Hair"));

    // Legacy names kept for compatibility
    public static final DeferredItem<Item> APPRENTICE_WAND = ITEMS.register("apprentice_wand",
            () -> new WandItem(new Item.Properties(), 1.5f, 250, "Vine"));

    public static final DeferredItem<Item> MASTER_WAND = ITEMS.register("master_wand",
            () -> new WandItem(new Item.Properties(), 2.0f, 500, "Elder"));

    // Spell Books - Used to learn new spells
    // Each has a unique color for programmatic glow effects (no texture needed!)
    public static final DeferredItem<Item> SPELL_BOOK_ACCIO = ITEMS.register("spell_book_accio",
            () -> new SpellBookItem(new Item.Properties().stacksTo(1), "accio", 0x00BFFF)); // Deep Sky Blue

    public static final DeferredItem<Item> SPELL_BOOK_STUPEFY = ITEMS.register("spell_book_stupefy",
            () -> new SpellBookItem(new Item.Properties().stacksTo(1), "stupefy", 0xFF4444)); // Red

    public static final DeferredItem<Item> SPELL_BOOK_AVADA_KEDAVRA = ITEMS.register("spell_book_avada_kedavra",
            () -> new SpellBookItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC), "avada_kedavra", 0x00FF00)); // Dark Green

    // Guide Book - Teaches players how to use the mod
    public static final DeferredItem<Item> WIZARDS_HANDBOOK = ITEMS.register("wizards_handbook",
            WizardsHandbookItem::new);

    // Mana Potions - Restore mana instantly
    public static final DeferredItem<Item> MINOR_MANA_POTION = ITEMS.register("minor_mana_potion",
            () -> new ManaPotionItem(25, "Minor", Rarity.UNCOMMON));

    public static final DeferredItem<Item> MANA_POTION = ITEMS.register("mana_potion",
            () -> new ManaPotionItem(50, "Standard", Rarity.RARE));

    public static final DeferredItem<Item> GREATER_MANA_POTION = ITEMS.register("greater_mana_potion",
            () -> new ManaPotionItem(100, "Greater", Rarity.EPIC));
}
