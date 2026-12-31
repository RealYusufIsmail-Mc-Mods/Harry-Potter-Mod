package io.github.realyusufismail.harrypotter.worldgen;

import com.mojang.datafixers.util.Pair;
import io.github.realyusufismail.harrypotter.HarryPotterMod;
import io.github.realyusufismail.harrypotter.mixin.StructureTemplatePoolAccessor;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;

import java.util.ArrayList;
import java.util.List;

public final class VillagePubs {
    public static final StructurePoolElement PUB = StructurePoolElement
            .single(HarryPotterMod.MODID + ":village/leaky_cauldron")
            .apply(StructureTemplatePool.Projection.RIGID);
    private static final String PUB_NAME = PUB.toString();

    public static final List<String> KINDS = List.of("plains", "desert", "savanna", "snowy", "taiga");
    public static final int WEIGHT = 1;

    private VillagePubs() {
    }

    public static ResourceLocation terminators(String village) {
        return ResourceLocation.withDefaultNamespace("village/" + village + "/terminators");
    }

    public static void add(MinecraftServer server) {
        Registry<StructureTemplatePool> pools = server.registryAccess().registryOrThrow(Registries.TEMPLATE_POOL);
        KINDS.forEach(village -> pools.getOptional(terminators(village)).ifPresentOrElse(
                pool -> add(pool),
                () -> HarryPotterMod.LOGGER.warn("No pool {}, so no pub in {} villages", terminators(village),
                        village)));
    }

    public static void add(StructureTemplatePool pool) {
        StructureTemplatePoolAccessor access = (StructureTemplatePoolAccessor) pool;
        List<Pair<StructurePoolElement, Integer>> raw = access.harrypottermod$getRawTemplates();
        if (raw.stream().anyMatch(entry -> entry.getFirst() == PUB)) {
            return;
        }
        List<Pair<StructurePoolElement, Integer>> withPub = new ArrayList<>(raw);
        withPub.add(Pair.of(PUB, WEIGHT));
        access.harrypottermod$setRawTemplates(withPub);
        for (int i = 0; i < WEIGHT; i++) {
            access.harrypottermod$getTemplates().add(PUB);
        }
    }

    public static void keepOne(List<StructurePoolElement> candidates, List<?> pieces) {
        if (!candidates.contains(PUB) || pieces.isEmpty()) {
            return;
        }
        if (isZombie(pieces.get(0)) || pieces.stream().anyMatch(VillagePubs::isPub)) {
            candidates.removeIf(candidate -> candidate == PUB);
        }
    }

    public static boolean isInside(ServerLevel level, BlockPos pos) {
        return level.isLoaded(pos) && level.structureManager().startsForStructure(new ChunkPos(pos), structure -> true).stream()
                .flatMap(start -> start.getPieces().stream())
                .anyMatch(piece -> isPub(piece) && piece.getBoundingBox().isInside(pos));
    }

    private static boolean isPub(Object piece) {
        return piece instanceof PoolElementStructurePiece house
                && house.getElement().toString().equals(PUB_NAME);
    }

    private static boolean isZombie(Object townCentre) {
        return townCentre instanceof PoolElementStructurePiece centre
                && centre.getElement().toString().contains("/zombie/");
    }
}
