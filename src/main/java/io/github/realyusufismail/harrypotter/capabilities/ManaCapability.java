package io.github.realyusufismail.harrypotter.capabilities;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.neoforged.neoforge.common.util.INBTSerializable;

/**
 * Default implementation of mana capability.
 * Handles mana storage, regeneration, and consumption.
 */
public class ManaCapability implements IManaCapability, INBTSerializable<CompoundTag> {

    // Default values
    private static final int DEFAULT_MAX_MANA = 100;
    private static final float DEFAULT_REGEN_RATE = 0.1f; // 0.1 mana per tick = 2 per second

    private int mana;
    private int maxMana;
    private float regenRate;
    private float regenAccumulator; // Accumulates fractional regen
    private boolean hasLumosActive; // Persistent Lumos state

    public ManaCapability() {
        this.maxMana = DEFAULT_MAX_MANA;
        this.mana = DEFAULT_MAX_MANA; // Start with full mana
        this.regenRate = DEFAULT_REGEN_RATE;
        this.regenAccumulator = 0.0f;
        this.hasLumosActive = false;
    }

    @Override
    public int getMana() {
        return mana;
    }

    @Override
    public void setMana(int mana) {
        this.mana = Math.max(0, Math.min(mana, maxMana));
    }

    @Override
    public int getMaxMana() {
        return maxMana;
    }

    @Override
    public void setMaxMana(int maxMana) {
        this.maxMana = Math.max(0, maxMana);
        // Clamp current mana to new max
        if (this.mana > this.maxMana) {
            this.mana = this.maxMana;
        }
    }

    @Override
    public boolean addMana(int amount) {
        if (mana >= maxMana) {
            return false;
        }

        int oldMana = mana;
        mana = Math.min(mana + amount, maxMana);
        return mana != oldMana;
    }

    @Override
    public boolean consumeMana(int amount) {
        if (mana < amount) {
            return false;
        }

        mana -= amount;
        return true;
    }

    @Override
    public boolean hasMana(int amount) {
        return mana >= amount;
    }

    @Override
    public void regenerate() {
        if (mana >= maxMana) {
            return;
        }

        // Accumulate fractional regeneration
        regenAccumulator += regenRate;

        // Convert to whole mana points
        if (regenAccumulator >= 1.0f) {
            int regenAmount = (int) regenAccumulator;
            regenAccumulator -= regenAmount;
            addMana(regenAmount);
        }
    }

    @Override
    public float getRegenRate() {
        return regenRate;
    }

    @Override
    public void setRegenRate(float rate) {
        this.regenRate = Math.max(0, rate);
    }

    // Lumos state persistence
    public boolean hasLumosActive() {
        return hasLumosActive;
    }

    public void setLumosActive(boolean active) {
        this.hasLumosActive = active;
    }

    @Override
    public CompoundTag serializeNBT(HolderLookup.Provider provider) {
        CompoundTag tag = new CompoundTag();
        tag.putInt("mana", mana);
        tag.putInt("maxMana", maxMana);
        tag.putFloat("regenRate", regenRate);
        tag.putFloat("regenAccumulator", regenAccumulator);
        tag.putBoolean("hasLumosActive", hasLumosActive);
        return tag;
    }

    @Override
    public void deserializeNBT(HolderLookup.Provider provider, CompoundTag tag) {
        this.mana = tag.getInt("mana");
        this.maxMana = tag.getInt("maxMana");
        this.regenRate = tag.getFloat("regenRate");
        this.regenAccumulator = tag.getFloat("regenAccumulator");
        this.hasLumosActive = tag.getBoolean("hasLumosActive");
    }
}

