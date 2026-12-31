package io.github.realyusufismail.harrypotter.capabilities;

import io.github.realyusufismail.harrypotter.advancements.WizardProgress;
import io.github.realyusufismail.harrypotter.spells.SpellRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.player.Player;

import java.util.HashSet;
import java.util.Set;
import java.util.function.Consumer;

/**
 * Helper class for managing player spell knowledge.
 */
public class SpellKnowledgeHelper {

    public static Set<String> getKnownSpells(Player player) {
        return WizardDataTypes.KNOWN_SPELLS.get(player);
    }

    /**
     * Check if player knows a spell
     */
    public static boolean knowsSpell(Player player, String spellId) {
        return getKnownSpells(player).contains(spellId);
    }

    /**
     * Teach a spell to a player
     * @return true if spell was newly learned
     */
    public static boolean learnSpell(Player player, String spellId) {
        MutableComponent spellName = SpellRegistry.getDisplayName(spellId).copy();

        // Check if already known
        if (knowsSpell(player, spellId)) {
            player.sendSystemMessage(Component.literal("§7You already know ")
                    .append(spellName.withStyle(ChatFormatting.GRAY))
                    .append(Component.literal("§7!")));
            return false;
        }

        // Learn the spell
        change(player, known -> known.add(spellId));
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
        return getKnownSpells(player).size();
    }

    /**
     * Forget a spell (admin command)
     */
    public static void forgetSpell(Player player, String spellId) {
        change(player, known -> known.remove(spellId));
    }

    /**
     * Clear all spells (admin command)
     */
    public static void clearAllSpells(Player player) {
        change(player, Set::clear);
        player.sendSystemMessage(Component.literal("§cAll spells forgotten!"));
    }

    private static void change(Player player, Consumer<Set<String>> change) {
        Set<String> known = new HashSet<>(getKnownSpells(player));
        change.accept(known);
        WizardDataTypes.KNOWN_SPELLS.set(player, WizardDataTypes.spells(known));
    }
}
