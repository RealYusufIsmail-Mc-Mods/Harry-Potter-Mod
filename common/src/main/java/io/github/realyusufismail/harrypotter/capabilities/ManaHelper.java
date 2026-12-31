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
        return WizardDataTypes.MANA.get(player).mana();
    }

    /**
     * Set player's mana.
     */
    public static void setMana(Player player, int mana) {
        WizardDataTypes.MANA.update(player, data -> data.withMana(mana));
    }

    /**
     * Get player's max mana.
     */
    public static int getMaxMana(Player player) {
        return WizardDataTypes.MANA.get(player).maxMana();
    }

    /**
     * Set player's max mana.
     */
    public static void setMaxMana(Player player, int maxMana) {
        WizardDataTypes.MANA.update(player, data -> data.withMaxMana(maxMana));
    }

    /**
     * Add mana to player.
     * @return true if mana was added
     */
    public static boolean addMana(Player player, int amount) {
        Mana data = WizardDataTypes.MANA.get(player);
        if (data.mana() >= data.maxMana()) {
            return false;
        }
        Mana added = new Mana(Math.min(data.mana() + amount, data.maxMana()), data.maxMana());
        WizardDataTypes.MANA.set(player, added);
        return added.mana() != data.mana();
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

        Mana data = WizardDataTypes.MANA.get(player);
        if (data.mana() < amount) {
            return false;
        }
        WizardDataTypes.MANA.set(player, new Mana(data.mana() - amount, data.maxMana()));
        return true;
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

        return getMana(player) >= amount;
    }

    /**
     * Get mana as percentage (0.0 - 1.0).
     */
    public static float getManaPercentage(Player player) {
        Mana data = WizardDataTypes.MANA.get(player);
        if (data.maxMana() == 0) return 0.0f;
        return (float) data.mana() / (float) data.maxMana();
    }

    /**
     * Regenerate player's mana, keeping fractions for the next call.
     */
    public static void regenerateMana(Player player, float rate) {
        Mana data = WizardDataTypes.MANA.get(player);
        if (data.mana() >= data.maxMana()) {
            return;
        }

        float stored = WizardDataTypes.MANA_REGEN.get(player) + rate;
        if (stored >= 1.0f) {
            int whole = (int) stored;
            stored -= whole;
            addMana(player, whole);
        }
        WizardDataTypes.MANA_REGEN.set(player, stored);
    }

    public static boolean hasLumosActive(Player player) {
        return WizardDataTypes.LUMOS.get(player);
    }

    public static void setLumosActive(Player player, boolean active) {
        WizardDataTypes.LUMOS.set(player, active);
    }
}
