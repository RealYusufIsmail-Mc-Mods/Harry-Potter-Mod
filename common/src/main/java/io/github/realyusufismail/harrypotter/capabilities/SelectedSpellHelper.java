package io.github.realyusufismail.harrypotter.capabilities;

import net.minecraft.world.entity.player.Player;

public class SelectedSpellHelper {

    /**
     * Get the currently selected spell ID
     */
    public static String getSelectedSpell(Player player) {
        return WizardDataTypes.SELECTED_SPELL.get(player);
    }

    /**
     * Set the currently selected spell
     */
    public static void setSelectedSpell(Player player, String spellId) {
        WizardDataTypes.SELECTED_SPELL.set(player, spellId);
    }
}
