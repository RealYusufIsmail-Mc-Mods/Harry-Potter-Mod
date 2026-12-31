package io.github.realyusufismail.harrypotter.capabilities;

import io.github.realyusufismail.harrypotter.advancements.WizardProgress;
import io.github.realyusufismail.harrypotter.spells.SpellRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.player.Player;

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
    public static boolean learnSpell(Player player, String spellId) {
        SpellKnowledgeCapability knowledge = getSpellKnowledge(player);
        MutableComponent spellName = SpellRegistry.getDisplayName(spellId).copy();

        // Check if already known
        if (knowledge.knowsSpell(spellId)) {
            player.sendSystemMessage(Component.literal("§7You already know ")
                    .append(spellName.withStyle(ChatFormatting.GRAY))
                    .append(Component.literal("§7!")));
            return false;
        }

        // Learn the spell
        knowledge.learnSpell(spellId);
        WizardProgress.spellsKnown(player);

        // Notify player with fancy message
        player.sendSystemMessage(Component.literal(""));
        player.sendSystemMessage(Component.literal("§6§l✦ NEW SPELL LEARNED ✦"));
        player.sendSystemMessage(spellName.withStyle(ChatFormatting.YELLOW));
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
        player.sendSystemMessage(Component.literal("§cAll spells forgotten!"));
    }
}

