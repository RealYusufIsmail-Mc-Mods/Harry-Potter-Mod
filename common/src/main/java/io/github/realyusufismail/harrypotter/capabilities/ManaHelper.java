package io.github.realyusufismail.harrypotter.capabilities;

import net.minecraft.world.entity.player.Player;

/**
 * Helper class for accessing player mana.
 * Provides convenient static methods for mana operations.
 */
public class ManaHelper {

    /**
     * Get player's current mana.
     */
    public static int getMana(Player player) {
        ManaCapability data = WizardData.get(player).getMana();
        return data.getMana();
    }

    /**
     * Set player's mana.
     */
    public static void setMana(Player player, int mana) {
        ManaCapability data = WizardData.get(player).getMana();
        data.setMana(mana);
    }

    /**
     * Get player's max mana.
     */
    public static int getMaxMana(Player player) {
        ManaCapability data = WizardData.get(player).getMana();
        return data.getMaxMana();
    }

    /**
     * Set player's max mana.
     */
    public static void setMaxMana(Player player, int maxMana) {
        ManaCapability data = WizardData.get(player).getMana();
        data.setMaxMana(maxMana);
    }

    /**
     * Add mana to player.
     * @return true if mana was added
     */
    public static boolean addMana(Player player, int amount) {
        ManaCapability data = WizardData.get(player).getMana();
        return data.addMana(amount);
    }

    /**
     * Consume mana from player.
     * Creative mode players have unlimited mana.
     * @return true if mana was consumed (or player is in creative), false if not enough mana
     */
    public static boolean consumeMana(Player player, int amount) {
        // Creative mode = unlimited mana
        if (player.isCreative()) {
            return true;
        }
        ManaCapability data = WizardData.get(player).getMana();
        return data.consumeMana(amount);
    }

    /**
     * Check if player has enough mana.
     * Creative mode players always have enough mana.
     */
    public static boolean hasMana(Player player, int amount) {
        // Creative mode = unlimited mana
        if (player.isCreative()) {
            return true;
        }
        ManaCapability data = WizardData.get(player).getMana();
        return data.hasMana(amount);
    }

    /**
     * Get mana as percentage (0.0 - 1.0).
     */
    public static float getManaPercentage(Player player) {
        ManaCapability data = WizardData.get(player).getMana();
        if (data.getMaxMana() == 0) return 0.0f;
        return (float) data.getMana() / (float) data.getMaxMana();
    }

    /**
     * Regenerate player's mana (call every tick).
     */
    public static void regenerateMana(Player player) {
        ManaCapability data = WizardData.get(player).getMana();
        data.regenerate();
    }
}

