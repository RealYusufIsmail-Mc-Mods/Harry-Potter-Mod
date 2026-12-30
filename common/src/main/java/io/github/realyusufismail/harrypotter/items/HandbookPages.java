package io.github.realyusufismail.harrypotter.items;

import io.github.realyusufismail.harrypotter.capabilities.ManaCapability;
import io.github.realyusufismail.harrypotter.core.init.HarryPotterItemsInit;
import io.github.realyusufismail.harrypotter.events.ManaRegenHandler;
import io.github.realyusufismail.harrypotter.platform.registry.RegistryObject;
import io.github.realyusufismail.harrypotter.spells.SpellRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class HandbookPages {
    public static final int LAST_PAGE = 6;

    private HandbookPages() {
    }

    public static List<Component> page(int page) {
        List<Component> lines = new ArrayList<>();
        lines.add(Component.literal(""));
        lines.add(Component.literal("§6§l━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"));
        lines.add(Component.literal("§5§l        ✦ THE WIZARD'S HANDBOOK ✦"));
        lines.add(Component.literal("§6§l━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"));
        lines.add(Component.literal(""));

        switch (page) {
            case 0 -> showTableOfContents(lines);
            case 1 -> showWandsPage(lines);
            case 2 -> showManaSystemPage(lines);
            case 3 -> showSpellsPage(lines);
            case 4 -> showManaRecoveryPage(lines);
            case 5 -> showProgressionPage(lines);
            case 6 -> showVillagersPage(lines);
            default -> showTableOfContents(lines);
        }

        lines.add(Component.literal(""));
        lines.add(Component.literal("§6§l━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"));
        lines.add(Component.literal("§7Use §e/handbook <0-6>§7 to view other pages"));
        lines.add(Component.literal(""));
        return lines;
    }

    private static void showTableOfContents(List<Component> lines) {
        text(lines, "§e§lTABLE OF CONTENTS");
        text(lines, "");
        text(lines, "§b1. Wands §7- Your magical tool");
        text(lines, "§b2. Mana System §7- Power source");
        text(lines, "§b3. Spells §7- Cast magic");
        text(lines, "§b4. Mana Recovery §7- Stay charged");
        text(lines, "§b5. Progression §7- Get new spells");
        text(lines, "§b6. Villagers §7- Wandmakers");
        text(lines, "");
        text(lines, "§7Use §e/handbook <page>§7 to read a page.");
    }

    private static void showWandsPage(List<Component> lines) {
        text(lines, "§e§l1. WANDS - YOUR MAGICAL TOOL");
        text(lines, "");
        text(lines, "§7You need a wand to cast spells.");
        text(lines, "§7Power changes the damage, healing and duration of some spells.");
        text(lines, "");
        wand(lines, HarryPotterItemsInit.BASIC_WAND, ChatFormatting.GOLD,
                "Starter wand. Also crafted or bought at level 1");
        wand(lines, HarryPotterItemsInit.UNICORN_WAND, ChatFormatting.WHITE, "Bought at level 3 or 4");
        wand(lines, HarryPotterItemsInit.APPRENTICE_WAND, ChatFormatting.GREEN, "Bought at level 2");
        wand(lines, HarryPotterItemsInit.PHOENIX_WAND, ChatFormatting.LIGHT_PURPLE, "Bought at level 2 or 4");
        wand(lines, HarryPotterItemsInit.DRAGON_WAND, ChatFormatting.DARK_RED, "Bought at level 3 or 4");
        wand(lines, HarryPotterItemsInit.MASTER_WAND, ChatFormatting.AQUA, "Bought at level 3, 4 or 5");
        wand(lines, HarryPotterItemsInit.ELDER_WAND, ChatFormatting.DARK_PURPLE, "Bought at level 5");
    }

    private static void showManaSystemPage(List<Component> lines) {
        text(lines, "§e§l2. MANA SYSTEM - POWER SOURCE");
        text(lines, "");
        text(lines, "§7Casting a spell costs mana.");
        text(lines, "");
        text(lines, "§bDefault: §e" + ManaCapability.DEFAULT_MAX_MANA + " mana");
        text(lines, "");
        text(lines, "§6Natural Regeneration:");
        text(lines, "  §8• §a" + perSecond(ManaRegenHandler.BASE_REGEN_RATE + ManaRegenHandler.STANDING_BONUS)
                + " mana a second");
        text(lines, "  §8• Slower while sprinting");
        text(lines, "");
        text(lines, "§6Bonuses:");
        text(lines, "  §8• Hunger above " + ManaRegenHandler.WELL_FED_FOOD_LEVEL + ": §a+"
                + perSecond(ManaRegenHandler.WELL_FED_BONUS) + " a second");
        text(lines, "  §8• Regeneration effect: §a+"
                + perSecond(ManaRegenHandler.REGEN_POTION_BONUS) + " a second");
        text(lines, "");
        text(lines, "§7Check your mana: §e/mana check");
    }

    private static void showSpellsPage(List<Component> lines) {
        text(lines, "§e§l3. SPELLS - CAST MAGIC");
        text(lines, "");
        text(lines, "§7Right-click with a wand to cast.");
        text(lines, "§7Shift + Right-click to pick a spell.");
        text(lines, "§7A spell book's tooltip says what its spell does.");
        text(lines, "");
        SpellRegistry.getAllSpells().values().forEach(spell -> lines.add(spell.getDisplayName().copy()
                .withStyle(ChatFormatting.GREEN)
                .append(Component.literal(" §7(" + spell.getManaCost() + " mana) - "
                        + StringUtils.capitalize(spell.getType().name().toLowerCase(Locale.ROOT))))));
        text(lines, "");
        text(lines, "§aLumos §7lights up the dark from your wand tip. Cast it again, or cast Nox, to turn it off.");
        text(lines, "§4Avada Kedavra §7takes half a heart of your max health for good and damages your wand.");
    }

    private static void showManaRecoveryPage(List<Component> lines) {
        text(lines, "§e§l4. MANA RECOVERY - STAY CHARGED");
        text(lines, "");
        text(lines, "§6Natural Regeneration:");
        text(lines, "  §8• Mana comes back on its own");
        text(lines, "  §8• Keep your hunger high for a bonus");
        text(lines, "");
        text(lines, "§6Mana Potions §7(right-click to drink):");
        potion(lines, HarryPotterItemsInit.MINOR_MANA_POTION);
        potion(lines, HarryPotterItemsInit.MANA_POTION);
        potion(lines, HarryPotterItemsInit.GREATER_MANA_POTION);
        text(lines, "  §8Only in Creative mode for now");
    }

    private static void showProgressionPage(List<Component> lines) {
        text(lines, "§e§l5. PROGRESSION - GET NEW SPELLS");
        text(lines, "");
        text(lines, "§6You start with:");
        text(lines, "  §8• A basic wand and this handbook");
        text(lines, "  §8• Lumos and Nox");
        text(lines, "");
        text(lines, "§6Spell books:");
        text(lines, "  §8• Accio: craft with a book, 4 lapis lazuli and a feather");
        text(lines, "  §8• Stupefy: craft with a book, 4 redstone and blaze powder");
        text(lines, "  §8• Wandmakers also sell both");
        text(lines, "  §8• Lumos Maxima: craft with a book and 4 glowstone dust");
        text(lines, "  §8• Lumos Solem: add a sunflower to that recipe");
        text(lines, "  §8• Avada Kedavra: a level 5 wandmaker");
        text(lines, "  §8• All other books: Creative mode only for now");
        text(lines, "");
        text(lines, "§6Better wands:");
        text(lines, "  §8• Buy them from wandmakers");
    }

    private static void showVillagersPage(List<Component> lines) {
        text(lines, "§e§l6. VILLAGERS - WANDMAKERS");
        text(lines, "");
        text(lines, "§6Wandmaker Profession:");
        text(lines, "  §8• Job site: Enchanting Table");
        text(lines, "  §8• Place one near a villager without a job");
        text(lines, "");
        text(lines, "§6Trades §7(each level adds two, picked at random):");
        text(lines, "  §7Novice: §8Basic wand, Accio book");
        text(lines, "  §7Apprentice: §8Vine and Phoenix wands, Accio and Stupefy books");
        text(lines, "  §7Journeyman: §8Unicorn, Dragon and Sensi wands, Stupefy book, a book");
        text(lines, "  §7Expert: §8Phoenix, Dragon, Unicorn and Sensi wands, a blank enchanted book");
        text(lines, "  §7Master: §8Elder and Sensi wands, Avada Kedavra book, a blank enchanted book");
        text(lines, "");
        text(lines, "§7Mr. Ollivander in Diagon Alley is a Master.");
        text(lines, "§7Find him with §e/diagonalley§7.");
    }

    private static void text(List<Component> lines, String line) {
        lines.add(Component.literal(line));
    }

    private static void wand(List<Component> lines, RegistryObject<Item> wand, ChatFormatting colour, String source) {
        int power = Math.round(((WandItem) wand.get()).getPowerMultiplier() * 100);
        lines.add(wand.get().getDescription().copy().withStyle(colour)
                .append(Component.literal(" §7(" + power + "% power)")));
        text(lines, "  §8• " + source);
    }

    private static void potion(List<Component> lines, RegistryObject<Item> potion) {
        lines.add(Component.literal("  §8• ").append(potion.get().getDescription())
                .append(Component.literal(": §a+" + ((ManaPotionItem) potion.get()).getManaRestored() + " mana")));
    }

    private static int perSecond(float rate) {
        return Math.round(rate * 20 / ManaRegenHandler.REGEN_FREQUENCY);
    }
}
