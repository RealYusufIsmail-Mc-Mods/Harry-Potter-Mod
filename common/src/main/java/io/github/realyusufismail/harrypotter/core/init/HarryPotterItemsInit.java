package io.github.realyusufismail.harrypotter.core.init;

import io.github.realyusufismail.harrypotter.HarryPotterMod;
import io.github.realyusufismail.harrypotter.items.ManaPotionItem;
import io.github.realyusufismail.harrypotter.items.SpellBookItem;
import io.github.realyusufismail.harrypotter.items.WandItem;
import io.github.realyusufismail.harrypotter.items.WizardsHandbookItem;
import io.github.realyusufismail.harrypotter.platform.registry.RegistrationProvider;
import io.github.realyusufismail.harrypotter.platform.registry.RegistryObject;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;

public class HarryPotterItemsInit {
    public static final RegistrationProvider<Item> ITEMS =
            RegistrationProvider.get(Registries.ITEM, HarryPotterMod.MODID);

    // Wands - Different tiers and cores
    // Starter wand (weak, given to new players)
    public static final RegistryObject<Item> BASIC_WAND = ITEMS.register("basic_wand",
            () -> new WandItem(new Item.Properties(), 0.5f, 100, "Unicorn Hair"));

    // Phoenix Feather Core - Balanced, versatile (from Ollivander)
    public static final RegistryObject<Item> PHOENIX_WAND = ITEMS.register("phoenix_wand",
            () -> new WandItem(new Item.Properties(), 1.5f, 300, "Phoenix Feather"));

    // Dragon Heartstring Core - High power, lower durability (from Ollivander)
    public static final RegistryObject<Item> DRAGON_WAND = ITEMS.register("dragon_wand",
            () -> new WandItem(new Item.Properties(), 2.0f, 200, "Dragon Heartstring"));

    // Unicorn Hair Core - Lower power, high durability (from Ollivander)
    public static final RegistryObject<Item> UNICORN_WAND = ITEMS.register("unicorn_wand",
            () -> new WandItem(new Item.Properties(), 1.3f, 500, "Unicorn Hair"));

    // Elder Wand - Legendary tier (future quest reward)
    public static final RegistryObject<Item> ELDER_WAND = ITEMS.register("elder_wand",
            () -> new WandItem(new Item.Properties(), 3.0f, 1000, "Thestral Tail Hair"));

    // Legacy names kept for compatibility
    public static final RegistryObject<Item> APPRENTICE_WAND = ITEMS.register("apprentice_wand",
            () -> new WandItem(new Item.Properties(), 1.5f, 250, "Dragon Heartstring"));

    public static final RegistryObject<Item> MASTER_WAND = ITEMS.register("master_wand",
            () -> new WandItem(new Item.Properties(), 2.0f, 500, "Dragon Heartstring"));

    // Spell Books - Used to learn new spells
    // Each has a unique color for programmatic glow effects (no texture needed!)

    // Basic/Utility Spell Books
    public static final RegistryObject<Item> SPELL_BOOK_ACCIO = ITEMS.register("spell_book_accio",
            () -> new SpellBookItem(new Item.Properties().stacksTo(1), "accio", 0x00BFFF)); // Deep Sky Blue

    public static final RegistryObject<Item> SPELL_BOOK_ALOHOMORA = ITEMS.register("spell_book_alohomora",
            () -> new SpellBookItem(new Item.Properties().stacksTo(1), "alohomora", 0xFFD700)); // Gold

    public static final RegistryObject<Item> SPELL_BOOK_REPARO = ITEMS.register("spell_book_reparo",
            () -> new SpellBookItem(new Item.Properties().stacksTo(1), "reparo", 0x32CD32)); // Lime Green

    public static final RegistryObject<Item> SPELL_BOOK_AGUAMENTI = ITEMS.register("spell_book_aguamenti",
            () -> new SpellBookItem(new Item.Properties().stacksTo(1), "aguamenti", 0x1E90FF)); // Dodger Blue

    public static final RegistryObject<Item> SPELL_BOOK_APARECIUM = ITEMS.register("spell_book_aparecium",
            () -> new SpellBookItem(new Item.Properties().stacksTo(1), "aparecium", 0xFFFFE0)); // Light Yellow

    public static final RegistryObject<Item> SPELL_BOOK_WINGARDIUM_LEVIOSA = ITEMS.register("spell_book_wingardium_leviosa",
            () -> new SpellBookItem(new Item.Properties().stacksTo(1), "wingardium_leviosa", 0xE6E6FA)); // Lavender

    public static final RegistryObject<Item> SPELL_BOOK_LUMOS_MAXIMA = ITEMS.register("spell_book_lumos_maxima",
            () -> new SpellBookItem(new Item.Properties().stacksTo(1), "lumos_maxima", 0xFFEFB0)); // White Gold

    public static final RegistryObject<Item> SPELL_BOOK_LUMOS_SOLEM = ITEMS.register("spell_book_lumos_solem",
            () -> new SpellBookItem(new Item.Properties().stacksTo(1), "lumos_solem", 0xFFC83C)); // Sun Gold

    // Combat Spell Books
    public static final RegistryObject<Item> SPELL_BOOK_STUPEFY = ITEMS.register("spell_book_stupefy",
            () -> new SpellBookItem(new Item.Properties().stacksTo(1), "stupefy", 0xFF4444)); // Red

    public static final RegistryObject<Item> SPELL_BOOK_EXPELLIARMUS = ITEMS.register("spell_book_expelliarmus",
            () -> new SpellBookItem(new Item.Properties().stacksTo(1), "expelliarmus", 0xFF6B6B)); // Coral Red

    public static final RegistryObject<Item> SPELL_BOOK_PETRIFICUS_TOTALUS = ITEMS.register("spell_book_petrificus_totalus",
            () -> new SpellBookItem(new Item.Properties().stacksTo(1), "petrificus_totalus", 0x808080)); // Gray

    public static final RegistryObject<Item> SPELL_BOOK_INCENDIO = ITEMS.register("spell_book_incendio",
            () -> new SpellBookItem(new Item.Properties().stacksTo(1), "incendio", 0xFF4500)); // Orange Red

    public static final RegistryObject<Item> SPELL_BOOK_OBLIVIATE = ITEMS.register("spell_book_obliviate",
            () -> new SpellBookItem(new Item.Properties().stacksTo(1), "obliviate", 0xDA70D6)); // Orchid Purple

    // Defensive Spell Books
    public static final RegistryObject<Item> SPELL_BOOK_PROTEGO = ITEMS.register("spell_book_protego",
            () -> new SpellBookItem(new Item.Properties().stacksTo(1), "protego", 0x87CEEB)); // Sky Blue

    // Healing Spell Books
    public static final RegistryObject<Item> SPELL_BOOK_EPISKEY = ITEMS.register("spell_book_episkey",
            () -> new SpellBookItem(new Item.Properties().stacksTo(1), "episkey", 0xFF69B4)); // Hot Pink

    // Dark Curse Spell Books (Rare)
    public static final RegistryObject<Item> SPELL_BOOK_REDUCTO = ITEMS.register("spell_book_reducto",
            () -> new SpellBookItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE), "reducto", 0xDC143C)); // Crimson

    public static final RegistryObject<Item> SPELL_BOOK_SECTUMSEMPRA = ITEMS.register("spell_book_sectumsempra",
            () -> new SpellBookItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE), "sectumsempra", 0x8B0000)); // Dark Red

    // Unforgivable Curse Spell Books (Epic/Dangerous)
    public static final RegistryObject<Item> SPELL_BOOK_AVADA_KEDAVRA = ITEMS.register("spell_book_avada_kedavra",
            () -> new SpellBookItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC), "avada_kedavra", 0x00FF00)); // Dark Green

    // Guide Book - Teaches players how to use the mod
    public static final RegistryObject<Item> WIZARDS_HANDBOOK = ITEMS.register("wizards_handbook",
            WizardsHandbookItem::new);

    // Mana Potions - Restore mana instantly
    public static final RegistryObject<Item> MINOR_MANA_POTION = ITEMS.register("minor_mana_potion",
            () -> new ManaPotionItem(25, "Minor", Rarity.UNCOMMON));

    public static final RegistryObject<Item> MANA_POTION = ITEMS.register("mana_potion",
            () -> new ManaPotionItem(50, "Standard", Rarity.RARE));

    public static final RegistryObject<Item> GREATER_MANA_POTION = ITEMS.register("greater_mana_potion",
            () -> new ManaPotionItem(100, "Greater", Rarity.EPIC));

    public static void init() {
    }
}
