package io.github.realyusufismail.harrypotter.capabilities;

import net.minecraft.world.entity.player.Player;

/**
 * Helper class for managing player's selected spell.
 */
public class SelectedSpellHelper {

    /**
     * Get a player's selected spell capability
     */
    public static SelectedSpellCapability getSelectedSpellCapability(Player player) {
        return player.getData(io.github.realyusufismail.harrypotter.core.init.HarryPotterAttachments.SELECTED_SPELL);
    }

    /**
     * Get the currently selected spell ID
     */
    public static String getSelectedSpell(Player player) {
        return getSelectedSpellCapability(player).getSelectedSpell();
    }

    /**
     * Set the currently selected spell
     */
    public static void setSelectedSpell(Player player, String spellId) {
        getSelectedSpellCapability(player).setSelectedSpell(spellId);
    }
}

