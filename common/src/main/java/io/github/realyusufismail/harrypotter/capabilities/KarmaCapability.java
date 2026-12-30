package io.github.realyusufismail.harrypotter.capabilities;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;

/**
 * Implementation of karma capability.
 * Tracks morality and permanent health penalties from unforgivable curses.
 */
public class KarmaCapability implements IKarmaCapability {

    public static final int MIN_KARMA = -100;
    public static final int MAX_KARMA = 100;
    public static final int DARK_WIZARD_THRESHOLD = -30;
    public static final int LIGHT_WIZARD_THRESHOLD = 30;
    public static final int HEALTH_PENALTY_PER_CURSE = 1;

    private int karma = 0; // Starts neutral
    private int unforgivableCount = 0; // Number of times unforgivable curses were used

    @Override
    public int getKarma() {
        return karma;
    }

    @Override
    public void setKarma(int karma) {
        this.karma = Math.max(MIN_KARMA, Math.min(karma, MAX_KARMA));
    }

    @Override
    public void addKarma(int amount) {
        setKarma(this.karma + amount);
    }

    @Override
    public int getUnforgivableCount() {
        return unforgivableCount;
    }

    @Override
    public void incrementUnforgivableCount() {
        this.unforgivableCount++;
    }

    @Override
    public int getHealthPenalty() {
        // Each unforgivable curse use = 1 HP (half heart) removed permanently
        return unforgivableCount * HEALTH_PENALTY_PER_CURSE;
    }

    @Override
    public boolean isDarkWizard() {
        return karma <= DARK_WIZARD_THRESHOLD;
    }

    @Override
    public boolean isLightWizard() {
        return karma >= LIGHT_WIZARD_THRESHOLD;
    }

    public CompoundTag serializeNBT(HolderLookup.Provider provider) {
        CompoundTag tag = new CompoundTag();
        tag.putInt("karma", karma);
        tag.putInt("unforgivableCount", unforgivableCount);
        return tag;
    }

    public void deserializeNBT(HolderLookup.Provider provider, CompoundTag tag) {
        this.karma = tag.getInt("karma");
        this.unforgivableCount = tag.getInt("unforgivableCount");
    }
}

