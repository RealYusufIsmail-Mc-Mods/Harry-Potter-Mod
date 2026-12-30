package io.github.realyusufismail.harrypotter.capabilities;

import io.github.realyusufismail.harrypotter.network.PacketHandler;
import io.github.realyusufismail.harrypotter.network.SyncSpellKnowledgePacket;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

import java.util.Set;

/**
 * Helper class for managing player spell knowledge.
 */
public class SpellKnowledgeHelper {

    /**
     * Get a player's spell knowledge
     */
    public static SpellKnowledgeCapability getSpellKnowledge(Player player) {
        return WizardData.get(player).getSpellKnowledge();
    }

    /**
     * Check if player knows a spell
     */
    public static boolean knowsSpell(Player player, String spellId) {
        return getSpellKnowledge(player).knowsSpell(spellId);
    }

    /**
     * Teach a spell to a player
     * @return true if spell was newly learned
     */
    public static boolean learnSpell(Player player, String spellId, String spellName) {
        SpellKnowledgeCapability knowledge = getSpellKnowledge(player);

        // Check if already known
        if (knowledge.knowsSpell(spellId)) {
            player.sendSystemMessage(Component.literal("§7You already know " + spellName + "!"));
            return false;
        }

        // Learn the spell
        knowledge.learnSpell(spellId);

        // Notify player with fancy message
        player.sendSystemMessage(Component.literal(""));
        player.sendSystemMessage(Component.literal("§6§l✦ NEW SPELL LEARNED ✦"));
        player.sendSystemMessage(Component.literal("§e" + spellName));
        player.sendSystemMessage(Component.literal("§7You can now cast this spell with your wand!"));
        player.sendSystemMessage(Component.literal(""));
        return true;
    }

    /**
     * Get total number of spells known
     */
    public static int getKnownSpellCount(Player player) {
        return getSpellKnowledge(player).getKnownSpells().size();
    }

    /**
     * Forget a spell (admin command)
     */
    public static void forgetSpell(Player player, String spellId) {
        getSpellKnowledge(player).forgetSpell(spellId);
    }

    /**
     * Clear all spells (admin command)
     */
    public static void clearAllSpells(Player player) {
        getSpellKnowledge(player).clearSpells();
        if (player instanceof ServerPlayer serverPlayer) {
            PacketHandler.sendToPlayer(new SyncSpellKnowledgePacket(Set.of()), serverPlayer);
        }
        player.sendSystemMessage(Component.literal("§cAll spells forgotten!"));
    }
}

