package io.github.realyusufismail.harrypotter.events;

import io.github.realyusufismail.harrypotter.HarryPotterMod;
import io.github.realyusufismail.harrypotter.capabilities.KarmaHelper;
import io.github.realyusufismail.harrypotter.capabilities.SelectedSpellHelper;
import io.github.realyusufismail.harrypotter.capabilities.SpellKnowledgeHelper;
import io.github.realyusufismail.harrypotter.capabilities.WizardData;
import io.github.realyusufismail.harrypotter.core.init.HarryPotterItemsInit;
import io.github.realyusufismail.harrypotter.network.PacketHandler;
import io.github.realyusufismail.harrypotter.network.SyncSpellKnowledgePacket;
import io.github.realyusufismail.harrypotter.spells.impl.LumosSpell;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public class PlayerJoinHandler {
    public static void onPlayerLogin(ServerPlayer player) {
        WizardData data = WizardData.get(player);
        LumosSpell.syncLumosStateFromData(player);
        HarryPotterMod.LOGGER.debug("Synced Lumos state for joining player: {}", player.getName().getString());
        giveStarterKit(player, data);
        giveHandbook(player, data);
    }

    private static void giveStarterKit(ServerPlayer player, WizardData data) {
        PacketHandler.sendToPlayer(
                new SyncSpellKnowledgePacket(SpellKnowledgeHelper.getSpellKnowledge(player).getKnownSpells()),
                player
        );

        KarmaHelper.applyHealthPenalty(player);

        if (data.isFirstJoinDone()) {
            return;
        }

        data.setFirstJoinDone(true);

        player.getInventory().add(new ItemStack(HarryPotterItemsInit.BASIC_WAND.get()));

        SpellKnowledgeHelper.learnSpell(player, "lumos", "Lumos");
        SpellKnowledgeHelper.learnSpell(player, "nox", "Nox");

        SelectedSpellHelper.setSelectedSpell(player, "lumos");

        player.sendSystemMessage(Component.literal(""));
        player.sendSystemMessage(Component.literal("§6§l━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"));
        player.sendSystemMessage(Component.literal("§5§l    Welcome to the Harry Potter Mod!"));
        player.sendSystemMessage(Component.literal("§6§l━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"));
        player.sendSystemMessage(Component.literal(""));
        player.sendSystemMessage(Component.literal("§7You've received:"));
        player.sendSystemMessage(Component.literal("  §e• Basic Wand"));
        player.sendSystemMessage(Component.literal("  §e• Lumos spell (create light)"));
        player.sendSystemMessage(Component.literal("  §e• Nox spell (remove light)"));
        player.sendSystemMessage(Component.literal(""));
        player.sendSystemMessage(Component.literal("§6How to use:"));
        player.sendSystemMessage(Component.literal("  §7• §eRight-Click§7 wand to cast selected spell"));
        player.sendSystemMessage(Component.literal("  §7• §eShift+Right-Click§7 to open spell selector"));
        player.sendSystemMessage(Component.literal("  §7• Select §eNox§7 to turn off Lumos"));
        player.sendSystemMessage(Component.literal(""));
        player.sendSystemMessage(Component.literal("§7Find spell books to learn more spells!"));
        player.sendSystemMessage(Component.literal("§7Use §e/handbook§7 to view the guide."));
        player.sendSystemMessage(Component.literal(""));
    }

    private static void giveHandbook(ServerPlayer player, WizardData data) {
        if (data.isHandbookReceived()) {
            return;
        }

        ItemStack handbook = new ItemStack(HarryPotterItemsInit.WIZARDS_HANDBOOK.get());
        player.addItem(handbook);

        // Mark as received
        data.setHandbookReceived(true);

        // Welcome message
        player.sendSystemMessage(Component.literal(""));
        player.sendSystemMessage(Component.literal("§6§l━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"));
        player.sendSystemMessage(Component.literal("§5§l    Welcome to the Harry Potter Mod!"));
        player.sendSystemMessage(Component.literal("§6§l━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"));
        player.sendSystemMessage(Component.literal(""));
        player.sendSystemMessage(Component.literal("§7You've received a §eWizard's Handbook§7!"));
        player.sendSystemMessage(Component.literal("§7Right-click it to learn about magic."));
        player.sendSystemMessage(Component.literal(""));
        player.sendSystemMessage(Component.literal("§7Or use §e/handbook§7 to view pages anytime!"));
        player.sendSystemMessage(Component.literal(""));
        player.sendSystemMessage(Component.literal("§aGood luck on your magical journey! ✦"));
        player.sendSystemMessage(Component.literal(""));
    }
}
