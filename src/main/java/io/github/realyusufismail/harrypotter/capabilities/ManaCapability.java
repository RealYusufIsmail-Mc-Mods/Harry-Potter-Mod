package io.github.realyusufismail.harrypotter.capabilities;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.neoforged.neoforge.common.util.INBTSerializable;

/**
 * Implementation of the mana capability.
 * Handles mana storage, consumption, and regeneration.
 */
public class ManaCapability implements IManaCapability, INBTSerializable<CompoundTag> {
    private int mana;
    private int maxMana;
    private int regenCooldown = 0;

    private static final int DEFAULT_MAX_MANA = 100;
    private static final int REGEN_DELAY = 60; // 3 seconds after casting
    private static final int REGEN_RATE = 1; // Mana per tick during regen
    private static final int REGEN_INTERVAL = 10; // Ticks between regen

    public ManaCapability() {
        this.maxMana = DEFAULT_MAX_MANA;
        this.mana = maxMana;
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
        this.maxMana = maxMana;
        if (this.mana > maxMana) {
            this.mana = maxMana;
        }
    }

    @Override
    public boolean consumeMana(int amount) {
        if (mana >= amount) {
            mana -= amount;
            regenCooldown = REGEN_DELAY;
            return true;
        }
        return false;
    }

    @Override
    public void tick() {
        if (mana < maxMana) {
            if (regenCooldown > 0) {
                regenCooldown--;
            } else {
                if (mana < maxMana && regenCooldown % REGEN_INTERVAL == 0) {
                    setMana(mana + REGEN_RATE);
                }
            }
        }
    }

    @Override
    public CompoundTag serializeNBT(HolderLookup.Provider provider) {
        CompoundTag tag = new CompoundTag();
        tag.putInt("mana", mana);
        tag.putInt("maxMana", maxMana);
        return tag;
    }

    @Override
    public void deserializeNBT(HolderLookup.Provider provider, CompoundTag tag) {
        this.maxMana = tag.getInt("maxMana");
        this.mana = tag.getInt("mana");
    }
}

