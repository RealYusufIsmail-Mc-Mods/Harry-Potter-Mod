package io.github.realyusufismail.harrypotter.capabilities;

/**
 * Interface for player mana capabilities.
 * Handles mana storage, regeneration, and consumption for spell casting.
 */
public interface IManaCapability {

    /**
     * Get the current mana amount.
     * @return current mana
     */
    int getMana();

    /**
     * Set the current mana amount.
     * @param mana the mana to set (will be clamped to 0-maxMana)
     */
    void setMana(int mana);

    /**
     * Get the maximum mana capacity.
     * @return max mana
     */
    int getMaxMana();

    /**
     * Set the maximum mana capacity.
     * @param maxMana the max mana to set
     */
    void setMaxMana(int maxMana);

    /**
     * Add mana to the current amount.
     * @param amount the amount to add
     * @return true if mana was added, false if already at max
     */
    boolean addMana(int amount);

    /**
     * Consume mana for spell casting.
     * @param amount the amount to consume
     * @return true if mana was consumed, false if not enough mana
     */
    boolean consumeMana(int amount);

    /**
     * Check if player has enough mana for a spell.
     * @param amount the amount to check
     * @return true if player has enough mana
     */
    boolean hasMana(int amount);

    /**
     * Regenerate mana over time (called every tick).
     */
    void regenerate();

    /**
     * Get the mana regeneration rate per tick.
     * @return regeneration rate
     */
    float getRegenRate();

    /**
     * Set the mana regeneration rate per tick.
     * @param rate the regeneration rate
     */
    void setRegenRate(float rate);
}

