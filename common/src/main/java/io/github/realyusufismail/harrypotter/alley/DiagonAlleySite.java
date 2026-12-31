package io.github.realyusufismail.harrypotter.alley;

import io.github.realyusufismail.harrypotter.HarryPotterMod;
import io.github.realyusufismail.harrypotter.entities.Wizard;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.storage.DimensionDataStorage;

import java.util.LinkedHashSet;
import java.util.Set;

public class DiagonAlleySite extends SavedData {
    public static final String NAME = HarryPotterMod.MODID + "_diagon_alley";
    private static final String BUILT_VERSION = "BuiltVersion";
    private static final String SORTING_STRAYS = "SortingStrays";
    private static final SavedData.Factory<DiagonAlleySite> FACTORY = new SavedData.Factory<>(DiagonAlleySite::new,
            DiagonAlleySite::load, DataFixTypes.SAVED_DATA_COMMAND_STORAGE);

    private final Set<Wizard> crowd = new LinkedHashSet<>();
    private int builtVersion;
    private boolean lookingForOllivander;
    private boolean sortingStrays;
    private boolean peopled;
    private boolean doorsShut;

    public static DiagonAlleySite of(ServerLevel level) {
        return of(level.getDataStorage());
    }

    public static DiagonAlleySite of(DimensionDataStorage storage) {
        return storage.computeIfAbsent(FACTORY, NAME);
    }

    public boolean areDoorsShut() {
        return doorsShut;
    }

    public void setDoorsShut(boolean doorsShut) {
        this.doorsShut = doorsShut;
    }

    public boolean isPeopled() {
        return peopled;
    }

    public void setPeopled(boolean peopled) {
        this.peopled = peopled;
    }

    public Set<Wizard> crowd() {
        return crowd;
    }

    public boolean isLookingForOllivander() {
        return lookingForOllivander;
    }

    public void setLookingForOllivander(boolean lookingForOllivander) {
        this.lookingForOllivander = lookingForOllivander;
    }

    public boolean isSortingStrays() {
        return sortingStrays;
    }

    public void setSortingStrays(boolean sortingStrays) {
        this.sortingStrays = sortingStrays;
        setDirty();
    }

    public int builtVersion() {
        return builtVersion;
    }

    public void setBuiltVersion(int builtVersion) {
        this.builtVersion = builtVersion;
        setDirty();
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putInt(BUILT_VERSION, builtVersion);
        tag.putBoolean(SORTING_STRAYS, sortingStrays);
        return tag;
    }

    private static DiagonAlleySite load(CompoundTag tag, HolderLookup.Provider registries) {
        DiagonAlleySite site = new DiagonAlleySite();
        site.builtVersion = tag.getInt(BUILT_VERSION);
        site.sortingStrays = tag.getBoolean(SORTING_STRAYS);
        return site;
    }
}
