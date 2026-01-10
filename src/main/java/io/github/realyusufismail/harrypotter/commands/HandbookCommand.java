package io.github.realyusufismail.harrypotter.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/**
 * Command to view the Wizard's Handbook pages.
 * /handbook - Show table of contents
 * /handbook <page> - Show specific page
 */
public class HandbookCommand {

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
                Commands.literal("handbook")
                        .executes(context -> showPage(context, 0))
                        .then(Commands.argument("page", IntegerArgumentType.integer(0, 6))
                                .executes(context -> showPage(context, IntegerArgumentType.getInteger(context, "page"))))
        );
    }

    private static int showPage(CommandContext<CommandSourceStack> context, int page) {
        if (!(context.getSource().getEntity() instanceof ServerPlayer player)) {
            return 0;
        }

        player.sendSystemMessage(Component.literal(""));
        player.sendSystemMessage(Component.literal("§6§l━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"));
        player.sendSystemMessage(Component.literal("§5§l        ✦ THE WIZARD'S HANDBOOK ✦"));
        player.sendSystemMessage(Component.literal("§6§l━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"));
        player.sendSystemMessage(Component.literal(""));

        switch (page) {
            case 0 -> showTableOfContents(player);
            case 1 -> showWandsPage(player);
            case 2 -> showManaSystemPage(player);
            case 3 -> showSpellsPage(player);
            case 4 -> showManaRecoveryPage(player);
            case 5 -> showProgressionPage(player);
            case 6 -> showVillagersPage(player);
            default -> {
                player.sendSystemMessage(Component.literal("§cInvalid page! Use 0-6."));
                return 0;
            }
        }

        player.sendSystemMessage(Component.literal(""));
        player.sendSystemMessage(Component.literal("§6§l━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"));
        player.sendSystemMessage(Component.literal("§7Use §e/handbook <0-6>§7 to view other pages"));
        player.sendSystemMessage(Component.literal(""));

        return 1;
    }

    private static void showTableOfContents(ServerPlayer player) {
        player.sendSystemMessage(Component.literal("§e§lTABLE OF CONTENTS"));
        player.sendSystemMessage(Component.literal(""));
        player.sendSystemMessage(Component.literal("§b1. Wands §7- Your magical tool"));
        player.sendSystemMessage(Component.literal("§b2. Mana System §7- Power source"));
        player.sendSystemMessage(Component.literal("§b3. Spells §7- Cast magic"));
        player.sendSystemMessage(Component.literal("§b4. Mana Recovery §7- Stay charged"));
        player.sendSystemMessage(Component.literal("§b5. Progression §7- Become stronger"));
        player.sendSystemMessage(Component.literal("§b6. Villagers §7- Wandmakers & traders"));
        player.sendSystemMessage(Component.literal(""));
        player.sendSystemMessage(Component.literal("§7Examples:"));
        player.sendSystemMessage(Component.literal("  §e/handbook 1 §7- View wands page"));
        player.sendSystemMessage(Component.literal("  §e/handbook 3 §7- View spells page"));
    }

    private static void showWandsPage(ServerPlayer player) {
        player.sendSystemMessage(Component.literal("§e§l1. WANDS - YOUR MAGICAL TOOL"));
        player.sendSystemMessage(Component.literal(""));
        player.sendSystemMessage(Component.literal("§7Wands are essential for casting spells!"));
        player.sendSystemMessage(Component.literal(""));
        player.sendSystemMessage(Component.literal("§6Basic Wand §7(50% power)"));
        player.sendSystemMessage(Component.literal("  §8• Your first wand"));
        player.sendSystemMessage(Component.literal("  §8• Can cast basic spells"));
        player.sendSystemMessage(Component.literal(""));
        player.sendSystemMessage(Component.literal("§dPhoenix Wand §7(100% power)"));
        player.sendSystemMessage(Component.literal("  §8• Balanced and reliable"));
        player.sendSystemMessage(Component.literal("  §8• Good for all spell types"));
        player.sendSystemMessage(Component.literal(""));
        player.sendSystemMessage(Component.literal("§4Dragon Wand §7(150% power)"));
        player.sendSystemMessage(Component.literal("  §8• Powerful but unstable"));
        player.sendSystemMessage(Component.literal("  §8• Best for combat spells"));
        player.sendSystemMessage(Component.literal(""));
        player.sendSystemMessage(Component.literal("§fUnicorn Wand §7(120% power)"));
        player.sendSystemMessage(Component.literal("  §8• Healing and protective magic"));
        player.sendSystemMessage(Component.literal(""));
        player.sendSystemMessage(Component.literal("§5Elder Wand §7(200% power)"));
        player.sendSystemMessage(Component.literal("  §8• The most powerful wand"));
        player.sendSystemMessage(Component.literal("  §8• Required for dark magic"));
    }

    private static void showManaSystemPage(ServerPlayer player) {
        player.sendSystemMessage(Component.literal("§e§l2. MANA SYSTEM - POWER SOURCE"));
        player.sendSystemMessage(Component.literal(""));
        player.sendSystemMessage(Component.literal("§7Every wizard has a mana pool!"));
        player.sendSystemMessage(Component.literal(""));
        player.sendSystemMessage(Component.literal("§bDefault: §e100/100 mana"));
        player.sendSystemMessage(Component.literal(""));
        player.sendSystemMessage(Component.literal("§6Natural Regeneration:"));
        player.sendSystemMessage(Component.literal("  §8• Standing: §a3 mana/second §7(fast)"));
        player.sendSystemMessage(Component.literal("  §8• Walking: §e2 mana/second §7(normal)"));
        player.sendSystemMessage(Component.literal("  §8• Sprinting: §c1 mana/second §7(slow)"));
        player.sendSystemMessage(Component.literal(""));
        player.sendSystemMessage(Component.literal("§6Bonuses:"));
        player.sendSystemMessage(Component.literal("  §8• Well-fed (hunger > 15): §a+0.5/sec"));
        player.sendSystemMessage(Component.literal("  §8• Regeneration potion: §a+1/sec"));
        player.sendSystemMessage(Component.literal(""));
        player.sendSystemMessage(Component.literal("§7Check your mana: §e/mana check"));
    }

    private static void showSpellsPage(ServerPlayer player) {
        player.sendSystemMessage(Component.literal("§e§l3. SPELLS - CAST MAGIC"));
        player.sendSystemMessage(Component.literal(""));
        player.sendSystemMessage(Component.literal("§7Right-click with a wand to cast!"));
        player.sendSystemMessage(Component.literal(""));
        player.sendSystemMessage(Component.literal("§aLumos §7(5 mana) - Charm"));
        player.sendSystemMessage(Component.literal("  §8• Creates a light source"));
        player.sendSystemMessage(Component.literal("  §8• Follows you as you move"));
        player.sendSystemMessage(Component.literal("  §8• Cast again to reposition"));
        player.sendSystemMessage(Component.literal(""));
        player.sendSystemMessage(Component.literal("§cNox §7(0 mana) - Charm"));
        player.sendSystemMessage(Component.literal("  §8• Extinguishes Lumos light"));
        player.sendSystemMessage(Component.literal("  §8• Free to cast"));
        player.sendSystemMessage(Component.literal(""));
        player.sendSystemMessage(Component.literal("§4Avada Kedavra §7(100 mana) - Curse"));
        player.sendSystemMessage(Component.literal("  §8• §4⚠ UNFORGIVABLE CURSE ⚠"));
        player.sendSystemMessage(Component.literal("  §8• Instant death projectile"));
        player.sendSystemMessage(Component.literal("  §8• Severe side effects on caster"));
        player.sendSystemMessage(Component.literal("  §8• Requires 200% power wand"));
        player.sendSystemMessage(Component.literal(""));
        player.sendSystemMessage(Component.literal("§7More spells coming soon!"));
    }

    private static void showManaRecoveryPage(ServerPlayer player) {
        player.sendSystemMessage(Component.literal("§e§l4. MANA RECOVERY - STAY CHARGED"));
        player.sendSystemMessage(Component.literal(""));
        player.sendSystemMessage(Component.literal("§6Natural Regeneration:"));
        player.sendSystemMessage(Component.literal("  §8• Automatic and passive"));
        player.sendSystemMessage(Component.literal("  §8• Stand still for faster regen"));
        player.sendSystemMessage(Component.literal("  §8• Keep hunger high for bonus"));
        player.sendSystemMessage(Component.literal(""));
        player.sendSystemMessage(Component.literal("§6Mana Potions:"));
        player.sendSystemMessage(Component.literal("  §8• Minor: §a+25 mana §7(instant)"));
        player.sendSystemMessage(Component.literal("  §8• Standard: §a+50 mana §7(instant)"));
        player.sendSystemMessage(Component.literal("  §8• Greater: §a+100 mana §7(full restore)"));
        player.sendSystemMessage(Component.literal(""));
        player.sendSystemMessage(Component.literal("§6Mana Crystal Block:"));
        player.sendSystemMessage(Component.literal("  §8• Place in your base"));
        player.sendSystemMessage(Component.literal("  §8• Right-click: §a+10 mana"));
        player.sendSystemMessage(Component.literal("  §8• 5 charges, recharges slowly"));
        player.sendSystemMessage(Component.literal("  §8• Glows when charged"));
        player.sendSystemMessage(Component.literal(""));
        player.sendSystemMessage(Component.literal("§7Tip: Build mana rooms with crystals!"));
    }

    private static void showProgressionPage(ServerPlayer player) {
        player.sendSystemMessage(Component.literal("§e§l5. PROGRESSION - BECOME STRONGER"));
        player.sendSystemMessage(Component.literal(""));
        player.sendSystemMessage(Component.literal("§6Early Game:"));
        player.sendSystemMessage(Component.literal("  §8• Find or buy a Basic Wand"));
        player.sendSystemMessage(Component.literal("  §8• Learn Lumos and Nox"));
        player.sendSystemMessage(Component.literal("  §8• Practice spell casting"));
        player.sendSystemMessage(Component.literal(""));
        player.sendSystemMessage(Component.literal("§6Mid Game:"));
        player.sendSystemMessage(Component.literal("  §8• Upgrade to Phoenix/Unicorn Wand"));
        player.sendSystemMessage(Component.literal("  §8• Craft mana potions"));
        player.sendSystemMessage(Component.literal("  §8• Learn more spells"));
        player.sendSystemMessage(Component.literal("  §8• Build a mana crystal"));
        player.sendSystemMessage(Component.literal(""));
        player.sendSystemMessage(Component.literal("§6Late Game:"));
        player.sendSystemMessage(Component.literal("  §8• Obtain Dragon or Elder Wand"));
        player.sendSystemMessage(Component.literal("  §8• Master advanced spells"));
        player.sendSystemMessage(Component.literal("  §8• Create mana crystal networks"));
        player.sendSystemMessage(Component.literal(""));
        player.sendSystemMessage(Component.literal("§6End Game:"));
        player.sendSystemMessage(Component.literal("  §8• All spells unlocked"));
        player.sendSystemMessage(Component.literal("  §8• Powerful wands"));
        player.sendSystemMessage(Component.literal("  §8• Efficient mana management"));
    }

    private static void showVillagersPage(ServerPlayer player) {
        player.sendSystemMessage(Component.literal("§e§l6. VILLAGERS - WANDMAKERS & TRADERS"));
        player.sendSystemMessage(Component.literal(""));
        player.sendSystemMessage(Component.literal("§6Wandmaker Profession:"));
        player.sendSystemMessage(Component.literal("  §8• Special villager profession"));
        player.sendSystemMessage(Component.literal("  §8• Trades wands and magical items"));
        player.sendSystemMessage(Component.literal("  §8• Job site: Wand Crafting Table"));
        player.sendSystemMessage(Component.literal(""));
        player.sendSystemMessage(Component.literal("§6Trades (by level):"));
        player.sendSystemMessage(Component.literal("  §7Novice: §8Basic Wands, Spell Books"));
        player.sendSystemMessage(Component.literal("  §7Apprentice: §8Minor Mana Potions"));
        player.sendSystemMessage(Component.literal("  §7Journeyman: §8Phoenix Wands"));
        player.sendSystemMessage(Component.literal("  §7Expert: §8Dragon/Unicorn Wands"));
        player.sendSystemMessage(Component.literal("  §7Master: §8Elder Wand, Rare Items"));
        player.sendSystemMessage(Component.literal(""));
        player.sendSystemMessage(Component.literal("§7Look for Wandmaker villages!"));
        player.sendSystemMessage(Component.literal("§7Or place a Wand Crafting Table"));
        player.sendSystemMessage(Component.literal("§7near an unemployed villager."));
    }
}

