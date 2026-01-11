package io.github.realyusufismail.harrypotter.events;

import io.github.realyusufismail.harrypotter.HarryPotterMod;
import io.github.realyusufismail.harrypotter.capabilities.ManaHelper;
import io.github.realyusufismail.harrypotter.capabilities.SelectedSpellHelper;
import io.github.realyusufismail.harrypotter.capabilities.SpellKnowledgeHelper;
import io.github.realyusufismail.harrypotter.compat.WandLightingHandler;
import io.github.realyusufismail.harrypotter.core.init.HarryPotterItemsInit;
import io.github.realyusufismail.harrypotter.spells.impl.LumosSpell;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

/**
 * Handles player-related events such as joining, spawning, and disconnecting.
 */
@EventBusSubscriber(modid = HarryPotterMod.MODID)
public class PlayerEventHandler {

    private static final String FIRST_JOIN_TAG = "harrypottermod:first_join";

    /**
     * Give new players a basic wand and starter spell.
     */
    @SubscribeEvent
    public static void onPlayerJoin(PlayerEvent.PlayerLoggedInEvent event) {
        Player player = event.getEntity();

        // Sync spell knowledge to client
        if (player instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
            java.util.Set<String> knownSpells = SpellKnowledgeHelper.getSpellKnowledge(serverPlayer).getKnownSpells();
            io.github.realyusufismail.harrypotter.network.PacketHandler.sendToPlayer(
                new io.github.realyusufismail.harrypotter.network.SyncSpellKnowledgePacket(knownSpells),
                serverPlayer
            );
        }

        // Apply karma health penalty (ensures it persists across logins)
        io.github.realyusufismail.harrypotter.capabilities.KarmaHelper.applyHealthPenalty(player);

        // Check if this is the player's first join
        boolean isFirstJoin = !player.getPersistentData().getBoolean(FIRST_JOIN_TAG);

        if (isFirstJoin) {
            // Mark as joined
            player.getPersistentData().putBoolean(FIRST_JOIN_TAG, true);

            // Give basic wand
            player.getInventory().add(new ItemStack(HarryPotterItemsInit.BASIC_WAND.get()));

            // Teach Lumos and Nox spells automatically (starter spells!)
            SpellKnowledgeHelper.learnSpell(player, "lumos", "Lumos");
            SpellKnowledgeHelper.learnSpell(player, "nox", "Nox");

            // Set Lumos as the default selected spell
            SelectedSpellHelper.setSelectedSpell(player, "lumos");

            // Welcome message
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
    }

    /**
     * Restore mana when player respawns.
     */
    @SubscribeEvent
    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        Player player = event.getEntity();

        // Restore mana to full on respawn
        int maxMana = ManaHelper.getMaxMana(player);
        ManaHelper.setMana(player, maxMana);

        player.sendSystemMessage(Component.literal("§bYour mana has been restored!"));
    }

    /**
     * Clean up lights when player disconnects to prevent memory leaks and lag.
     */
    @SubscribeEvent
    public static void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        Player player = event.getEntity();

        // Remove all Lumos lights for this player
        if (!player.level().isClientSide()) {
            LumosSpell.removeAllPlayerLights(player.getUUID(), player.level());
        }

        // Clean up dynamic wand lighting
        WandLightingHandler.cleanupPlayer(player.getUUID());
    }
}

