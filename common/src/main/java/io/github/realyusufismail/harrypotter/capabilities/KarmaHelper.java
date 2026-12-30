package io.github.realyusufismail.harrypotter.capabilities;

import net.minecraft.world.entity.player.Player;

/**
 * Helper class for accessing and modifying player karma.
 */
public class KarmaHelper {
    public static final int UNFORGIVABLE_KARMA_CHANGE = -25;
    public static final float BASE_MAX_HEALTH = 20.0f;
    public static final float MIN_MAX_HEALTH = 2.0f;


    /**
     * Get the player's karma capability.
     */
    public static KarmaCapability getKarmaCapability(Player player) {
        return WizardData.get(player).getKarma();
    }

    /**
     * Get the player's current karma level.
     */
    public static int getKarma(Player player) {
        return getKarmaCapability(player).getKarma();
    }

    /**
     * Set the player's karma level.
     */
    public static void setKarma(Player player, int karma) {
        getKarmaCapability(player).setKarma(karma);
    }

    /**
     * Add or subtract karma from the player.
     */
    public static void addKarma(Player player, int amount) {
        getKarmaCapability(player).addKarma(amount);
    }

    /**
     * Get the number of times the player used unforgivable curses.
     */
    public static int getUnforgivableCount(Player player) {
        return getKarmaCapability(player).getUnforgivableCount();
    }

    /**
     * Record that the player used an unforgivable curse.
     * This permanently reduces their max health.
     */
    public static void useUnforgivableCurse(Player player) {
        KarmaCapability karma = getKarmaCapability(player);
        karma.incrementUnforgivableCount();
        karma.addKarma(UNFORGIVABLE_KARMA_CHANGE);

        // Apply permanent health penalty
        applyHealthPenalty(player);
    }

    /**
     * Apply the permanent health penalty from unforgivable curses.
     * Each use removes 1 HP (half a heart) permanently.
     */
    public static void applyHealthPenalty(Player player) {
        int penalty = getKarmaCapability(player).getHealthPenalty();

        // Max health attribute: 20.0 = 10 hearts
        // Each penalty removes 1 HP (0.5 hearts)
        float newMaxHealth = BASE_MAX_HEALTH - penalty;

        // Don't go below 2 HP (1 heart) - player must have at least 1 heart
        newMaxHealth = Math.max(MIN_MAX_HEALTH, newMaxHealth);

        // Set max health attribute
        player.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH)
            .setBaseValue(newMaxHealth);

        // Heal to new max if current health exceeds it
        if (player.getHealth() > newMaxHealth) {
            player.setHealth(newMaxHealth);
        }
    }

    /**
     * Check if player is a dark wizard.
     */
    public static boolean isDarkWizard(Player player) {
        return getKarmaCapability(player).isDarkWizard();
    }

    /**
     * Check if player is a light wizard.
     */
    public static boolean isLightWizard(Player player) {
        return getKarmaCapability(player).isLightWizard();
    }

    /**
     * Get the permanent health penalty in HP (half hearts).
     */
    public static int getHealthPenalty(Player player) {
        return getKarmaCapability(player).getHealthPenalty();
    }
}

