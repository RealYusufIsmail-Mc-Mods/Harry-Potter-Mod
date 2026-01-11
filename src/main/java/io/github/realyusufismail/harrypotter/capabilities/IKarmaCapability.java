package io.github.realyusufismail.harrypotter.capabilities;

/**
 * Interface for player karma/morality system.
 * Tracks the use of unforgivable curses and their permanent consequences.
 */
public interface IKarmaCapability {

    /**
     * Get the current karma level.
     * Negative karma = dark wizard, Positive karma = light wizard
     * @return karma value (-100 to +100)
     */
    int getKarma();

    /**
     * Set the karma level.
     * @param karma the karma to set (will be clamped to -100 to +100)
     */
    void setKarma(int karma);

    /**
     * Add or subtract karma.
     * @param amount the amount to add (negative to subtract)
     */
    void addKarma(int amount);

    /**
     * Get the number of times unforgivable curses were used.
     * @return unforgivable curse usage count
     */
    int getUnforgivableCount();

    /**
     * Increment the unforgivable curse counter.
     * Each use permanently reduces max health.
     */
    void incrementUnforgivableCount();

    /**
     * Get the permanent health penalty from using unforgivable curses.
     * Each use removes 1 HP (half a heart) permanently.
     * @return health penalty in HP (half hearts)
     */
    int getHealthPenalty();

    /**
     * Check if player is considered a dark wizard.
     * @return true if karma is very negative
     */
    boolean isDarkWizard();

    /**
     * Check if player is considered a light wizard.
     * @return true if karma is very positive
     */
    boolean isLightWizard();
}

