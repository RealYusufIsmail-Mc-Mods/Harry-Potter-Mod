package io.github.realyusufismail.harrypotter.entities;

import io.github.realyusufismail.harrypotter.HarryPotterMod;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.storage.DimensionDataStorage;

import java.util.HashMap;
import java.util.Map;

public class TomReturns extends SavedData {
    public static final int DELAY = 20 * 60;
    public static final String NAME = HarryPotterMod.MODID + "_tom_returns";
    private static final SavedData.Factory<TomReturns> FACTORY = new SavedData.Factory<>(TomReturns::new,
            TomReturns::load, DataFixTypes.SAVED_DATA_COMMAND_STORAGE);

    private final Map<BlockPos, Long> due = new HashMap<>();

    public static TomReturns of(ServerLevel level) {
        return of(level.getDataStorage());
    }

    public static TomReturns of(DimensionDataStorage storage) {
        return storage.computeIfAbsent(FACTORY, NAME);
    }

    public static void tick(MinecraftServer server) {
        if (server.getTickCount() % 20 != 0) {
            return;
        }
        for (ServerLevel level : server.getAllLevels()) {
            TomReturns returns = level.getDataStorage().get(FACTORY, NAME);
            if (returns != null) {
                returns.bringBack(level);
            }
        }
    }

    public void schedule(BlockPos home, long time) {
        due.putIfAbsent(home.immutable(), time);
        setDirty();
    }

    public Long dueTime(BlockPos home) {
        return due.get(home);
    }

    public void cancel(BlockPos home) {
        if (due.remove(home) != null) {
            setDirty();
        }
    }

    public void bringBack(ServerLevel level) {
        boolean changed = due.entrySet().removeIf(entry -> {
            BlockPos home = entry.getKey();
            return level.getGameTime() >= entry.getValue()
                    && level.areEntitiesLoaded(ChunkPos.asLong(home))
                    && level.isPositionEntityTicking(home)
                    && (Tom.isAt(level, home) || Tom.comeBack(level, home));
        });
        if (changed) {
            setDirty();
        }
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag list = new ListTag();
        due.forEach((home, time) -> {
            CompoundTag entry = new CompoundTag();
            entry.putLong("Home", home.asLong());
            entry.putLong("Time", time);
            list.add(entry);
        });
        tag.put("Returns", list);
        return tag;
    }

    private static TomReturns load(CompoundTag tag, HolderLookup.Provider registries) {
        TomReturns returns = new TomReturns();
        for (Tag element : tag.getList("Returns", Tag.TAG_COMPOUND)) {
            CompoundTag entry = (CompoundTag) element;
            returns.due.put(BlockPos.of(entry.getLong("Home")), entry.getLong("Time"));
        }
        return returns;
    }
}
