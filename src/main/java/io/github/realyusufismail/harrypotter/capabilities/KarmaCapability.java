package io.github.realyusufismail.harrypotter.capabilities;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.neoforged.neoforge.common.util.INBTSerializable;

/**
 * Implementation of karma capability.
 * Tracks morality and permanent health penalties from unforgivable curses.
 */
public class KarmaCapability implements IKarmaCapability, INBTSerializable<CompoundTag> {

    private static final int MIN_KARMA = -100;
    private static final int MAX_KARMA = 100;
    private static final int DARK_WIZARD_THRESHOLD = -30;
    private static final int LIGHT_WIZARD_THRESHOLD = 30;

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
        return unforgivableCount;
    }

    @Override
    public boolean isDarkWizard() {
        return karma <= DARK_WIZARD_THRESHOLD;
    }

    @Override
    public boolean isLightWizard() {
        return karma >= LIGHT_WIZARD_THRESHOLD;
    }

    @Override
    public CompoundTag serializeNBT(HolderLookup.Provider provider) {
        CompoundTag tag = new CompoundTag();
        tag.putInt("karma", karma);
        tag.putInt("unforgivableCount", unforgivableCount);
        return tag;
    }

    @Override
    public void deserializeNBT(HolderLookup.Provider provider, CompoundTag tag) {
        this.karma = tag.getInt("karma");
        this.unforgivableCount = tag.getInt("unforgivableCount");
    }
}

