package io.github.realyusufismail.harrypotter.alley;

import io.github.realyusufismail.harrypotter.HarryPotterMod;
import io.github.realyusufismail.harrypotter.capabilities.WizardData;
import io.github.realyusufismail.harrypotter.worldgen.structures.DiagonAlleyStructure.DiagonAlleyPiece;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.portal.DimensionTransition;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.nio.charset.StandardCharsets;
import java.util.Comparator;
import java.util.UUID;

public final class DiagonAlley {
    public static final ResourceLocation ID =
            ResourceLocation.fromNamespaceAndPath(HarryPotterMod.MODID, "diagon_alley");
    public static final ResourceKey<Level> LEVEL = ResourceKey.create(Registries.DIMENSION, ID);
    public static final int BUILD_VERSION = 1;
    public static final BlockPos CENTRE = new BlockPos(0, 64, 0);
    public static final BlockPos ARCH = CENTRE.offset(0, 1, -DiagonAlleyPiece.STREET_LENGTH / 2);
    public static final int ARCH_WIDTH = 3;
    public static final int ARCH_HEIGHT = 3;
    public static final Direction ARCH_FACING = Direction.SOUTH;
    public static final Vec3 ARRIVAL = Vec3.atBottomCenterOf(ARCH.relative(ARCH_FACING, 2));
    public static final UUID OLLIVANDER =
            UUID.nameUUIDFromBytes((ID + "/ollivander").getBytes(StandardCharsets.UTF_8));
    private static final int FALL_DEPTH = 8;
    private static final int STREET_RADIUS = 4;
    private static final TicketType<ChunkPos> STREET =
            TicketType.create(ID.toString(), Comparator.comparingLong(ChunkPos::toLong), 100);

    private static BlockPos ollivanderHome;

    private DiagonAlley() {
    }

    public static boolean isInside(Entity entity) {
        return entity.level().dimension() == LEVEL;
    }

    public static boolean enter(ServerPlayer player, WayBack comeBackTo) {
        ServerLevel alley = player.server.getLevel(LEVEL);
        if (alley == null || !player.isAlive()) {
            return false;
        }
        build(alley);
        expectOllivander(alley);
        if (!isInside(player)) {
            WizardData.get(player).setWayBack(comeBackTo);
        }
        return travel(player, new DimensionTransition(alley, ARRIVAL, Vec3.ZERO, ARCH_FACING.toYRot(), 0,
                DimensionTransition.DO_NOTHING));
    }

    public static boolean leave(ServerPlayer player) {
        return isInside(player) && player.isAlive() && travel(player, wayOut(player));
    }

    public static void build(ServerLevel alley) {
        build(alley, () -> alley.save(null, true, false));
    }

    public static void build(ServerLevel alley, Runnable saveStreet) {
        DiagonAlleySite site = DiagonAlleySite.of(alley);
        if (site.builtVersion() != 0) {
            return;
        }
        Entity ticking = AlleyProtection.setTicking(null);
        try {
            DiagonAlleyStreet.build(alley);
        } finally {
            AlleyProtection.setTicking(ticking);
        }
        saveStreet.run();
        site.setBuiltVersion(BUILD_VERSION);
        alley.getDataStorage().save();
    }

    public static void expectOllivander(ServerLevel alley) {
        DiagonAlleySite.of(alley).setLookingForOllivander(true);
    }

    public static void tick(MinecraftServer server) {
        ServerLevel alley = server.getLevel(LEVEL);
        if (alley == null) {
            return;
        }
        if (DiagonAlleySite.of(alley).isLookingForOllivander()) {
            lookForOllivander(alley);
        }
        if (alley.getEntity(OLLIVANDER) instanceof Villager ollivander && ollivander.isAlive()) {
            keepInShop(ollivander);
        }
    }

    public static void catchFall(ServerPlayer player) {
        if (!isInside(player) || player.isSpectator() || player.getAbilities().flying
                || player.getY() >= CENTRE.getY() - FALL_DEPTH) {
            return;
        }
        build(player.serverLevel());
        Vec3 spot = SafeSpot.near(player.serverLevel(), ARRIVAL);
        if (spot == null) {
            leave(player);
            return;
        }
        player.teleportTo(player.serverLevel(), spot.x, spot.y, spot.z, ARCH_FACING.toYRot(), 0);
        player.setDeltaMovement(Vec3.ZERO);
        player.resetFallDistance();
    }

    private static void keepInShop(Villager ollivander) {
        if (ollivanderHome == null) {
            ollivanderHome = DiagonAlleyPiece.hidden(CENTRE, OLLIVANDER).ollivanderPos();
        }
        ollivander.getBrain().getMemory(MemoryModuleType.WALK_TARGET)
                .filter(walk -> !isInShop(walk.getTarget().currentPosition()))
                .ifPresent(walk -> {
                    ollivander.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
                    ollivander.getNavigation().stop();
                });
        if (!isInShop(ollivander.position())) {
            ollivander.getNavigation().stop();
            ollivander.teleportTo(ollivanderHome.getX() + 0.5, ollivanderHome.getY(), ollivanderHome.getZ() + 0.5);
        }
    }

    private static boolean isInShop(Vec3 pos) {
        return new AABB(ollivanderHome).inflate(0, 1, 0).expandTowards(-2, 0, -4).expandTowards(1, 0, 1)
                .contains(pos);
    }

    private static void lookForOllivander(ServerLevel alley) {
        ChunkPos centre = new ChunkPos(CENTRE);
        alley.getChunkSource().addRegionTicket(STREET, centre, STREET_RADIUS, centre);
        DiagonAlleySite site = DiagonAlleySite.of(alley);
        DiagonAlleyPiece street = DiagonAlleyPiece.hidden(CENTRE, OLLIVANDER);
        BoundingBox box = street.getBoundingBox();
        BlockPos home = street.ollivanderPos();
        Entity found = alley.getEntity(OLLIVANDER);
        if (found != null && found.isAlive()) {
            if (!AABB.of(box).setMaxY(CENTRE.getY() + DiagonAlleyStreet.BARRIER_HEIGHT).contains(found.position())) {
                found.teleportTo(home.getX() + 0.5, home.getY(), home.getZ() + 0.5);
            }
            site.setLookingForOllivander(false);
            return;
        }
        boolean loaded = ChunkPos.rangeClosed(new ChunkPos(box.minX() >> 4, box.minZ() >> 4),
                        new ChunkPos(box.maxX() >> 4, box.maxZ() >> 4))
                .allMatch(chunk -> alley.areEntitiesLoaded(chunk.toLong()));
        if (loaded && DiagonAlleyPiece.addOllivander(alley, home, OLLIVANDER)) {
            site.setLookingForOllivander(false);
        }
    }

    private static boolean travel(ServerPlayer player, DimensionTransition transition) {
        if (player.isSleeping()) {
            player.stopSleepInBed(true, true);
        }
        player.stopRiding();
        boolean moved = player.changeDimension(transition) != null;
        player.resetFallDistance();
        return moved;
    }

    private static DimensionTransition wayOut(ServerPlayer player) {
        WayBack back = WizardData.get(player).getWayBack();
        if (back != null && back.dimension() != LEVEL) {
            ServerLevel level = player.server.getLevel(back.dimension());
            DimensionTransition there = level == null ? null : safely(level, back.pos(), back.yRot());
            if (there != null) {
                return there;
            }
        }
        if (player.getRespawnPosition() != null) {
            DimensionTransition bed =
                    player.findRespawnPositionAndUseSpawnBlock(true, DimensionTransition.DO_NOTHING);
            if (!bed.missingRespawnBlock() && bed.newLevel().dimension() != LEVEL) {
                DimensionTransition there = safely(bed.newLevel(), bed.pos(), bed.yRot());
                if (there != null) {
                    return there;
                }
            }
        }
        return worldSpawn(player);
    }

    private static DimensionTransition worldSpawn(ServerPlayer player) {
        ServerLevel overworld = player.server.overworld();
        BlockPos spawn = overworld.getSharedSpawnPos();
        float angle = overworld.getSharedSpawnAngle();
        DimensionTransition there = safely(overworld, Vec3.atBottomCenterOf(spawn), angle);
        if (there == null) {
            overworld.getChunk(new ChunkPos(spawn).x, new ChunkPos(spawn).z);
            BlockPos surface = overworld.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, spawn);
            there = safely(overworld, Vec3.atBottomCenterOf(surface), angle);
        }
        return there != null ? there
                : new DimensionTransition(overworld, player, DimensionTransition.DO_NOTHING);
    }

    private static DimensionTransition safely(ServerLevel level, Vec3 wanted, float yRot) {
        Vec3 spot = SafeSpot.near(level, wanted);
        return spot == null ? null
                : new DimensionTransition(level, spot, Vec3.ZERO, yRot, 0, DimensionTransition.DO_NOTHING);
    }
}
