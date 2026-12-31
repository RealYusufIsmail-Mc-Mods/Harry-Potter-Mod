package io.github.realyusufismail.harrypotter.capabilities;

import net.minecraft.nbt.CompoundTag;

public interface WizardPlayer {
    CompoundTag harrypottermod$unconvertedSave();

    void harrypottermod$keepUnconvertedSave(CompoundTag tag);

    boolean harrypottermod$isBackInOldStreet();

    void harrypottermod$setBackInOldStreet(boolean backInOldStreet);
}
